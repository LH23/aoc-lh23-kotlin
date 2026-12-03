package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.readInputAsString
import io.liodev.aoc.runDay
import io.liodev.aoc.utils.Coord
import io.liodev.aoc.utils.findAll
import io.liodev.aoc.utils.times
import io.liodev.aoc.utils.get

// --- 2026 Day 3: Foggy Forest ---
class Day03(
    input: String,
) : Day<Long> {
    override val expectedValues = listOf(1L, 275, 5, 906)

    private val map = input.split("\n").map { it.toList() }

    override fun solvePart1(): Long = alignedSquares(map.findAll('#'))
    
    private fun alignedSquares(trees: List<Coord>): Long {
        return trees.sumOf { topLeft ->
            val topRightCandidates = trees.filter { (r, c) -> topLeft.r == r && topLeft.c < c }
            topRightCandidates.count { topRight ->
                val hDist = topRight.c - topLeft.c
                val bottomLeft = topLeft.goDown(hDist)
                val bottomRight = topRight.goDown(hDist)
                bottomLeft.validIndex(map) && bottomRight.validIndex(map) &&
                        map[bottomLeft] == '#' && map[bottomRight] == '#'
            }
        }.toLong()
    }

    override fun solvePart2(): Long {
        val trees = map.findAll('#')
        return alignedSquares(trees) + rotatedSquares(trees)
    }

    private fun rotatedSquares(trees: List<Coord>): Long {
        return trees.sumOf { topLeft ->
            val topRightCandidates = trees.filter { (r, c) -> topLeft.r < r && topLeft.c < c }
            topRightCandidates.count { topRight ->
                val vDist = topRight.r - topLeft.r
                val hDist = topRight.c - topLeft.c
                val bottomLeft = topLeft.goLeft(vDist).goDown(hDist)
                val bottomRight = topRight.goDown(hDist).goLeft(vDist)
                bottomLeft.validIndex(map) && bottomRight.validIndex(map) &&
                        map[bottomLeft] == '#' && map[bottomRight] == '#'
            }
        }.toLong()
    }
}

fun main() {
    val name = Day03::class.simpleName
    val year = 2026
    val testInput = readInputAsString("src/input/$year/${name}_test.txt")
    val realInput = readInputAsString("src/input/$year/$name.txt")
    runDay(Day03(testInput), Day03(realInput), year, printTimings = true)
}
