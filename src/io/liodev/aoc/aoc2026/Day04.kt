package io.liodev.aoc.aoc2026

import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec

// --- 2026 Day 4: Perilous Pier ---
class Day04(
    input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day04, cases = listOf(
            DayCase.test(part1 = 16, part2 = 29),
            DayCase.extra(2, part1 = 31, part2 = 16),
            DayCase.real(part1 = 8057, part2 = 1921),
        )
    )

    private val barcodesList = input.split("\n")

    override fun solvePart1(): Long = barcodesList.sumOf { barcode ->
        calculateMinPrintSize(barcode)
    }.toLong()

    override fun solvePart2(): Long {
        val longBarcode = barcodesList.joinToString("") { it }
        return calculateMinPrintSize(longBarcode).toLong()
    }

    private fun calculateMinPrintSize(barcode: String): Int {
        val min = barcode.toSet().filter { it != '?' }.size.coerceAtLeast(1)
        val max = barcode.length
        for (size in min..max) {
            if (canBeRepeatedPattern(barcode.substring(0, size), barcode)) return size
        }
        return -1
    }

    private fun canBeRepeatedPattern(pattern: String, barcode: String): Boolean {
        return if (pattern.length >= barcode.length) {
            pattern.isPrefixIgnoreWildcard(barcode)
        } else {
            val chunks = barcode.chunked(pattern.length)
            var updatedPattern = pattern
            for (chunk in chunks) {
                if (!updatedPattern.isPrefixIgnoreWildcard(chunk)) {
                    return false
                }
                updatedPattern = mergePattern(updatedPattern, chunk)
            }
            true
        }
    }

    private fun mergePattern(pattern: String, chunk: String): String {
        var newPattern = ""
        for (i in pattern.indices) {
            newPattern += if (pattern[i] != '?') pattern[i]
            else if (i in chunk.indices && chunk[i] != '?') chunk[i]
            else pattern[i]
        }
        return newPattern
    }

    private fun String.isPrefixIgnoreWildcard(other: String): Boolean {
        for (i in 0..<length.coerceAtMost(other.length)) {
            if (this[i] != '?' && other[i] != '?' && this[i] != other[i]) return false
        }
        return true
    }

    // SLOW PART 1 VERSION
    private fun calculateMinPrintSizeSlow(barcode: String): Int {
        if (barcode.isEmpty()) return 1
        val min = barcode.toSet().filter { it != '?' }.size
        val max = barcode.length
        for (size in min..max) {
            if (generatePatterns(size, barcode).any { pattern ->
                    isRepeatedPattern(pattern, barcode)
                }) {
                return size
            }
        }
        return -1
    }

    private val colors = "roygbv".toList()

    private fun generatePatterns(size: Int, barcode: String): List<String> {
        return when {
            barcode.isEmpty() -> listOf()
            size == 1 -> if (barcode[0] != '?') {
                listOf("${barcode[0]}")
            } else {
                colors.map { "$it" }
            }

            else -> {
                val sublist = generatePatterns(size - 1, barcode.substring(1))
                if (barcode[0] != '?') {
                    sublist.map { "${barcode[0]}$it" }
                } else {
                    sublist.flatMap { colors.map { color -> "$color$it" } }
                }
            }
        }
    }

    private fun isRepeatedPattern(pattern: String, barcode: String): Boolean {
        if (pattern.length >= barcode.length) return pattern.length == barcode.length
        for (i in barcode.indices) {
            if (barcode[i] != '?' && barcode[i] != pattern[i % pattern.length]) return false
        }
        return true
    }
}


fun main() = Day04.run(printTimings = true)
