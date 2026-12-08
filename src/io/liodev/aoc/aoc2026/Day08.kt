package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec

// --- 2026 Day 8: Word Pass ---
class Day08(
    input: String,
) : Day<String> {
    companion object : DaySpec<String>(
        factory = ::Day08,
        cases = listOf(
            DayCase.test(part1 = "dceacbed", part2 = "edebcaac"),
            DayCase.real(part1 = "gvcnrpvcfwrngvcn", part2 = "gnfwrrncvgnfrpvg"),
        )
    )

    private val params = input.split("\n").toPasswordParams()

    private fun List<String>.toPasswordParams(): PasswordParams {
        return PasswordParams(
            seed = this[0].substringAfter(": "),
            start = this[1].substringAfter(": ").toLong(),
            length = this[2].substringAfter(": ").toInt(),
        )
    }

    data class PasswordParams(
        val seed: String,
        val start: Long,
        val length: Int,
    ) {
        fun generatePassword(): String {
            var passphrase = seed
            var n = 1
            while (passphrase.length < start + length) {
                passphrase += passphrase.substring(n - 1, n - 1 + n).reversed()
                n++
            }
            return passphrase.substring((start - 1).toInt(), (start - 1 + length).toInt())
        }


        fun generatePasswordFaster(): String {
            var calcLength = seed.length.toLong()
            var n = 1
            while (calcLength < start + length) {
                calcLength += n
                n++
            }
            n--
            var passphrase = seed
            var n2 = 1
            while (passphrase.length < 2 * n + 1) {
                passphrase += passphrase.substring(n2 - 1, 2 * n2 - 1).reversed()
                n2++
            }
            val offset = start - (calcLength - n) - 1
            val finalChunk = passphrase.substring(n - 1, n - 1 + n).reversed()
            return finalChunk.substring(offset.toInt(), offset.toInt() + length)
        }
    }

    override fun solvePart1(): String = params.generatePassword()

    override fun solvePart2(): String = params.copy(start = params.start + 100000000000000L).generatePasswordFaster()
}

fun main() = Day08.run(printTimings = true, benchmark = false)
