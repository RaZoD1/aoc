package dev.freunberger.aoc2025.day12

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.puzzle

const val TILE = "#"
const val EMPTY = "."
const val SIZE = 3

data class Shape(val key: String) {
    val tiles = key.chunked(1).count { it == TILE }
}

data class Region(val width: Int, val height: Int, val presents: List<Int>)

fun isPackingPossible(region: Region, shapes: List<Shape>): Boolean {
    val totalSpace = region.width * region.height
    val totalTiles = region.presents.mapIndexed { index, amount -> shapes[index].tiles * amount }.sum()
    return totalSpace >= totalTiles * 1.05 // some leeway allowed
}

fun solveLevel1(shapes: List<Shape>, regions: List<Region>): Long {
    return regions.count { isPackingPossible(it, shapes) }.toLong()
}

fun parseShapes(input: Input): List<Shape> =
    input.sections.dropLast(1).map { section -> section.trim().lines().drop(1).joinToString("\n").let { Shape(it) } }

fun parseRegions(input: Input): List<Region> =
    input.sections.last().lines().filter { it.isNotBlank() }.map { region ->
        val (size, shapes) = region.split(": ")
        val (width, height) = size.split("x").map { it.toInt() }
        val presents = shapes.split(" ").map { it.toInt() }
        Region(width, height, presents)
    }

// Day 12 has no second part.
val puzzle =
    puzzle(2025, 12, "Christmas Tree Farm") {
        part1(answer = 512) { solveLevel1(parseShapes(it), parseRegions(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
