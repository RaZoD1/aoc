package dev.freunberger.aoc.utils

import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.div
import kotlin.io.path.exists
import kotlin.io.path.fileSize
import kotlin.io.path.isRegularFile
import kotlin.io.path.readText

/**
 * The text a part solves. Every part invocation gets a fresh instance, so the lazy views below
 * are computed (and timed) inside the part, never shared between runs.
 */
class Input(
    /** Whole file, `\r` removed, trailing newlines trimmed. */
    val text: String,
    /** True when running on a sample file instead of the real input. */
    val isSample: Boolean,
    /** File name inside `inputFiles/dayNN/`, e.g. `input` or `sample2`. */
    val name: String,
) {
    /** Every line, blank ones included. */
    val rawLines: List<String> by lazy { text.split("\n") }

    /** Non-blank lines. */
    val lines: List<String> by lazy { rawLines.filter { it.isNotBlank() } }

    /** Blocks separated by blank lines. */
    val sections: List<String> by lazy { text.split(Regex("\n[ \t]*\n")).filter { it.isNotBlank() } }

    val grid: Grid by lazy { parseGrid(text) }

    override fun toString() = "Input($name)"
}

object InputFiles {
    /** The Gradle root (the directory holding settings.gradle.kts), found from the working directory upwards. */
    val rootDir: Path by lazy {
        generateSequence(Path("").toAbsolutePath()) { it.parent }
            .firstOrNull { (it / "settings.gradle.kts").exists() }
            ?: error("Can't find the project root (settings.gradle.kts) above ${Path("").toAbsolutePath()}")
    }

    fun path(
        year: Int,
        day: Int,
        name: String,
    ): Path = rootDir / "$year" / "inputFiles" / "day%02d".format(day) / name

    /** The normalized text of the file, or null when it's missing or empty. */
    fun read(
        year: Int,
        day: Int,
        name: String,
    ): String? {
        val path = path(year, day, name)
        if (!path.isRegularFile() || path.fileSize() == 0L) return null
        return path.readText().replace("\r", "").trimEnd('\n')
    }

    /** Years present in the project (4-digit directories), ascending. */
    fun years(): List<Int> =
        rootDir
            .toFile()
            .listFiles { f -> f.isDirectory && f.name.matches(Regex("\\d{4}")) }
            .orEmpty()
            .map { it.name.toInt() }
            .sorted()
}
