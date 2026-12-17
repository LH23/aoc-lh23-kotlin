package io.liodev.aoc

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import kotlin.reflect.KClass
import kotlin.reflect.full.companionObjectInstance

class AllDaysTest {
    companion object {
        @JvmStatic
        fun data(): List<Array<Any>> {
            val tests2022 = (1..16).map { arrayOf<Any>("Day ${it.pad()}", 2022) }
            val tests2023 = (1..25).map { arrayOf<Any>("Day ${it.pad()}", 2023) }
            val tests2024 = (1..25).map { arrayOf<Any>("Day ${it.pad()}", 2024) }
            val tests2025 = (1..12).map { arrayOf<Any>("Day ${it.pad()}", 2025) }
            val tests2026 = (1..12).map { arrayOf<Any>("Day ${it.pad()}", 2026) }
            return (tests2022 + tests2023 + tests2024 + tests2025 + tests2026)
        }

        private fun Int.pad() = toString().padStart(2, '0')
    }

    @Suppress("UNCHECKED_CAST")
    @ParameterizedTest
    @MethodSource("data")
    fun testAllDays(
        day: String,
        year: Int,
    ) {
        val dayClassName = "Day${day.drop(4)}"
        val dayClass = Class.forName("io.liodev.aoc.aoc$year.$dayClassName").kotlin
        val spec = dayClass.companionObjectInstance as? DaySpec<*>
        if (spec != null) {
            spec.run(benchmark = false)
        } else {
            runTestForDay(dayClass as KClass<Day<*>>, year)
        }
    }

    private fun runTestForDay(
        kDay: KClass<out Day<*>>,
        year: Int = 2023,
    ) {
        val name = kDay.simpleName
        val testInput = readInputAsString("src/input/$year/${name}_test.txt")
        val realInput = readInputAsString("src/input/$year/$name.txt")
        val testDay = kDay.constructors.first().call(testInput)
        val realDay = kDay.constructors.first().call(realInput)
        runDay(testDay, realDay, year = year)
    }
}
