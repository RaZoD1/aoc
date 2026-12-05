package dev.freunberger.aoc.utils

import java.io.OutputStream
import java.io.PrintStream
import kotlin.math.sqrt
import kotlin.system.exitProcess

/**
 * Command line of the runner:
 *
 * ```
 * run   <year> <day> [--sample[=name]] [--part N]
 * test  <year|all> [day] [--verbose]
 * bench <year|all> [day] [--part N] [--warmup 1s] [--time 3s] [--min-iter 1] [--max-iter 100000] [--md]
 *
 * Every mode takes `--timeout D` (default 15s, 0 = off): the longest a single part may run.
 * ```
 */
object Cli {
    private const val USAGE = """Usage:
  run   <year> <day> [--sample[=name]] [--part N] [--no-debug]
  test  <year|all> [day] [--verbose] [--debug]
  bench <year|all> [day] [--part N] [--warmup 1s] [--time 3s] [--min-iter N] [--max-iter N] [--md] [--json FILE|-]
  profile <year> <day> [--part N] [--sample[=name]] [--warmup 1s] [--time 5s] [--top N] [--jfr FILE]
  all modes: --timeout D  longest a part may run (default 15s, 0 = off)
  debug { … } output: on in run, off in test (--debug), always off in bench"""

    fun main(args: Array<String>) {
        val positional = args.takeWhile { !it.startsWith("-") }
        val options = Options.parse(args.drop(positional.size))
        val mode = positional.getOrNull(0) ?: fail(USAGE)
        val yearArg = positional.getOrNull(1) ?: fail(USAGE)
        val day = positional.getOrNull(2)?.let { it.toIntOrNull() ?: fail("Not a day: $it") }

        val years =
            if (yearArg == "all") {
                InputFiles.years()
            } else {
                listOf(yearArg.toIntOrNull() ?: fail("Not a year: $yearArg"))
            }
        if (yearArg == "all" && day != null) fail("A day only makes sense with a single year")
        if ((mode == "run" || mode == "profile") && (yearArg == "all" || day == null)) fail("$mode needs a year and a day: $mode <year> <day>")

        val puzzlesByYear =
            years.associateWith { year ->
                if (day != null) {
                    listOfNotNull(loadPuzzle(year, day) ?: fail("No puzzle for $year day $day"))
                } else {
                    loadYear(year)
                }
            }.filterValues { it.isNotEmpty() }
        if (puzzlesByYear.isEmpty()) fail("No puzzles found for $yearArg")
        setDebug(mode, options)

        val ok =
            when (mode) {
                "run" -> {
                    runMode(puzzlesByYear.values.single().single(), options)
                }

                "test" -> testMode(puzzlesByYear, options)
                "bench" -> benchMode(puzzlesByYear, options, singleDay = day != null)
                "profile" -> profileMode(puzzlesByYear.values.single().single(), options)
                else -> fail(USAGE)
            }
        warnAbandoned()
        exitProcess(if (ok) 0 else 1)
    }

    /** Fixes `debug {}` output for this JVM, before any part runs. */
    private fun setDebug(
        mode: String,
        options: Options,
    ) {
        val on =
            when (mode) {
                "run" -> options.debug != false
                "test" -> options.debug == true
                else -> if (options.debug == true) fail("No debug output in $mode: it would skew the timings") else false
            }
        configureDebug(on)
    }

    /** IDE entry point of a single day: `[run|test|bench] [options]`. */
    fun runForPuzzle(
        puzzle: Puzzle,
        args: List<String>,
    ) {
        val mode = args.firstOrNull()?.takeIf { !it.startsWith("-") } ?: "run"
        val options = Options.parse(if (args.firstOrNull() == mode) args.drop(1) else args)
        val byYear = mapOf(puzzle.year to listOf(puzzle))
        setDebug(mode, options)
        val ok =
            when (mode) {
                "run" -> runMode(puzzle, options)
                "test" -> testMode(byYear, options)
                "bench" -> benchMode(byYear, options, singleDay = true)
                "profile" -> profileMode(puzzle, options)
                else -> fail(USAGE)
            }
        warnAbandoned()
        // exitProcess also ends a timed-out part's thread (daemon threads alone wouldn't block, but be explicit)
        exitProcess(if (ok) 0 else 1)
    }

