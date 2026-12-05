package dev.freunberger.aoc2023.day01

import dev.freunberger.aoc.utils.puzzle

// ---- Part 1
fun getCalibrationValue(line: String): Int {
    var start = 0;
    var end = line.length - 1;

    while(start != end){
        val startChar = line[start]
        val endChar = line[end]

        if(!startChar.isDigit()) start++;
        if(!endChar.isDigit()) end--;

        if(startChar.isDigit() && endChar.isDigit()) break;
    }

    val result = "${line[start]}${line[end]}".toInt();
    return result;
}

fun solveLevel1(lines: List<String>): Int = lines.sumOf { getCalibrationValue(it) }

// ---- Part 2
val digitMap: Map<String, Int> = HashMap<String, Int>().apply {
    put("one", 1)
    put("two", 2)
    put("three", 3)
    put("four", 4)
    put("five", 5)
    put("six", 6)
    put("seven", 7)
    put("eight", 8)
    put("nine", 9)
}
val digitTexts: Set<String> = digitMap.keys;

fun getCalibrationValue2(line: String): Int {
    var startNum: Int? = null;
    var endNum: Int? = null;
    var start = 0
    var end = line.length - 1;

    do {

        if (startNum == null) {
            if (line[start].isDigit())
                startNum = line[start].digitToInt()
            else {
                val substring = line.substring(start);
                for (digitText in digitTexts) {
                    if (substring.matches(Regex("^$digitText.*$"))) {
                        startNum = digitMap[digitText];
                        break;
                    }
                }

            }

        }
        if (endNum == null) {
            if (line[end].isDigit())
                endNum = line[end].digitToInt()
            else {
                val substring = line.substring(0, end + 1);
                for (digitText in digitTexts) {
                    if (substring.matches(Regex("^.*$digitText$"))) {
                        endNum = digitMap[digitText];
                        break;
                    }
                }
                if (endNum == null) end--;
            }
        }

        if (startNum != null && endNum != null) break;
    } while (true)

    if (startNum == null || endNum == null) {
        throw Exception("Error: $startNum $endNum ; $start $end\n$line")
    }

    val result = startNum * 10 + endNum;

    return result;
}

fun solveLevel2(lines: List<String>): Int = lines.sumOf { getCalibrationValue2(it) }

val puzzle =
    puzzle(2023, 1, "Trebuchet?!") {
        part1(answer = 54159) { solveLevel1(it.lines) }
        part2(answer = 53866) { solveLevel2(it.lines) }
    }

fun main(args: Array<String>) = puzzle.main(args)
