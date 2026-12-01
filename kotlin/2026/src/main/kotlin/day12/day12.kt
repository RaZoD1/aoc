package day12

import getInput
import runLevels

fun solveLevel1(lines: List<String>): Long = -1L

fun solveLevel2(lines: List<String>): Long = -1L

const val DAY = 12
const val USE_SAMPLE = true

fun main() {
    val text = getInput(DAY, USE_SAMPLE)
    val lines = text.lines().filter { it.isNotBlank() }

    runLevels(DAY, { solveLevel1(lines) }, { solveLevel2(lines) })
}