    private fun warnAbandoned() {
        if (abandonedPartRunning) {
            System.err.println(yellow("Note: a timed-out part kept running on another core; timings measured after it may be skewed."))
        }
        if (memoryExhausted) {
            System.err.println(
                yellow("Note: a part ran out of memory (heap: ${Runtime.getRuntime().maxMemory() / (1 shl 20)} MiB, set AOC_HEAP to change it); timings right after it may be skewed."),
            )
        }
    }

    // ---------------------------------------------------------------- run

    private fun runMode(
        puzzle: Puzzle,
        options: Options,
    ): Boolean {
        val file = options.sample ?: "input"
        val isSample = options.sample != null
        println(bold(puzzle.label) + dim("  ($file)"))
        val text = InputFiles.read(puzzle.year, puzzle.day, file) ?: return missingFile(puzzle, file)

        var ok = true
        for (part in selectedParts(puzzle, options)) {
            val expected =
                if (isSample) {
                    puzzle.samples.firstOrNull { it.file == file }?.expected?.get(part.number)
                } else {
                    part.answer
                }
            val result = executeWithTimeout(part, text, isSample, file, options.timeout)
            val verdict = Verdict.of(result.outcome, expected)
            if (verdict.isFailure) ok = false
            val time = if (result.outcome is Outcome.TimedOut) "" else "  " + dim(formatDuration(result.nanos))
            println("  Part ${part.number}  ${verdict.render(result.outcome, expected)}$time")
        }
        return ok
    }

    // ---------------------------------------------------------------- profile

    private fun profileMode(
        puzzle: Puzzle,
        options: Options,
    ): Boolean {
        val file = options.sample ?: "input"
        val isSample = options.sample != null
        println(bold(puzzle.label) + dim("  ($file)"))
        val text = InputFiles.read(puzzle.year, puzzle.day, file) ?: return missingFile(puzzle, file)
        val parts = selectedParts(puzzle, options)
        var ok = true
        for (part in parts) {
            val expected = if (isSample) puzzle.samples.firstOrNull { it.file == file }?.expected?.get(part.number) else part.answer
            // the cold run checks the part works (and isn't stuck) before profiling it
            val cold = muted(true) { executeWithTimeout(part, text, isSample, file, options.timeout) }
            val verdict = Verdict.of(cold.outcome, expected)
            println()
            println(bold("Part ${part.number}") + "  " + verdict.render(cold.outcome, expected))
            if (cold.outcome !is Outcome.Value) {
                ok = false
                continue
            }
            if (verdict.isFailure) ok = false
            val jfr =
                options.jfr?.let { target ->
                    val path = callerPath(target)
                    if (parts.size == 1) path else path.resolveSibling(path.fileName.toString().removeSuffix(".jfr") + "-p${part.number}.jfr")
                }
            val settings =
                Profiler.Settings(
                    warmup = options.warmup ?: 1_000_000_000L,
                    time = options.time ?: 5_000_000_000L,
                    interval = java.time.Duration.ofMillis(1),
                    top = options.top,
                    keepJfr = jfr,
                )
            val result = muted(true) { Profiler.record(settings) { execute(part, text, isSample, file).nanos } }
            Profiler.report(puzzle, result, settings)
        }
        return ok
    }

    // ---------------------------------------------------------------- test

