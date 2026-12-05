package dev.freunberger.aoc.utils

import jdk.jfr.Recording
import jdk.jfr.consumer.RecordedEvent
import jdk.jfr.consumer.RecordedFrame
import jdk.jfr.consumer.RecordingFile
import java.io.DataInputStream
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.readLines

/**
 * Samples a part with the JDK's Flight Recorder while it runs warm, and maps the samples back to the lines of
 * the day's source file: which lines (with everything they call) take the time, which functions, which methods
 * the CPU is actually in, and which lines allocate. Kotlin `inline` functions (`filter`, `all`, …) are compiled
 * into the caller under made-up line numbers; those are mapped back to the line that calls them.
 */
internal object Profiler {
    class Settings(
        val warmup: Long,
        val time: Long,
        val interval: Duration,
        val top: Int,
        val keepJfr: Path?,
    )

    class Result(
        val runs: List<Long>,
        val events: List<RecordedEvent>,
        val threadId: Long,
    )

    /** Runs [part] repeatedly for [Settings.time] while recording. [run] does one timed run and returns its nanos. */
    fun record(
        settings: Settings,
        run: () -> Long,
    ): Result {
        var elapsed = 0L
        while (elapsed < settings.warmup) elapsed += run()

        val file = Files.createTempFile("aoc-profile-", ".jfr")
        val runs = mutableListOf<Long>()
        Recording().use { recording ->
            recording.enable("jdk.ExecutionSample").withPeriod(settings.interval)
            recording.enable("jdk.ObjectAllocationSample").with("throttle", "2000/s").withStackTrace()
            recording.enable("jdk.GarbageCollection")
            recording.start()
            elapsed = 0L
            while (elapsed < settings.time || runs.size < 3) {
                val nanos = run()
                runs += nanos
                elapsed += nanos
            }
            recording.stop()
            recording.dump(file)
        }
        settings.keepJfr?.let { Files.copy(file, it, java.nio.file.StandardCopyOption.REPLACE_EXISTING) }
        val events = RecordingFile.readAllEvents(file)
        Files.deleteIfExists(file)
        return Result(runs, events, Thread.currentThread().threadId())
    }

    // ---------------------------------------------------------------- analysis

    /** A line of the solution's source, after undoing Kotlin's inlining. */
    private data class SourceLine(
        val file: Path?,
        val fileName: String,
        val line: Int,
    )

    private class Located(
        val at: SourceLine,
        /** The inline function (e.g. `_Collections.kt`) the sample was in, if any. */
        val inlinedFrom: String?,
    )

