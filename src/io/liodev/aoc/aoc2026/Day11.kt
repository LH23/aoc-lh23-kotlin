package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec

// --- 2026 Day 11: Sprawling Warehouse ---
class Day11(
    val input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day11, cases = listOf(
            DayCase.test(part1 = 3545, part2 = 40),
            DayCase.real(part1 = 13059428, part2 = 142216182003510),
        )
    )

    private val instructions = input.split("\n").map { it.toInstruction() }

    fun String.toInstruction(): Instruction {
        val parts = split(' ')
        val operation = parts[3].single()
        val operationValue = if (operation == '+') {
            parts[4].toLong()
        } else {
            parts[2].toLong()
        }
        val condition = if (parts.size == 9) {
            parts[7].single()
        } else {
            null
        }
        val conditionValue = if (condition != null) {
            parts[8].toLong()
        } else {
            0L
        }
        return Instruction(
            operation = operation,
            operationValue = operationValue,
            condition = condition,
            conditionValue = conditionValue,
        )
    }

    data class Instruction(
        val operation: Char,
        val operationValue: Long,
        val condition: Char?,
        val conditionValue: Long,
    ) {
        val hasCondition: Boolean = condition != null

        override fun toString(): String {
            val condition = if (hasCondition) "if acc $condition $conditionValue"
            else ""
            val operation = if (operation == '+') "acc + $operationValue"
            else "$operationValue - acc"
            return "($operation $condition)"
        }

        fun execute(acc: Long): Long {
            if (hasCondition) {
                if (condition == '>' && acc <= conditionValue) {
                    return acc
                } else if (condition == '<' && acc >= conditionValue) {
                    return acc
                }
            }
            return if (operation == '+') {
                operationValue + acc
            } else {
                operationValue - acc
            }
        }

        fun revert(acc: Long): List<Long> {
            val reverted = if (operation == '+') {
                acc - operationValue
            } else {
                operationValue - acc
            }
            val result = listOf(reverted, acc)
            return result.filter { execute(it) == acc }
        }

        
        fun revertOp(acc: Long): Long {
            return if (operation == '+') {
                acc - operationValue
            } else {
                operationValue - acc
            }
        }

        fun revert(range: LongRange): List<LongRange> {
            val opStart = revertOp(range.first)
            val opEnd = revertOp(range.last)
            val prevStart = minOf(opStart, opEnd)
            val prevEnd = maxOf(opStart, opEnd)

            if (!hasCondition) {
                return listOf(prevStart..prevEnd)
            }

            val result = mutableListOf<LongRange>()
            if (condition == '>') {
                val bypassEnd = minOf(range.last, conditionValue)
                if (range.first <= bypassEnd) result.add(range.first..bypassEnd)

                val activeStart = maxOf(prevStart, conditionValue + 1)
                if (activeStart <= prevEnd) result.add(activeStart..prevEnd)
            } else {
                val bypassStart = maxOf(range.first, conditionValue)
                if (bypassStart <= range.last) result.add(bypassStart..range.last)

                val activeEnd = minOf(prevEnd, conditionValue - 1)
                if (prevStart <= activeEnd) result.add(prevStart..activeEnd)
            }
            return result
        }
    }

    override fun solvePart1(): Long {
        var acc = 2026L
        for (instr in instructions) {
            acc = instr.execute(acc)
        }
        return acc
    }

    override fun solvePart2(): Long {
        var ranges = listOf(2026L..2026L)
        for (instr in instructions.reversed()) {
            //println("Calculating ranges before $instr")
            ranges = revertInstruction(ranges, instr)
        }
        //println("Final ranges $ranges")
        return ranges.sumOf { it.last - it.first + 1L }
    }

    private fun revertInstruction(
        ranges: List<LongRange>,
        instruction: Instruction,
    ): List<LongRange> {
        val prevRanges = mutableListOf<LongRange>()
        for (range in ranges) {
            prevRanges.addAll(instruction.revert(range))
        }
        return prevRanges.simplify()
    }

    private fun List<LongRange>.simplify(): List<LongRange> {
        if (isEmpty()) return emptyList()
        val sorted = filterNot { it.isEmpty() }.sortedBy { it.first }
        if (sorted.isEmpty()) return emptyList()

        val mergedRanges = mutableListOf(sorted.first())
        for (range in sorted.drop(1)) {
            val last = mergedRanges.last()
            if (last.last + 1 < range.first) {
                mergedRanges.add(range)
            } else {
                mergedRanges[mergedRanges.lastIndex] = last.first..maxOf(last.last, range.last)
            }
        }
        return mergedRanges
    }

    private fun getCandidates(
        target: Long, reversedInstructions: List<Instruction>
    ): Set<Long> {
        var candidates = setOf(target)
        for (i in reversedInstructions.indices) {
            val instr = reversedInstructions[i]
            val result = candidates.flatMap { instr.revert(it) }.toSet()
            candidates = result
        }
        return candidates
    }

    private fun goBackRecursive(
        instructions: List<Instruction>,
        acc: Long,
    ): Long {
        if (instructions.isEmpty()) {
            return 1L
        } else {
            val instr = instructions.first()
            return instr.revert(acc).sumOf {
                if (instructions.size == 1) 1L
                else goBackRecursive(instructions.drop(1), it)
            }
        }
    }
}

fun main() = Day11.run(printTimings = true)