    private fun testMode(
        puzzlesByYear: Map<Int, List<Puzzle>>,
        options: Options,
    ): Boolean {
        var passed = 0
        var failed = 0
        var skipped = 0
        for (puzzle in puzzlesByYear.values.flatten()) {
            val checks =
                puzzle.samples.flatMap { sample ->
                    sample.expected.map { (partNo, expected) -> Triple(sample.file, partNo, expected) }
                } + puzzle.parts.map { Triple("input", it.number, it.answer) }

            if (checks.all { it.third == null }) {
                println(bold(puzzle.label) + "  " + yellow("? no answers or samples yet"))
                skipped += checks.size
                continue
            }
            for ((file, partNo, expected) in checks) {
                val part = puzzle.part(partNo)
                val prefix = "  %-10s part %d  ".format(file, partNo)
                if (file == checks.first().first && partNo == checks.first().second) println(bold(puzzle.label))
                if (part == null) {
                    println(prefix + red("✗ no part$partNo declared"))
                    failed++
                    continue
                }
                if (expected == null) {
                    println(prefix + yellow("? no answer yet, skipped"))
                    skipped++
                    continue
                }
                val text = InputFiles.read(puzzle.year, puzzle.day, file)
                if (text == null) {
                    println(prefix + yellow("? ${InputFiles.path(puzzle.year, puzzle.day, file)} missing, skipped"))
                    skipped++
                    continue
                }
                val result = muted(!options.verbose) { executeWithTimeout(part, text, file != "input", file, options.timeout) }
                val verdict = Verdict.of(result.outcome, expected)
                val time = if (result.outcome is Outcome.TimedOut) "" else "  " + dim(formatDuration(result.nanos))
                println(prefix + verdict.render(result.outcome, expected) + time)
                when {
                    verdict == Verdict.OK -> passed++
                    verdict.isFailure -> failed++
                    else -> skipped++
                }
            }
        }
        println()
        val summary = "$passed passed, $failed failed, $skipped skipped"
        println(if (failed > 0) red(summary) else green(summary))
        return failed == 0
    }

    // ---------------------------------------------------------------- bench

    private class PartBench(
        val part: Int,
        val verdict: Verdict,
        val outcome: Outcome,
        val expected: Any?,
        val cold: Long,
        val warm: List<Long>,
        val inconsistent: Boolean,
    ) {
        val median: Long? get() = warm.takeIf { it.isNotEmpty() }?.sorted()?.let { it[it.size / 2] }
    }

    private class DayBench(
        val puzzle: Puzzle,
        val parts: Map<Int, PartBench>,
        val missing: Boolean,
    ) {
        /** No input, or not a single part produced a result. */
        val isEmpty: Boolean get() = missing || parts.values.none { it.median != null || it.verdict.isFailure }
        val totalMedian: Long get() = parts.values.sumOf { it.median ?: 0L }
        val totalCold: Long get() = parts.values.sumOf { if (it.median != null) it.cold else 0L }
    }

    private fun benchMode(
        puzzlesByYear: Map<Int, List<Puzzle>>,
        options: Options,
        singleDay: Boolean,
    ): Boolean {
        val warmup = options.warmup ?: if (singleDay) 1_000_000_000L else 300_000_000L
        val time = options.time ?: if (singleDay) 3_000_000_000L else 1_000_000_000L
        // when and on what the bench started: the checkout may change while it runs
        val started = java.time.OffsetDateTime.now().withNano(0).toString() to gitCommit()
        var ok = true
        val yearResults = mutableMapOf<Int, List<DayBench>>()

        // --json - : stdout carries only the JSON, so no tables and no solution output
        val tables = options.json != "-"
        if (tables && !options.md) println(dim("warmup ${formatDuration(warmup)}, measure ${formatDuration(time)} per part"))
        for ((year, puzzles) in puzzlesByYear) {
            val days =
                puzzles.map { puzzle ->
                    if (!singleDay && !options.md) System.err.print("\rbenching ${puzzle.label} ...".padEnd(60))
                    benchDay(puzzle, options, warmup, time, showOutput = singleDay && tables)
                }
            if (!singleDay && !options.md) System.err.print("\r" + " ".repeat(60) + "\r")
            if (days.any { d -> d.parts.values.any { it.verdict.isFailure } }) ok = false
            yearResults[year] = days
            if (tables) {
                if (singleDay) printDayDetail(days.single()) else printYearTable(year, days, options.md)
            }
        }
        if (tables && yearResults.size > 1) printAllYears(yearResults, options.md)
        options.json?.let { writeBenchJson(it, started, yearResults, warmup, time, options.timeout) }
        return ok
    }