    fun report(
        puzzle: Puzzle,
        result: Result,
        settings: Settings,
    ) {
        val pkg = "dev.freunberger.aoc${puzzle.year}.day%02d.".format(puzzle.day)
        val samples =
            result.events.filter {
                it.eventType.name == "jdk.ExecutionSample" && it.getThread("sampledThread")?.javaThreadId == result.threadId
            }
        val allocations =
            result.events.filter {
                it.eventType.name == "jdk.ObjectAllocationSample" && it.thread?.javaThreadId == result.threadId
            }
        val gcs = result.events.filter { it.eventType.name == "jdk.GarbageCollection" }
        val runs = result.runs.size
        val median = result.runs.sorted()[runs / 2]
        val total = result.runs.sum()

        println(
            dim("  $runs runs in ${formatDuration(total)}, median ${formatDuration(median)} · ") +
                dim("${samples.size} CPU samples every ${formatDuration(settings.interval.toNanos())}"),
        )
        if (samples.isEmpty()) {
            println(yellow("  No samples: the part ran too briefly. Try a longer --time."))
            return
        }

        val byLine = mutableMapOf<SourceLine, Int>()
        val inlineTag = mutableMapOf<SourceLine, MutableMap<String, Int>>()
        val byFunction = mutableMapOf<String, Int>()
        val bySelf = mutableMapOf<String, Int>()
        var inYourCode = 0
        for (sample in samples) {
            val frames = sample.stackTrace?.frames ?: continue
            bySelf.merge(describe(frames.first(), pkg), 1, Int::plus)
            val own = frames.firstOrNull { isOwn(it, pkg) }
            if (own != null) {
                inYourCode++
                val located = locate(own)
                byLine.merge(located.at, 1, Int::plus)
                located.inlinedFrom?.let { inlineTag.getOrPut(located.at) { mutableMapOf() }.merge(it, 1, Int::plus) }
            }
            frames.filter { isOwn(it, pkg) }.map { functionName(it) }.toSet().forEach { byFunction.merge(it, 1, Int::plus) }
        }

        val n = samples.size.toDouble()
        val multipleFiles = byLine.keys.map { it.fileName }.toSet().size > 1
        val lineWidth = byLine.keys.maxOfOrNull { label(it, multipleFiles).length } ?: 4

        println()
        println(bold("  Lines") + dim("  where your code spends the time, with the library calls it makes"))
        byLine.entries.sortedByDescending { it.value }.take(settings.top).filter { it.value / n >= 0.005 }.forEach { (at, count) ->
            val tag = inlineTag[at]?.maxByOrNull { it.value }?.key?.let { dim("  ⟵ inlined $it") } ?: ""
            println("  ${pct(count / n)} ${bar(count / n)}  ${dim(label(at, multipleFiles).padStart(lineWidth))}  ${sourceText(at)}$tag")
        }
        val outside = samples.size - inYourCode
        if (outside / n >= 0.005) println(dim("  ${pct(outside / n)} outside your code (runner, parsing in utils before your code is on the stack, …)"))

        println()
        println(bold("  Functions") + dim("  including everything they call"))
        byFunction.entries.sortedByDescending { it.value }.take(settings.top).filter { it.value / n >= 0.005 }.forEach { (name, count) ->
            println("  ${pct(count / n)} ${bar(count / n)}  $name")
        }

        println()
        println(bold("  Hottest methods") + dim("  where the CPU actually is (self time)"))
        bySelf.entries.sortedByDescending { it.value }.take(settings.top).filter { it.value / n >= 0.005 }.forEach { (name, count) ->
            println("  ${pct(count / n)} ${bar(count / n)}  $name")
        }

        val allocTotal = allocations.sumOf { it.getLong("weight") }
        if (allocations.isNotEmpty() && allocTotal > 0) {
            val allocByLine = mutableMapOf<SourceLine, Long>()
            var allocOutside = 0L
            for (event in allocations) {
                val weight = event.getLong("weight")
                val own = event.stackTrace?.frames?.firstOrNull { isOwn(it, pkg) }
                if (own == null) allocOutside += weight else allocByLine.merge(locate(own).at, weight, Long::plus)
            }
            println()
            println(bold("  Allocations") + dim("  ~${formatBytes(allocTotal / runs)} per run (sampled estimate)"))
            allocByLine.entries.sortedByDescending { it.value }.take(settings.top).filter { it.value.toDouble() / allocTotal >= 0.01 }.forEach { (at, bytes) ->
                val share = bytes.toDouble() / allocTotal
                println(
                    "  ${pct(share)} ${bar(share)}  ${dim(label(at, multipleFiles).padStart(lineWidth))}  " +
                        "${sourceText(at)}  ${dim(formatBytes(bytes / runs) + "/run")}",
                )
            }
            if (allocOutside.toDouble() / allocTotal >= 0.01) {
                println(dim("  ${pct(allocOutside.toDouble() / allocTotal)} outside your code"))
            }
        }

        if (gcs.isNotEmpty()) {
            val paused = gcs.sumOf { it.getDuration("sumOfPauses").toNanos() }
            println()
            println(dim("  GC: ${gcs.size} collections, ${formatDuration(paused)} paused (${pct(paused.toDouble() / total).trim()} of the run time)"))
        }
        settings.keepJfr?.let { println(dim("  Recording saved to $it (open it in JDK Mission Control or IntelliJ)")) }
    }

    private fun isOwn(
        frame: RecordedFrame,
        pkg: String,
    ): Boolean = frame.isJavaFrame && frame.method.type.name.startsWith(pkg) && "$$" !in frame.method.type.name

