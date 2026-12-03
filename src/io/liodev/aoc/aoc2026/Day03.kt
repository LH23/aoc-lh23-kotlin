package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.utils.Coord
import io.liodev.aoc.utils.findAll
import io.liodev.aoc.utils.get

// --- 2026 Day 3: Foggy Forest ---
class Day03(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day03,
        cases = listOf(
            DayCase.test(part1 = 1L, part2 = 5),
            DayCase.extra(2, part1 = 0, part2 = 6),
            DayCase.extra(3, part1 = 2, part2 = 2),
            DayCase.extra(4, part1 = 5, part2 = 6),
            DayCase.extra(5, part1 = 91, part2 = 196),
            DayCase.real(part1 = 275, part2 = 906),
        )
    )

    private val map = input.split("\n").map { it.toList() }

    override fun solvePart1(): Long = alignedSquares(map.findAll('#'))

    private fun alignedSquares(trees: List<Coord>): Long = trees.sumOf { topLeft ->
        val topRightCandidates = trees.filter { (r, c) -> topLeft.r == r && topLeft.c < c }
        topRightCandidates.count { topRight ->
            val dist = topRight.c - topLeft.c
            val bottomLeft = topLeft.goDown(dist)
            val bottomRight = topRight.goDown(dist)
            bottomLeft.validIndex(map) && map[bottomLeft] == '#' && map[bottomRight] == '#'
        }
    }.toLong()

    override fun solvePart2(): Long {
        val trees = map.findAll('#')
        return alignedSquares(trees) + rotatedSquares(trees)
    }

    private fun rotatedSquares(trees: List<Coord>): Long = trees.sumOf { topLeft ->
        val topRightCandidates = trees.filter { (r, c) -> topLeft.r < r && topLeft.c < c }
        topRightCandidates.count { topRight ->
            val vDist = topRight.r - topLeft.r
            val hDist = topRight.c - topLeft.c
            val bottomLeft = topLeft.goLeft(vDist).goDown(hDist)
            val bottomRight = topRight.goDown(hDist).goLeft(vDist)
            bottomLeft.validIndex(map) && bottomRight.validIndex(map) && map[bottomLeft] == '#' && map[bottomRight] == '#'
        }
    }.toLong()

}

fun main() = Day03.run(printTimings = true)