    private fun benchDay(
        puzzle: Puzzle,
        options: Options,
        warmup: Long,
        time: Long,
        showOutput: Boolean,
    ): DayBench {
        val text = InputFiles.read(puzzle.year, puzzle.day, "input") ?: return DayBench(puzzle, emptyMap(), missing = true)
        val parts =
            selectedParts(puzzle, options).associate { part ->
                // Only the cold run is guarded: a thread per warm run would distort µs timings,
                // and a part that finished once in time finishes again.
                val cold = muted(!showOutput) { executeWithTimeout(part, text, false, "input", options.timeout) }
                val verdict = Verdict.of(cold.outcome, part.answer)
                val warm = mutableListOf<Long>()
                var inconsistent = false
                if (cold.outcome is Outcome.Value) {
                    muted(true) {
                        var elapsed = cold.nanos
                        while (elapsed < warmup) elapsed += execute(part, text, false, "input").nanos
                        elapsed = 0L
                        while ((warm.size < options.minIter || elapsed < time) && warm.size < options.maxIter) {
                            val run = execute(part, text, false, "input")
                            // compare like the checks do (toString), so arrays or classes without equals() don't count as different
                            val outcome = run.outcome
                            if (outcome !is Outcome.Value || outcome.text != (cold.outcome as Outcome.Value).text) inconsistent = true
                            warm += run.nanos
                            elapsed += run.nanos
                        }
                    }
                }
                part.number to PartBench(part.number, verdict, cold.outcome, part.answer, cold.nanos, warm, inconsistent)
            }
        return DayBench(puzzle, parts, missing = false)
    }

    /** Raw bench data (nanoseconds, one entry per part) plus the context needed to compare runs later. */
    private fun writeBenchJson(
        target: String,
        started: Pair<String, String?>,
        results: Map<Int, List<DayBench>>,
        warmup: Long,
        time: Long,
        timeout: Long,
    ) {
        val entries =
            results.values.flatten().filter { !it.missing }.flatMap { day ->
                day.parts.values.map { pb ->
                    val warm =
                        if (pb.warm.isEmpty()) {
                            null
                        } else {
                            val mean = pb.warm.average()
                            val sd = sqrt(pb.warm.sumOf { (it - mean) * (it - mean) } / pb.warm.size)
                            Json.obj(
                                "runs" to pb.warm.size,
                                "medianNs" to pb.median,
                                "minNs" to pb.warm.min(),
                                "meanNs" to mean.toLong(),
                                "sdNs" to sd.toLong(),
                            )
                        }
                    Json.obj(
                        "year" to day.puzzle.year,
                        "day" to day.puzzle.day,
                        "name" to day.puzzle.name,
                        "part" to pb.part,
                        "status" to pb.verdict.name.lowercase(),
                        "coldNs" to (if (pb.outcome is Outcome.Value) pb.cold else null),
                        "inconsistent" to pb.inconsistent,
                        "warm" to warm,
                    )
                }
            }
        val doc =
            Json.obj(
                "date" to started.first,
                "commit" to started.second,
                "machine" to
                    Json.obj(
                        "cpu" to cpuModel(),
                        "cores" to Runtime.getRuntime().availableProcessors(),
                        "os" to "${System.getProperty("os.name")} ${System.getProperty("os.version")}",
                        "jvm" to "${System.getProperty("java.vm.name")} ${System.getProperty("java.runtime.version")}",
                    ),
                "settings" to Json.obj("warmupNs" to warmup, "timeNs" to time, "timeoutNs" to timeout),
                "results" to Json.Raw(entries.joinToString(",\n    ", "[\n    ", "\n  ]") { it.text }),
            )
        if (target == "-") {
            println(doc.text)
        } else {
            val path = callerPath(target)
            path.parent?.toFile()?.mkdirs()
            path.toFile().writeText(doc.text + "\n")
            System.err.println(dim("Wrote $path"))
        }
    }

