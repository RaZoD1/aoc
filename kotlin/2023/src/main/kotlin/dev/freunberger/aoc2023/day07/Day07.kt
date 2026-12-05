package dev.freunberger.aoc2023.day07

import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc2023.Level
import kotlin.math.min

// ---- Part 1
private val cardRanking = listOf(
    'A', 'K', 'Q', 'J', 'T', '9', '8', '7', '6', '5', '4', '3', '2'
)

private fun Char.cardRank() = cardRanking.indexOf(this)


enum class Hands(val value: Int) {
    FIVE_OF_A_KIND(7),
    FOUR_OF_A_KIND(6),
    FULL_HOUSE(5),
    THREE_OF_A_KIND(4),
    TWO_PAIR(3),
    ONE_PAIR(2),
    HIGH_CARD(1)
}

data class PokerBet(val hand: String, val bid: Int) {
    fun highestHand(): Hands {
        val characterMap = hand.toCharArray().groupBy { it }

        if (characterMap.count() == 1) return Hands.FIVE_OF_A_KIND
        if (characterMap.count() == 2 && characterMap.any { it.value.size == 4 }) return Hands.FOUR_OF_A_KIND
        if (characterMap.count() == 2 && characterMap.any { it.value.size == 3 }) return Hands.FULL_HOUSE
        if (characterMap.any { it.value.size == 3 }) return Hands.THREE_OF_A_KIND
        if (characterMap.count { it.value.size == 2 } == 2) return Hands.TWO_PAIR
        if (characterMap.any { it.value.size == 2 }) return Hands.ONE_PAIR
        return Hands.HIGH_CARD
    }


};
class Day07lvl1() : Level() {

    var result = 0;

    override fun onLines(lines: List<String>) {

        result = lines
            .map { PokerBet(it.split(" ").first(), it.split(" ").last().toInt()) }
            .sortedWith(compareBy({ it.highestHand() }, { it.hand[0].cardRank() }, { it.hand[1].cardRank() }, { it.hand[2].cardRank() }, { it.hand[3].cardRank() }, { it.hand[4].cardRank() }))
            .onEach { println("$it ${it.highestHand()}") }
            .reversed()
            .mapIndexed { index, pokerBet -> (index+1)*pokerBet.bid }
            .sum()

    }

    override fun onResult(): String = "${this.result}"
}

// ---- Part 2
private val cardRankingWithJoker = listOf(
    'A', 'K', 'Q', 'T', '9', '8', '7', '6', '5', '4', '3', '2', 'J'
)

private fun Char.cardRankWithJoker() = cardRankingWithJoker.indexOf(this)

data class PokerBet2(val hand: String, val bid: Int) {
    fun highestHand(): Hands {
        val characterMap = hand.toCharArray().groupBy { it }.filterNot { it.key == 'J' }
        val jokerCount = hand.count { it == 'J' }

        if (characterMap.count() == 1 || jokerCount == 5) return Hands.FIVE_OF_A_KIND
        if (characterMap.count() == 2 && characterMap.any { (it.value.size + jokerCount)  == 4 }) return Hands.FOUR_OF_A_KIND
        if (characterMap.count() <= 2) return Hands.FULL_HOUSE
        if (characterMap.any { (it.value.size + jokerCount) == 3 }) return Hands.THREE_OF_A_KIND


        if (jokerCount == 0 && characterMap.count { it.value.size == 2 } == 2) return Hands.TWO_PAIR

        if (characterMap.any { (it.value.size + min(jokerCount, 1)) == 2 }) return Hands.ONE_PAIR
        return Hands.HIGH_CARD
    }


};
class Day07lvl2() : Level() {

    var result = 0;

    override fun onLines(lines: List<String>) {

        result = lines
            .map { PokerBet2(it.split(" ").first(), it.split(" ").last().toInt()) }
            .sortedWith(compareBy({ it.highestHand() }, { it.hand[0].cardRankWithJoker() }, { it.hand[1].cardRankWithJoker() }, { it.hand[2].cardRankWithJoker() }, { it.hand[3].cardRankWithJoker() }, { it.hand[4].cardRankWithJoker() }))
            .onEach { println("$it ${it.highestHand()}") }
            .reversed()
            .mapIndexed { index, pokerBet -> (index+1)*pokerBet.bid }
            .sum()

    }

    override fun onResult(): String = "${this.result}"
}

val puzzle =
    puzzle(2023, 7, "Camel Cards") {
        part1(answer = 253866470) { Day07lvl1().solve(it) }
        part2(answer = 254494947) { Day07lvl2().solve(it) }
    }

fun main(args: Array<String>) = puzzle.main(args)
