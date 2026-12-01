package day01

import getInput
import runLevels

fun solveLevel1(lines: List<String>): Long {
    val ids = lines.map { it.toLong() }
    val countMap = ids.groupingBy { it }.eachCount().toMutableMap()
    val id1 = countMap.maxBy { it.value }.also { countMap.remove(it.key) }.key
    val id2 = countMap.maxBy { it.value }.also { countMap.remove(it.key) }.key
    val id3 = countMap.maxBy { it.value }.also { countMap.remove(it.key) }.key
    return id1 * id2 * id3;
}

fun solveLevel2(lines: List<String>): Long {
    val ids = lines.map { it.toLong() }
    val countMap = ids.groupingBy { it }.eachCount().toMutableMap()
    val id1 = countMap.minBy { it.value }.also { countMap.remove(it.key) }.key
    val id2 = countMap.minBy { it.value }.also { countMap.remove(it.key) }.key
    val id3 = countMap.minBy { it.value }.also { countMap.remove(it.key) }.key
    return id1 * id2 * id3;
}

const val DAY = 1
const val USE_SAMPLE = false

fun main() {
    val text = getInput(DAY, USE_SAMPLE)
    val lines = text.lines().filter { it.isNotBlank() }

    runLevels(DAY, { solveLevel1(lines) }, { solveLevel2(lines) })
}
