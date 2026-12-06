package aoc2026

import AoCPuzzle
import jdk.javadoc.internal.doclets.toolkit.taglets.snippet.Replace
import util.Input
import util.arrayDequeOf
import util.permutations
import util.sortedByKeys
import java.awt.Button
import kotlin.collections.joinToString

object Day05 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test(4268, """
            [9] [*9] [/2] [1->9] [oct] [bksp]
        """.trimIndent()),
	)

    private class FancyMicrowave {
        val buttons: List<Button>

        var display: Int = 0
            private set(value) {
                if (value <= 9999) field = value else return
            }

        constructor(buttons: List<String>) {
            this.buttons = buttons.map { button(it) }
        }

        fun resetDisplay() {
            display = 0
        }

        fun simulate(display: Int, button: Button): Int {
            this.display = display
            button.press()
            return this.display
        }

        companion {
            private val AddRegex = Regex("""\[(\d+)]""")
            private val MultiplyRegex = Regex("""\[\*(\d+)]""")
            private val DivideRegex = Regex("""\[/(\d+)]""")
            private val ReplaceRegex = Regex("""\[(\d+)->(\d+)]""")
        }

        fun button(stringRepresentation: String): Button {
            AddRegex.matchEntire(stringRepresentation)?.destructured?.let { [value] -> return Add(value.toInt()) }
            MultiplyRegex.matchEntire(stringRepresentation)?.destructured?.let { [value] -> return Multiply(value.toInt()) }
            DivideRegex.matchEntire(stringRepresentation)?.destructured?.let { [value] -> return Divide(value.toInt()) }
            ReplaceRegex.matchEntire(stringRepresentation)?.destructured?.let { [value, replacement] -> return Replace(
                value.toInt(),
                replacement.toInt()
            )
            }
            return when (stringRepresentation) {
                "[oct]" -> Octal()
                "[bksp]" -> Backspace()
                else -> error("Invalid button: $stringRepresentation")
            }
        }

        interface Button {
            fun press()

            override fun toString(): String
        }

        inner class Add(val value: Int) : Button {
            override fun press() {
                display = display * 10 + value
            }

            override fun toString(): String = "[$value]"
        }
        inner class Multiply(val value: Int) : Button {
            override fun press() {
                display *= value
            }

            override fun toString(): String = "[*$value]"
        }
        inner class Divide(val value: Int) : Button {
            override fun press() {
                display /= value
            }

            override fun toString(): String = "[/$value]"
        }
        inner class Replace(val target: Int, val replacement: Int) : Button {
            override fun press() {
                display = display.toString().replace(target.toString(), replacement.toString()).toInt()
            }

            override fun toString(): String = "[$target->$replacement]"
        }
        inner class Octal : Button {
            override fun press() {
                display = display.toString(8).toInt()
            }
            override fun toString(): String = "[oct]"
        }
        inner class Backspace : Button {
            override fun press() {
                display /= 10
            }
            override fun toString(): String = "[bksp]"
        }
    }

    override fun part1(input: Input): Int {
        val maxButtonsPressed = 3
        val input = input.first()
        val microwave = FancyMicrowave(input.split(" "))
        val buttonPatterns = mutableMapOf<Int, List<FancyMicrowave.Button>>()
        for (buttonsPressed in 1..maxButtonsPressed) {
            val permutations = microwave.buttons.permutations(buttonsPressed)
            for (buttons in permutations) {
                microwave.resetDisplay()
                buttons.forEach(FancyMicrowave.Button::press)
//                println("${microwave.display}: ${buttons.joinToString("")}")
                buttonPatterns.merge(microwave.display, buttons) { old, new ->
                    if (old.size <= new.size) old else new
                }
//                buttonPatterns[microwave.display] = buttons
            }
        }
        buttonPatterns.sortedByKeys().filterNot { it.key == 0 }.forEach { [display, buttons] ->
            println("$display: ${buttons.joinToString("")}")
        }
        return buttonPatterns.keys.sum()
    }

    override val part2Tests = listOf(
		Test(35332647, """
            [9] [*9] [/2] [1->9] [oct] [bksp]
        """.trimIndent()),
	)

    override fun part2(input: Input): Int {
        val input = input.first()
        val microwave = FancyMicrowave(input.split(" "))
        val buttonOperations = mutableMapOf<Pair<Int, FancyMicrowave.Button>, Int>()
        val buttonOperationQueue = arrayDequeOf<Pair<Int, FancyMicrowave.Button>>()
        microwave.buttons.forEach { button ->
            buttonOperationQueue.add(Pair(0, button))
        }
        while (buttonOperationQueue.isNotEmpty()) {
            val buttonOperation = buttonOperationQueue.removeFirst()
            val output = buttonOperations.computeIfAbsent(buttonOperation) { [display, button] ->
                microwave.simulate(display, button)
            }
            microwave.buttons
                .filterNot { button -> buttonOperations.containsKey(output to button) }
                .ifEmpty { continue }
                .forEach { button -> buttonOperationQueue.add(Pair(output, button)) }
        }
        return buttonOperations.values.distinct().sum()
    }

    object Part1 {
        @JvmStatic
        fun main() {
            if (testPart1()) {
                runPart1()
            }
        }
    }

    object Part2 {
        @JvmStatic
        fun main() {
            if (testPart2()) {
                runPart2()
            }
        }
    }
}
