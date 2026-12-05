package dev.freunberger.aoc2024.day20

import dev.freunberger.aoc.utils.Grid
import dev.freunberger.aoc.utils.Vec2
import dev.freunberger.aoc.utils.at
import dev.freunberger.aoc.utils.findCharInGrid
import dev.freunberger.aoc.utils.inGrid
import dev.freunberger.aoc.utils.puzzle
import java.util.*

val DIRECTIONS = listOf(Vec2.UP, Vec2.DOWN, Vec2.LEFT, Vec2.RIGHT)
fun getNeighbors(grid: Grid, pos: Vec2): List<Vec2> {
    return DIRECTIONS
        .map { it + pos }
        .filter { grid.inGrid(it) && grid.at(it) != '#' }
}

data class PathKey(val pos: Vec2, val cheatsLeft: Int, val cheatStarted: Boolean)

fun getNeighborsWithCheats(grid: Grid, pathKey: PathKey): List<PathKey> {
    val (pos, cheatsLeft, cheatStarted) = pathKey
    return DIRECTIONS
        .map { it + pos }
        .filter { grid.inGrid(it) }
        .map {
            val isCheat = grid.at(it) == '#' || grid.at(pos) == '#'


            if (cheatsLeft == 1 && cheatStarted) {
                return@map PathKey(it, 0, false)
            }

            if (cheatStarted || isCheat) {
                return@map PathKey(it, cheatsLeft - 1, true)
            }

            PathKey(it, cheatsLeft, false)
        }.filter {
            it.cheatsLeft >= 0
        }
}


fun minPicoSecs(grid: Grid): Long {
    val startPos = findCharInGrid(grid, 'S')
    val goalPos = findCharInGrid(grid, 'E')

    val distances = mutableMapOf<Vec2, Long>()
    val queue = PriorityQueue<Vec2>(compareBy { t -> distances.getOrElse(t) { Long.MAX_VALUE } })

    queue.add(startPos)
    distances[startPos] = 0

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

    return distances[goalPos]!!
}


fun allCheatPaths(
    grid: Grid,
    maxSteps: Long,
    pathKey: PathKey,
    goal: Vec2 = findCharInGrid(grid, 'E'),
    visited: MutableSet<Vec2> = mutableSetOf<Vec2>(pathKey.pos),
): Long {

    if (maxSteps < visited.size) return 0
    if (pathKey.pos == goal) return 1

    var paths = 0L

    for (neigh in getNeighborsWithCheats(grid, pathKey).filter { it.pos !in visited }) {
        visited.add(neigh.pos)

        paths += allCheatPaths(grid, maxSteps, neigh, goal, visited)
        visited.remove(neigh.pos)

    }

    return paths
}


fun solveLevel1(
    grid: Grid,
    minSaving: Int,
): Long {
    return optimizedCountCheatPaths(grid, 2, minSaving)
}


fun allDistancesFrom(grid: Grid, startPos: Vec2 = findCharInGrid(grid, 'S')): Map<Vec2, Long> {

    val distances = mutableMapOf<Vec2, Long>()
    val queue = PriorityQueue<Vec2>(compareBy { t -> distances.getOrElse(t) { Long.MAX_VALUE } })

    queue.add(startPos)
    distances[startPos] = 0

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

    return distances
}

fun solveLevel2(
    grid: Grid,
    minSaving: Int,
): Long {
    return optimizedCountCheatPaths(grid, 20, minSaving)
}

fun optimizedCountCheatPaths(grid: Grid, cheatLength: Int, better: Int): Long {
    val bestNonCheat = minPicoSecs(grid)
    val maxCost = bestNonCheat - better

    val allDistances = allDistancesFrom(grid)


    return allDistances.entries.sumOf { (pos, distFromStart) ->
        return@sumOf allDistances.count { (pos2, dist2) ->
            val m = pos.manhattan(pos2)
            m <= cheatLength && bestNonCheat - (dist2 - distFromStart) + m <= maxCost

        }.toLong()
    }
}

val puzzle =
    puzzle(2024, 20, "Race Condition") {
        part1(answer = 1399) { solveLevel1(it.grid, minSaving = if (it.isSample) 0 else 100) }
        part2(answer = 994807) { solveLevel2(it.grid, minSaving = if (it.isSample) 50 else 100) }
    }

fun main(args: Array<String>) = puzzle.main(args)
