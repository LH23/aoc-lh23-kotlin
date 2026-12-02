package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.println
import io.liodev.aoc.readInputAsString
import io.liodev.aoc.runDay

// --- 2026 Day 2: Fulminating Farmland ---
class Day02(
    input: String,
) : Day<Long> {
    override val expectedValues = listOf(16L, 3411, 32, 5623)

    private val instructions = input.toList()

    private val pattern = "roygbv"
    private val distances = buildMap {
        for (start in pattern) {
            for (end in pattern) {
                val distance = (pattern.indexOf(end) - pattern.indexOf(start)) % pattern.length
                this[start to end] = if (distance > 0) distance else distance + pattern.length
            }
        }
    }

    override fun solvePart1(): Long {
        return calculateDistance(instructions)
    }

    private fun calculateDistanceFunc(instr: List<Char>): Long =
        (listOf('r') + instr).zipWithNext().sumOf { ab ->
            distances[ab]!!
        }.toLong()

    private fun calculateDistance(instructions: List<Char>): Long {
        var distance = 0
        for (waypoint in instructions) {
            distance++
            while (waypoint != pattern[distance % pattern.length]) {
                distance++
            }
        }
        return distance.toLong()
    }

    override fun solvePart2(): Long {
        val colorCount = instructions.groupingBy { it }.eachCount()
        val longerWalkPattern = pattern[0] + pattern.substring(1).reversed()
        val ordered = longerWalkPattern.filter { colorCount[it] != null }.toList()
        return calculateRepeated(colorCount) + calculateDistance(ordered)
    }

    private fun calculateRepeated(colorCount: Map<Char, Int>) = pattern.sumOf { color ->
        ((colorCount[color] ?: 1) - 1) * pattern.length
    }
}

fun main() {
    val name = Day02::class.simpleName
    val year = 2026
    val testInput = readInputAsString("src/input/$year/${name}_test.txt")
    val realInput = readInputAsString("src/input/$year/$name.txt")
    runDay(Day02(testInput), Day02(realInput), year, printTimings = true)
}
