package dev.freunberger.aoc2024.day14

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.Vec2
import dev.freunberger.aoc.utils.plotVec2s
import dev.freunberger.aoc.utils.puzzle

data class Robot(var p: Vec2, val v: Vec2) {
    val initP = p

    companion object {
        fun parse(line: String): Robot {
            val (pL, vL) = line.split(" ")
            val p = pL.drop(2).split(",").map { it.toInt() }.let { Vec2(it.first(), it.last()) }
            val v = vL.drop(2).split(",").map { it.toInt() }.let { Vec2(it.first(), it.last()) }
            return Robot(p, v)
        }
    }

    fun takeStep(size: Vec2) {
        this.p += v
        this.p = Vec2((this.p.col + size.col * 4) % size.col, (this.p.row + size.row * 4) % size.row)
    }


}

fun groupByQuads(
    robots: List<Robot>,
    size: Vec2,
): Map<Int, List<Robot>> {
    return robots.groupBy {
        if (it.p.col < (size.col / 2)) {
            if (it.p.row < (size.row / 2)) {
                1
            } else if (it.p.row > (size.row / 2)) {
                3
            } else {
                0
            }
        } else if (it.p.col > (size.col / 2)) {
            if (it.p.row < (size.row / 2)) {
                2
            } else if (it.p.row > (size.row / 2)) {
                4
            } else {
                0
            }
        } else {
            0
        }
    }
}

fun solveLevel1(
    text: String,
    size: Vec2,
): Long {
    val robots = text.split("\n").map { Robot.parse(it) }
    robots.forEach { robot -> repeat(100) { robot.takeStep(size) } }
    val quads = groupByQuads(robots, size)
    val safetyScore = (1..4).fold(1) { mult, quad ->
        mult * quads.getOrElse(quad) { emptyList() }.size
    }

    println("Safety Score: $safetyScore")
    return safetyScore.toLong()
}

fun mayContainTree(
    robots: List<Robot>,
    size: Vec2,
): Boolean {
    return groupByQuads(robots, size).any { it.value.size > robots.size / 2 }
}


fun printRobots(robots: List<Robot>) {
    plotVec2s(robots.map { it.p })
}


fun solveLevel2(
    text: String,
    size: Vec2,
): Long {
    val robots = text.split("\n").map { Robot.parse(it) }

    var secs = 0
    while (true) {
        secs++
        for (robot in robots) {
            robot.takeStep(size)
        }
        if (mayContainTree(robots, size)) {
            //printRobots(robots)
            println(secs)
            return secs.toLong()
        }
    }
}

fun gridSize(input: Input): Vec2 = if (input.isSample) Vec2(col = 11, row = 7) else Vec2(101, 103)

val puzzle =
    puzzle(2024, 14, "Restroom Redoubt") {
        part1(answer = 231019008) { solveLevel1(it.text, gridSize(it)) }
        part2(answer = 8280) { solveLevel2(it.text, gridSize(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
