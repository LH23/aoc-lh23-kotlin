package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.println
import io.liodev.aoc.utils.Coord
import io.liodev.aoc.utils.Dir
import io.liodev.aoc.utils.dirFromTo
import io.liodev.aoc.utils.get
import io.liodev.aoc.utils.validIndex
import java.util.PriorityQueue
import java.util.logging.Level
import kotlin.math.abs

// --- 2026 12
class Day12(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day12, cases = listOf(
            DayCase.test(part1 = 19472200, part2 = 12_12_2026),
            DayCase.real(part1 = 951767742853854, part2 = 12_12_2026),
        )
    )

    private val infinity: Long = Long.MAX_VALUE / 4
    private val schematics = input
        .split("\n\n\n")
        .map { it.toRoom() }
        .associateBy { it.name }

    private fun String.toRoom(): Room {
        val sections = this.split("\n\n")
        val name = sections[0][6]
        val rec = sections[1].lines().map { it.toList() }
        val mun = sections[2].lines().map { it.toList() }
        return Room(name, rec, mun)
    }

    data class Room(
        val name: Char,
        val recursiveMode: List<List<Char>>,
        val mundaneMode: List<List<Char>>,
    )

    override fun solvePart1(): Long {
        return recursiveLabyrinth(9, 'T', Dir.West, Dir.East)
    }

    data class Key(
        val level: Int,
        val roomName: Char,
        val startDir: Dir,
        val endDir: Dir,
    )
    val minStepsMap = mutableMapOf<Key, Long>()

    private fun List<List<Char>>.getCoord(dir: Dir): Coord = when (dir) {
        Dir.West -> Coord(this.size / 2, 0)
        Dir.East -> Coord(this.size / 2, this[0].lastIndex)
        Dir.North -> Coord(0, this[0].size / 2)
        Dir.South -> Coord(this.lastIndex, this[0].size / 2)
    }

    private fun recursiveLabyrinth(level: Int, roomName: Char, start: Dir, end: Dir): Long {
        val minSteps = minStepsMap[Key(level, roomName, start, end)]
        return minSteps ?: if (level == 0) {
            val labyrinth = schematics[roomName]!!.mundaneMode
            val startCoord = labyrinth.getCoord(start)
            val endCoord = labyrinth.getCoord(end)
            val steps = calculateMinStepsAStarMundane(startCoord, endCoord, labyrinth)
            minStepsMap[Key(level, roomName, start, end)] = steps
            steps
        } else {
            val labyrinth = schematics[roomName]!!.recursiveMode
            val startCoord = labyrinth.getCoord(start)
            val endCoord = labyrinth.getCoord(end)
            val steps = calculateMinStepsDijkstraRecursive(
                startCoord, endCoord, start, end, labyrinth, level
            )
            minStepsMap[Key(level, roomName, start, end)] = steps
            steps
        }
    }

    typealias CoordFromDir = Pair<Coord, Dir>

    private fun calculateMinStepsDijkstraRecursive(
        start: Coord,
        end: Coord,
        startDir: Dir,
        endDir: Dir,
        region: List<List<Char>>,
        depth: Int,
    ): Long {
        val startState = CoordFromDir(start, startDir)
        val endState = CoordFromDir(end, endDir)
        val openSet = PriorityQueue<Pair<CoordFromDir, Long>>(compareBy { (_, gValue) -> gValue }).apply { add(startState to 0L) }
        val visited = mutableSetOf<CoordFromDir>()
        val bestState = mutableMapOf(startState to 0L)

        while (openSet.isNotEmpty()) {
            val (current, gValue) = openSet.poll()
            if (!visited.add(current)) continue
            if (current == endState) return gValue

            for (exitDir in Dir.entries) {
                val minSteps =
                    recursiveLabyrinth(depth - 1, region[current.first], current.second, exitDir)
                if (minSteps >= infinity) continue
                val sameCellState = CoordFromDir(current.first, exitDir)
                val sameCellGScore = gValue + minSteps
                if (sameCellState !in visited && sameCellGScore < bestState.getOrDefault(
                        sameCellState, infinity
                    )
                ) {
                    bestState[sameCellState] = sameCellGScore
                    openSet.offer(sameCellState to sameCellGScore)
                }

                val next = current.first.move(exitDir)
                if (next.validIndex(region)) {
                    val nextState = CoordFromDir(next, exitDir.opposite())
                    val tentativeGScore = gValue + minSteps + 1
                    if (nextState !in visited && tentativeGScore < bestState.getOrDefault(
                            nextState, infinity
                        )
                    ) {
                        bestState[nextState] = tentativeGScore
                        openSet.offer(nextState to tentativeGScore)
                    }
                }
            }
        }
        return infinity
    }
    
    private fun calculateMinStepsAStarMundane(
        start: Coord,
        end: Coord,
        region: List<List<Char>>,
    ): Long {
        if (region[start] == '#' || region[end] == '#') return infinity
        val openSet = PriorityQueue<Pair<List<Coord>, Int>>(compareBy { (path, gValue) ->
            gValue + path.last().manhattanDistance(end)
        }).apply { add(listOf(start) to 0) }
        val gScore = mutableMapOf(start to 0)
        val visited = mutableSetOf<Coord>()

        while (openSet.isNotEmpty()) {
            val (path, gValue) = openSet.poll()
            val current = path.last()
            visited.add(current)
            if (current == end) return gValue.toLong()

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
        return infinity
    }

    override fun solvePart2(): Long {
        // Merry Christmas :D
        return 12_12_2026
    }
}

fun main() = Day12.run(printTimings = true)
