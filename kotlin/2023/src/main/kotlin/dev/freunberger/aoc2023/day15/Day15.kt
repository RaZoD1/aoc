package dev.freunberger.aoc2023.day15

import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc2023.Level

// ---- Part 1
class Day15lvl1 : Level() {

    var result = 0L;

    fun hash(input: String): Int {
        var current = 0;

        for(c in input){
            current += c.code
            current *= 17
            current %= 256
        }
        return current
    }

    override fun onText(text: String) {
        result = text.split(",").map { hash(it) }.sum().toLong()
    }

    override fun onResult(): String = "${this.result}"
}

// ---- Part 2
class Day15lvl2 : Level() {

    var result = 0L;

    fun hash(input: String): Int {
        var current = 0;

        for(c in input){
            current += c.code
            current *= 17
            current %= 256
        }
        return current
    }

    override fun onText(text: String) {
        val strings = text.split(",")

        val boxes: Array<MutableList<Pair<String, Int>>> = Array(265) { mutableListOf() }

        for (string in strings) {
            val label = string.split(Regex("[-=]")).first()
            val hash = hash(label)
            val operation = string.split(Regex("[-=]")).last()

            if (string.contains("-")) {
                val box = boxes[hash]
                val index = box.indexOfFirst { (lensLabel, focus) -> label == lensLabel}
                if (index != -1) box.removeAt(index)
            } else {
                val focal = operation[0].digitToInt()

                if(boxes[hash].none { (lensLabel, focus) -> label == lensLabel }){
                    boxes[hash].add(label to focal)
                } else {
                    boxes[hash]
                        .indexOfFirst { (lensLabel, focus) -> label == lensLabel }
                        .let { index -> boxes[hash][index] = label to focal }
                }
            }
        }

        result = boxes.mapIndexed { index, box -> (index + 1) to box }
            .filter { (nr, box) -> box.isNotEmpty() }
            .sumOf { (boxNr, box) ->
                 box.mapIndexed { slot, lens -> (boxNr * (slot+1) * lens.second).also { println("Box $boxNr Slot $slot Label ${lens.first} Focal ${lens.second}") } }.sum()
            }.toLong()
    }

    override fun onResult(): String = "${this.result}"
}

val puzzle =
    puzzle(2023, 15, "Lens Library") {
        part1(answer = 514281) { Day15lvl1().solve(it) }
        part2(answer = 244199) { Day15lvl2().solve(it) }
    }

fun main(args: Array<String>) = puzzle.main(args)
