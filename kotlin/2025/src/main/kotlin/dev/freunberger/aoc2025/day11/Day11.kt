package dev.freunberger.aoc2025.day11

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.puzzle

// Memo of path counts; created per part run so nothing carries over between runs.
typealias PathCache = MutableMap<Pair<String, String>, Long>

fun countPathsFromTo(
    from: String,
    to: String,
    conns: Map<String, Set<String>>,
    cache: PathCache = mutableMapOf(),
): Long {
    val key = Pair(from, to)
    if (cache.containsKey(key)) {
        return cache[key]!!
    }
    if (from == to) return 1
    if (!conns.containsKey(from)) return 0
    return conns[from]!!.sumOf { countPathsFromTo(it, to, conns, cache) }.also { cache[key] = it }
}

fun solveLevel1(conns: Map<String, Set<String>>): Long {
    return countPathsFromTo("you", "out", conns)
}

fun solveLevel2(conns: Map<String, Set<String>>): Long {
    val cache: PathCache = mutableMapOf()
    return countPathsFromTo("svr", "dac", conns, cache) *
        countPathsFromTo("dac", "fft", conns, cache) *
        countPathsFromTo("fft", "out", conns, cache) +
        countPathsFromTo("svr", "fft", conns, cache) *
        countPathsFromTo("fft", "dac", conns, cache) *
        countPathsFromTo("dac", "out", conns, cache)
}

fun parseConnections(input: Input): Map<String, Set<String>> =
    input.lines.associate { line ->
        val (start, outs) = line.split(": ")
        start to outs.split(" ").toSet()
    }

val puzzle =
    puzzle(2025, 11, "Reactor") {
        part1(answer = 668) { solveLevel1(parseConnections(it)) }
        part2(answer = 294310962265680) { solveLevel2(parseConnections(it)) }
    }

fun main(args: Array<String>) = puzzle.main(args)
