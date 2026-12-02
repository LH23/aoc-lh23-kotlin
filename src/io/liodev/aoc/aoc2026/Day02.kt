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
    private val patternLongWalk = "rvbgyo"
    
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
            while (waypoint != pattern[currentElement % 6]) {
                distance++
                currentElement++
            }
        }
        return distance
    }

    override fun solvePart2(): Long {
        var distance = 0L
        val colorCount = instructions.groupingBy { it }.eachCount()
        for (color in pattern) {
            distance += ((colorCount[color]?: 1) - 1) * 6
        }
        val ordered = patternLongWalk.filter { colorCount[it] != null }.toList()
        distance += calculateDistance(ordered)
        return distance
    }
}

fun main() {
    val name = Day02::class.simpleName
    val year = 2026
    val testInput = readInputAsString("src/input/$year/${name}_test.txt")
    val realInput = readInputAsString("src/input/$year/$name.txt")
    runDay(Day02(testInput), Day02(realInput), year)
}
