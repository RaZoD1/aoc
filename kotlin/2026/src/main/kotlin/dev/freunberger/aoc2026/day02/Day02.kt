package dev.freunberger.aoc2026.day02

import dev.freunberger.aoc.utils.debugSample
import dev.freunberger.aoc.utils.puzzle

val colorToIndexMap =
    mapOf(
        'r' to 0,
        'o' to 1,
        'y' to 2,
        'g' to 3,
        'b' to 4,
        'v' to 5,
    )
const val START_COLOR = 'r'

fun distanceToNext(
    from: Int,
    to: Int,
): Int {
    val dist = (to - from + 6) % 6

    return if (dist == 0) 6 else dist
}

fun calcTotalDistance(program: CharArray): Long {
    var totalDistance = 0L
    var cur = START_COLOR

    for (ch in program) {
        totalDistance +=
            distanceToNext(
                colorToIndexMap[cur]!!,
                colorToIndexMap[ch]!!,
            ).also { debugSample { "Cur: $cur Goal: $ch Dist: $it Total: $totalDistance" } }
        cur = ch
    }

    return totalDistance
}

fun maxDistanceWithRearranging(program: CharArray): Long {
    val rotatedMap = colorToIndexMap.mapValues { (it.value - 1 + 6) % 6 }
    val optimalProgram = program.sortedByDescending { rotatedMap[it]!! }.toCharArray()
    return calcTotalDistance(optimalProgram)
}

fun solveLevel1(lines: List<String>): Long {
    val program = lines.single().toCharArray()

    return calcTotalDistance(program)
}

fun solveLevel2(lines: List<String>): Long {
    val program = lines.single().toCharArray()

    return maxDistanceWithRearranging(program)
}

val puzzle =
    puzzle(2026, 2, "Fulminating Farmland") {
        part1(answer = 3475) { solveLevel1(it.lines) }
        part2(answer = 5677) { solveLevel2(it.lines) }
        sample("sample_p1", part1 = 16)
        sample("sample_p2", part2 = 32)
    }

fun main(args: Array<String>) = puzzle.main(args)
