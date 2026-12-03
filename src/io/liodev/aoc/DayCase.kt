package io.liodev.aoc

enum class CaseType {
    TEST, EXTRA, REAL,
}

data class DayCase<T>(
    val name: String,
    val fileName: String,
    val expectedPart1: T,
    val expectedPart2: T,
    val skipPart1: Boolean = false,
    val skipPart2: Boolean = false,
    val type: CaseType = CaseType.EXTRA,
) {
    companion object {
        fun <T> test(
            part1: T,
            part2: T,
            skipPart1: Boolean = false,
            skipPart2: Boolean = false,
            fileName: String = "_test",
        ) = DayCase("Test", fileName, part1, part2, skipPart1, skipPart2, CaseType.TEST)

        fun <T> real(
            part1: T,
            part2: T,
            skipPart1: Boolean = false,
            skipPart2: Boolean = false,
            fileName: String = "",
        ) = DayCase("Real", fileName, part1, part2, skipPart1, skipPart2, CaseType.REAL)

        fun <T> extra(
            index: Int = 2,
            part1: T,
            part2: T,
            skipPart1: Boolean = false,
            skipPart2: Boolean = false,
            fileName: String = "_test$index",
        ) = DayCase("Extra$index", fileName, part1, part2, skipPart1, skipPart2, CaseType.EXTRA)
    }
}