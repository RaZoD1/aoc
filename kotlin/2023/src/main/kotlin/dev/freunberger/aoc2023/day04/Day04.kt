package dev.freunberger.aoc2023.day04

import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc2023.Level

// ---- Part 1
data class ScratchCard(val id: Int, val winningNumbers: HashSet<Int>, val numbers: List<Int>){
    companion object {
        fun parse(line: String): ScratchCard {
            // Card 1: 41 48 83 86 17 | 83 86  6 31 17  9 48 53
            val (card, numbersRaw) = line.split(":").map { it.trim().replace("\\s+".toRegex(), " ") }
            val cardId = card.split(" ").last().toInt()

            val winningNumbers = numbersRaw.split("|").first().trim().split(" ").map { it.toInt() }.toHashSet()
            val numbers = numbersRaw.split("|").last().trim().split(" ").map { it.toInt() }

           return ScratchCard(cardId, winningNumbers, numbers)
        }
    }

    fun score(): Int {
        var score = 0;

        for (number in numbers) {
            if(winningNumbers.contains(number)){
                score = if(score == 0) 1 else score * 2
            }

        }
        return score
    }

    fun wins(): Int  = numbers.count { winningNumbers.contains(it) }
}

fun solveLevel1(lines: List<String>): Int = lines.sumOf { ScratchCard.parse(it).score() }

// ---- Part 2
class Day04lvl2() : Level(){

    private var sum  = 0;

    override fun onLines(lines: List<String>) {
        val cards = lines.map { ScratchCard.parse(it) }
        val cardAmountMap = cards.associateBy({it.id}, {1}).toMutableMap()

        for (card in cards) {
            val wins = card.wins()
            val amount = cardAmountMap[card.id]!!;

            if(wins > 0) {
                for (i in (card.id + 1)..card.id + wins) {
                    cardAmountMap[i] = (cardAmountMap[i]?:0) + amount
                }
            }
        }

        sum = cardAmountMap.values.sum()
    }

    override fun onResult(): String = "${this.sum}"
}

val puzzle =
    puzzle(2023, 4, "Scratchcards") {
        part1(answer = 22488) { solveLevel1(it.lines) }
        part2(answer = 7013204) { Day04lvl2().solve(it) }
    }

fun main(args: Array<String>) = puzzle.main(args)
