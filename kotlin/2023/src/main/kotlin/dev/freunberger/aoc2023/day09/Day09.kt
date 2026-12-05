package dev.freunberger.aoc2023.day09

import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc2023.Level

// ---- Part 1
class Day09lvl1() : Level() {

    var result = 0;

    fun extrapolateValue(values: List<Int>): Int{

        val diffs = mutableListOf<Int>()
        for(i in 1..<values.size)
        {
            diffs.add(values[i] - values[i-1])
        }
        return if(diffs.all { it == diffs.first() }) values.last() + diffs.first() else values.last() + extrapolateValue(diffs)
    }

    override fun onLine(line: String) {
        result += extrapolateValue(line.split(" ").map(String::toInt)).also(::println)
    }

    override fun onResult(): String = "${this.result}"
}

// ---- Part 2
class Day09lvl2() : Level() {

    var result = 0;

    fun extrapolateValueBack(values: List<Int>): Int{

        val diffs = mutableListOf<Int>()
        for(i in 1..<values.size)
        {
            diffs.add(values[i] - values[i-1])
        }
        return if(diffs.all { it == diffs.first() }) values.first() - diffs.first() else values.first() - extrapolateValueBack(diffs)
    }

    override fun onLine(line: String) {
        result += extrapolateValueBack(line.split(" ").map(String::toInt)).also(::println)
    }

    override fun onResult(): String = "${this.result}"
}

val puzzle =
    puzzle(2023, 9, "Mirage Maintenance") {
        part1(answer = 1861775706) { Day09lvl1().solve(it) }
        part2(answer = 1082) { Day09lvl2().solve(it) }
    }

fun main(args: Array<String>) = puzzle.main(args)
