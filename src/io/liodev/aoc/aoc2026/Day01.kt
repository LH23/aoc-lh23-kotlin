package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.readInputAsString
import io.liodev.aoc.runDay

// --- 2026 Day 1: Dusty Shed ---
class Day01(
    input: String,
) : Day<Long> {
    override val expectedValues = listOf(186276L, 689672100, 193050, 157068288)

    private val containerIds = input.split("\n").map { it.toInt() }
    private val idsSortedByCount = containerIds.toSet().sortedByDescending { value -> containerIds.count { it == value } }

    override fun solvePart1(): Long {
        return idsSortedByCount.take(3).fold(1, Long::times)
    }

    override fun solvePart2(): Long {
        return idsSortedByCount.takeLast(3).fold(1, Long::times)
    }
}

fun main() {
    val name = Day01::class.simpleName
    val year = 2026
    val testInput = readInputAsString("src/input/$year/${name}_test.txt")
    val realInput = readInputAsString("src/input/$year/$name.txt")
    runDay(Day01(testInput), Day01(realInput), year, printTimings = true)
}
