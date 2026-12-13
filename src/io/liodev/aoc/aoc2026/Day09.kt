package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.utils.Coord
import io.liodev.aoc.utils.Dir
import io.liodev.aoc.utils.allCoordinates
import io.liodev.aoc.utils.dirFromTo
import io.liodev.aoc.utils.findAll
import io.liodev.aoc.utils.set
import io.liodev.aoc.utils.get
import io.liodev.aoc.utils.validIndex
import kotlin.collections.forEach

// --- 2026 Day 9: Peaceful Parlor ---
class Day09(
    val input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day09, cases = listOf(
            DayCase.test(part1 = 290521, part2 = 662985),
            DayCase.extra(4, part1 = 46160, part2 = 74223),
            DayCase.extra(2, part1 = 15882898, part2 = 17791005),
            DayCase.extra(3, part1 = 1853455, part2 = 2663193),
            DayCase.real(part1 = 7991196083, part2 = 8684207471),
        )
    )

    val basePrintTime = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13,
    )
    val pieces = listOf('|', '-', 'F', '7', 'L', 'J')

    private val mainboard = input.split("\n").map { it.toList() }

    override fun solvePart1(): Long {
        val filled = fillTraces(mainboard)
        return calculatePrintTime(filled)
    }

    override fun solvePart2(): Long {
        val filled = fillTraces(mainboard)
        //println("Filled")
        //filled.printMatrix()
        val completed = completeCircuit(filled) ?: error("Invalid circuit, no full cycle")
//        println("Completed")
//        completed.printMatrix(replacements = pipeToBorder)
        return calculatePrintTime(completed)
    }

    private fun completeCircuit(board: List<List<Char>>): List<List<Char>>? {
        val maxTraces = (board.size * board[0].size) - board.findAll('#').size
        var current = board
        do {
            var changed = false
            val groups = current.findAll('.').groupedByArea(current).sortedBy { it.size }
            for (group in groups) {
                val solutions = mutableListOf<List<List<Char>>>()
                collectGroupSolutions(current, group.toList(), maxTraces, solutions, limit = 2)
                if (solutions.isEmpty()) return null
                if (solutions.size == 1) {
                    current = fillTraces(solutions.first())
                    changed = true
                    break
                }
            }
        } while (changed)

        val dots = current.findAll('.')
        return completeCircuitDots(current, dots, maxTraces)
    }

    private fun collectGroupSolutions(
        board: List<List<Char>>,
        groupDots: List<Coord>,
        maxPathSize: Int,
        out: MutableList<List<List<Char>>>,
        limit: Int
    ) {
        if (out.size >= limit) return
        val remaining = groupDots.filter { board[it] == '.' }
        if (remaining.isEmpty()) {
            if (!hasInternalCycle(board, groupDots, maxPathSize)) {
                out.add(board)
            }
            return
        }
        val dot = remaining.minBy { board.pieceCandidates(it).size }
        val dotCandidates = board.pieceCandidates(dot)
        if (dotCandidates.isEmpty()) return

        for (newPiece in dotCandidates) {
            if (out.size >= limit) return
            val newBoard = board.mapIndexed { i, row ->
                row.mapIndexed { j, piece ->
                    if (Coord(i, j) == dot) newPiece else piece
                }
            }
            val cardinalBorderDots = dot.getCardinalBorder()
                .filter { newBoard.validIndex(it) && newBoard[it] == '.' }
            if (cardinalBorderDots.any { newBoard.pieceCandidates(it).isEmpty() }) continue

            val filled = fillTraces(newBoard)
            if (hasInternalCycle(filled, groupDots, maxPathSize)) continue

            collectGroupSolutions(filled, groupDots, maxPathSize, out, limit)
        }
    }

    private fun hasInternalCycle(
        board: List<List<Char>>,
        coords: Collection<Coord>,
        maxPathSize: Int
    ): Boolean {
        val visited = mutableSetOf<Coord>()
        for (c in coords) {
            if (board[c] == '.' || board[c] == '#' || c in visited) continue
            val path = followPath(c, board) ?: continue
            visited.addAll(path)
            if (board[path.last()] !in listOf('.', '#') && path.size < maxPathSize) {
                return true
            }
        }
        return false
    }

    private fun completeCircuitDots(
        board: List<List<Char>>,
        dots: List<Coord>,
        maxPathSize: Int,
    ): List<List<Char>>? {
        if (dots.isEmpty()) {
            return if (followPath(Coord(0, 0), board)?.size == maxPathSize) board else null
        } else {
            val dot = dots.minBy { board.pieceCandidates(it).size }
            val dotCandidates = board.pieceCandidates(dot)

            return dotCandidates.firstNotNullOfOrNull { newPiece ->
                val newBoard = board.mapIndexed { i, row ->
                    row.mapIndexed { j, piece ->
                        if (Coord(i, j) == dot) newPiece else piece
                    }
                }
                val cardinalBorderDots = dot.getCardinalBorder()
                    .filter { newBoard.validIndex(it) && newBoard[it] == '.' }
                if (cardinalBorderDots.any { newBoard.pieceCandidates(it).isEmpty() }) null
                else {
                    val filled = fillTraces(newBoard)
                    val changed = dots.filter { filled[it] != '.' }
                    if (hasInternalCycle(filled, changed, maxPathSize)) null
                    else {
                        val tryPath = followPath(dot, filled)
                        if (tryPath != null && filled[tryPath.last()] == '#') null
                        else if (tryPath != null && filled[tryPath.last()] !in listOf('.', '#') && tryPath.size == maxPathSize) filled
                        else completeCircuitDots(filled, dots.filter { filled[it] == '.' }, maxPathSize)
                    }
                }
            }
        }
    }

    private fun List<Coord>.groupedByArea(board: List<List<Char>>) : List<Set<Coord>> {
        val remaining = this.toMutableList()
        val groups = mutableListOf<Set<Coord>>()
        while (remaining.isNotEmpty()) {
            val coord = remaining.first()
            val area = board.getWaterArea(coord) { it == '.'}
            groups.add(area)
            remaining.removeAll(area)
        }
        return groups
    }

    private fun List<List<Char>>.getWaterArea(
        at: Coord,
        water: Char = 'W',
        isWaterCondition: (Char) -> Boolean
    ): Set<Coord> {
        val result = mutableSetOf(at)
        val mutable = this.map { it.toMutableList() }
        val queue = ArrayDeque<Coord>().apply { add(at) }
        while (queue.isNotEmpty()) {
            val next = queue.removeFirst()
            if (isWaterCondition(mutable[next]) && mutable[next] != water) {
                mutable[next] = water
                result.add(next)
                queue.addAll(next.getCardinalBorder().filter { mutable.validIndex(it) })
            }
        }
        return result
    }

    private fun List<List<Char>>.pieceCandidates(coord: Coord): List<Char> {
        return pieces.filter { fit(it, coord, this) }
    }

    private fun followPath(start: Coord, board: List<List<Char>>): List<Coord>? {
        val path = mutableListOf(start)
        val pathCoords = path.toMutableSet()

        var nextTrace = board[start]
        var nextTraceCoord = start
        var nextDir = firstDir(nextTrace)

        while (true) {
            val moveDir = getNextDir(nextTrace, nextDir)
            nextTraceCoord = nextTraceCoord.move(moveDir)
            nextTrace = board[nextTraceCoord]
            nextDir = dirFromTo(nextTraceCoord, nextTraceCoord.moveInverse(moveDir))

            if (nextTraceCoord in pathCoords) {
                break
            }
            
            path.add(nextTraceCoord)
            pathCoords.add(nextTraceCoord)
            if (nextTrace == '.' || nextTrace == '#') {
                path.add(nextTraceCoord) // last item will be the broken path item
                return path
            }
        }
        return path
    }

    private fun firstDir(trace: Char): Dir {
        return when (trace) {
            '|' -> Dir.South
            '-' -> Dir.West
            'F' -> Dir.South
            '7' -> Dir.West
            'L' -> Dir.North
            'J' -> Dir.West
            else -> error("Invalid trace $trace")
        }
    }

    val pipeToBorder = mapOf(
        '|' to '│',
        '-' to '─',
        'F' to '┌',
        '7' to '┐',
        'L' to '└',
        'J' to '┘',
        '#' to '█',
        '.' to '?'
    )

    private fun getNextDir(trace: Char, dir: Dir): Dir {
        return when (trace) {
            '|' -> (setOf(Dir.South, Dir.North) - dir).single()
            '-' -> (setOf(Dir.West, Dir.East) - dir).single()
            'F' -> (setOf(Dir.South, Dir.East) - dir).single()
            'L' -> (setOf(Dir.North, Dir.East) - dir).single()
            'J' -> (setOf(Dir.North, Dir.West) - dir).single()
            '7' -> (setOf(Dir.South, Dir.West) - dir).single()
            else -> error("Invalid trace $trace $dir")
        }
    }

    private fun fillTraces(board: List<List<Char>>): List<List<Char>> {
        val filled = board.map { it.toMutableList() }
        var changed: Int
        do {
            changed = 0
            filled.allCoordinates.forEach { coord ->
                if (filled[coord] == '.') {
                    val piece = getPieceThatFit(coord, filled)
                    if (piece != null) {
                        filled[coord] = piece
                        changed++
                    }
                }
            }
        } while (changed > 0)
        return filled
    }

    private fun getPieceThatFit(coord: Coord, board: List<List<Char>>): Char? {
        val piecesThatFit = pieces.filter { fit(it, coord, board) }
        return if (piecesThatFit.size == 1) piecesThatFit.single()
        else null
    }

    private fun fit(piece: Char, coord: Coord, board: List<List<Char>>): Boolean {
        val up = coord.goUp()
        val down = coord.goDown()
        val left = coord.goLeft()
        val right = coord.goRight()
        return when (piece) {
            '|' -> {
                validUp(up, board) && validDown(down, board) && !invalidLeft(
                    left, board
                ) && !invalidRight(right, board)
            }

            '-' -> {
                validLeft(left, board) && validRight(right, board) && !invalidUp(
                    up, board
                ) && !invalidDown(down, board)
            }

            'F' -> {
                validDown(down, board) && validRight(right, board) && !invalidUp(
                    up, board
                ) && !invalidLeft(left, board)
            }

            '7' -> {
                validDown(down, board) && validLeft(left, board) && !invalidUp(
                    up, board
                ) && !invalidRight(right, board)
            }

            'L' -> {
                validUp(up, board) && validRight(right, board) && !invalidLeft(
                    left, board
                ) && !invalidDown(down, board)
            }

            'J' -> {
                validUp(up, board) && validLeft(left, board) && !invalidRight(
                    right, board
                ) && !invalidDown(down, board)
            }

            else -> error("Unknown piece: $piece")
        }
    }

    private fun validUp(up: Coord, board: List<List<Char>>) =
        up.validIndex(board) && board[up] in validUp

    private fun validDown(down: Coord, board: List<List<Char>>) =
        down.validIndex(board) && board[down] in validDown

    private fun validLeft(left: Coord, board: List<List<Char>>) =
        left.validIndex(board) && board[left] in validLeft

    private fun validRight(right: Coord, board: List<List<Char>>) =
        right.validIndex(board) && board[right] in validRight

    val validUp = setOf('.', 'F', '|', '7')
    val validDown = setOf('.', 'L', '|', 'J')
    val validLeft = setOf('.', 'F', '-', 'L')
    val validRight = setOf('.', '7', '-', 'J')

    fun invalidUp(up: Coord, board: List<List<Char>>) =
        up.validIndex(board) && board[up] in invalidUp

    fun invalidDown(down: Coord, board: List<List<Char>>) =
        down.validIndex(board) && board[down] in invalidDown

    fun invalidLeft(left: Coord, board: List<List<Char>>) =
        left.validIndex(board) && board[left] in invalidLeft

    fun invalidRight(right: Coord, board: List<List<Char>>) =
        right.validIndex(board) && board[right] in invalidRight

    val invalidUp = setOf('F', '7', '|')
    val invalidDown = setOf('J', 'L', '|')
    val invalidLeft = setOf('F', 'L', '-')
    val invalidRight = setOf('J', '7', '-')

    private fun calculatePrintTime(board: List<List<Char>>): Long {
        return board.allCoordinates.sumOf { coord ->
            if (board[coord] in pieces) {
                val time = basePrintTime[board[coord]]!! * (1 + coord.r + coord.c * 1000L)
                time
            } else 0L
        }
    }
}

fun main() = Day09.run(printTimings = true, benchmark = false)
