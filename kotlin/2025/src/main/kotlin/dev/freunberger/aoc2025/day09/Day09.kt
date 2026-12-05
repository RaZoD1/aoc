package dev.freunberger.aoc2025.day09

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.LVec2
import dev.freunberger.aoc.utils.Vec2
import dev.freunberger.aoc.utils.plotVec2s
import dev.freunberger.aoc.utils.puzzle
import kotlin.math.abs

fun solveLevel1(tiles: List<LVec2>): Long {
    var maxArea = 0L
    for (i in tiles.indices) {
        val tile1 = tiles[i]
        for (j in tiles.indices.drop(i + 1)) {
            val tile2 = tiles[j]
            val d = tile1 - tile2
            val area = (abs(d.x) + 1) * (abs(d.y) + 1)
            if (area > maxArea) {
                maxArea = area
            }
        }
    }
    return maxArea
}

fun inArea(
    area: Pair<LVec2, LVec2>,
    target: LVec2,
): Boolean {
    val (corner1, corner2) = area
    val minX = minOf(corner1.x, corner2.x)
    val maxX = maxOf(corner1.x, corner2.x)
    val minY = minOf(corner1.y, corner2.y)
    val maxY = maxOf(corner1.y, corner2.y)

    return target.x in minX..maxX && target.y in minY..maxY
}

fun isValidRect(
    cornerIndices: Pair<Int, Int>,
    tiles: List<LVec2>,
): Boolean {
    val corner1 = tiles[cornerIndices.first]
    val corner2 = tiles[cornerIndices.second]

    val originalMinX = minOf(corner1.x, corner2.x)
    val originalMaxX = maxOf(corner1.x, corner2.x)
    val originalMinY = minOf(corner1.y, corner2.y)
    val originalMaxY = maxOf(corner1.y, corner2.y)

    val insetMinX = originalMinX + 1
    val insetMaxX = originalMaxX - 1
    val insetMinY = originalMinY + 1
    val insetMaxY = originalMaxY - 1

    if (insetMinX > insetMaxX || insetMinY > insetMaxY) {
        return tiles.isEmpty()
    }

    val insetAreaCorner1 = LVec2(insetMinX, insetMinY)
    val insetAreaCorner2 = LVec2(insetMaxX, insetMaxY)

    return !tiles.any { inArea(insetAreaCorner1 to insetAreaCorner2, it) }
}

fun solveLevel2(tiles: List<LVec2>): Long {
    var maxArea = 0L
    plotVec2s(tiles.map { Vec2(it.x.toInt(), it.y.toInt()) })
    for (i in tiles.indices) {
        val tile1 = tiles[i]
        for (j in tiles.indices.drop(i + 1)) {
            val tile2 = tiles[j]
            val d = tile1 - tile2
            val area = (abs(d.x) + 1) * (abs(d.y) + 1)
            if (area <= maxArea) continue
            if (isValidRect(i to j, tiles)) {
                println("new max $maxArea for $tile1 to $tile2")
                maxArea = area
            }
        }
    }
    return maxArea
}

fun parseTiles(input: Input): List<LVec2> =
    input.lines.map { line ->
        val (x, y) = line.split(",").map(String::toLong)
        LVec2(x, y)
    }

val puzzle =
    puzzle(2025, 9, "Movie Theater") {
        part1(answer = 4745816424) { solveLevel1(parseTiles(it)) }
        part2 { solveLevel2(parseTiles(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
