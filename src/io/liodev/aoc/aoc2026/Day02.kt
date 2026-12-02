package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.readInputAsString
import io.liodev.aoc.runDay

// --- 2026 Day 2: Fulminating Farmland ---
class Day02(
    input: String,
) : Day<Long> {
    override val expectedValues = listOf(16L, 3411, 32, 5623)

    private val pattern = "roygbv"

    private val instructions = input.toList()

    override fun solvePart1(): Long {
        return calculateDistance(instructions)
    }

    private fun calculateDistance(instructions: List<Char>): Long {
        var distance = 0L
        var currentElement = 0
        for (waypoint in instructions) {
            currentElement++
            distance++
            while (waypoint != pattern[currentElement % pattern.length]) {
                distance++
                currentElement++
            }
        }
        return distance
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
