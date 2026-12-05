package dev.freunberger.aoc2024.day02

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.puzzle
import kotlin.math.sign

fun isReportValid(report: List<Int>): Boolean {
    val toCheck = report.zipWithNext()
    val direction = toCheck.first().let { sign((it.second - it.first).toDouble()).toInt() }

    for (check in toCheck) {
        val absDifference = (check.second - check.first) * direction
        if (absDifference < 1 || absDifference > 3) {
            return false
        }
    }
    return true
}


fun isReportValidWithDampener(report: List<Int>): Boolean {

    if (isReportValid(report)) return true

    for (i in report.indices) {
        if (isReportValid(report.filterIndexed { index, _ -> index != i }))
            return true
    }
    return false

}

fun solveLevel1(reports: List<List<Int>>): Long {
    val validReports = reports.filter { isReportValid(it) }

    println("Amount of valid reports: ${validReports.size}")
    return validReports.size.toLong()
}

fun solveLevel2(reports: List<List<Int>>): Long {
    val validReports = reports.filter { isReportValidWithDampener(it) }

    println("Amount of valid reports (with dampener): ${validReports.size}")
    return validReports.size.toLong()
}

fun parseReports(input: Input): List<List<Int>> = input.lines.map { line -> line.split(" ").map { it.toInt() } }

val puzzle =
    puzzle(2024, 2, "Red-Nosed Reports") {
        part1(answer = 486) { solveLevel1(parseReports(it)) }
        part2(answer = 540) { solveLevel2(parseReports(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
