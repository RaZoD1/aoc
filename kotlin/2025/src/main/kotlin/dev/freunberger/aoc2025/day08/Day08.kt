package dev.freunberger.aoc2025.day08

import dev.freunberger.aoc.utils.Input
import dev.freunberger.aoc.utils.Vec3
import dev.freunberger.aoc.utils.puzzle

fun solveLevel1(
    junctions: List<Vec3>,
    pairsToConnect: Int,
): Long {
    val circuits = mutableSetOf<Set<Vec3>>()
    circuits.addAll(junctions.map { setOf(it) })
    val junctionPairs = mutableSetOf<Pair<Vec3, Vec3>>()
    for ((index, junction) in junctions.withIndex()) {
        junctionPairs.addAll(junctions.drop(index + 1).map { junction to it })
    }
    val sortedPairs = junctionPairs.sortedBy { it.first.euclidean(it.second) }

    var pairIndex = 0
    while (pairIndex < pairsToConnect) {
        if (sortedPairs.size <= pairIndex) {
            throw IndexOutOfBoundsException()
        }
        val pair = sortedPairs[pairIndex]
        pairIndex++
        val circuit1 = circuits.first { it.contains(pair.first) }
        val circuit2 = circuits.first { it.contains(pair.second) }
        if (circuit1 == circuit2) {
            // already in the same circuit
//            println("Skipped $pair in $circuit1")
            continue
        }
        circuits.remove(circuit1)
        circuits.remove(circuit2)
        circuits.add(circuit1 union circuit2)
//        println("Merged ${circuit1.size} and ${circuit2.size} Pair$pair")
    }

    return circuits
        .sortedByDescending { it.size }
        .take(3)
        .fold(1L) { acc, circ -> acc * circ.size }
}

fun solveLevel2(junctions: List<Vec3>): Long {
    val circuits = mutableSetOf<Set<Vec3>>()
    circuits.addAll(junctions.map { setOf(it) })
    val junctionPairs = mutableSetOf<Pair<Vec3, Vec3>>()
    for ((index, junction) in junctions.withIndex()) {
        junctionPairs.addAll(junctions.drop(index + 1).map { junction to it })
    }
    val sortedPairs = junctionPairs.sortedBy { it.first.euclidean(it.second) }

    for (pair in sortedPairs) {
        val circuit1 = circuits.first { it.contains(pair.first) }
        val circuit2 = circuits.first { it.contains(pair.second) }
        if (circuit1 == circuit2) {
            // already in the same circuit
//            println("Skipped $pair in $circuit1")
            continue
        }
        circuits.remove(circuit1)
        circuits.remove(circuit2)
        circuits.add(circuit1 union circuit2)
//        println("Merged ${circuit1.size} and ${circuit2.size} Pair$pair")
        if (circuits.size == 1) return pair.first.x * pair.second.x
    }
    error("Junction Boxes couldn't be connected to 1 circuit. This should not be possible")
}

fun parseJunctions(input: Input): List<Vec3> =
    input.lines.map { line ->
        val (x, y, z) = line.split(",").map(String::toLong)
        Vec3(x, y, z)
    }

val puzzle =
    puzzle(2025, 8, "Playground") {
        part1(answer = 97384) { solveLevel1(parseJunctions(it), pairsToConnect = if (it.isSample) 10 else 1000) }
        part2(answer = 9003685096) { solveLevel2(parseJunctions(it)) }
        sample(part1 = 40, part2 = 25272)
    }

fun main(args: Array<String>) = puzzle.main(args)
