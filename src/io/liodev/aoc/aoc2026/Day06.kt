package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.utils.Coord
import kotlin.collections.buildMap
import kotlin.collections.filter
import kotlin.collections.set

// --- 2026 Day 6: Obscured Airfield ---
class Day06(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day06, cases = listOf(
            DayCase.test(part1 = 6, part2 = 12_22, skipPart2 = false),
            DayCase.real(part1 = 397, part2 = 27_49),
        )
    )

    private val isTest = input.startsWith("7-8")

    val realId = 2026
    val realCoords = mapOf(
        1 to Coord(47, 30), 2 to Coord(29, 59), 3 to Coord(56, 35)
    )
    val testId = 7
    val testCoords = mapOf(
        1 to Coord(11, 20), 2 to Coord(10, 22), 3 to Coord(12, 20)
    )

    private val lightsGrid = buildMap<Int, MutableList<Int>> {
        input.split("\n").map { instruction ->
            val nodes = instruction.split("-").let {
                it[0].toInt() to it[1].split(",").map { connection ->
                    connection.toInt()
                }
            }
            for (connection in nodes.second) {
                getOrPut(nodes.first) { mutableListOf() }.add(connection)
                getOrPut(connection) { mutableListOf() }.add(nodes.first)
            }
        }
    }

    override fun solvePart1(): Long {
        val lights = lightsGrid.keys.toMutableSet()
        var i = 0
        while (lights.size > 1) {
            val border = lights.filter { lightsGrid[it]!!.filter { id -> id in lights }.size <= 3 }
            lights.removeAll { it in border }
            i++
        }
        return lights.first().toLong()
    }

    override fun solvePart2(): Long {
        val corners = lightsGrid.filter { it.value.size == 2 }.keys
        val borders = buildMap {
            for (c1 in corners) {
                for (c2 in corners) {
                    put((c1 to c2), getPath(c1, c2, lightsGrid.filter { it.value.size <= 3 }))
                }
            }
        }
        val corner = corners.take(1)[0]
        val opposite = borders.filter { it.key.first == corner }.maxBy { it.value.size }.key.second
        val adjacent = corners.filter { it !in setOf(corner, opposite) }.toList()

        val borderA = borders[corner to adjacent[0]]!!
        val borderB = borders[corner to adjacent[1]]!!

        val (knownCoords, x) = if (isTest) testCoords to testId else realCoords to realId

        val xCoordA = findScanningLine(x, borderA, knownCoords)
        val xCoordB = findScanningLine(x, borderB, knownCoords)
        val xCoord = xCoordA + xCoordB
        return "${xCoord.r}${xCoord.c}".toLong()
    }

    @OptIn(ExperimentalStdlibApi::class)
    private fun findScanningLine(x: Int, border: List<Int>, knownCoords: Map<Int, Coord>): Coord {
        var lineNum = 0
        val processed = mutableSetOf<Int>()
        val lineFor = mutableMapOf<Int, Int>()
        var nextLine = border
        while (true) {
            if (x in nextLine) {
                lineFor[x] = lineNum
            }
            for (k in knownCoords.keys) {
                if (k in nextLine) {
                    lineFor[k] = lineNum
                }
            }
            processed.addAll(nextLine)
            if (processed.size == lightsGrid.keys.size) break
            nextLine = calculateNextLine(nextLine, processed)
            lineNum++
        }
        knownCoords.keys.map { knownCoords[it]!!.r - lineFor[it]!! }
        val firstKeyCoord = knownCoords[knownCoords.keys.first()]!!
        val firstKeyLine = lineFor[knownCoords.keys.first()]!!
        val xLine = lineFor[x]!!
        val xCoord = when {
            knownCoords.keys.map { knownCoords[it]!!.r - lineFor[it]!! }.allEqual() ->
                Coord(firstKeyCoord.r - firstKeyLine + xLine, 0)

            knownCoords.keys.map { knownCoords[it]!!.r + lineFor[it]!! }.allEqual() ->
                Coord(firstKeyCoord.r + firstKeyLine - xLine, 0)

            knownCoords.keys.map { knownCoords[it]!!.c - lineFor[it]!! }.allEqual() ->
                Coord(0, firstKeyCoord.c - firstKeyLine + xLine)

            knownCoords.keys.map { knownCoords[it]!!.c + lineFor[it]!! }.allEqual() ->
                Coord(0, firstKeyCoord.c + firstKeyLine - xLine)

            else -> error("Invalid lines $lineFor for $knownCoords")
        }
        return xCoord
    }

    private fun calculateNextLine(
        line: List<Int>, processed: MutableSet<Int>
    ): List<Int> = line.map { light -> lightsGrid[light]!!.first { it !in processed } }.toList()

    private fun getPath(
        a: Int,
        b: Int,
        grid: Map<Int, List<Int>>,
        paths: MutableMap<Pair<Int, Int>, List<Int>> = mutableMapOf()
    ) = if (paths[a to b] != null) paths[a to b]!!
    else if (paths[b to a] != null) paths[b to a]!!.reversed()
    else {
        val queue = ArrayDeque<Pair<Int, List<Int>>>()
        queue.add(a to listOf(a))
        val visited = mutableSetOf<Int>()
        while (queue.isNotEmpty()) {
            val (e, path) = queue.removeFirst()
            visited.add(e)
            paths[a to e] = path
            if (grid[e] != null && b in grid[e]!!) {
                paths[a to b] = path + listOf(b)
                break
            } else if (paths[e to b] != null) {
                paths[a to b] = path + (paths[e to b]!!).drop(1)
                break
            } else {
                grid[e]?.filter { it !in visited }?.forEach {
                    queue.add(it to path + listOf(it))
                }
            }
        }
        paths[a to b] ?: listOf()
    }
}

fun main() = Day06.run(printTimings = true)
