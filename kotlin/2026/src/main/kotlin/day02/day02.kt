package day02

import getInput
import runLevels
import kotlin.math.abs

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
            )
        // .also { println("Cur: $cur Goal: $ch Dist: $it Total: $totalDistance") }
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

const val DAY = 2
const val USE_SAMPLE = false

fun main() {
    val text = getInput(DAY, USE_SAMPLE)
    val lines = text.lines().filter { it.isNotBlank() }

    runLevels(DAY, { solveLevel1(lines) }, { solveLevel2(lines) })
}
