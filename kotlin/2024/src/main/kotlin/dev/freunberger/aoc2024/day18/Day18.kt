package dev.freunberger.aoc2024.day18

import dev.freunberger.aoc.utils.Grid
import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.Vec2
import dev.freunberger.aoc.utils.at
import dev.freunberger.aoc.utils.inGrid
import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc.utils.toMutableGrid
import java.util.*

val DIRECTIONS = listOf(Vec2.UP, Vec2.DOWN, Vec2.LEFT, Vec2.RIGHT)
fun getNeighbors(grid: Grid, pos: Vec2): List<Vec2> {
    return DIRECTIONS.map { it + pos }.filter { grid.inGrid(it) && grid.at(it) == '.' }
}

fun minDistance(
    grid: Grid,
    size: Vec2,
): Long? {
    val startPos = Vec2(0, 0)
    val goalPos = size - Vec2(1, 1)

    val distances = mutableMapOf<Vec2, Long>()
    val queue = PriorityQueue<Vec2>(compareBy { t -> distances.getOrElse(t) { Long.MAX_VALUE } })

    queue.add(startPos)
    distances[startPos] = 0L

    while (queue.isNotEmpty()) {
        val cur = queue.remove()
        val curDistance = distances[cur] ?: error("Not in scores")


        for (neighbor in getNeighbors(grid, cur)) {
            if (neighbor !in distances) {
                distances[neighbor] = curDistance + 1
                queue.add(neighbor)
                continue
            }
            if (distances[neighbor]!! > curDistance + 1) {
                distances[neighbor] = curDistance + 1
                queue.add(neighbor)
            }
        }
    }

    return distances[goalPos]
}

fun solveLevel1(
    bytes: List<Vec2>,
    size: Vec2,
    fallen: Int,
): Long {
    val grid = List(size.row) { index -> List(size.col) { '.' } }.toMutableGrid()

    for (pos in bytes.take(fallen)) {
        grid[pos.row][pos.col] = '#'
    }

    //println(grid.joinToString("\n") { it.joinToString("")})


    return minDistance(grid, size)!!
}

fun solveLevel2(
    bytes: List<Vec2>,
    size: Vec2,
): String {
    val grid = List(size.row) { index -> List(size.col) { '.' } }.toMutableGrid()


    for (pos in bytes) {
        grid[pos.row][pos.col] = '#'
        if (minDistance(grid, size) == null) {
            return "${pos.col},${pos.row}"
        }
    }
    error("The exit never gets blocked")
}


fun memorySize(input: Input): Vec2 = if (input.isSample) Vec2(7, 7) else Vec2(71, 71)

fun parseBytes(input: Input): List<Vec2> =
    input.lines.map { line ->
        line.split(",").let { Vec2(it.first().toInt(), it.last().toInt()) }
    }

val puzzle =
    puzzle(2024, 18, "RAM Run") {
        part1(answer = 322) { solveLevel1(parseBytes(it), memorySize(it), fallen = if (it.isSample) 12 else 1024) }
        part2(answer = "60,21") { solveLevel2(parseBytes(it), memorySize(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
