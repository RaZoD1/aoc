package dev.freunberger.aoc2024.day04

import dev.freunberger.aoc.utils.Grid
import dev.freunberger.aoc.utils.Vec2
import dev.freunberger.aoc.utils.at
import dev.freunberger.aoc.utils.inGrid
import dev.freunberger.aoc.utils.puzzle

val DIRECTIONS = listOf<Vec2>(
    Vec2.UP,
    Vec2.DOWN,
    Vec2.LEFT,
    Vec2.RIGHT,
    Vec2.UP_LEFT,
    Vec2.UP_RIGHT,
    Vec2.DOWN_LEFT,
    Vec2.DOWN_RIGHT
)


fun solveLevel1(grid: Grid): Long {
    var xmasCount = 0

    for (rowIdx in grid.indices) {
        for (colIdx in grid[rowIdx].indices) {
            val pos = Vec2(col = colIdx, row = rowIdx)

            if (grid[rowIdx][colIdx] != 'X') continue

            directions@ for (dir in DIRECTIONS) {
                for (i in 1..3) {
                    val letterPos = pos + (dir * i)
                    if (!grid.inGrid(letterPos)) continue@directions

                    if (grid.at(letterPos) != ("XMAS"[i])) continue@directions
                }
                xmasCount++

            }
        }
    }

    println("Amount of XMAS: $xmasCount")
    return xmasCount.toLong()
}


val DIAG_DIRECTIONS = listOf(Vec2.UP_LEFT, Vec2.UP_RIGHT, Vec2.DOWN_LEFT, Vec2.DOWN_RIGHT)

fun msToggle(c: Char): Char = if (c == 'M') 'S' else 'M'

fun solveLevel2(grid: Grid): Long {
    var xmasCount = 0

    for (rowIdx in grid.indices) {
        cols@ for (colIdx in grid[rowIdx].indices) {
            val pos = Vec2(col = colIdx, row = rowIdx)

            if (grid[rowIdx][colIdx] != 'A') continue

            for (dir in DIAG_DIRECTIONS) {
                if (!grid.inGrid(pos + dir)) continue@cols
            }
            val upLeftChar = grid.at(pos + Vec2.UP_LEFT)
            if (upLeftChar == 'M' || upLeftChar == 'S') {
                if (msToggle(upLeftChar) != grid.at(pos + Vec2.DOWN_RIGHT)) continue@cols
            } else continue@cols
            val upRightChar = grid.at(pos + Vec2.UP_RIGHT)
            if (upRightChar == 'M' || upRightChar == 'S') {
                if (msToggle(upRightChar) != grid.at(pos + Vec2.DOWN_LEFT)) continue@cols
            } else continue@cols

            xmasCount++
        }
    }

    println("Amount of X-MAS: $xmasCount")
    return xmasCount.toLong()
}

val puzzle =
    puzzle(2024, 4, "Ceres Search") {
        part1(answer = 2642) { solveLevel1(it.grid) }
        part2(answer = 1974) { solveLevel2(it.grid) }
    }

fun main(args: Array<String>) = puzzle.main(args)
