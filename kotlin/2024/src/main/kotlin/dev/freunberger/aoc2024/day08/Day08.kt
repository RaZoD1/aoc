package dev.freunberger.aoc2024.day08

import dev.freunberger.aoc.utils.Grid
import dev.freunberger.aoc.utils.Vec2
import dev.freunberger.aoc.utils.at
import dev.freunberger.aoc.utils.inGrid
import dev.freunberger.aoc.utils.puzzle

fun calculateAntinodePositions(grid: Grid, antennas: List<Vec2>): Set<Vec2> {

    val antinodes = mutableSetOf<Vec2>()

    for (i in antennas.indices) {
        val a1 = antennas[i]
        for (j in (i + 1)..<antennas.size) {
            val a2 = antennas[j]

            val delta = a2 - a1

            val possibleAntinodes = listOf(a1 - delta, a2 + delta)
            possibleAntinodes.forEach {
                if (grid.inGrid(it)) antinodes += it
            }
        }
    }
    return antinodes
}

fun solveLevel1(grid: Grid): Long {
    val antennaMap = grid.mapIndexed { rowIdx, row ->
        row.mapIndexed { colIdx, char ->
            val pos = Vec2(colIdx, rowIdx)
            pos
        }
    }.flatten().filter { grid.at(it) != '.' }.groupBy { grid.at(it) }


    val antinodeCount =
        antennaMap.flatMap { (_, positions) -> calculateAntinodePositions(grid, positions) }.toSet().count()

    println("Amount of antinodes: $antinodeCount")
    return antinodeCount.toLong()
}

fun calculateAntinodePositions2(grid: Grid, antennas: List<Vec2>): Set<Vec2> {

    val antinodes = mutableSetOf<Vec2>()

    for (i in antennas.indices) {
        val a1 = antennas[i]
        for (j in (i + 1)..<antennas.size) {
            val a2 = antennas[j]

            val delta = a2 - a1

            var nextAntinode = a1
            while (grid.inGrid(nextAntinode)) {
                antinodes.add(nextAntinode)
                nextAntinode -= delta
            }
            nextAntinode = a2
            while (grid.inGrid(nextAntinode)) {
                antinodes.add(nextAntinode)
                nextAntinode += delta
            }
        }
    }
    return antinodes
}

fun solveLevel2(grid: Grid): Long {
    val antennaMap = grid.mapIndexed { rowIdx, row ->
        row.mapIndexed { colIdx, char ->
            val pos = Vec2(colIdx, rowIdx)
            pos
        }
    }.flatten().filter { grid.at(it) != '.' }.groupBy { grid.at(it) }


    val antinodeCount =
        antennaMap.flatMap { (_, positions) -> calculateAntinodePositions2(grid, positions) }.toSet().count()

    println("Amount of antinodes: $antinodeCount")
    return antinodeCount.toLong()
}

val puzzle =
    puzzle(2024, 8, "Resonant Collinearity") {
        part1(answer = 247) { solveLevel1(it.grid) }
        part2(answer = 861) { solveLevel2(it.grid) }
    }

fun main(args: Array<String>) = puzzle.main(args)
