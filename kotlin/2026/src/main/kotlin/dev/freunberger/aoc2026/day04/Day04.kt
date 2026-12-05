package dev.freunberger.aoc2026.day04

import dev.freunberger.aoc.utils.puzzle
import kotlin.math.min

const val X = '?'
val COLORS = setOf('r', 'o', 'y', 'g', 'b', 'v')

fun fitMask(
    mask: CharArray,
    barcode: CharArray,
    partRange: IntRange,
): Boolean {
    for (i in partRange) {
        if (mask[i - partRange.start] == barcode[i] || barcode[i] == X) continue
        if (mask[i - partRange.start] == X) {
            mask[i - partRange.start] = barcode[i]
        } else {
            return false
        }
    }

    return true
}

fun isValidPatternLength(
    barcode: CharArray,
    len: Int,
): Boolean {
    val mask = CharArray(len) { X }
    for (i in barcode.indices step len) {
        if (!fitMask(mask, barcode, i until min(i + len, barcode.size))) {
            return false
        }
    }
    return true
}

fun findMinInstructions(barcode: CharArray): Int {
    for (len in 1..barcode.size) {
        if (isValidPatternLength(barcode, len)) {
            return len
        }
    }
    return barcode.size
}

fun solveLevel1(lines: List<String>): Long {
    val barcodes = lines.map { line -> line.toCharArray() }

    return barcodes
        .sumOf { barcode ->
            findMinInstructions(barcode)
        }.toLong()
}

fun solveLevel2(lines: List<String>): Long {
    val barcode = lines.joinToString("").toCharArray()

    return findMinInstructions(barcode).toLong()
}

val puzzle =
    puzzle(2026, 4, "Perilous Pier") {
        part1(answer = 7920) { solveLevel1(it.lines) }
        part2(answer = 1912) { solveLevel2(it.lines) }
        sample("sample_p1", part1 = 16)
        sample("sample_p2", part2 = 16)
    }

fun main(args: Array<String>) = puzzle.main(args)
