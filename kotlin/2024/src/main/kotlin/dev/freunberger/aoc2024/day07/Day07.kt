package dev.freunberger.aoc2024.day07

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.puzzle
import kotlin.time.measureTimedValue

fun isCalculationFixable(result: Long, numbers: List<Long>): Boolean {

    val possibleResults = listOf(numbers[0] + numbers[1], numbers[0] * numbers[1])
    for (possibleResult in possibleResults) {
        if (possibleResult > result) continue

        val newList = numbers.toMutableList().also {
            it.removeFirst()
            it[0] = possibleResult
        }.toList()

        if (numbers.size == 2) {
            if (possibleResult == result) return true
        } else {
            if (isCalculationFixable(result, newList)) return true
        }
    }
    return false
}

fun isCalculationFixableWithConcat(result: Long, numbers: List<Long>): Boolean {

    val possibleResults =
        listOf(numbers[0] + numbers[1], numbers[0] * numbers[1], "${numbers[0]}${numbers[1]}".toLong())
    for (possibleResult in possibleResults) {
        if (possibleResult > result) continue

        val newList = numbers.toMutableList().also {
            it.removeFirst()
            it[0] = possibleResult
        }.toList()

        if (numbers.size == 2) {
            if (possibleResult == result) return true
        } else {
            if (isCalculationFixableWithConcat(result, newList)) return true
        }
    }
    return false
}

fun solveLevel1(calculations: Map<Long, List<Long>>): Long {
    val result = measureTimedValue {
        calculations.filter { (result, numbers) ->
            isCalculationFixable(
                result,
                numbers
            )
        }.keys.sum()
    }.let {
        println("Took ${it.duration.inWholeMilliseconds}ms")
        it.value
    }

    println("Fixable calculations sum: $result")
    return result
}

fun solveLevel2(calculations: Map<Long, List<Long>>): Long {
    val result = measureTimedValue {
        calculations.filter { (result, numbers) ->
            isCalculationFixableWithConcat(
                result,
                numbers
            )
        }.keys.also { println("valid results: $it") }.sum()
    }.let {
        println("Took ${it.duration.inWholeMilliseconds}ms")
        it.value
    }

    println("Fixable calculations sum: $result")
    return result
}

fun parseCalculations(input: Input): Map<Long, List<Long>> =
    input.lines.associate { line ->
        Pair(
            line.takeWhile { c -> c != ':' }.toLong(),
            line.split(":").last().split(" ").filter { it.isNotEmpty() }.map { it.toLong() },
        )
    }

val puzzle =
    puzzle(2024, 7, "Bridge Repair") {
        part1(answer = 10741443549536) { solveLevel1(parseCalculations(it)) }
        part2(answer = 500335179214836) { solveLevel2(parseCalculations(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
