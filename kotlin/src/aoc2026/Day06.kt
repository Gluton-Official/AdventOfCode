package aoc2026

import AoCPuzzle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import util.Input
import util.Position
import util.Vector2
import util.expandToContain
import util.lengthInclusive
import util.minus
import util.notEmptyOrNull
import util.plus
import util.toGridString
import util.width

object Day06 : AoCPuzzle() {
    override val part1Tests = listOf(
		Test(6, """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """.trimIndent()),
	)

    private fun buildGraph(lights: List<Pair<Int, List<Int>>>): Map<Int, Set<Int>> {
        val lightGraph = mutableMapOf<Int, MutableSet<Int>>()
        lights.forEach { [light, connections] ->
            lightGraph.compute(light) { _, connectionsSet ->
                connectionsSet?.apply { addAll(connections) } ?: connections.toMutableSet()
            }
            connections.forEach { connection ->
                lightGraph.compute(connection) { _, connectionsSet ->
                    connectionsSet?.apply { add(light) } ?: mutableSetOf(light)
                }
            }
        }
        return lightGraph
    }

    private fun printMatrix(matrix: List<List<Any?>>) {
        println(buildString {
            appendLine((1..<matrix.width).joinToString("  ", "   "))
            matrix.forEachIndexed { rowIndex, row ->
                if (rowIndex != 0) {
                    append("$rowIndex  ")
                    appendLine(row.drop(1).joinToString("  ") { value -> value?.toString() ?: "∞" })
                }
            }
        })
    }

    /** Floyd-Warshall algorithm */
    private fun buildDistanceMatrix(lightGraph: Map<Int, Set<Int>>): List<List<Int?>> {
        val maxId = lightGraph.keys.max()
        val distances = List(maxId + 1) {
            MutableList<Int?>(maxId + 1) { null }
        }
        for (light in lightGraph.keys) {
            distances[light][light] = 0
        }
        for ([light, connections] in lightGraph.entries) {
            for (connection in connections) {
                distances[light][connection] = 1
            }
        }
        for (k in 1..maxId) {
            for (i in 1..maxId) {
                for (j in 1..maxId) {
                    if (distances[i][j] == null && distances[i][k] != null && distances[k][j] != null) {
                        distances[i][j] = distances[i][k]!! + distances[k][j]!!
                    } else if (distances[i][j] != null && distances[i][k] != null && distances[k][j] != null) {
                        distances[i][j] = minOf(distances[i][j]!!, distances[i][k]!! + distances[k][j]!!)
                    }
                }
            }
        }
        return distances
    }

    override fun part1(input: Input): Int {
        val lights = input.map { instruction ->
            instruction.split('-').let {
                it[0].toInt() to it[1].split(',').map { it.toInt() }
            }
        }
        val lightGraph = buildGraph(lights)
        val distances = buildDistanceMatrix(lightGraph)

        val totalDistances = distances.withIndex().drop(1)
            .associate { [light, connectionDistances] ->
                val totalDistance = connectionDistances.drop(1).sumOf { it ?: 0 }
                light to totalDistance
            }
            .filterNot { it.value == 0 }
        val smallestDistances = totalDistances.entries.sortedBy { it.value }
        return smallestDistances.first().key
    }

    override val part2Tests = listOf(
		Test("12,22", """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """.trimIndent()),
	)

    private fun buildAdjacencyMatrix(lightGraph: Map<Int, Set<Int>>): List<List<Int?>> {
        val maxId = lightGraph.keys.max()
        val matrix = List(maxId + 1) {
            MutableList<Int?>(maxId + 1) { null }
        }
        for (light in lightGraph.keys) {
            matrix[light][light] = 0
        }
        for ([light, connections] in lightGraph.entries) {
            for (connection in connections) {
                matrix[light][connection] = 1
            }
        }
        return matrix
    }

