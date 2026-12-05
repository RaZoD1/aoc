package dev.freunberger.aoc2024.day05

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.puzzle

fun checkUpdateOrder(allRules: List<Pair<Int, Int>>, pages: List<Int>): Boolean {
    val pageSet = pages.toSet()
    val requiredPagesForPages = allRules
        .filter { rule -> pageSet.contains(rule.first) && pageSet.contains(rule.second) }
        .groupBy({ it.second }, { it.first })

    val pagesHandled = mutableSetOf<Int>()
    for (page in pages) {
        val pagesRequiredBefore = requiredPagesForPages.getOrElse(page) { emptyList() }
        if (!pagesHandled.containsAll(pagesRequiredBefore)) {
            return false
        }
        pagesHandled += page
    }
    return true
}

fun solveLevel1(rules: List<Pair<Int, Int>>, updates: List<List<Int>>): Long {
    val result = updates.sumOf { update ->
        if (checkUpdateOrder(rules, update))
            update[update.size / 2]
        else 0
    }

    println("Result: $result")
    return result.toLong()
}

fun fixUpdateOrder(allRules: List<Pair<Int, Int>>, pages: List<Int>): List<Int> {
    val pageSet = pages.toSet()
    val requiredPagesForPages = allRules
        .filter { rule -> pageSet.contains(rule.first) && pageSet.contains(rule.second) }
        .groupBy({ it.second }, { it.first })

    val orderedPages = pages.sortedBy { page -> requiredPagesForPages.getOrElse(page) { emptyList() }.size }

    return orderedPages
}

fun solveLevel2(rules: List<Pair<Int, Int>>, updates: List<List<Int>>): Long {
    val result = updates.sumOf { update ->
        if (checkUpdateOrder(rules, update))
            0
        else {
            fixUpdateOrder(rules, update).let { it[it.size / 2] }
        }
    }

    println("Result: $result")
    return result.toLong()
}

fun parseRules(input: Input): List<Pair<Int, Int>> =
    input.sections.first().lines().filter { it.isNotEmpty() }.map { line ->
        line.split("|").map { it.toInt() }.let { Pair(it.first(), it.last()) }
    }

fun parseUpdates(input: Input): List<List<Int>> =
    input.sections.last().lines().filter { it.isNotEmpty() }.map { line -> line.split(",").map { it.toInt() } }

val puzzle =
    puzzle(2024, 5, "Print Queue") {
        part1(answer = 6612) { solveLevel1(parseRules(it), parseUpdates(it)) }
        part2(answer = 4944) { solveLevel2(parseRules(it), parseUpdates(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
