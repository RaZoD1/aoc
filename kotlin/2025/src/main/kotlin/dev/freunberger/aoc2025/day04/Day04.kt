package dev.freunberger.aoc2025.day04

import dev.freunberger.aoc.utils.Grid
import dev.freunberger.aoc.utils.Vec2
import dev.freunberger.aoc.utils.at
import dev.freunberger.aoc.utils.inGrid
import dev.freunberger.aoc.utils.map
import dev.freunberger.aoc.utils.puzzle

const val ROLL: Char = '@';
const val EMPTY: Char = '.';

val DIRS =
    listOf(Vec2.UP, Vec2.DOWN, Vec2.LEFT, Vec2.RIGHT, Vec2.UP_LEFT, Vec2.DOWN_RIGHT, Vec2.UP_RIGHT, Vec2.DOWN_LEFT)

fun solveLevel1(grid: Grid): Long {
    var accessibleRolls = 0L
    for ((rowIdx, row) in grid.withIndex()) {
        for ((colIdx, c) in row.withIndex()) {
            if (c != ROLL) continue
            val pos = Vec2(colIdx, rowIdx)
            val neighbours = grid.neighbours(pos).count { grid.at(it) == ROLL }
            val accessible = neighbours < 4
            if (accessible) accessibleRolls++
        }
    }

    return accessibleRolls
}

fun Grid.neighbours(pos: Vec2): Set<Vec2> = DIRS.map { pos + it }.filter { this.inGrid(it) }.toSet()

fun solveLevel2(grid: Grid): Long {

    var newGrid = grid;
    var totalRemoved = 0L
    do {
        var removed: Int = 0
        newGrid = newGrid.map { pos, c ->
            if (c == ROLL && newGrid.neighbours(pos).count { newGrid.at(it) == ROLL } < 4)
                EMPTY.also { removed++ }
            else c
        }
//        println(newGrid.joinToString("\n"))
//        println("Removed $removed")
        totalRemoved += removed
    } while (removed > 0)
    return totalRemoved
}

val puzzle =
    puzzle(2025, 4, "Printing Department") {
        part1(answer = 1491) { solveLevel1(it.grid) }
        part2(answer = 8722) { solveLevel2(it.grid) }
    }

fun main(args: Array<String>) = puzzle.main(args)