    private fun gitCommit(): String? =
        try {
            fun git(vararg args: String) =
                ProcessBuilder("git", *args)
                    .directory(InputFiles.rootDir.toFile())
                    .redirectErrorStream(true)
                    .start()
                    .let { p -> p.inputStream.bufferedReader().readText().trim().takeIf { p.waitFor() == 0 } }
            git("rev-parse", "--short", "HEAD")?.let { hash ->
                if (git("status", "--porcelain").isNullOrEmpty()) hash else "$hash+dirty"
            }
        } catch (_: Exception) {
            null
        }

    private fun cpuModel(): String? =
        try {
            java.io.File("/proc/cpuinfo").useLines { lines ->
                lines.firstOrNull { it.startsWith("model name") }?.substringAfter(":")?.trim()
            }
        } catch (_: Exception) {
            null
        }

    private fun printDayDetail(day: DayBench) {
        println(bold(day.puzzle.label))
        if (day.missing) {
            missingFile(day.puzzle, "input")
            return
        }
        for (pb in day.parts.values) {
            println("  Part ${pb.part}  ${pb.verdict.render(pb.outcome, pb.expected)}")
            if (pb.warm.isEmpty()) continue
            val mean = pb.warm.average()
            val sd = sqrt(pb.warm.sumOf { (it - mean) * (it - mean) } / pb.warm.size)
            println("    cold    ${formatDuration(pb.cold)}")
            println(
                "    warm    median ${bold(formatDuration(pb.median!!))}   min ${formatDuration(pb.warm.min())}" +
                    "   mean ${formatDuration(mean.toLong())} ± ${formatDuration(sd.toLong())}" +
                    dim("   (${pb.warm.size} runs)"),
            )
            if (pb.inconsistent) println(yellow("    WARNING: not every run returned the same result"))
        }
    }

    private fun printYearTable(
        year: Int,
        days: List<DayBench>,
        md: Boolean,
    ) {
        println()
        println(if (md) "### $year" else bold("$year"))
        val shown = days.filter { !it.isEmpty }
        val withNames = shown.any { it.puzzle.name != null }
        val header = listOf("Day", "Name", "P1 cold", "P1 median", "P2 cold", "P2 median", "Total cold", "Total median")
        val rows =
            shown.map { d ->
                fun cell(
                    part: Int,
                    cold: Boolean,
                ): String {
                    if (d.missing) return "no input"
                    val pb = d.parts[part] ?: return ""
                    val mark = if (md) "" else pb.verdict.mark()
                    val time =
                        when {
                            pb.median == null -> pb.verdict.shortText()
                            cold -> formatDuration(pb.cold)
                            else -> formatDuration(pb.median!!)
                        }
                    return if (cold || pb.median == null) time else "$time $mark".trimEnd()
                }
                listOf(
                    "%02d".format(d.puzzle.day),
                    d.puzzle.name ?: "",
                    cell(1, true),
                    cell(1, false),
                    cell(2, true),
                    cell(2, false),
                    if (d.missing) "" else formatDuration(d.totalCold),
                    if (d.missing) "" else formatDuration(d.totalMedian),
                )
            }
        val benched = shown
        val total =
            listOf(
                "Total",
                "",
                formatDuration(benched.sumOf { it.parts[1]?.takeIf { p -> p.median != null }?.cold ?: 0L }),
                formatDuration(benched.sumOf { it.parts[1]?.median ?: 0L }),
                formatDuration(benched.sumOf { it.parts[2]?.takeIf { p -> p.median != null }?.cold ?: 0L }),
                formatDuration(benched.sumOf { it.parts[2]?.median ?: 0L }),
                formatDuration(benched.sumOf { it.totalCold }),
                formatDuration(benched.sumOf { it.totalMedian }),
            )
        val dropName = { r: List<String> -> if (withNames) r else r.filterIndexed { i, _ -> i != 1 } }
        printTable(
            dropName(header),
            rows.map(dropName),
            dropName(total),
            md,
            rightAligned = if (withNames) setOf(2, 3, 4, 5, 6, 7) else setOf(1, 2, 3, 4, 5, 6),
        )
        benched.maxByOrNull { it.totalCold }?.let {
            println(dim("Slowest: ${it.puzzle.label} (${formatDuration(it.totalCold)} cold, ${formatDuration(it.totalMedian)} median)"))
        }
        val skipped = days.filter { it.isEmpty }
        if (skipped.isNotEmpty()) {
            println(dim("Skipped (no input or nothing implemented): " + skipped.joinToString(", ") { "%02d".format(it.puzzle.day) }))
        }
    }

