package aoc2026

import AoCPuzzle
import util.Input

object Day02 : AoCPuzzle() {
    override val part1Tests = listOf(
        Test(6, """
            r
        """.trimIndent()),
		Test(16, """
            obbvb
        """.trimIndent()),
        Test(11, """
            roygbv
        """.trimIndent()),
        Test(30, """
            vbgyor
        """.trimIndent()),
        Test(35, """
            vvvvvv
        """.trimIndent()),
	)

    private val waypoints = "roygbv"

    private fun getWaypointForDistance(distance: Int): Char {
        return waypoints[distance % waypoints.length]
    }

    private data class Robot(var pos: Int = 0) {
        private val distanceCache = mutableMapOf<Pair<Char, Char>, Int>()

        val currentWaypoint: Char get() = getWaypointForDistance(pos)

        fun getDistanceTo(waypoint: Char): Int = distanceCache.getOrPut(getWaypointForDistance(pos) to waypoint) {
            val waypointDistanceFromRed = waypoints.indexOf(waypoint)
            val robotDistanceFromRed = pos % waypoints.length
            val distance = if (waypointDistanceFromRed == robotDistanceFromRed) {
                waypoints.length
            } else {
                ((waypointDistanceFromRed - robotDistanceFromRed) + waypoints.length) % waypoints.length
            }
            distance
        }

        fun moveTo(waypoint: Char) {
            val moveDistance = getDistanceTo(waypoint)
            pos += moveDistance
        }
    }

    override fun part1(input: Input): Int {
        val pattern = input.first()
        val robot = Robot()
        for (waypoint in pattern) {
            robot.moveTo(waypoint)
        }
        return robot.pos
    }

    override val part2Tests = listOf(
		Test(32, """
            rybryb
        """.trimIndent()),
        Test(33, """
            vrvbvg
        """.trimIndent()),
        Test(55, """
            groovyyoyo
        """.trimIndent()),
        Test(103, """
            roygbvroygbvroygbv
        """.trimIndent()),
	)

    override fun part2(input: Input): Int {
        val program = input.first()
        val mutableProgram = program.toCharArray().toMutableList()
        val robot = Robot()
        val rearrangedProgram = mutableListOf<Char>()
        while (mutableProgram.isNotEmpty()) {
            mutableProgram.sortByDescending { waypoint -> robot.getDistanceTo(waypoint) }
            val nextWaypoint = mutableProgram.removeFirst()
            rearrangedProgram.add(nextWaypoint)
            robot.moveTo(nextWaypoint)
        }
        println(String(rearrangedProgram.toCharArray()))
        return robot.pos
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
