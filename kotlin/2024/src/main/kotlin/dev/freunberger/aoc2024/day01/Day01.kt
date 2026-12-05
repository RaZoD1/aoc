package dev.freunberger.aoc2024.day01

import dev.freunberger.aoc.utils.puzzle
import kotlin.math.abs

fun solveLevel1(text: String): Long {

    val list1 = mutableListOf<Int>()
    val list2 = mutableListOf<Int>()


    text.split("\n")
        .filter { it.isNotEmpty() }
        .forEach {
            it.split("   ").also {
                list1.add(it.first().toInt())
                list2.add(it.last().toInt())
            }
        }

    list1.sort()
    list2.sort()

    val differenceSum = list1.zip(list2).sumOf {
        abs(it.first - it.second)
    }

    println("Sum: $differenceSum")
    return differenceSum.toLong()
}

fun solveLevel2(text: String): Long {
    val list1 = mutableListOf<Int>()
    val list2 = mutableListOf<Int>()


    text.split("\n")
        .filter { it.isNotEmpty() }
        .forEach {
            it.split("   ").also {
                list1.add(it.first().toInt())
                list2.add(it.last().toInt())
            }
        }

    val rightCounts = list2.groupBy { it }.mapValues { it.value.size }

    val similarityScore = list1.sumOf {
        it * rightCounts.getOrElse(it) { 0 }
    }

    println("Similarity Score: $similarityScore")
    return similarityScore.toLong()
}

val puzzle =
    puzzle(2024, 1, "Historian Hysteria") {
        part1(answer = 1889772) { solveLevel1(it.text) }
        part2(answer = 23228917) { solveLevel2(it.text) }
    }

fun main(args: Array<String>) = puzzle.main(args)