    private fun printAllYears(
        results: Map<Int, List<DayBench>>,
        md: Boolean,
    ) {
        println()
        println(if (md) "### All years" else bold("All years"))
        val header = listOf("Year", "Days", "Total cold", "Total median", "Slowest day (cold)")
        val rows =
            results.map { (year, days) ->
                val benched = days.filter { !it.isEmpty }
                val slowest = benched.maxByOrNull { it.totalCold }
                listOf(
                    "$year",
                    "${benched.size}",
                    formatDuration(benched.sumOf { it.totalCold }),
                    formatDuration(benched.sumOf { it.totalMedian }),
                    slowest?.let { "%02d".format(it.puzzle.day) + (it.puzzle.name?.let { n -> " $n" } ?: "") + " (${formatDuration(it.totalCold)})" } ?: "",
                )
            }
        val all = results.values.flatten().filter { !it.isEmpty }
        val total =
            listOf(
                "Total",
                "${all.size}",
                formatDuration(all.sumOf { it.totalCold }),
                formatDuration(all.sumOf { it.totalMedian }),
                "",
            )
        printTable(header, rows, total, md, rightAligned = setOf(1, 2, 3))
    }

    // ---------------------------------------------------------------- helpers

    /** A path the user passed, relative to where ./aoc was called, not the kotlin dir the script switched to. */
    private fun callerPath(target: String): java.nio.file.Path {
        val base = System.getenv("AOC_CALLER_CWD")?.let { java.nio.file.Path.of(it) } ?: java.nio.file.Path.of("")
        return base.resolve(target).toAbsolutePath().normalize()
    }

    private fun selectedParts(
        puzzle: Puzzle,
        options: Options,
    ): List<Part> = puzzle.parts.filter { options.part == null || it.number == options.part }

    private fun missingFile(
        puzzle: Puzzle,
        file: String,
    ): Boolean {
        println(red("  ${InputFiles.path(puzzle.year, puzzle.day, file)} is missing or empty"))
        if (file == "input") println(dim("  fetch it with: ./aoc fetch ${puzzle.year} ${puzzle.day}"))
        return false
    }

    private val nullOut = PrintStream(OutputStream.nullOutputStream())

    /** Silences the solution's stdout while [block] runs. */
    private fun <T> muted(
        enabled: Boolean,
        block: () -> T,
    ): T {
        if (!enabled) return block()
        val original = System.out
        System.setOut(nullOut)
        try {
            return block()
        } finally {
            System.setOut(original)
        }
    }

    private fun fail(message: String): Nothing {
        System.err.println(message)
        exitProcess(2)
    }
}

