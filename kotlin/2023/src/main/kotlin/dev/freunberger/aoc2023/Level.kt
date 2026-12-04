package dev.freunberger.aoc2023

import dev.freunberger.aoc.utils.Input

/**
 * The callback style the 2023 solutions were written in, adapted to the runner: a part creates a
 * fresh instance and calls [solve], so state kept in fields never leaks between runs.
 * Same text handling as the old `InputFile`: trimmed text, lines without empty ones.
 */
abstract class Level {
    open fun onInit() {}

    open fun onText(text: String) {}

    open fun onLines(lines: List<String>) {}

    open fun onLine(line: String) {}

    abstract fun onResult(): String

    fun solve(input: Input): String {
        val text = input.text.trim()
        val lines = text.split("\n").filterNot { it.isEmpty() }
        onInit()
        onText(text)
        onLines(lines)
        lines.forEach { onLine(it) }
        return onResult()
    }
}
