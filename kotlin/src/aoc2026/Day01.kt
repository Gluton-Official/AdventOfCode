package aoc2026

import AoCPuzzle
import util.Input

object Day01 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test(186276, """
            57
            57
            55
            57
            76
            78
            57
            45
            43
            78
            43
            76
            43
            78
            57
            45
            57
            76
            43
            43
            76
        """.trimIndent()),
	)

    override fun part1(input: Input): Int {
        return input
            .map { it.toInt() }
            .groupBy { it }
            .map { it.key to it.value.size }
            .sortedBy { it.second }
            .takeLast(3)
            .fold(1) { acc, it -> acc * it.first }
    }

    override val part2Tests = listOf(
		Test(193050, """
            57
            57
            55
            57
            76
            78
            57
            45
            43
            78
            43
            76
            43
            78
            57
            45
            57
            76
            43
            43
            76
        """.trimIndent()),
	)

    override fun part2(input: Input): Int {
        return input
            .map { it.toInt() }
            .groupBy { it }
            .map { it.key to it.value.size }
            .sortedBy { it.second }
            .take(3)
            .fold(1) { acc, it -> acc * it.first }
    }

    object TestPart1 {
        @JvmStatic
        fun main(args: Array<String>) {
            if (testPart1()) {
                runPart1()
            }
        }
    }

    object TestPart2 {
        @JvmStatic
        fun main(args: Array<String>) {
            if (testPart2()) {
                runPart2()
            }
        }
    }
}
