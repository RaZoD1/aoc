package dev.freunberger.aoc2025.day02

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.puzzle

data class Range(
    val min: Long,
    val max: Long,
) {
    fun getInvalidIds(): List<Long> =
        (min..max).filter {
            val str = it.toString()
            if (str.length % 2 != 0) {
                false
            } else {
                if (str.take(str.length / 2) == str.takeLast(str.length / 2)) {
                    true
                } else {
                    false
                }
            }
        }

    fun getInvalidIds2(): List<Long> {
        return (min..max).filter {
            val str = it.toString()
            val len = str.length

            (1..(len / 2)).any { patternLen ->
                if (len % patternLen != 0) return@any false
                val times = len / patternLen
                val pattern = str.take(patternLen)

                pattern.repeat(times) == str
            }
        }
    }
}

fun solveLevel1(turns: List<Range>): Long = turns.sumOf { range -> range.getInvalidIds().sum() }

fun solveLevel2(turns: List<Range>): Long = turns.sumOf { range -> range.getInvalidIds2().sum() }

fun parseRanges(input: Input): List<Range> =
    input.lines
        .first()
        .split(",")
        .map { range ->
            range
                .split('-')
                .let { Range(it.first().toLong(), it.last().toLong()) }
        }

val puzzle =
    puzzle(2025, 2, "Gift Shop") {
        part1(answer = 41294979841) { solveLevel1(parseRanges(it)) }
        part2(answer = 66500947346) { solveLevel2(parseRanges(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
