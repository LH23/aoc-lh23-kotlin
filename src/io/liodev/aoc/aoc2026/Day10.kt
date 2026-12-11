package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.utils.Coord
import io.liodev.aoc.utils.Dir
import io.liodev.aoc.utils.get
import io.liodev.aoc.utils.findAll
import java.util.PriorityQueue
import kotlin.math.abs

// --- 2026 10
class Day10(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day10,
        cases = listOf(
            // p2: 21 * 16 * 34 = 
            DayCase.test(part1 = 48384, part2 = 11424),
            DayCase.real(part1 = 40609382400, part2 = 1),
        )
    )

    //paths (.), crystals (#), robots (@), and shelters (S)
    private val regions = input.split("\n\n").map { region -> region.lines().map { it.toList() } }

    override fun solvePart1(): Long {
        return regions.map { calculateSumMinSteps(it).toLong() }.reduce { acc, a -> acc * a }
    }
    
    override fun solvePart2(): Long {
        return regions.map { calculateBroadcastSteps(it).toLong() }.reduce { acc, a -> acc * a }
    }

    private fun calculateSumMinSteps(region: List<List<Char>>): Int {
        val robots = region.findAll('@').sortedBy { it.c }
        val shelter = region.findAll('S').sortedBy { it.c }
        val pathSizes = robots.zip(shelter).map { (r,s) ->
            calculateMinPathAStar(r, s, region).size - 1
        }
        return pathSizes.sum()
    }

    private fun calculateMinPathAStar(
        start: Coord,
        end: Coord,
        region: List<List<Char>>,
    ): List<Coord> {
        val openSet = PriorityQueue<Pair<List<Coord>, Int>>(compareBy { (path, gValue) ->
            gValue + path.last().heuristic(end)
        }).apply { add(listOf(start) to 0) }
        val gScore = mutableMapOf(start to 0)
        val visited = mutableSetOf<Coord>()

        while (openSet.isNotEmpty()) {
            val (path, _) = openSet.poll()
            val current = path.last()
            visited.add(current)
            if (current == end) return path

            for (next in current.getCardinalBorder()) {
                if (next.validIndex(region) && region[next] != '#') {
                    val tentativeGScore = gScore[current]!! + 1
                    if (tentativeGScore < gScore.getOrDefault(next, Int.MAX_VALUE)) {
                        gScore[next] = tentativeGScore
                        openSet.offer(path + next to tentativeGScore)
                    }
                }
            }
        }
        error("No path found")
    }

    // Manhattan distance works here for optimal path
    private fun Coord.heuristic(end: Coord): Int = abs(this.r - end.r) + abs(this.c - end.c)

    private fun calculateBroadcastSteps(region: List<List<Char>>): Int {
        val robots = region.findAll('@').sortedBy { it.c }
        val shelter = region.findAll('S').sortedBy { it.c }
        val paths = buildMap {
            robots.zip(shelter).forEach { (r,s) ->
                val path = calculateMinPathAStar(r, s, region)
                put(r, path)
            }
        }
        val path = listOf<Dir>()
        return path.size
    }
}

fun main() = Day10.run()
