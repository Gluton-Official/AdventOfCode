package aoc2026

import AoCPuzzle
import util.Input

object Day08 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test("dceacbed", """
            Seed: abcde
            Password start: 60
            Password length: 8
        """.trimIndent()),
	)

    private fun parseParameters(input: Input): Triple<String, Int, Int> {
        [var seed, val startString, val lengthString] = input
        seed = seed.split(':').last().trim()
        val start = startString.split(':').last().trim().toInt()
        val length = lengthString.split(':').last().trim().toInt()
        return Triple(seed, start, length)
    }

    override fun part1(input: Input): String {
        val [seed, start, length] = parseParameters(input)
        val password = StringBuilder(seed)
        var index = 0
        while (password.length < start + length) {
            val part = password.subSequence(index, index + 1 + index)
            password.append(part.reversed())
            index++
        }
        println(password.toString())
        return password.substring(start - 1, start + length - 1)
    }

    override val part2Tests = listOf(
        Test("edebcaac", """
            Seed: abcde
            Password start: 60
            Password length: 8
        """.trimIndent()),
	)

    override fun part2(input: Input): String {
        val [seed, startInt, length] = parseParameters(input)
        val start = startInt + 100000000000000
        var passwordLength = seed.length.toLong()
        var index = 0L
        var seedIndex = 0L
//        while (passwordLength < start + length) {
//            val part = password.subSequence(index, index + 1 + index)
//            password.append(part.reversed())
//            index++
//        }
//        return password.substring(start - 1, start + length - 1)
        return ""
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
            if (testPart2()) {
                runPart2()
            }
        }
    }
}
