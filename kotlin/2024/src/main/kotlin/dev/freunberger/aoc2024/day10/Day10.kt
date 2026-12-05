@file:Suppress("UNCHECKED_CAST")

package dev.freunberger.aoc2024.day10

import dev.freunberger.aoc.utils.Grid
import dev.freunberger.aoc.utils.Vec2
import dev.freunberger.aoc.utils.at
import dev.freunberger.aoc.utils.inGrid
import dev.freunberger.aoc.utils.puzzle

val DIRECTIONS = listOf(Vec2.UP, Vec2.DOWN, Vec2.RIGHT, Vec2.LEFT)

fun countTrailheadScore(grid: Grid, startPos: Vec2): Int {

    var trackedPositions = mutableSetOf(startPos)
    var nextPositions = mutableSetOf<Vec2>()
    val finalPositions = mutableSetOf<Vec2>()
    while (trackedPositions.isNotEmpty()) {

        trackedPositions.forEach { pos ->
            val height = grid.at(pos).digitToInt()
            if (height == 9) finalPositions.add(pos)
            for (dir in DIRECTIONS) {
                val nextPosition = pos + dir
                if (!grid.inGrid(nextPosition)) continue
                if (grid.at(nextPosition).digitToInt() == (height + 1)) {
                    nextPositions.add(nextPosition)
                }
            }
        }
        trackedPositions = nextPositions
        nextPositions = mutableSetOf()
    }


    return finalPositions.size
}


fun getTrailheadRating(grid: Grid, startPos: Vec2): Int {

    var trackedPositions = mutableListOf(startPos)
    var nextPositions = mutableListOf<Vec2>()
    val finalPositions = mutableListOf<Vec2>()
    while (trackedPositions.isNotEmpty()) {

        trackedPositions.forEach { pos ->
            val height = grid.at(pos).digitToInt()
            if (height == 9) finalPositions.add(pos)
            for (dir in DIRECTIONS) {
                val nextPosition = pos + dir
                if (!grid.inGrid(nextPosition)) continue
                if (grid.at(nextPosition).digitToInt() == (height + 1)) {
                    nextPositions.add(nextPosition)
                }
            }
        }
        trackedPositions = nextPositions
        nextPositions = mutableListOf()
    }


    return finalPositions.size
}

fun solveLevel1(grid: Grid): Long {
    val startPositions: List<Vec2> = grid.mapIndexed { rowIdx, row ->
        row.mapIndexed { colIdx, c ->
            val pos = Vec2(colIdx, rowIdx)
            if (c == '0') pos else null
        }.filterNot { it == null }
    }.flatten() as List<Vec2>

    val totalScore = startPositions.sumOf { countTrailheadScore(grid, it) }

    println("Total score: $totalScore")
    return totalScore.toLong()
}

fun solveLevel2(grid: Grid): Long {
    val startPositions: List<Vec2> = grid.mapIndexed { rowIdx, row ->
        row.mapIndexed { colIdx, c ->
            val pos = Vec2(colIdx, rowIdx)
            if (c == '0') pos else null
        }.filterNot { it == null }
    }.flatten() as List<Vec2>

    val totalScore = startPositions.sumOf { getTrailheadRating(grid, it) }

    println("Total score: $totalScore")
    return totalScore.toLong()
}

val puzzle =
    puzzle(2024, 10, "Hoof It") {
        part1(answer = 719) { solveLevel1(it.grid) }
        part2(answer = 1530) { solveLevel2(it.grid) }
    }

fun main(args: Array<String>) = puzzle.main(args)
