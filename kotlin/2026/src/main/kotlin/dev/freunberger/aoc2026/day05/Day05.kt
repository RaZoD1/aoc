package dev.freunberger.aoc2026.day05

import dev.freunberger.aoc.utils.puzzle
import kotlin.Int

sealed interface MicrowaveButton {
    fun apply(state: Int): Int

    data class Append(
        val value: Int,
    ) : MicrowaveButton {
        override fun apply(state: Int): Int = state * 10 + value
    }

    data class Mult(
        val factor: Int,
    ) : MicrowaveButton {
        override fun apply(state: Int): Int = state * factor
    }

    data class Div(
        val divisor: Int,
    ) : MicrowaveButton {
        override fun apply(state: Int): Int = state / divisor
    }

    data class Replace(
        val source: Int,
        val target: Int,
    ) : MicrowaveButton {
        override fun apply(state: Int): Int {
            var rest = state
            var result = 0
            var place = 1
            do {
                val digit = rest % 10
                result += (if (digit == source) target else digit) * place
                rest /= 10
                place *= 10
            } while (rest > 0)
            return result
        }
    }

    data object Oct : MicrowaveButton {
        override fun apply(state: Int): Int {
            var rest = state
            var result = 0
            var place = 1
            while (rest > 0) {
                result += (rest % 8) * place // next octal digit
                rest /= 8
                place *= 10 // written as a decimal digit
            }
            return result
        }
    }

    data object Bksp : MicrowaveButton {
        override fun apply(state: Int): Int = state / 10
    }
}

data class Microwave(
    val btns: List<MicrowaveButton>,
) {
    companion object {
        fun parse(input: String): Microwave =
            input
                .split(" ")
                .map { btnStr ->
                    val s = btnStr.removeSurrounding("[", "]")
                    when {
                        s == "bksp" -> MicrowaveButton.Bksp
                        s == "oct" -> MicrowaveButton.Oct
                        s.startsWith("*") -> MicrowaveButton.Mult(s.drop(1).toInt())
                        s.startsWith("/") -> MicrowaveButton.Div(s.drop(1).toInt())
                        s.contains("->") -> s.split("->").map { it.toInt() }.let { MicrowaveButton.Replace(it[0], it[1]) }
                        else -> MicrowaveButton.Append(s.toInt())
                    }
                }.let { Microwave(it) }
    }

    fun findPossibleTimes(
        n: Int = 3,
        startState: Int = 0,
    ): Set<Int> {
        val possibleTimes = mutableSetOf(startState)
        for (btn in this.btns) {
            possibleTimes.add(btn.apply(startState))
        }

        if (n > 1) {
            for (time in possibleTimes.toSet()) {
                for (nextTime in this.findPossibleTimes(n = n - 1, startState = time)) {
                    possibleTimes.add(nextTime)
                }
            }
        }

        return possibleTimes
    }

    fun findAllPossibleTimes(startState: Int = 0): Long {
        val maxTime = 9999

        var sum = 0L

        val visited = BooleanArray(maxTime + 1) { false }
        val queue = ArrayDeque<Int>(maxTime + 1).also { it.add(startState) }
        while (queue.isNotEmpty()) {
            val time = queue.removeFirst()
            if (visited[time]) continue
            sum += time
            visited[time] = true

            for (btn in this.btns) {
                val newTime = btn.apply(time)
                if (!newTime.hasAtMost4DecimalDigits()) continue
                if (visited[newTime]) continue
                queue.add(newTime)
            }
        }

        return sum
    }
}

fun Int.hasAtMost4DecimalDigits(): Boolean = (this / 10_000) == 0

fun solveLevel1(lines: List<String>): Long {
    val m = Microwave.parse(lines.single())
    return m.findPossibleTimes().sum().toLong()
}

fun solveLevel2(lines: List<String>): Long {
    val m = Microwave.parse(lines.single())
    return m.findAllPossibleTimes()
}

val puzzle =
    puzzle(2026, 5, "Rhythmic Factory") {
        part1(23055L) { solveLevel1(it.lines) }
        part2(38595490L) { solveLevel2(it.lines) }
        sample(part1 = 4268L, part2 = 35332647L)
    }

fun main(args: Array<String>) = puzzle.main(args)
