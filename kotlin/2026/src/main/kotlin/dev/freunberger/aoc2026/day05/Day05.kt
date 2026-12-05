package dev.freunberger.aoc2026.day05

import dev.freunberger.aoc.utils.debug
import dev.freunberger.aoc.utils.puzzle
import java.util.LinkedList
import java.util.Queue

sealed interface MicrowaveButton {
    fun apply(state: Long): Long

    data class Append(
        val value: Long,
    ) : MicrowaveButton {
        override fun apply(state: Long): Long =
            when (state) {
                0L -> value
                else -> state * 10 + value
            }
    }

    data class Mult(
        val factor: Long,
    ) : MicrowaveButton {
        override fun apply(state: Long): Long = state * factor
    }

    data class Div(
        val divisor: Long,
    ) : MicrowaveButton {
        override fun apply(state: Long): Long = state / divisor
    }

    data class Replace(
        val source: Long,
        val target: Long,
    ) : MicrowaveButton {
        private val sourceCh = source.toString()[0]
        private val targetCh = target.toString()[0]

        override fun apply(state: Long): Long = state.toString().replace(sourceCh, targetCh).toLong()
    }

    data object Oct : MicrowaveButton {
        override fun apply(state: Long): Long = state.toString(8).toLong(10)
    }

    data object Bksp : MicrowaveButton {
        override fun apply(state: Long): Long = state / 10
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
                        s.startsWith("*") -> MicrowaveButton.Mult(s.drop(1).toLong())
                        s.startsWith("/") -> MicrowaveButton.Div(s.drop(1).toLong())
                        s.contains("->") -> s.split("->").map { it.toLong() }.let { MicrowaveButton.Replace(it[0], it[1]) }
                        else -> MicrowaveButton.Append(s.toLong())
                    }
                }.let { Microwave(it) }
    }

    fun findPossibleTimes(
        n: Int = 3,
        startState: Long = 0L,
    ): Set<Long> {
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

    fun findAllPossibleTimes(startState: Long = 0L): Set<Long> {
        val possibleTimes = mutableSetOf<Long>()
        val queue = mutableSetOf(startState)
        while (queue.isNotEmpty()) {
            val time = queue.first().also { queue.remove(it) }
            possibleTimes.add(time)

            for (btn in this.btns) {
                val newTime = btn.apply(time)
                if (!newTime.hasAtMost4DecimalDigits()) continue
                if (possibleTimes.contains(newTime)) continue
                queue.add(newTime)
            }
        }

        return possibleTimes
    }
}

fun Long.hasAtMost4DecimalDigits(): Boolean = (this / 10_000L) == 0L

fun solveLevel1(lines: List<String>): Long {
    val m = Microwave.parse(lines.single())
    return m.findPossibleTimes().sum()
}

fun solveLevel2(lines: List<String>): Long {
    val m = Microwave.parse(lines.single())
    return m.findAllPossibleTimes().sum()
}

val puzzle =
    puzzle(2026, 5) {
        part1(23055L) { solveLevel1(it.lines) }
        part2(38595490L) { solveLevel2(it.lines) }
        sample(part1 = 4268L, part2 = 35332647L)
    }

fun main(args: Array<String>) = puzzle.main(args)
