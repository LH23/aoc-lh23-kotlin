package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec

// --- 2026 Day 5: Rhythmic Factory ---
class Day05(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day05, cases = listOf(
            DayCase.test(part1 = 4268, part2 = 35332647),
            DayCase.real(part1 = 26904, part2 = 43594368),
        )
    )

    private val buttons = input.split(" ").map { it.toMicrowaveButton() }

    private fun String.toMicrowaveButton(): MicrowaveButton {
        val instr = this.drop(1).dropLast(1)
        return when {
            this.contains('*') -> MicrowaveButton.Mult(instr.drop(1).toInt())
            this.contains('/') -> MicrowaveButton.Div(instr.drop(1).toInt())
            this.contains("->") -> MicrowaveButton.Repl(instr.split("->").let { it[0] to it[1] })
            this.contains("oct") -> MicrowaveButton.Oct
            this.contains("bksp") -> MicrowaveButton.Bksp
            else -> MicrowaveButton.Append(instr.toInt())
        }
    }

    override fun solvePart1(): Long {
        return buildSet {
            for (b1 in buttons) {
                for (b2 in buttons) {
                    for (b3 in buttons) {
                        val d1 = microwaveValueAfter(b1, 0)
                        val d2 = microwaveValueAfter(b2, d1)
                        val d3 = microwaveValueAfter(b3, d2)
                        add (d3)
                    }
                }
            }
        }.sumOf { it }.toLong()
    }

    override fun solvePart2(): Long {
        val queuePresses = ArrayDeque<Int>()
        queuePresses.add(0)
        val visited = mutableSetOf<Int>()
        while (queuePresses.isNotEmpty()) {
            val displayedValue = queuePresses.removeFirst()
            visited.add(displayedValue)            
            for (button in buttons) {
                val newValue = microwaveValueAfter(button, displayedValue)
                if (newValue in visited) continue
                queuePresses.addLast(newValue)
            }
        }
        return visited.sumOf { it }.toLong()
    }

    private fun microwaveValueAfter(buttonPress: MicrowaveButton, displayed: Int): Int {
        val newValue = when (buttonPress) {
            is MicrowaveButton.Append -> "$displayed${buttonPress.value}".toInt()
            is MicrowaveButton.Mult -> displayed * buttonPress.value
            is MicrowaveButton.Div -> displayed / buttonPress.value
            is MicrowaveButton.Repl -> "$displayed".replace(
                buttonPress.values.first, buttonPress.values.second
            ).toInt()

            MicrowaveButton.Oct -> displayed.toString(8).toInt()
            MicrowaveButton.Bksp -> displayed / 10
        }
        return if (newValue <= 9999) newValue else displayed
    }
}

sealed class MicrowaveButton {
    data class Append(
        val value: Int
    ) : MicrowaveButton()

    data class Mult(
        val value: Int
    ) : MicrowaveButton()

    data class Div(
        val value: Int,
    ) : MicrowaveButton()


    data class Repl(
        val values: Pair<String, String>
    ) : MicrowaveButton()

    object Oct : MicrowaveButton()

    object Bksp : MicrowaveButton()
}

fun main() = Day05.run(printTimings = true)
