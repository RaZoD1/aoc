package dev.freunberger.aoc2024.day19

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.puzzle

fun possibleTowelArrangements(
    towels: Set<String>,
    design: String,
    cache: MutableMap<String, Long> = mutableMapOf(),
): Long {

    if (cache.containsKey(design)) return cache[design]!!

    val possibleTowels = towels.filter { towel -> design.startsWith(towel) }
    var arrangements = 0L

    for (towel in possibleTowels) {
        val designLeft = design.drop(towel.length)
        if (designLeft.isEmpty()) {
            arrangements += 1
        } else {
            arrangements += possibleTowelArrangements(towels, designLeft, cache)
        }
    }
    cache[design] = arrangements
    return arrangements
}

fun solveLevel1(towels: Set<String>, designs: List<String>): Long {
    val cache = mutableMapOf<String, Long>()
    return designs.count { possibleTowelArrangements(towels, it, cache) > 0 }.toLong()
}

fun solveLevel2(towels: Set<String>, designs: List<String>): Long {
    val cache = mutableMapOf<String, Long>()
    return designs.sumOf { possibleTowelArrangements(towels, it, cache) }.toLong()
}


fun parseTowels(input: Input): Set<String> = input.rawLines[0].split(", ").toSet()

fun parseDesigns(input: Input): List<String> = input.rawLines.drop(2).filter { it.isNotBlank() }

val puzzle =
    puzzle(2024, 19, "Linen Layout") {
        part1(answer = 283) { solveLevel1(parseTowels(it), parseDesigns(it)) }
        part2(answer = 615388132411142) { solveLevel2(parseTowels(it), parseDesigns(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