private enum class Verdict(
    val isFailure: Boolean,
) {
    OK(false),
    WRONG(true),
    UNVERIFIED(false),
    TODO(false),
    ERROR(true),
    TIMEOUT(true),
    ;

    fun mark() =
        when (this) {
            OK -> green("✓")
            WRONG -> red("✗")
            UNVERIFIED -> yellow("?")
            TODO -> dim("–")
            ERROR -> red("!")
            TIMEOUT -> red("⏱")
        }

    fun shortText() =
        when (this) {
            TODO -> "todo"
            ERROR -> "error"
            TIMEOUT -> "timeout"
            else -> ""
        }

    fun render(
        outcome: Outcome,
        expected: Any?,
    ): String =
        when (outcome) {
            is Outcome.Value ->
                when (this) {
                    OK -> "${mark()} ${bold(outcome.text)}"
                    WRONG -> "${mark()} ${bold(outcome.text)} ${red("(expected $expected)")}"
                    else -> "${mark()} ${bold(outcome.text)} ${dim("(unverified)")}"
                }

            Outcome.NotImplemented -> "${mark()} ${dim("not implemented")}"
            Outcome.OutOfMemory -> "${mark()} ${red("out of memory")}"
            is Outcome.TimedOut -> "${mark()} ${red("timed out after ${formatDuration(outcome.afterNanos)}")}"
            is Outcome.Failed -> "${mark()} ${red(outcome.error.toString())}\n" + outcome.error.stackTraceSummary()
        }

    companion object {
        fun of(
            outcome: Outcome,
            expected: Any?,
        ): Verdict =
            when (outcome) {
                is Outcome.Value ->
                    when {
                        expected == null -> UNVERIFIED
                        outcome.text == expected.toString() -> OK
                        else -> WRONG
                    }

                Outcome.NotImplemented -> TODO
                Outcome.OutOfMemory -> ERROR
                is Outcome.TimedOut -> TIMEOUT
                is Outcome.Failed -> ERROR
            }
    }
}

private fun Throwable.stackTraceSummary(): String =
    stackTrace
        .filter { it.className.startsWith("dev.freunberger.aoc") && !it.className.startsWith("dev.freunberger.aoc.utils.Cli") }
        .take(5)
        .joinToString("\n") { dim("      at $it") }
        .ifEmpty { dim("      at ${stackTrace.firstOrNull()}") }

private class Options(
    val sample: String?,
    val part: Int?,
    val verbose: Boolean,
    val warmup: Long?,
    val time: Long?,
    val minIter: Int,
    val maxIter: Int,
    val md: Boolean,
    val timeout: Long,
    val json: String?,
    /** null = the mode's default. */
    val debug: Boolean?,
    /** profile: rows per table, and where to keep the recording */
    val top: Int,
    val jfr: String?,
) {
    companion object {
        fun parse(args: List<String>): Options {
            var sample: String? = null
            var part: Int? = null
            var verbose = false
            var warmup: Long? = null
            var time: Long? = null
            var minIter = 1
            var maxIter = 100_000
            var md = false
            var timeout = 15_000_000_000L
            var json: String? = null
            var debug: Boolean? = null
            var top = 15
            var jfr: String? = null

            val it = args.iterator()
            fun value(flag: String): String = if (it.hasNext()) it.next() else bad("$flag needs a value")
            while (it.hasNext()) {
                val arg = it.next()
                val (flag, inline) = arg.split("=", limit = 2).let { p -> p[0] to p.getOrNull(1) }
                when (flag) {
                    "--sample" -> sample = inline?.ifEmpty { null } ?: "sample"
                    "--part" -> part = (inline ?: value(flag)).toIntOrNull() ?: bad("--part needs 1 or 2")
                    "--verbose", "-v" -> verbose = true
                    "--warmup" -> warmup = parseDuration(inline ?: value(flag))
                    "--time" -> time = parseDuration(inline ?: value(flag))
                    "--min-iter" -> minIter = (inline ?: value(flag)).toIntOrNull() ?: bad("--min-iter needs a number")
                    "--max-iter" -> maxIter = (inline ?: value(flag)).toIntOrNull() ?: bad("--max-iter needs a number")
                    "--md" -> md = true
                    "--timeout" -> timeout = parseDuration(inline ?: value(flag))
                    "--json" -> json = inline ?: value(flag)
                    "--debug" -> debug = true
                    "--no-debug" -> debug = false
                    "--top" -> top = (inline ?: value(flag)).toIntOrNull() ?: bad("--top needs a number")
                    "--jfr" -> jfr = inline ?: value(flag)
                    else -> bad("Unknown option $arg")
                }
            }
            return Options(sample, part, verbose, warmup, time, minIter, maxIter, md, timeout, json, debug, top, jfr)
        }

        private fun bad(message: String): Nothing {
            System.err.println(message)
            exitProcess(2)
        }

        /** `500ms`, `2s`, `1.5s`, `100us`, or a bare number of seconds. */
        private fun parseDuration(s: String): Long {
            val match = Regex("""([0-9.]+)\s*(ns|us|µs|ms|s|m)?""").matchEntire(s.trim()) ?: bad("Bad duration: $s")
            val n = match.groupValues[1].toDoubleOrNull() ?: bad("Bad duration: $s")
            val factor =
                when (match.groupValues[2]) {
                    "ns" -> 1.0
                    "us", "µs" -> 1e3
                    "ms" -> 1e6
                    "m" -> 60e9
                    else -> 1e9
                }
            return (n * factor).toLong()
        }
    }
}

