package day04

import getInput
import runLevels

const val X = '?'
val COLORS = setOf('r', 'o', 'y', 'g', 'b', 'v')

/**
 * @return null when invalid, else new mask
 */
fun fitMask(
    mask: CharArray,
    part: CharArray,
): CharArray? {
    require(part.size <= mask.size)
    val newMask = mask.clone()

    for (i in part.indices) {
        if (mask[i] == part[i] || part[i] == X) continue
        if (mask[i] == X) {
            newMask[i] = part[i]
        } else {
            return null
        }
    }

    return newMask
}

fun isValidPatternLength(
    barcode: CharArray,
    len: Int,
): Boolean {
    var mask = CharArray(len) { X }
    for (chars in barcode.toList().chunked(len)) {
        mask = fitMask(mask, chars.toCharArray()) ?: return false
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

const val DAY = 4
const val USE_SAMPLE = false

fun main() {
    val text = getInput(DAY, USE_SAMPLE)
    val lines = text.lines().filter { it.isNotBlank() }

    runLevels(DAY, { solveLevel1(lines) }, { solveLevel2(lines) }, 1)
}
