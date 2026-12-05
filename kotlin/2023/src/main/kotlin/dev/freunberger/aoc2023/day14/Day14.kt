package dev.freunberger.aoc2023.day14

import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc2023.Level

// ---- Part 1
class RockPlatform(val grid: List<String>){

    private fun rollRight(): RockPlatform {
        val rows = mutableListOf<String>();
        for(initRow in grid){
            val space = initRow.length

            var newRow = "";
            var current: Int = 0;

            var row = initRow
            while(current < space){
                val nextStopper = row.indexOfFirst { it == '#'  }.takeIf { it >= 0 } ?: space
                val stones = row.substring(current, nextStopper).count { it == 'O' }
                if(nextStopper == space){
                    newRow += ".".repeat(space-current-stones) + "O".repeat(stones)
                    break;
                }
                newRow += ".".repeat(nextStopper-current-stones) + "O".repeat(stones) + "#"
                row = row.replaceRange(current, nextStopper+1, ".".repeat((nextStopper+1)-current))
                current = nextStopper+1
            }
            if(newRow.length != row.length){
                println("${newRow.length}, ${row.length} : $newRow, $row")
                throw Exception("Row length changed")
            }
            rows.add(newRow)
        }
        return RockPlatform(rows)
    }

    fun turnCounterClockwise(): RockPlatform{
        val rows = mutableListOf<String>();
        for(col in 0..<grid[0].length){
            var newRow = "";
            for(row in grid){
                newRow += row[grid[0].length - col - 1]
            }
            rows.add(newRow)
        }
        return RockPlatform(rows)
    }

    fun turnClockwise(): RockPlatform {
        return turnCounterClockwise().turnCounterClockwise().turnCounterClockwise()
    }

    fun rollNorth(): RockPlatform {
        return turnClockwise().rollRight().turnCounterClockwise()
    }
    fun rollSouth(): RockPlatform {
        return turnCounterClockwise().rollRight().turnClockwise()
    }

    fun rollEast(): RockPlatform {
        return rollRight()
    }
    fun rollWest(): RockPlatform {
        return turnCounterClockwise().turnCounterClockwise().rollRight().turnCounterClockwise().turnCounterClockwise()
    }

    fun calculateLoad(): Long {
        return grid.mapIndexed{ row, line ->
            (line.count{ it == 'O' } * (grid.size - row).toLong()).also { println("$row: $it") }
        }.sum()
    }

    override fun toString(): String {
        return grid.joinToString("\n")
    }

    override fun equals(other: Any?): Boolean {
        if(other !is RockPlatform){
            return false
        }
        return this.grid.zip(other.grid).all { it.first == it.second }
    }

    override fun hashCode(): Int {
        return toString().hashCode()
    }
}

class Day14lvl1() : Level() {

    var result = 0L;


    override fun onLines(lines: List<String>) {
        val platform = RockPlatform(lines)

        /*println(platform.grid.joinToString("\n"))
        println()
        println(platform.turnClockwise().grid.joinToString("\n"))
*/

        result = platform.rollNorth().also{
            it.grid.joinToString("\n").also { println(it) }
        }.calculateLoad()
    }

    override fun onResult(): String = "${this.result}"
}

// ---- Part 2
val CYCLES = 1_000_000_000L
fun RockPlatform.cycle(): RockPlatform {
    return this.rollNorth().rollWest().rollSouth().rollEast()
}

data class CycleResult(val length: Long, val offset: Long, val platform: RockPlatform)
fun RockPlatform.checkCycles():CycleResult{
    var current = this
    var count = 0L
    val previous = mutableMapOf<RockPlatform, Long>()
    while(count < CYCLES){
        previous[current] = count
        current = current.cycle()
        count++
        if(previous.contains(current)){
            break;
        }
    }
    return CycleResult(count-previous[current]!!, previous[current]!!, current)
}

fun RockPlatform.calculateCycleLoad(): Long {

    var (cycleLen, offset, platform) = this.checkCycles().also { println("Cycle: $it") }

    val remainingCycles = (CYCLES - offset) % cycleLen
    println("Remaining cycles: $remainingCycles")
    for(i in 0..<remainingCycles){
        platform = platform.cycle()
    }


    return platform.calculateLoad()
}
class Day14lvl2() : Level() {

    var result = 0L;


    override fun onLines(lines: List<String>) {
        val platform = RockPlatform(lines)

        result = platform.calculateCycleLoad()
    }

    override fun onResult(): String = "${this.result}"
}

val puzzle =
    puzzle(2023, 14, "Parabolic Reflector Dish") {
        part1(answer = 108144) { Day14lvl1().solve(it) }
        part2(answer = 108404) { Day14lvl2().solve(it) }
    }

fun main(args: Array<String>) = puzzle.main(args)
