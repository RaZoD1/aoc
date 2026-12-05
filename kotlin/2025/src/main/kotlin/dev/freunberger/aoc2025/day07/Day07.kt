package dev.freunberger.aoc2025.day07

import dev.freunberger.aoc.utils.Grid
import dev.freunberger.aoc.utils.puzzle

const val EMPTY = '.'
const val START = 'S'
const val SPLITTER = '^'

fun solveLevel1(grid: Grid): Long {
    var splits = 0L
    var beams = mutableSetOf<Int>()
    for (row in grid) {
        val newBeams = mutableSetOf<Int>()
        row.indexOf(START).let { if (it != -1) newBeams.add(it) }
        beams.forEach { beam ->
            if (row[beam] == EMPTY) {
                newBeams.add(beam)
            } else if (row[beam] == SPLITTER) {
                splits++
                newBeams.add(beam - 1)
                newBeams.add(beam + 1)
            }
        }
        beams = newBeams
    }
    return splits
}

fun solveLevel2(grid: Grid): Long {
    // Map<ColumnIndex to AmountOfTimelines>
    val beams = mutableMapOf<Int, Long>()

    fun setOrAdd(
        key: Int,
        value: Long,
    ) {
        beams[key] = (beams[key] ?: 0L) + value
    }

    for (row in grid) {
        row.indexOf(START).let { if (it != -1) beams[it] = 1L }
        beams.toMap().forEach { (index, timelines) ->
            if (row[index] == SPLITTER) {
                beams.remove(index)
                setOrAdd(index - 1, timelines)
                setOrAdd(index + 1, timelines)
            }
        }
    }
    return beams.values.sum()
}

val puzzle =
    puzzle(2025, 7, "Laboratories") {
        part1(answer = 1541) { solveLevel1(it.grid) }
        part2(answer = 80158285728929) { solveLevel2(it.grid) }
    }

fun main(args: Array<String>) = puzzle.main(args)