    private fun functionName(frame: RecordedFrame): String {
        // f$default is the helper Kotlin generates for default arguments: it belongs to f
        val name = frame.method.name.removeSuffix("\$default")
        // part lambdas from the puzzle { } builder: puzzle$lambda$1$lambda$0 → "part lambda in puzzle { }"
        return when {
            name.startsWith("puzzle\$lambda") -> "part lambda in puzzle { }"
            "\$lambda" in name -> "lambda in " + name.substringBefore("\$lambda")
            else -> name
        }
    }

    private fun describe(
        frame: RecordedFrame,
        pkg: String,
    ): String {
        if (!frame.isJavaFrame) return "(native) ${frame.method.name}"
        val type = frame.method.type.name
        return if (type.startsWith(pkg) && "$$" !in type) {
            val located = locate(frame)
            "${functionName(frame)}  ${dim("line ${located.at.line}" + (located.inlinedFrom?.let { ", inlined $it" } ?: ""))}"
        } else {
            "$type.${frame.method.name}"
        }
    }

    private fun locate(frame: RecordedFrame): Located {
        val info = classInfo(frame.method.type.name)
        val raw = frame.lineNumber
        val mapped = info.smap.callSite[raw]
        val line = mapped ?: raw
        return Located(SourceLine(info.source, info.sourceName, line), if (mapped != null) info.smap.inlinedFile[raw] else null)
    }

    private fun label(
        at: SourceLine,
        withFile: Boolean,
    ): String = if (withFile) "${at.fileName}:${at.line}" else "${at.line}"

    private fun sourceText(at: SourceLine): String {
        val lines = at.file?.let { sources.getOrPut(it) { if (it.exists()) it.readLines() else emptyList() } } ?: emptyList()
        val text = lines.getOrNull(at.line - 1)?.trim() ?: return dim("?")
        return if (text.length > 70) text.take(69) + "…" else text
    }

    private val sources = mutableMapOf<Path, List<String>>()

    // ---------------------------------------------------------------- class files

    private class Smap(
        /** bytecode line → line in the source file where the inline function was called */
        val callSite: Map<Int, Int>,
        /** bytecode line → file name of the inline function (e.g. `_Collections.kt`) */
        val inlinedFile: Map<Int, String>,
    )

    private class ClassInfo(
        val source: Path?,
        val sourceName: String,
        val smap: Smap,
    )

    private val classes = mutableMapOf<String, ClassInfo>()

    private fun classInfo(className: String): ClassInfo =
        classes.getOrPut(className) {
            val (sourceFile, debug) = readAttributes(className)
            val packageDir = className.substringBeforeLast('.').replace('.', '/')
            val sourceName = sourceFile ?: (className.substringAfterLast('.').substringBefore('$').removeSuffix("Kt") + ".kt")
            val year = Regex("""aoc(\d{4})""").find(className)?.groupValues?.get(1)
            val path = year?.let { InputFiles.rootDir / it / "src/main/kotlin" / packageDir / sourceName }
            ClassInfo(path, sourceName, debug?.let(::parseSmap) ?: Smap(emptyMap(), emptyMap()))
        }

