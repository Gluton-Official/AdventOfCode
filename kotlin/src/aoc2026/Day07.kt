package aoc2026

import AoCPuzzle
import util.Input
import util.Vector2
import util.div
import util.plus
import util.unaryMinus

object Day07 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test("10185,13797", """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
        """.trimIndent()),
	)

    private sealed interface LocationInstruction {
        val name: String

        data class Exact(override val name: String, val position: Vector2<Int>) : LocationInstruction
        data class Offset(override val name: String, val offset: Vector2<Int>, val from: String) : LocationInstruction {
            fun inverse() = Offset(from, -offset, name)
        }
        data class Between(override val name: String, val first: String, val second: String) : LocationInstruction

        companion object {
            private val exactRegex = Regex("^(?<name>\\w+) is at (?<x>\\d+),(?<y>\\d+)$")
            private val offsetRegex = Regex("^(?<name>\\w+) is (?<x>[-+]\\d+),(?<y>[-+]\\d+) from (?<from>\\w+)$")
            private val betweenRegex = Regex("^(?<name>\\w+) is between (?<first>\\w+) and (?<second>\\w+)$")

            fun parse(instruction: String): LocationInstruction =
                exactRegex.matchEntire(instruction)?.destructured?.let { [name, x, y] ->
                    Exact(name, Vector2(x.toInt(), y.toInt()))
                } ?: offsetRegex.matchEntire(instruction)?.destructured?.let { [name, x, y, from] ->
                    Offset(name, Vector2(x.trimStart('+').toInt(), y.trimStart('+').toInt()), from)
                } ?: betweenRegex.matchEntire(instruction)?.destructured?.let { [name, first, second] ->
                    Between(name, first, second)
                } ?: error("Unable to parse instruction: $instruction")

        }
    }

    private fun LocationInstruction.resolveWith(instructionMap: MutableMap<String, LocationInstruction>): LocationInstruction.Exact {
        return when (this) {
            is LocationInstruction.Exact -> this
            is LocationInstruction.Offset -> {
                val exactLocation = instructionMap.getOrElse(from) { error("Missing instruction: $from") }.resolveWith(instructionMap)
                val position = exactLocation.position + offset
                val asExact = LocationInstruction.Exact(name, position)
                instructionMap[name] = asExact
                asExact
            }
            is LocationInstruction.Between -> {
                val firstExact = instructionMap.getOrElse(first) { error("Missing instruction: $first") }.resolveWith(instructionMap)
                val secondExact = instructionMap.getOrElse(second) { error("Missing instruction: $second") }.resolveWith(instructionMap)
                val center = (firstExact.position + secondExact.position) / 2
                val asExact = LocationInstruction.Exact(name, center)
                instructionMap[name] = asExact
                asExact
            }
        }
    }

    override fun part1(input: Input): String {
        val instructions = input.map { LocationInstruction.parse(it) }
        val instructionMap = instructions.associateBy { it.name }.toMutableMap()
        val shovel = instructionMap["SHOVEL"]!!.resolveWith(instructionMap)
        return shovel.position.let { [x, y] -> "$x,$y" }
    }

    override val part2Tests = listOf(
        Test("10185,13797", """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
        """.trimIndent()),

	)

    private fun LocationInstruction.resolveWith(instructionList: MutableList<LocationInstruction>): LocationInstruction.Exact? {
        return when (this) {
            is LocationInstruction.Exact -> this
            is LocationInstruction.Offset -> {
                val fromIndex = instructionList.binarySearchBy(from) { it.name }.takeUnless { it < 0 } ?: return null
                val fromInstructions = instructionList.subList(fromIndex, instructionList.size)
                    .takeWhile { it.name == from }
                    .mapIndexed { index, it -> it to (fromIndex + index) }
                val exactFrom = fromInstructions.indexOfFirst { it.first is LocationInstruction.Exact }.takeUnless { it == -1 }
                // TODO: handle multiple matching instruction names
                val exactLocation = instructionList[fromIndex].resolveWith(instructionList) ?: return null
                val position = exactLocation.position + offset
                val asExact = LocationInstruction.Exact(name, position)
                val index = instructionList.binarySearchBy(name) { it.name }
                instructionList[index] = asExact
                asExact
            }
            is LocationInstruction.Between -> {
                val firstIndex = instructionList.binarySearchBy(first) { it.name }.takeUnless { it < 0 } ?: return null
                val firstExact = instructionList[firstIndex].resolveWith(instructionList) ?: return null
                val secondIndex = instructionList.binarySearchBy(second) { it.name }.takeUnless { it < 0 } ?: return null
                val secondExact = instructionList[secondIndex].resolveWith(instructionList) ?: return null
                val center = (firstExact.position + secondExact.position) / 2
                val asExact = LocationInstruction.Exact(name, center)
                val index = instructionList.binarySearchBy(name) { it.name }
                instructionList[index] = asExact
                asExact
            }
        }
    }

    override fun part2(input: Input): String {
        val instructions = input.map { LocationInstruction.parse(it) }
        val instructionList = instructions.sortedBy { it.name }.toMutableList()
        var iterations = 0
        do {
            iterations++
            var resolvedThisIteration = false
            for (index in instructionList.indices) {
                val instruction = instructionList[index]
                if (instruction !is LocationInstruction.Exact) {
                    val resolved = instruction.resolveWith(instructionList)
                    if (resolved != null) {
                        if (!resolvedThisIteration) {
                            println("Resolved in Iteration $iterations: $instruction -> $resolved")
                        }
                        resolvedThisIteration = true
                    }
                }
            }
        } while (resolvedThisIteration && iterations < 10)
        println(instructionList.joinToString("\n"))

        val xInstruction = (instructions.find { it is LocationInstruction.Offset && it.from == "X" } as? LocationInstruction.Offset)?.inverse()
        val x = xInstruction!!.resolveWith(instructionList) ?: error("Could not resolve X")
        return x.position.let { [x, y] -> "$x,$y" }
    }

    object Part1 {
        @JvmStatic
        fun main(args: Array<String>) {
            if (testPart1()) {
                runPart1()
            }
        }
    }

    object Part2 {
        @JvmStatic
        fun main(args: Array<String>) {
            runPart2()
        }
    }
}
