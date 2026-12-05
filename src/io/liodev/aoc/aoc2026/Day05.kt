package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.println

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
                        val result = microwaveValueAfter(listOf(b1, b2, b3), 0)
                        //println("value for $b1, $b2, $b3: $result")
                        add(result)
                    }
                }
            }
        }.sumOf { it }.toLong()
    }

    override fun solvePart2(): Long {
        val results = mutableSetOf(0)
        val queuePresses = ArrayDeque<Pair<Int, MicrowaveButton>>()
        val visited = mutableSetOf<Pair<Int, MicrowaveButton>>()
        queuePresses.addAll(buttons.map { 0 to it })
        while (queuePresses.isNotEmpty()) {
            val (displayedValue, button) = queuePresses.removeFirst()
            visited.add(displayedValue to button)
            val newValue = microwaveValueAfter(listOf(button), displayedValue)
            results.add(newValue)
            for (b in buttons) {
                if ((newValue to b) in visited) continue
                queuePresses.addLast(newValue to b)
            }
        }
        return results.sumOf { it }.toLong()
    }

    private fun microwaveValueAfter(buttonPresses: List<MicrowaveButton>, initialValue: Int): Int {
        var displayed = initialValue
        for (pressed in buttonPresses) {
            val newValue = when (pressed) {
                is MicrowaveButton.Append -> "$displayed${pressed.value}".toInt()
                is MicrowaveButton.Mult -> displayed * pressed.value
                is MicrowaveButton.Div -> displayed / pressed.value
                is MicrowaveButton.Repl -> "$displayed".replace(
                    pressed.values.first, pressed.values.second
                ).toInt()

                MicrowaveButton.Oct -> displayed.toString(8).toInt()
                MicrowaveButton.Bksp -> displayed / 10
            }
            displayed = if (newValue <= 9999) newValue else displayed
        }
        return displayed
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

fun main() = Day05.run()