    /**
     * Reads the `SourceFile` and `SourceDebugExtension` attributes straight from the class file: just enough
     * of the format to skip the constant pool, fields and methods.
     */
    private fun readAttributes(className: String): Pair<String?, String?> {
        val stream = Profiler::class.java.classLoader.getResourceAsStream(className.replace('.', '/') + ".class") ?: return null to null
        DataInputStream(stream.buffered()).use { input ->
            if (input.readInt() != 0xCAFEBABE.toInt()) return null to null
            input.readUnsignedShort()
            input.readUnsignedShort()
            val poolSize = input.readUnsignedShort()
            val utf8 = HashMap<Int, String>()
            var i = 1
            while (i < poolSize) {
                when (val tag = input.readUnsignedByte()) {
                    1 -> utf8[i] = input.readUTF()
                    3, 4 -> input.skipNBytes(4)
                    5, 6 -> {
                        input.skipNBytes(8)
                        i++
                    }
                    7, 8, 16, 19, 20 -> input.skipNBytes(2)
                    9, 10, 11, 12, 17, 18 -> input.skipNBytes(4)
                    15 -> input.skipNBytes(3)
                    else -> error("Unknown constant pool tag $tag in $className")
                }
                i++
            }
            input.skipNBytes(6)
            input.skipNBytes(2L * input.readUnsignedShort())
            repeat(2) {
                // fields, then methods
                repeat(input.readUnsignedShort()) {
                    input.skipNBytes(6)
                    repeat(input.readUnsignedShort()) {
                        input.skipNBytes(2)
                        input.skipNBytes(input.readInt().toLong())
                    }
                }
            }
            var sourceFile: String? = null
            var debug: String? = null
            repeat(input.readUnsignedShort()) {
                val name = utf8[input.readUnsignedShort()]
                val length = input.readInt()
                when (name) {
                    "SourceFile" -> sourceFile = utf8[input.readUnsignedShort()]
                    "SourceDebugExtension" -> debug = String(input.readNBytes(length), Charsets.UTF_8)
                    else -> input.skipNBytes(length.toLong())
                }
            }
            return sourceFile to debug
        }
    }

    /**
     * Kotlin's SMAP (JSR-45): the `Kotlin` stratum says which file each made-up line comes from, the
     * `KotlinDebug` stratum which line of this file called the inline function.
     * Line entries: `InputStart[#FileId][,Repeat]:OutputStart[,Increment]`.
     */
    private fun parseSmap(text: String): Smap {
        val callSite = HashMap<Int, Int>()
        val inlinedFile = HashMap<Int, String>()
        var stratum = ""
        var section = ""
        val files = HashMap<Int, String>()
        val lines = text.lines()
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            when {
                line.startsWith("*S ") -> {
                    stratum = line.removePrefix("*S ").trim()
                    section = ""
                }
                line == "*F" || line == "*L" || line == "*E" -> section = line
                section == "*F" && line.startsWith("+ ") && stratum == "Kotlin" -> {
                    val (id, name) = line.removePrefix("+ ").split(" ", limit = 2)
                    files[id.toInt()] = name
                    i++ // the next line is the class path of that file
                }
                section == "*L" -> {
                    val match = Regex("""(\d+)(?:#(\d+))?(?:,(\d+))?:(\d+)(?:,(\d+))?""").matchEntire(line.trim())
                    if (match != null) {
                        val (inStart, fileId, repeat, outStart, increment) = match.destructured
                        val r = repeat.ifEmpty { "1" }.toInt()
                        val inc = increment.ifEmpty { "1" }.toInt()
                        for (k in 0 until r) {
                            for (o in 0 until inc) {
                                val out = outStart.toInt() + k * inc + o
                                when (stratum) {
                                    "Kotlin" -> {
                                        val id = fileId.ifEmpty { "1" }.toInt()
                                        if (id != 1) files[id]?.let { inlinedFile[out] = it }
                                    }
                                    "KotlinDebug" -> callSite[out] = inStart.toInt() + k
                                }
                            }
                        }
                    }
                }
            }
            i++
        }
        return Smap(callSite, inlinedFile)
    }

    // ---------------------------------------------------------------- formatting

    private fun pct(share: Double): String = "%5.1f%%".format(share * 100)

    private fun bar(share: Double): String {
        val eighths = (share * 12 * 8).toInt().coerceIn(0, 12 * 8)
        val partial = " ▏▎▍▌▋▊▉"[eighths % 8]
        return ("█".repeat(eighths / 8) + (if (eighths % 8 > 0) partial.toString() else "")).padEnd(12)
    }

    private fun formatBytes(bytes: Long): String =
        when {
            bytes < 1024 -> "$bytes B"
            bytes < 1 shl 20 -> "%.1f KB".format(bytes / 1024.0)
            bytes < 1 shl 30 -> "%.1f MB".format(bytes / 1048576.0)
            else -> "%.2f GB".format(bytes / 1073741824.0)
        }
}
