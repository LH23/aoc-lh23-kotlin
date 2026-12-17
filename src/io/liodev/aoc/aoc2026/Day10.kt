package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.utils.Coord
import io.liodev.aoc.utils.Dir
import io.liodev.aoc.utils.get
import io.liodev.aoc.utils.findAll
import io.liodev.aoc.utils.printMatrix
import io.liodev.aoc.utils.set
import io.liodev.aoc.utils.validIndex
import java.util.PriorityQueue
import kotlin.math.abs

// --- 2026 Day 10: Icy Expanse ---
class Day10(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day10,
        cases = listOf(
            // p2: 21 * 16 * 34
            DayCase.test(part1 = 48384, part2 = 11424),
            DayCase.real(part1 = 40609382400, part2 = 705219840),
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
        val shelters = region.findAll('S').sortedBy { it.c }
        val pathSizes = robots.zip(shelters).map { (r, s) ->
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

    private fun Coord.heuristic(end: Coord): Int = abs(this.r - end.r) + abs(this.c - end.c)

    private fun calculateBroadcastSteps(region: List<List<Char>>): Int {
        val shelters = region.findAll('S')
        val distanceToShelter = buildMap {
            shelters.forEach { shelter ->
                val reached = region.calculateMinDistances(shelter)
                putAll(reached)
            }
        }
        // debug print
//        val distancesArray = region.map { it.toMutableList() }
//        for (coord in distanceToShelter.keys) {
//            distancesArray[coord] = distanceToShelter[coord]!!.digitToChar(30)
//        }
//        distancesArray.printMatrix()

        val robots = region.findAll('@').sortedBy { it.c }
        val broadcast = minBroadcastLengthAStar(region, robots, distanceToShelter)
//        println("Min broadcast $broadcast length ${broadcast.length}")
        return broadcast.length
    }

    private fun minBroadcastLengthAStar(
        region: List<List<Char>>,
        robots: List<Coord>,
        distanceToShelter: Map<Coord, Int>
    ): String {
        val openSet = PriorityQueue<Pair<List<Coord>, String>>(compareBy { (robotPositions, steps) ->
            steps.length + robotPositions.maxOf { distanceToShelter[it]!! }
        }).apply { add(robots to "") }
        val bestPaths = mutableMapOf(robots to "")
        val visited = mutableSetOf<List<Coord>>()

        while (openSet.isNotEmpty()) {
            val (robotPositions, steps) = openSet.poll()
            if (!visited.add(robotPositions)) continue
            if (robotPositions.sumOf { distanceToShelter[it]!! } == 0) return steps

            for (dir in Dir.entries) {
                val nextRobotPositions = robotPositions.map { region.tryToMove(it, dir) }
                if (nextRobotPositions !in visited) {
                    val newPath = steps + dir.toStep()
                    if (newPath.length < (bestPaths[nextRobotPositions]?.length ?: (Int.MAX_VALUE / 2))) {
                        bestPaths[nextRobotPositions] = newPath
                        openSet.offer(nextRobotPositions to newPath)
                    }
                }
            }
        }
        error("No path found")
    }
}

private fun List<List<Char>>.tryToMove(
    coord: Coord, dir: Dir
): Coord = if (this[coord.move(dir)] == '#') coord else coord.move(dir)

private fun Dir.toStep() = when (this) {
    Dir.North -> 'U'
    Dir.West -> 'L'
    Dir.South -> 'D'
    Dir.East -> 'R'
}

private fun List<List<Char>>.calculateMinDistances(shelter: Coord): List<Pair<Coord, Int>> {
    val visited = mutableSetOf<Coord>()
    val queue = ArrayDeque<Pair<Coord,Int>>().also { it.add(shelter to 0) }
    val minDistances = mutableListOf<Pair<Coord,Int>>()
    while (queue.isNotEmpty()) {
        val (coord, distance) = queue.removeFirst()
        minDistances.add(coord to distance)
        visited.add(coord)
        coord.getCardinalBorder().filter { this.validIndex(it) && this[it] in ".@" && it !in visited }.forEach {
            queue.add(it to distance + 1)
        }
    }
    return minDistances
}

fun main() = Day10.run(printTimings = true)
