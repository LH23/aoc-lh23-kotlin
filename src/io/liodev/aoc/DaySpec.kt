package io.liodev.aoc

import kotlin.time.measureTime

open class DaySpec<T>(
    private val factory: (String) -> Day<T>,
    val cases: List<DayCase<T>>,
    private val year: Int? = null,
    private val dayName: String? = null,
    private val printTimings: Boolean = false,
) {
    fun run(
        printTimings: Boolean = this.printTimings,
        benchmark: Boolean = printTimings,
    ) {
        if (benchmark) println("Benchmarking $cases")
        val enclosing = this::class.java.enclosingClass
        val resolvedDayName = dayName ?: enclosing?.simpleName ?: error("Cannot infer day name")
        val resolvedYear =
            year ?: enclosing?.packageName?.substringAfterLast(".aoc", "")?.toIntOrNull()
                ?: error("Cannot infer year for $resolvedDayName")

        val benchmarkRuns = if (benchmark) 10 else 1
        val christmasSeparator = "❆⋆꙳•✩⋆☃⋆✩•꙳⋆❆"
        val longChristmasSeparator = "$christmasSeparator⋆$christmasSeparator⋆$christmasSeparator"

        println("\n$christmasSeparator⋆꙳ $resolvedDayName $resolvedYear ꙳⋆$christmasSeparator")

        val instances =
            cases
                .sortedBy { it.type }
                .map { case ->
                    val path =
                        when {
                            '/' in case.fileName -> case.fileName
                            case.fileName.endsWith(".txt") -> "src/input/$resolvedYear/${case.fileName}"
                            else -> "src/input/$resolvedYear/$resolvedDayName${case.fileName}.txt"
                        }
                    case to factory(readInputAsString(path))
                }

        val part1Cases = instances.filterNot { (case, _) -> case.skipPart1 }
        if (part1Cases.isNotEmpty()) {
            val elapsedPart1 =
                measureTime {
                    repeat(benchmarkRuns) { runIndex ->
                        for ((case, day) in part1Cases) {
                            val result = day.solvePart1()
                            if (runIndex == 0) checkResult(
                                "${case.name} Part1",
                                result,
                                case.expectedPart1
                            )
                        }
                    }
                } / benchmarkRuns
            if (printTimings) println(" Elapsed Part1: $elapsedPart1")
            println(longChristmasSeparator)
        }

        val part2Cases = instances.filterNot { (case, _) -> case.skipPart2 }
        if (part2Cases.isNotEmpty()) {
            val elapsedPart2 =
                measureTime {
                    repeat(benchmarkRuns) { runIndex ->
                        for ((case, day) in part2Cases) {
                            val result = day.solvePart2()
                            if (runIndex == 0) checkResult(
                                "${case.name} Part2",
                                result,
                                case.expectedPart2
                            )
                        }
                    }
                } / benchmarkRuns
            if (printTimings) println(" Elapsed Part2: $elapsedPart2")
            println(longChristmasSeparator)
        }
    }
}