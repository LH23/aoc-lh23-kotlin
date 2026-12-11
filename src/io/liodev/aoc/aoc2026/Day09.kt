package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.println
import io.liodev.aoc.utils.Coord
import io.liodev.aoc.utils.Dir
import io.liodev.aoc.utils.allCoordinates
import io.liodev.aoc.utils.dirFromTo
import io.liodev.aoc.utils.findAll
import io.liodev.aoc.utils.printMatrix
import io.liodev.aoc.utils.set
import io.liodev.aoc.utils.get
import kotlin.collections.forEach

// --- 2026 Day 9: Peaceful Parlor ---
class Day09(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day09,
        cases = listOf(
            DayCase.test(part1 = 290521, part2 = 662985),
            DayCase.extra(4, part1 = 46160, part2 = 74223),
            DayCase.extra(2, part1 = 16151161, part2 = 50104, skipPart1 = true),
            DayCase.extra(3, part1 = 1853455, part2 = 2663193),
            DayCase.real(part1 = 7991196083, part2 = 1),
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
        //filled.printMatrix()
        val completed = completeCircuit(filled) ?: error("Invalid circuit, no full cycle")
        //completed.printMatrix()
        return calculatePrintTime(completed)
    }

    private fun completeCircuit(board: List<List<Char>>): List<List<Char>>? {
        val path = listOf(Coord(0,0) to Dir.South)
        val maxTraces = (board.size * board[0].size) - board.findAll('#').size
        return completeCircuitRec(path, board, maxTraces)
    }

    val deadEnds = mutableSetOf<Triple<Coord, Dir, Char>>()
        
    private fun completeCircuitRec(
        path: List<Pair<Coord, Dir>>,
        board: List<List<Char>>,
        maxPathSize: Int,
    ): List<List<Char>>? {
//        println("PathSize ${path.size} $maxPathSize")
        if (path.size == maxPathSize) {
            return board
        } else {
            val newPath = mutableListOf<Pair<Coord, Dir>>()
            newPath.addAll(path)
            val pathCoords = newPath.map { it.first }.toMutableSet()
            val (traceCoord, dir) = path.last()
            
            var nextTrace = board[traceCoord]
            var nextTraceCoord = traceCoord
            var nextDir = dir
            
            while (nextTrace != '.') {
                //println("Current position is $nextTraceCoord=$nextTrace from $nextDir")
                val moveDir = getNextDir(nextTrace, nextDir)
                nextTraceCoord = nextTraceCoord.move(moveDir)
                nextTrace = board[nextTraceCoord]
                nextDir = dirFromTo(nextTraceCoord, nextTraceCoord.moveInverse(moveDir))
                //println("moving $moveDir to $nextTraceCoord=$nextTrace, next dir $nextDir")
                
                if (nextTraceCoord in pathCoords) {
                    return if (newPath.size == maxPathSize) {
                        board
                    } else {
                        null
                    }
                }
                if (nextTrace != '.') {
                    newPath.add(nextTraceCoord to nextDir)
                    pathCoords.add(nextTraceCoord)
                }
            }
            //println("Recursion in $nextTraceCoord")
            // recursion on available fits
            val candidates = pieces.filter { fit(it, nextTraceCoord, board) }
            if (candidates.size > 2) println("Candidates bigger than 2: ${candidates.size}")
            for (piece in candidates) {
                if (Triple(nextTraceCoord, nextDir, piece) in deadEnds) return null
                //println("Checking $piece in $newPath")
                val mutableBoard = board.map { it.toMutableList() }
                mutableBoard[nextTraceCoord] = piece
                val result = completeCircuitRec(newPath + (nextTraceCoord to nextDir), mutableBoard, maxPathSize)
                if (result != null) {
                    return result
                } else {
                    //deadEnds.add(Triple(nextTraceCoord, nextDir, piece))
                }
            }
        }
//        println("Result null")
//        board.printMatrix(replacements = pipeToBorder)
        return null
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
        return when(piece) {
            '|' -> {
                validUp(up, board) && validDown(down, board) && !invalidLeft(left, board) && !invalidRight(right, board)
            }
            '-' -> {
                validLeft(left, board) && validRight(right, board) && !invalidUp(up, board) && !invalidDown(down, board)
            }
            'F' -> {
                validDown(down, board) && validRight(right, board) && !invalidUp(up, board) && !invalidLeft(left, board)
            }
            '7' -> {
                validDown(down, board) && validLeft(left, board) && !invalidUp(up, board) && !invalidRight(right, board)
            }
            'L' -> {
                validUp(up, board) && validRight(right, board) && !invalidLeft(left, board) && !invalidDown(down, board)
            }
            'J' -> {
                validUp(up, board) && validLeft(left, board) && !invalidRight(right, board) && !invalidDown(down, board)
            }
            else -> error("Unknown piece: $piece")
        }
    }

    private fun validUp(up: Coord, board: List<List<Char>>) = up.validIndex(board) && board[up] in validUp
    private fun validDown(down: Coord, board: List<List<Char>>) = down.validIndex(board) && board[down] in validDown
    private fun validLeft(left: Coord, board: List<List<Char>>) = left.validIndex(board) && board[left] in validLeft
    private fun validRight(right: Coord, board: List<List<Char>>) = right.validIndex(board) && board[right] in validRight

    val validUp = setOf('.','F','|','7')
    val validDown = setOf('.','L','|','J')
    val validLeft = setOf('.','F','-','L')
    val validRight = setOf('.','7','-','J')

    fun invalidUp(up: Coord, board: List<List<Char>>) = up.validIndex(board) && board[up] in invalidUp
    fun invalidDown(down: Coord, board: List<List<Char>>) = down.validIndex(board) && board[down] in invalidDown
    fun invalidLeft(left: Coord, board: List<List<Char>>) = left.validIndex(board) && board[left] in invalidLeft
    fun invalidRight(right: Coord, board: List<List<Char>>) = right.validIndex(board) && board[right] in invalidRight
    
    val invalidUp = setOf('F','7','|')
    val invalidDown = setOf('J','L','|')
    val invalidLeft = setOf('F','L','-')
    val invalidRight = setOf('J','7','-')
    
    private fun calculatePrintTime(board: List<List<Char>>): Long {
        return board.allCoordinates.sumOf { coord -> 
            if (board[coord] in pieces) {
                val time = basePrintTime[board[coord]]!! * (1 + coord.r + coord.c * 1000L)
                time
            } else 0L
        }
    }
}

fun main() = Day09.run()
