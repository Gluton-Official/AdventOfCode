package aoc2026

import AoCPuzzle
import util.Input
import util.Vector2
import util.getOrNull
import util.minus
import util.plus

object Day03 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test(1, """
            #...#
            .....
            .....
            .....
            #...#
        """.trimIndent()),
        Test(1, """
            .#..#
            .....
            .....
            .#..#
            .....
        """.trimIndent()),
        Test(1, """
            .....
            .....
            .##..
            .##..
            .....
        """.trimIndent()),
        Test(1, """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent()),
        Test(2, """
            #..#
            .##.
            .##.
            #..#
        """.trimIndent()),
        Test(2, """
            #...#
            .....
            ..#.#
            .....
            #.#.#
        """.trimIndent()),
        Test(2, """
            #...#..
            .......
            ..#...#
            .......
            #...#..
            .......
            ..#...#
        """.trimIndent()),
        Test(2, """
            .##..
            .##.#
            .....
            #.##.
            ..##.
        """.trimIndent()),
        Test(5, """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """.trimIndent()),
        Test(30, """
            #####
            #####
            #####
            #####
            #####
        """.trimIndent()),
	)

    private enum class ForestTile {
        Ground,
        Tree;

        companion {
            fun fromChar(char: Char): ForestTile {
                return when (char) {
                    '.' -> Ground
                    '#' -> Tree
                    else -> throw IllegalArgumentException("Invalid forest tile: $char")
                }
            }
        }
    }

    override fun part1(input: Input): Int {
        val forest = input.map { line ->
            line.map { char ->
                ForestTile.fromChar(char)
            }
        }
        var squares = 0
        val topEdges = mutableMapOf<Pair<Int, Int>, MutableSet<Int>>()
        for ([rowIndex, row] in forest.withIndex()) {
            for ([columnIndex, tile] in row.withIndex()) {
                if (columnIndex == row.size - 1) continue
                if (tile == ForestTile.Tree) {
                    val leftCorner = columnIndex
                    for ([rightCorner, tile] in row.withIndex().toList().subList(leftCorner + 1, row.size)) {
                        if (tile == ForestTile.Tree) {
                            val topEdge = Pair(leftCorner, rightCorner)
                            val width = rightCorner - leftCorner
                            if (topEdges.contains(topEdge)) {
                                val topEdgeRows = topEdges[topEdge]!!
                                for (topEdgeRowIndex in topEdgeRows) {
                                    val height = rowIndex - topEdgeRowIndex
                                    if (height == width) {
                                        squares++
                                    }
                                }
                            }
                            val topEdgesIndexes = topEdges.getOrDefault(topEdge, mutableSetOf())
                            topEdgesIndexes.add(rowIndex)
                            topEdges[topEdge] = topEdgesIndexes
                        }
                    }
                }
            }
        }
        return squares
    }

    override val part2Tests = listOf(
		Test(1, """
            #...#
            .....
            .....
            .....
            #...#
        """.trimIndent()),
        Test(1, """
            .#...
            ....#
            .....
            #....
            ...#.
        """.trimIndent()),
        Test(1, """
            ..#..
            .....
            #...#
            .....
            ..#..
        """.trimIndent()),
        Test(1, """
            ....#..
            .......
            #......
            .......
            ......#
            .......
            ..#....
        """.trimIndent()),
        Test(6, """
            #..#..#
            .......
            .......
            #..#..#
            .......
            .......
            #..#..#
        """.trimIndent()),
        Test(6, """
            ..#....
            ....#..
            .#....#
            ...#...
            #....#.
            ..#....
            ....#..
        """.trimIndent()),
        Test(5, """
            #.###
            .##.#
            ##.##
            .#.#.
            .##.#
        """.trimIndent()),
        Test(196, """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
        """.trimIndent()),
	)

    override fun part2(input: Input): Int {
        val forest = input.map { line ->
            line.map { char ->
                ForestTile.fromChar(char)
            }
        }
        var squares = 0
        for ([rowIndex, outerRow] in forest.withIndex()) {
            for ([columnIndex, tile] in outerRow.withIndex()) {
                if (columnIndex == outerRow.size - 1) continue
                if (tile == ForestTile.Tree) {
                    val upperLeftCorner = Vector2(columnIndex, rowIndex)
                    for ([rowIndex, row] in forest.withIndex().toList().subList(rowIndex, forest.size)) {
                        for ([columnIndex, tile] in row.withIndex().toList().subList(columnIndex + 1, outerRow.size)) {
                            if (tile == ForestTile.Tree) {
                                val upperRightCorner = Vector2(columnIndex, rowIndex)
                                val offset = upperRightCorner - upperLeftCorner
                                val perpendicularOffset = Vector2(-offset.y, offset.x)
                                val lowerLeftCorner = upperLeftCorner + perpendicularOffset
                                if (forest.getOrNull(lowerLeftCorner) == ForestTile.Tree) {
                                    val diagonalOffset = offset + perpendicularOffset
                                    val lowerRightCorner = upperLeftCorner + diagonalOffset
                                    if (forest.getOrNull(lowerRightCorner) == ForestTile.Tree) {
                                        squares++
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return squares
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
