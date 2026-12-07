package io.liodev.aoc.aoc2026

import com.microsoft.z3.Context
import com.microsoft.z3.Model
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import io.liodev.aoc.Day
import io.liodev.aoc.DayCase
import io.liodev.aoc.DaySpec
import io.liodev.aoc.utils.Coord

// --- 2026 Day 7: Lava Flows ---
class Day07(
    val input: String,
) : Day<Long> {
    companion object : DaySpec<Long>(
        factory = ::Day07,
        cases = listOf(
            DayCase.test(part1 = 10185_13797, part2 = 1018513797, skipPart2 = false),
            DayCase.real(part1 = 10475_11012, part2 = 14327_13754),
        )
    )

    private val instructionsManual = input.split("\n").map { it.toLocationInstruction() }
    private val instructions = instructionsManual.associateBy { it.id }

    private fun String.toLocationInstruction(): LocationInstruction {
        val id = substringBefore(" is ")
        return when {
            contains(" is at ") -> {
                val coord = substringAfter(" at ").split(',').map { it.toInt() }
                LocationInstruction.Exact(id, Coord(coord[0], coord[1]))
            }

            contains(" from ") -> {
                val distance =
                    substringAfter(" is ").substringBefore(" from ").split(',').map { it.toInt() }
                val other = substringAfter(" from ")
                LocationInstruction.Relative(id, Coord(distance[0], distance[1]), other)
            }

            contains(" is between ") -> {
                val a = substringAfter(" is between ").substringBefore(" and ")
                val b = substringAfter(" and ")
                LocationInstruction.Middle(id, a, b)
            }

            else -> error("Invalid $this")
        }
    }

    sealed class LocationInstruction(open val id: String) {
        data class Exact(override val id: String, val coord: Coord) : LocationInstruction(id)
        data class Relative(override val id: String, val distance: Coord, val other: String) :
            LocationInstruction(id)

        data class Middle(override val id: String, val a: String, val b: String) :
            LocationInstruction(id)
    }

    fun LocationInstruction.resolveCoord(knownCoords: MutableMap<String, Coord> = mutableMapOf()): Coord? {
        //println("Resolving $this")
        return when (this) {
            is LocationInstruction.Exact -> this.coord
            is LocationInstruction.Relative -> {
                val other =
                    knownCoords[this.other] ?: instructions[this.other]?.resolveCoord(knownCoords)
                if (other == null) return null
                other + this.distance
            }

            is LocationInstruction.Middle -> {
                val a = knownCoords[this.a] ?: instructions[this.a]?.resolveCoord(knownCoords)
                val b = knownCoords[this.b] ?: instructions[this.b]?.resolveCoord(knownCoords)
                if (a == null || b == null) return null
                middle(a, b)
            }
        }
    }

    private fun middle(a: Coord, b: Coord): Coord =
        if ((a.r + b.r) % 2 == 0 && (a.c + b.c) % 2 == 0) Coord((a.r + b.r) / 2, (a.c + b.c) / 2)
        else error("Invalid middle from $a to $b")

    override fun solvePart1(): Long {
        val location = instructions["SHOVEL"]!!.resolveCoord()!!
        return "${location.r}${location.c}".toLong()
    }

    override fun solvePart2(): Long {
        val target = if (isTest()) "SHOVEL" else "X"
        //val location = tryToResolveCoord(target)
        val location = solveCoordWithZ3(target)
        return "${location.r}${location.c}".toLong()
    }

    fun isTest() = input.startsWith("A is at ")

    @Suppress("SameParameterValue")
    private fun solveCoordWithZ3(id: String): Coord {
        with(Context()) {
            val solver = mkSolver()
            val targetR = mkRealConst("${id}_r")
            val targetC = mkRealConst("${id}_c")

            for (instruction in instructionsManual) {
                val idR = mkRealConst("${instruction.id}_r")
                val idC = mkRealConst("${instruction.id}_c")
                val term = when (instruction) {
                    is LocationInstruction.Exact -> {
                        val termR = mkInt(instruction.coord.r)
                        val termC = mkInt(instruction.coord.c)
                        termR to termC
                    }

                    is LocationInstruction.Relative -> {
                        val otherR = mkRealConst("${instruction.other}_r")
                        val otherC = mkRealConst("${instruction.other}_c")
                        val termR = mkAdd(otherR, mkInt(instruction.distance.r))
                        val termC = mkAdd(otherC, mkInt(instruction.distance.c))
                        termR to termC
                    }

                    is LocationInstruction.Middle -> {
                        val aR = mkRealConst("${instruction.a}_r")
                        val aC = mkRealConst("${instruction.a}_c")
                        val bR = mkRealConst("${instruction.b}_r")
                        val bC = mkRealConst("${instruction.b}_c")

                        val termR = mkDiv(mkAdd(aR, bR), mkInt(2))
                        val termC = mkDiv(mkAdd(aC, bC), mkInt(2))
                        termR to termC
                    }
                }
                solver.add(mkEq(idR, term.first))
                solver.add(mkEq(idC, term.second))
            }

            return if (solver.check() == Status.SATISFIABLE) {
                Coord(solver.model[targetR], solver.model[targetC])
            } else {
                Coord(0, 0)
            }
        }

    }

    operator fun Model.get(x: RealExpr?): Int {
        return (getConstInterp(x) as RatNum).let { real ->
            real.bigIntNumerator.toInt() / real.bigIntDenominator.toInt()
        }
    }

    // still wrong answ, transitive equivalences required (maybe more?)
    private fun tryToResolveCoord(id: String): Coord {
        val unknowns = ArrayDeque<String>()
        unknowns.add(id)
        val knownCoords = mutableMapOf<String, Coord>()
        for (inst in instructionsManual) {
            if (inst is LocationInstruction.Exact) knownCoords[inst.id] = inst.coord
        }
        val deadEnds = mutableSetOf<Pair<String, Set<String>>>()
        loop@ while (unknowns.isNotEmpty() && id !in knownCoords) {
            val current = unknowns.removeFirst()
            if (current in knownCoords) {
                continue
            }
            val resolved = instructions[current]?.resolveCoord(knownCoords)
            if (resolved != null) {
                knownCoords[current] = resolved
                continue
            }
            val partOf = instructionsManual.filter {
                it.id == current ||
                        (it is LocationInstruction.Relative && it.other == current) ||
                        (it is LocationInstruction.Middle && (it.a == current || it.b == current))
            }
            val requiredUnk = partOf.flatMap { it.unknowns(current) }
                .filter { it != current && it !in knownCoords }.toSet()
            partOf.forEach {
                if (!it.canBeResolvedFor(current, knownCoords)) {
                    if (it is LocationInstruction.Middle) {
                        val equivalent = instructionsManual.firstOrNull { instr ->
                            instr is LocationInstruction.Middle && instr.id == it.id &&
                                    (instr.a == it.a || instr.b == it.b || instr.a == it.b || instr.b == it.a) && it != instr
                        }
                        if (equivalent != null && equivalent is LocationInstruction.Middle) {

                            if (it.a != equivalent.a && equivalent.a.canBeResolved(knownCoords)) {
                                val ea = instructions[equivalent.a]!!.resolveCoord(knownCoords)
                                if (ea != null) {
                                    knownCoords[it.a] = ea
                                    //println("Resolved equivalence between ${it.a} and ${equivalent.a}")
                                    continue@loop
                                }
                            } else if (it.b != equivalent.b && equivalent.b.canBeResolved(
                                    knownCoords
                                )
                            ) {
                                val eb = instructions[equivalent.b]!!.resolveCoord(knownCoords)
                                if (eb != null) {
                                    knownCoords[it.b] = eb
                                    //println("Resolved equivalence between ${it.b} and ${equivalent.b}")
                                    continue@loop
                                }
                            } else if (it.a != equivalent.b && equivalent.b.canBeResolved(
                                    knownCoords
                                )
                            ) {
                                val eb = instructions[equivalent.b]!!.resolveCoord(knownCoords)
                                if (eb != null) {
                                    knownCoords[it.a] = eb
                                    //println("Resolved equivalence between ${it.a} and ${equivalent.b}")
                                    continue@loop
                                }
                            } else if (it.b != equivalent.a && equivalent.a.canBeResolved(
                                    knownCoords
                                )
                            ) {
                                val ea = instructions[equivalent.a]!!.resolveCoord(knownCoords)
                                if (ea != null) {
                                    knownCoords[it.b] = ea
                                    //println("Resolved equivalence between ${it.b} and ${equivalent.a}")
                                    continue@loop
                                }
                            }
                        }
                    }
                    if (it is LocationInstruction.Relative) {
                        val equivalent = instructionsManual.firstOrNull { instr ->
                            instr is LocationInstruction.Relative && instr.id == it.id &&
                                    instr.other != it.other && instr.distance == it.distance && it != instr
                        }
                        if (equivalent != null && equivalent is LocationInstruction.Relative) {
                            if (it.other != equivalent.other && equivalent.other.canBeResolved(
                                    knownCoords
                                )
                            ) {
                                val eo = instructions[equivalent.other]!!.resolveCoord(knownCoords)
                                if (eo != null) {
                                    knownCoords[it.other] = eo
                                    //println("Resolved equivalence between ${it.other} and ${equivalent.other}")
                                    continue@loop
                                }
                            }
                        }
                    }
                }
            }
            val resolvers = partOf.groupBy { it.canBeResolvedFor(current, knownCoords) }
            //println("Resolvers for $current: $resolvers")
            for (resolver in resolvers[true] ?: listOf()) {
                knownCoords[current] = if (current == resolver.id) {
                    resolver.resolveCoord(knownCoords)!!
                } else if (resolver is LocationInstruction.Relative) {
                    val other =
                        knownCoords[resolver.id] ?: instructions[resolver.id]!!.resolveCoord(
                            knownCoords
                        )
                    other!! - resolver.distance
                } else if (resolver is LocationInstruction.Middle) {
                    val idCoord =
                        knownCoords[resolver.id] ?: instructions[resolver.id]!!.resolveCoord(
                            knownCoords
                        )
                    val other = if (resolver.a == current) resolver.b else resolver.a
                    val otherCoord = knownCoords[other] ?: instructions[other]!!.resolveCoord(
                        knownCoords
                    )
                    val newCoord =
                        Coord(idCoord!!.r * 2 - otherCoord!!.r, idCoord.c * 2 - otherCoord.c)
                    newCoord
                } else {
                    error("Invalid resolver $resolver for $current")
                }
                //println("Resolved $current=${knownCoords[current]} with $resolver")
                unknowns.addLast(id)
            }
            if (knownCoords[current] == null && (current to requiredUnk) !in deadEnds) {
                deadEnds.add(current to requiredUnk)
                unknowns.addAll(requiredUnk)
                unknowns.addLast(current)
            }
        }
//        println("KNOWN: $knownCoords")
//        println("KNOWN size: ${knownCoords.size}")
        return knownCoords[id]!!
    }

    private fun LocationInstruction.canBeResolvedFor(
        unknown: String,
        knownCoords: MutableMap<String, Coord>
    ): Boolean {
        return when (this) {
            is LocationInstruction.Exact -> true
            is LocationInstruction.Relative -> listOf(
                id,
                other
            ).all { it == unknown || it.canBeResolved(knownCoords) }

            is LocationInstruction.Middle -> listOf(id, a, b).all {
                it == unknown || it.canBeResolved(knownCoords)
            }
        }
    }

    private fun LocationInstruction.unknowns(unknown: String): List<String> {
        return when (this) {
            is LocationInstruction.Exact -> listOf()
            is LocationInstruction.Relative -> listOf(id, other)
            is LocationInstruction.Middle -> listOf(id, a, b)
        }.filter { it != unknown }
    }

    fun String.canBeResolved(knownCoords: MutableMap<String, Coord>): Boolean {
        return this in knownCoords || when (val instruction = instructions[this]) {
            null -> false
            is LocationInstruction.Exact -> true
            is LocationInstruction.Relative -> instruction.other in knownCoords || instruction.other.canBeResolved(
                knownCoords
            )

            is LocationInstruction.Middle -> (instruction.a in knownCoords || instruction.a.canBeResolved(
                knownCoords
            )) && (instruction.b in knownCoords || instruction.b.canBeResolved(knownCoords))
        }
    }
}

private operator fun Coord.minus(distance: Coord): Coord {
    return Coord(this.r - distance.r, this.c - distance.c)
}

fun main() = Day07.run(printTimings = true)