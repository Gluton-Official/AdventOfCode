package aoc2026

import AoCPuzzle
import com.sun.jndi.ldap.LdapPoolManager.trace
import util.Direction
import util.Input
import util.Position
import util.associateWithNotNull
import util.forEach2D
import util.forEach2DIndexed
import util.get
import util.getOrNull
import util.map2DIndexed
import util.mapValuesNotNull
import util.set
import util.sumOf2D
import util.sumOf2DIndexed
import kotlin.collections.forEach
import kotlin.collections.sorted

object Day09 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test(290521L, """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent()),
        Test(50104L, """
            ...
            .#.
            ...
        """.trimIndent()),
        Test(1853455L, """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """.trimIndent()),
	)

    private enum class Trace(val symbol: Char, val basePrintTime: Long, val connectionDirections: List<Direction>) {
        Obstruction('#', 0, []),
        Damaged('.', 0, Direction.entries),
        Vertical('|', 2, [Direction.North, Direction.South]),
        Horizontal('-', 3, [Direction.West, Direction.East]),
        TopLeftCorner('F', 5, [Direction.South, Direction.East]),
        TopRightCorner('7', 7, [Direction.West, Direction.South]),
        BottomLeftCorner('L', 11, [Direction.North, Direction.East]),
        BottomRightCorner('J', 13, [Direction.West, Direction.North]);

        fun connectsTo(vararg traces: Pair<Direction, Trace>): Boolean = traces.all { [direction, trace] ->
            direction in connectionDirections && direction.opposite() in trace.connectionDirections
        }

        companion {
            operator fun invoke(symbol: Char): Trace = when (symbol) {
                '#' -> Obstruction
                '.' -> Damaged
                '|' -> Vertical
                '-' -> Horizontal
                'F' -> TopLeftCorner
                '7' -> TopRightCorner
                'L' -> BottomLeftCorner
                'J' -> BottomRightCorner
                else -> error("Unknown trace: $symbol")
            }

            fun findTraceBetween(traces: Map<Direction, Trace>): Trace? {
                if (traces.size < 2) return null
                var validConnections = traces.mapNotNull { [direction, trace] ->
                    direction.takeIf { it.opposite() in trace.connectionDirections }?.let { it to trace }
                }
                if (validConnections.isEmpty()) return null
                val validConnectionDirections = if (validConnections.count { [_, trace] -> trace != Damaged } == 2) {
                    validConnections.filter { [_, trace] -> trace != Damaged }.map { it.first }
                } else {
                    validConnections.map { it.first }
                }
                if (validConnectionDirections.size != 2) return null
                // TODO: handle 3-4 connection directions (more than 1 possible valid trace)
                return when (validConnectionDirections.sorted()) {
                    [Direction.North, Direction.South] -> Vertical
                    [Direction.East, Direction.West] -> Horizontal
                    [Direction.East, Direction.South] -> TopLeftCorner
                    [Direction.South, Direction.West] -> TopRightCorner
                    [Direction.North, Direction.East] -> BottomLeftCorner
                    [Direction.North, Direction.West] -> BottomRightCorner
                    else -> null
                }
            }
        }
    }

    private class Mainboard(val board: List<MutableList<Trace>>) {

        fun simpleRepair() {
            var foundRepair: Boolean
            do {
                foundRepair = false
                for (rowIndex in board.indices) {
                    for (columnIndex in board[rowIndex].indices) {
                        val position = Position(rowIndex, columnIndex)
                        val trace = board[position]
                        if (trace == Trace.Damaged) {
                            val orthogonalNeighbors = Direction.entries
                                .associateWithNotNull { direction -> board.getOrNull(position.offset(direction)) }
                            val replacement = Trace.findTraceBetween(orthogonalNeighbors)
                            if (replacement != null) {
                                board[position] = replacement
                                foundRepair = true
                            }
                        }
                    }
                }
            } while (foundRepair)
        }

        fun timeToPrint(): Long = board.sumOf2DIndexed { [rowIndex, columnIndex], trace ->
            (trace.basePrintTime * (1 + rowIndex + columnIndex * 1000))
        }

        override fun toString(): String = board.joinToString("\n") { row -> String(row.map { it.symbol }.toCharArray()) }

        companion {
            operator fun invoke(input: Input): Mainboard = Mainboard(input.map { row -> row.map { Trace(it) }.toMutableList() })
        }
    }

    override fun part1(input: Input): Long {
        val board = Mainboard(input)
        println(board)
        board.simpleRepair()
        println("Resulting board:")
        println(board)
        return board.timeToPrint()
    }

    override val part2Tests = listOf(
        Test(662985L, """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent()),
        Test(2663193L, """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """.trimIndent()),
	)

    override fun part2(input: Input): Int {
        return 0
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
