package dev.freunberger.aoc2023.day02

import dev.freunberger.aoc.utils.puzzle

// ---- Part 1
data class ColorCombo(val red: Int, val green: Int, val blue: Int);

fun String.toColorCombo(): ColorCombo{
    val colors = this.trim().split(",").map { it.trim() };
    val red = colors.findLast { it.contains("red") }?.split(" ")?.first()?.toInt() ?: 0
    val green = colors.findLast { it.contains("green") }?.split(" ")?.first()?.toInt() ?: 0
    val blue = colors.findLast { it.contains("blue") }?.split(" ")?.first()?.toInt() ?: 0
    return ColorCombo(red, green, blue);
}

fun isGamePossible(line: String): Int{
    val (game, setsRaw) = line.split(":");

    val gameId = game.split(" ").last().toInt()

    val sets = setsRaw.trim().split(";").map { it.toColorCombo() }
    if (sets.any { it.red > 12 || it.green > 13 || it.blue > 14 }) {
        return 0;
    }
    return gameId
}

fun solveLevel1(lines: List<String>): Int = lines.sumOf { isGamePossible(it) }

// ---- Part 2
fun ColorCombo.power(): Int = this.red * this.green* this.blue

fun mergeColorCombos(combos: List<ColorCombo>): ColorCombo {
    var (red, green, blue) = listOf(0,0,0);

    for (combo in combos) {
        if(combo.red > red) red = combo.red
        if(combo.green > green) green = combo.green
        if(combo.blue > blue) blue = combo.blue
    }
    return ColorCombo(red, green, blue)
}

fun getPower(line: String): Int{
    val (game, setsRaw) = line.split(":");

    val gameId = game.split(" ").last().toInt()

    val sets = setsRaw.trim().split(";").map { it.toColorCombo() }
    return mergeColorCombos(sets).power()
}

fun solveLevel2(lines: List<String>): Int = lines.sumOf { getPower(it) }

val puzzle =
    puzzle(2023, 2, "Cube Conundrum") {
        part1(answer = 2505) { solveLevel1(it.lines) }
        part2(answer = 70265) { solveLevel2(it.lines) }
    }

fun main(args: Array<String>) = puzzle.main(args)
