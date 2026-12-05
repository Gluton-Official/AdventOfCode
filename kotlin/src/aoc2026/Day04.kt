package aoc2026

import AoCPuzzle
import util.Input
import util.filterNotEquals

object Day04 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test(16, """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
        """.trimIndent()),
	)

    private enum class BarcodeColor(val char: Char) {
        Red('r'),
        Orange('o'),
        Yellow('y'),
        Green('g'),
        Blue('b'),
        Violet('v'),
        Unknown('?');

        companion {
            val comparator = Comparator<Char> { a, b ->
                if (a == Unknown.char || b == Unknown.char) 0 else a.compareTo(b)
            }

            operator fun invoke(char: Char): BarcodeColor {
                return when (char) {
                    'r' -> Red
                    'o' -> Orange
                    'y' -> Yellow
                    'g' -> Green
                    'b' -> Blue
                    'v' -> Violet
                    '?' -> Unknown
                    else -> error("Invalid barcode color: $char")
                }
            }
        }
    }

    private class BarcodePrinter {
        fun costOf(barcode: String): Int {
            val distinctColors = barcode.map { BarcodeColor(it) }.distinct().filterNotEquals(BarcodeColor.Unknown)
            if (distinctColors.isEmpty()) return 1
            var instructions = distinctColors.size
            while (instructions <= barcode.length) {
                val chunks = barcode.chunkedSequence(instructions) {
                    if (it.length == instructions) it else {
                        it.padEnd(instructions, BarcodeColor.Unknown.char)
                    }
                }
                var pattern: List<Char>? = null
                chunks@ for (chunk in chunks) {
                    if (pattern == null) {
                        pattern = chunk.toList()
                    } else {
                        pattern = pattern.zip(chunk.toList()).map { [a, b] ->
                            when {
                                a == BarcodeColor.Unknown.char -> b
                                b == BarcodeColor.Unknown.char -> a
                                a != b -> {
                                    pattern = null
                                    break@chunks
                                }
                                else -> a
                            }
                        }
                    }
                }
                if (pattern != null) {
                    println("pattern: ${pattern.joinToString("")} (length: $instructions)")
                    break
                }
                instructions++
            }
            return instructions
        }
    }

    override fun part1(input: Input): Int {
        val printer = BarcodePrinter()
        return input.sumOf { barcode ->
            println("barcode: $barcode")
            printer.costOf(barcode)
        }
    }

    override val part2Tests = listOf(
		Test(16, """
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
        """.trimIndent()),
	)

    override fun part2(input: Input): Int {
        val printer = BarcodePrinter()
        val barcode = input.joinToString("")
        println("barcode: $barcode")
        val cost = printer.costOf(barcode)
        return cost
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