    private fun matrixToGridPoints(matrix: List<List<Int?>>): Map<Int, Position>? {
        val nodesByDegreesDescending = matrix.indices.drop(1).sortedByDescending { row ->
            val degrees = matrix[row].count { it != null && it > 0 }
            if (degrees > 4) error("Light $row has more than 4 connections")
            degrees
        }
        val coords = mutableMapOf<Int, Position>()
        val gridPoints = mutableSetOf<Position>()

        fun isValid(id: Int, position: Position): Boolean {
            val orthogonalNeighbors = position.orthogonalNeighbors()
            for ([otherId, otherPosition] in coords) {
                val areAdjacent = otherPosition in orthogonalNeighbors
                val areConnected = (matrix[id][otherId] ?: 0) > 0

                if (areAdjacent != areConnected) return false
            }
            return true
        }

        fun backtrack(index: Int): Boolean {
            if (index == nodesByDegreesDescending.size) return true
            val id = nodesByDegreesDescending[index]
            println("$index: $id")
            Thread.sleep(10)

            val neighbors = matrix.indices
                .mapNotNull { if ((matrix[id][it] ?: 0) > 0) coords[it] else null }

            val candidates =
                neighbors.notEmptyOrNull()
                    ?.map { position -> position.orthogonalNeighbors().toSet() }
                    ?.reduce { acc, positions -> acc.intersect(positions) }
                    ?.subtract(gridPoints)
                    ?: gridPoints.notEmptyOrNull()
                        ?.flatMap { position -> position.orthogonalNeighbors() }
                        ?.subtract(gridPoints)
                        ?: setOf(Position(0, 0))

            for (position in candidates) {
//                if (!isValid(id, position)) {
//                    println("$index: $id - invalid")
//                    continue
//                }

                coords[id] = position
                gridPoints.add(position)
                if (backtrack(index + 1)) {
                    println("$index: $id - success")
                    return true
                }
                gridPoints.remove(position)
                coords.remove(id)
            }
            println("$index: $id - failed")
            return false
        }

        return if (backtrack(0)) coords else null
    }

    private fun buildGrid(gridPoints: Map<Int, Position>): Pair<List<List<Int?>>, Vector2<Int>> {
        var xRange = IntRange(0, 0)
        var yRange = IntRange(0, 0)
        for ([_, point] in gridPoints) {
            xRange = xRange.expandToContain(point.column)
            yRange = yRange.expandToContain(point.row)
        }
        val xOffset = -xRange.first
        val yOffset = -yRange.first
        val grid = List(yRange.lengthInclusive) {
            MutableList<Int?>(xRange.lengthInclusive) { null }
        }
        for ([id, point] in gridPoints) {
            grid[point.row + yOffset][point.column + xOffset] = id
        }
        return grid to Vector2(xOffset, yOffset)
    }

    private fun createGridOffset(gridPoints: Map<Int, Position>, referencePoints: Map<Int, Position>): Vector2<Int> {
        return referencePoints.entries.fold(null) { acc, [referenceLightId, referencePoint] ->
            val coord = gridPoints[referenceLightId] ?: error("Unable to find grid point for reference point $referenceLightId")
            println("$referenceLightId: $coord (ref: $referencePoint)")
            val offset = referencePoint.asVector() - coord.asVector()
            when (acc) {
                null -> offset
                offset -> acc
                else -> error("Grid offset is not consistent")
            }
        } ?: Vector2(0, 0)
    }

    override fun part2(input: Input, vararg args: Any): String {
        val lights = input.map { instruction ->
            instruction.split('-').let {
                it[0].toInt() to it[1].split(',').map { it.toInt() }
            }
        }
        val [lightCoordsArg, targetLightArg] = args.toList()
        val lightCoords = (lightCoordsArg as Map<Int, String>).mapValues { [_, value] ->
            value.split(',').map(String::toInt).let { [y, x] -> Position(y, x) }
        }
        val targetLight = targetLightArg as Int
        val lightGraph = buildGraph(lights)
        val adjacencyMatrix = buildAdjacencyMatrix(lightGraph)
        val gridPoints = matrixToGridPoints(adjacencyMatrix) ?: error("Unable to compute grid points")
        (gridPoints as MutableMap<Int, Position>).remove(0)
        val transposedGridPoints = gridPoints.mapValues { [_, point] -> Position(point.column, point.row) }
        val [grid, indexOffset] = buildGrid(transposedGridPoints)
        grid.toGridString(rowSeparator = '|', columnSeparator = "--").println()
        val offset = createGridOffset(transposedGridPoints, lightCoords)
        println(offset)
//        val targetLightPosition = grid.positionOf(targetLight) ?: error("Unable to find target light position")
        val targetLightPosition = transposedGridPoints[targetLight] ?: error("Unable to find target light position")
        println(targetLightPosition)
        val targetLightCoords = targetLightPosition.asVector() + offset
        return "${targetLightCoords.y},${targetLightCoords.x}"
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
            val testLightCoords = mapOf(
                1 to "11,20",
                2 to "10,22",
                3 to "12,20",
            )
            val testTargetLight = 7
            if (testPart2(testLightCoords, testTargetLight)) {
                val lightCoords = mapOf(
                    1 to "47,30",
                    2 to "29,59",
                    3 to "56,35",
                )
                val targetLight = 2026
                runPart2(lightCoords, targetLight)
            }
        }
    }
}