// ---------------------------------------------------------------- formatting

fun formatDuration(nanos: Long): String =
    when {
        nanos < 1_000 -> "$nanos ns"
        nanos < 1_000_000 -> "%.1f µs".format(nanos / 1e3)
        nanos < 1_000_000_000 -> "%.2f ms".format(nanos / 1e6)
        else -> "%.3f s".format(nanos / 1e9)
    }

private val useColor =
    System.getenv("NO_COLOR").isNullOrEmpty() && System.getenv("TERM") != "dumb" && System.console()?.isTerminal == true

private fun ansi(
    code: String,
    s: String,
) = if (useColor) "\u001b[${code}m$s\u001b[0m" else s

internal fun bold(s: String) = ansi("1", s)

internal fun dim(s: String) = ansi("2", s)

private fun red(s: String) = ansi("31", s)

private fun green(s: String) = ansi("32", s)

internal fun yellow(s: String) = ansi("33", s)

private val ansiRegex = Regex("\u001b\\[[0-9;]*m")

private fun visibleLength(s: String) = ansiRegex.replace(s, "").length

private fun printTable(
    header: List<String>,
    rows: List<List<String>>,
    footer: List<String>,
    md: Boolean,
    rightAligned: Set<Int>,
) {
    val shownFooter = if (md) footer.map { if (it.isEmpty()) it else "**$it**" } else footer
    val all = listOf(header) + rows + listOf(shownFooter)
    val widths = header.indices.map { col -> all.maxOf { visibleLength(it[col]) } }

    fun pad(
        s: String,
        col: Int,
    ): String {
        val fill = " ".repeat(widths[col] - visibleLength(s))
        return if (col in rightAligned) fill + s else s + fill
    }

    if (md) {
        println("| " + header.indices.joinToString(" | ") { pad(header[it], it) } + " |")
        println("|" + header.indices.joinToString("|") { "-".repeat(widths[it] + 1) + if (it in rightAligned) ":" else "-" } + "|")
        for (row in rows) println("| " + row.indices.joinToString(" | ") { pad(row[it], it) } + " |")
        println("| " + footer.indices.joinToString(" | ") { pad(shownFooter[it], it) } + " |")
    } else {
        val line = { r: List<String> -> r.indices.joinToString("  ") { pad(it.let { i -> r[i] }, it) }.trimEnd() }
        println(bold(line(header)))
        for (row in rows) println(line(row))
        println(dim("─".repeat(widths.sum() + 2 * (widths.size - 1))))
        println(bold(line(footer)))
    }
}

/** Just enough JSON for the bench export: values are rendered when the object is built. */
private object Json {
    class Raw(
        val text: String,
    )

    fun obj(vararg fields: Pair<String, Any?>): Raw =
        Raw(fields.joinToString(", ", "{ ", " }") { (k, v) -> "${str(k)}: ${value(v)}" })

    private fun value(v: Any?): String =
        when (v) {
            null -> "null"
            is Raw -> v.text
            is Boolean, is Int, is Long -> v.toString()
            else -> str(v.toString())
        }

    private fun str(s: String): String =
        buildString {
            append('"')
            for (c in s) {
                when {
                    c == '"' -> append("\\\"")
                    c == '\\' -> append("\\\\")
                    c < ' ' -> append("\\u%04x".format(c.code))
                    else -> append(c)
                }
            }
            append('"')
        }
}
