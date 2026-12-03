package io.liodev.aoc

// TEMPLATE 2026
class Day99Cases(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day99Cases,
        cases = listOf(
            DayCase.test(part1 = -1L, part2 = -1),
            DayCase.real(part1 = -1L, part2 = -1),
        )
    )

    private val parsedInput = input.split("\n")

    override fun solvePart1(): Long {
        return 0
    }

    override fun solvePart2(): Long {
        return 0
    }
}

fun main() = Day99Cases.run()
