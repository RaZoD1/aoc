package dev.freunberger.aoc2023.day06

import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc2023.Level

// ---- Part 1
class Day06lvl1() : Level(){

    var result = 1;

    override fun onLines(lines: List<String>) {
        val lines2 = lines.map { it.replace(Regex("\\s+"), " ") }

        val times = lines2.first().split(": ").last().split(" ").map { it.toInt() }
        val distances = lines2.last().split(": ").last().split(" ").map { it.toInt() }

        result = times.zip(distances).map { (time, dist)->
                var possibilites = 0
                for(buttonTime in 0..time){
                    val timeLeft = time - buttonTime;
                    if(buttonTime * timeLeft > dist) possibilites++;
                }
                return@map possibilites
        }.reduce{ acc, cur -> acc*cur }

    }

    override fun onResult(): String = "${this.result}"
}

// ---- Part 2
class Day06lvl2() : Level(){

    var result: Long = 1;

    override fun onLines(lines: List<String>) {
        val lines2 = lines.map { it.replace(Regex("\\s+"), "") }

        val time = lines2.first().split(":").last().toLong()
        val distance = lines2.last().split(":").last().toLong()

        var possibilites:Long = 0
        for(buttonTime in 0..time){
            val timeLeft = time - buttonTime;
            if(buttonTime * timeLeft > distance) possibilites++;
        }

        result = possibilites
    }

    override fun onResult(): String = "${this.result}"
}

val puzzle =
    puzzle(2023, 6, "Wait For It") {
        part1(answer = 74698) { Day06lvl1().solve(it) }
        part2(answer = 27563421) { Day06lvl2().solve(it) }
    }

fun main(args: Array<String>) = puzzle.main(args)
