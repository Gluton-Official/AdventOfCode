package aoc2026

import AoCPuzzle
import util.Input
import util.asInts
import util.counts
import util.product
import util.sortedByValues
import util.takeLast

object Day01 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test(186276L, """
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

    override fun part1(input: Input): Long {
        return input.asInts()
            .counts()
            .sortedByValues()
            .keys
            .takeLast(3)
            .product()
    }

    override val part2Tests = listOf(
		Test(193050L, """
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

    override fun part2(input: Input): Long {
        return input.asInts()
            .counts()
            .sortedByValues()
            .keys
            .take(3)
            .product()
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
