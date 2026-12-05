package dev.freunberger.aoc2026.day01

import dev.freunberger.aoc.utils.puzzle

fun solveLevel1(lines: List<String>): Long {
    val ids = lines.map { it.toLong() }
    val countMap = ids.groupingBy { it }.eachCount().toMutableMap()
    val id1 = countMap.maxBy { it.value }.also { countMap.remove(it.key) }.key
    val id2 = countMap.maxBy { it.value }.also { countMap.remove(it.key) }.key
    val id3 = countMap.maxBy { it.value }.also { countMap.remove(it.key) }.key
    return id1 * id2 * id3
}

fun solveLevel2(lines: List<String>): Long {
    val ids = lines.map { it.toLong() }
    val countMap = ids.groupingBy { it }.eachCount().toMutableMap()
    val id1 = countMap.minBy { it.value }.also { countMap.remove(it.key) }.key
    val id2 = countMap.minBy { it.value }.also { countMap.remove(it.key) }.key
    val id3 = countMap.minBy { it.value }.also { countMap.remove(it.key) }.key
    return id1 * id2 * id3
}

val puzzle =
    puzzle(2026, 1, "Dusty Shed") {
        part1(answer = 126865256) { solveLevel1(it.lines) }
        part2(answer = 22929900) { solveLevel2(it.lines) }
        sample(part1 = 186276, part2 = 193050)
    }

fun main(args: Array<String>) = puzzle.main(args)
