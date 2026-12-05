package dev.freunberger.aoc2023.day05

import dev.freunberger.aoc.utils.puzzle
import dev.freunberger.aoc2023.Level
import java.util.SortedMap

// ---- Part 1
data class Mapping(val sourceStart: Long, val destinationStart: Long, val range: Long){
    fun covers(num: Long): Boolean = num >= sourceStart && num < sourceStart + range

    fun map(num: Long): Long = if(covers(num)) num - sourceStart + destinationStart else num;

}

class Day05lvl1() : Level(){

    private var min = Long.MAX_VALUE;
    lateinit var seeds: List<Long>;

    fun sectionToMap(section: String): SortedMap<Long, Mapping> {
        val mapLines = section.split("\n").toMutableList().apply { removeFirst() }
        return mapLines.map { line ->
            val (destStart, sourceStart, range) = line.split(" ").map { it.toLong() }
            return@map Mapping(sourceStart, destStart, range);
        }.associateBy { it.sourceStart }.toSortedMap()
    }

    override fun onText(text: String) {
        val sections = text.split("\n\n").map { it.trim() }.filterNot { it.isEmpty() }

        seeds = sections.first().split(": ").last().split(" ").map { it.toLong() }

        val seedToSoil = sectionToMap(sections[1])
        val soilToFertilizer = sectionToMap(sections[2])
        val fertilizerToWater = sectionToMap(sections[3])
        val waterToLight = sectionToMap(sections[4])
        val lightToTemperature = sectionToMap(sections[5])
        val temperatureToHumidity = sectionToMap(sections[6])
        val humidityToLocation = sectionToMap(sections[7])

        val maps = listOf(seedToSoil, soilToFertilizer, fertilizerToWater, waterToLight, lightToTemperature, temperatureToHumidity, humidityToLocation)

        min = seeds.map {seed ->
            var currentNumber = seed;
            print("Seed $seed ")
            maps@for (map in maps) {

                for(mapping in map.values){
                    if(mapping.covers(currentNumber)){
                        currentNumber = mapping.map(currentNumber)
                        print("-> $currentNumber")
                        continue@maps
                    }
                }
                print("-> $currentNumber")

            }
            print("\n")
            return@map currentNumber;
        }.min()

    }

    override fun onResult(): String = "${this.min}"
}

// ---- Part 2, brute force over every seed (not wired into the puzzle, see Day05lvl2_2)
class Day05lvl2() : Level(){

    private var min = Long.MAX_VALUE;

    fun sectionToMap(section: String): SortedMap<Long, Mapping> {
        val mapLines = section.split("\n").toMutableList().apply { removeFirst() }
        return mapLines.map { line ->
            val (destStart, sourceStart, range) = line.split(" ").map { it.toLong() }
            return@map Mapping(sourceStart, destStart, range);
        }.associateBy { it.sourceStart }.toSortedMap()
    }

    override fun onText(text: String) {
        val sections = text.split("\n\n").map { it.trim() }.filterNot { it.isEmpty() }

        val seeds = sections.first().split(": ").last().split(" ").map { it.toLong() }

        val seedRanges = mutableListOf<Pair<Long, Long>>();
        for(i in seeds.indices step 2){
            seedRanges.add(Pair(seeds[i], seeds[i+1]))
        }

        val maps = sections.toMutableList().apply { removeFirst() }.map { sectionToMap(it) }

        for ((baseSeed, range) in seedRanges) {
            println("Working on Seed $baseSeed Range: $range")
            for (seed in baseSeed..<(baseSeed+range)) {
                var currentNumber = seed;
                //                print("Seed $seed ")
                maps@for (map in maps) {

                    for(mapping in map.values){
                        if(mapping.sourceStart > currentNumber) continue@maps
                        if(mapping.covers(currentNumber)){
                            currentNumber = mapping.map(currentNumber)
                            //                            print("-> $currentNumber")
                            continue@maps
                        }
                    }
                    //                    print("-> $currentNumber")

                }
                //                print("\n")
                if(currentNumber < min ) min = currentNumber;
            }
        }

    }

    override fun onResult(): String = "${this.min}"
}

// ---- Part 2, mapping whole ranges (the one the puzzle runs)
fun Mapping.overlap(rangePair: Pair<Long, Long>):Pair<Long, Long>?{
    val (start, range ) = rangePair;
    val end = start + range;

    val overlapStart = if(start > this.sourceStart) start else this.sourceStart;
    val overlapEnd = if(end < this.sourceStart + this.range) end else this.sourceStart + this.range;

    if(overlapStart > overlapEnd) return null;
    return Pair(overlapStart, overlapEnd - overlapStart);
}
class Day05lvl2_2() : Level(){

    private var min = Long.MAX_VALUE;

    fun sectionToMappings(section: String): List<Mapping> {
        val mapLines = section.split("\n").toMutableList().apply { removeFirst() }
        return mapLines.map { line ->
            val (destStart, sourceStart, range) = line.split(" ").map { it.toLong() }
            return@map Mapping(sourceStart, destStart, range);
        }.sortedBy { it.sourceStart }
    }

    fun performRangeMapping(ranges: MutableList<Pair<Long, Long>>, mappings: List<Mapping>): MutableList<Pair<Long, Long>> {
        val nextRanges = mutableListOf<Pair<Long, Long>>()

        while(ranges.isNotEmpty()){
            val range = ranges.removeAt(0); // get the first range and process it

            val rangeEnd = range.first + range.second;
            var mappingIdx = 0;
            // skip all mappings that are before the range
            while(mappingIdx < mappings.size && (mappings[mappingIdx].sourceStart + mappings[mappingIdx].range) < range.first){
                mappingIdx += 1;
            }

            var current = range.first;
            while(mappingIdx < mappings.size && mappings[mappingIdx].sourceStart < rangeEnd){
                val mapping = mappings[mappingIdx];

                // direct mapping from current to start of mapping
                val notMappedLen = mapping.sourceStart - current;
                if(notMappedLen > 0){
                    nextRanges.add(Pair(current, notMappedLen))
                }
                current+= notMappedLen;

                // get the overlap of the mapping and the range and map it
                val overlap = mapping.overlap(range);
                if(overlap != null){
                    nextRanges.add(Pair(mapping.map(overlap.first), overlap.second))
                    current = overlap.first + overlap.second;
                }
                mappingIdx += 1;
            }
            // map the rest of the range directly
            val notMappedLen = rangeEnd - current;
            if(notMappedLen > 0)
                nextRanges.add(Pair(current, notMappedLen))

        }
        return nextRanges;
    }

    override fun onText(text: String) {
        val sections = text.split("\n\n").map { it.trim() }.filterNot { it.isEmpty() }

        val seeds = sections.first().split(": ").last().split(" ").map { it.toLong() }

        var ranges = mutableListOf<Pair<Long, Long>>();
        for(i in seeds.indices step 2){
            ranges.add(Pair(seeds[i], seeds[i+1]))
        }

        val steps = sections.toMutableList().apply { removeFirst() }.map { sectionToMappings(it) }

        for(stepIdx in steps.indices){
            println("Step $stepIdx working on ${ranges.size} ranges")
            val mappings = steps[stepIdx];
            ranges = performRangeMapping(ranges, mappings)
        }
        min = ranges.minOf { it.first }
    }

    override fun onResult(): String = "${this.min}"
}

val puzzle =
    puzzle(2023, 5, "If You Give A Seed A Fertilizer") {
        part1(answer = 313045984) { Day05lvl1().solve(it) }
        part2(answer = 20283860) { Day05lvl2_2().solve(it) }
    }

fun main(args: Array<String>) = puzzle.main(args)
