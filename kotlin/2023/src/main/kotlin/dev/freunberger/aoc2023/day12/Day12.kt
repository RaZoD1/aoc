package dev.freunberger.aoc2023.day12

import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc2023.Level

// ---- Part 1
private data class SpringRecord(val springs: String, val arrangement: List<Int>){
    companion object{
        fun parse(line: String): SpringRecord {
            val arrangements = line.split(" ").last().split(",").map { it.toInt() }
            val springs = line.split(" ").first()
            return SpringRecord(springs, arrangements)
        }
    }

    fun matchesArrangement(possibleLine: String): Boolean{

        var line = possibleLine;
        for (count in arrangement){
            line = line.trimStart { it == '.' }
            if(line.substringBefore(".").length != count) return false
            line = line.trimStart {it == '#'}
        }

        return line.all { it == '.' }
    }

    fun findVariations(): Int {
        return recFindVariations(this.springs, 0).size

    }

    fun recFindVariations(string: String, depth: Int): Set<String> {
        //println("Depth: $depth")
        val posToTry = string.indexOfFirst { it == '?' }

        if(posToTry == -1) return if(matchesArrangement(string)) setOf(string) else emptySet()

        val var1 = string.replaceRange(posToTry, posToTry+1, "#")
        val var2 = string.replaceRange(posToTry, posToTry+1, ".")

        return recFindVariations(var1, depth +1) + recFindVariations(var2, depth +1)
    }
}
class Day12lvl1() : Level() {

    var result = 0L;


    override fun onLine(line: String) {
        val record = SpringRecord.parse(line)
        val vars = record.findVariations();
        result += vars
        println("Finished: $vars variations")
    }


    override fun onResult(): String = "${this.result}"
}

// ---- Part 2
private data class SpringRecord2(val springs: String, val arrangement: List<Int>) {
    companion object {
        fun parse(line: String): SpringRecord2 {
            val arrangements = line.split(" ").last().split(",").map { it.toInt() }
            val springs = line.split(" ").first()
            return SpringRecord2(springs, arrangements)
        }
    }


    var cached: MutableMap<String, Long> = mutableMapOf()
    fun findVariations(): Long {
        cached = mutableMapOf()
        return recFindVariations(this.springs, this.arrangement)
    }


    private fun recFindVariations(pattern: String, groups: List<Int>): Long {

        val key = "$pattern ${groups.joinToString(",")}"
        if(cached.containsKey(key)) return cached[key]!!

        val space = pattern.length

        if(groups.size == 1){
            val result = (0..(space - groups[0])).map {
                ".".repeat(it) +
                        "#".repeat(groups[0]) +
                        ".".repeat(space - groups[0] - it)
            }.count {possibleLine ->
                isMatching(possibleLine, pattern)
            }
            cached[key] = result.toLong()
            return result.toLong()
        }

        val (first, rest) = groups.first() to groups.drop(1)
        val restMinSpace = rest.sum() + rest.size - 1
        val firstPossiblePositions = space - restMinSpace - first

        val result: Long = (0..firstPossiblePositions).map { firstPos ->
            val curStr = ".".repeat(firstPos) + "#".repeat(first) + "."
            if(!isMatching(curStr, pattern.substring(0, curStr.length))) return@map 0

            recFindVariations(pattern.substring(curStr.length), rest)
        }.sum()

        cached[key] = result
        return result
    }

    fun isMatching(str: String, pattern: String): Boolean {
        if(str.length != pattern.length) throw IllegalArgumentException("Lengths don't match")
        for (i in str.indices) {
            if (pattern[i] == '?') continue
            if (pattern[i] != str[i]) return false
        }
        return true
    }


}

class Day12lvl2() : Level() {

    var result = 0L;


    override fun onLine(line: String) {
        var record = SpringRecord2.parse(line)
        val newLine = List(5) { record.springs }.joinToString("?")
        val newArrangement = List(5) { line.split(" ").last() }.joinToString(",").split(",").map { it.toInt() }
        record = SpringRecord2(newLine, newArrangement)
        //println(record.arrangement.joinToString(", "))
        //println("Qs: ${record.springs.count { it == '?' }}")
        val vars = record.findVariations();
        result += vars
        println("Finished: $vars variations")
    }


    override fun onResult(): String = "${this.result}"
}

val puzzle =
    puzzle(2023, 12, "Hot Springs") {
        part1(answer = 8193) { Day12lvl1().solve(it) }
        part2(answer = 45322533163795) { Day12lvl2().solve(it) }
    }

fun main(args: Array<String>) = puzzle.main(args)
