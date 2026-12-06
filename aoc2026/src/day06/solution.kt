package day06

import kotlin.collections.ArrayDeque
import kotlin.collections.ArrayList
import kotlin.collections.HashMap
import kotlin.collections.HashSet
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.math.sqrt

typealias inputType = HashMap<Int, MutableList<Int>>;

fun parseInput(input: String): inputType {
    val lines = input.lines()
    val lights = HashMap<Int, MutableList<Int>>()

    for (line in lines) {
        val (first, seconds) = line.split("-")
        val node1 = first.toInt()
        for (second in seconds.split(",")) {
            val node2 = second.toInt()
            if (!lights.contains(node1)) {
                lights[node1] = ArrayList()
            }
            if (!lights.contains(node2)) {
                lights[node2] = ArrayList()
            }
            lights[node1]!!.add(node2)
            lights[node2]!!.add(node1)
        }
    }

    return lights
}

fun bfs(input: inputType, corners: List<Int>): Int {
    val visited = HashSet<Int>()
    val queue: ArrayDeque<Int> = ArrayDeque<Int>()
    corners.forEach { visited.add(it); queue.add(it) }

    while (true) {
        val next = queue.removeFirst()
        for (neighbour in input[next]!!) {
            if (visited.contains(neighbour)) {
                continue
            }

            visited.add(neighbour)
            queue.add(neighbour)
        }

        if (queue.isEmpty()) {
            return next
        }
    }
}

fun solvePart1(input: inputType): Int {
    return bfs(input, input.entries.filter({ it.value.size == 2 }).map { it.key })
}

fun bfs2(input: inputType, start: Int, end: Int): Int {
    val visited = HashSet<Int>()
    val queue: ArrayDeque<Pair<Int, Int>> = ArrayDeque()
    visited.add(start)
    queue.add(start to 0)

    while (queue.isNotEmpty()) {
        val next = queue.removeFirst()

        if (next.first == end) {
            return next.second
        }

        for (neighbour in input[next.first]!!) {
            if (visited.contains(neighbour)) {
                continue
            }

            visited.add(neighbour)
            queue.add(neighbour to next.second + 1)
        }
    }

    println("WE ARE COOKED")
    return -1
}

fun inRange(x: Int, y: Int, dist: Int): Set<Pair<Int, Int>> {
    val set = HashSet<Pair<Int, Int>>()

    for (dx in -dist..dist) {
        set.add(x + dx to y + (dist - dx.absoluteValue))
        set.add(x + dx to y - (dist - dx.absoluteValue))
    }

    return set
}

fun solvePart2(input: inputType): Int {
    val sideLen = sqrt(input.size.toDouble()).roundToInt()

    val corners = input.entries.filter({ it.value.size == 2 }).map { it.key }

    for (i in corners.indices) {
        val root = corners[i]
        val (x, y) = corners.sortedBy {
            bfs2(input, root, it)
        }.drop(1).dropLast(1)

        val distRoot1 = bfs2(input, root, 1)
        val distX1 = bfs2(input, x, 1)
        val distY1 = bfs2(input, y, 1)
        val x1 = (distRoot1 + distY1 - sideLen + 1) / 2
        val y1 = (distRoot1 + distX1 - sideLen + 1) / 2

        val distRoot2 = bfs2(input, root, 2)
        val distX2 = bfs2(input, x, 2)
        val distY2 = bfs2(input, y, 2)
        val x2 = (distRoot2 + distY2 - sideLen + 1) / 2
        val y2 = (distRoot2 + distX2 - sideLen + 1) / 2

        val distRoot3 = bfs2(input, root, 3)
        val distX3 = bfs2(input, x, 3)
        val distY3 = bfs2(input, y, 3)
        val x3 = (distRoot3 + distY3 - sideLen + 1) / 2
        val y3 = (distRoot3 + distX3 - sideLen + 1) / 2

        val distRoot2026 = bfs2(input, root, 2026)
        val distX2026 = bfs2(input, x, 2026)
        val distY2026 = bfs2(input, y, 2026)
        val x2026 = (distRoot2026 + distY2026 - sideLen + 1) / 2
        val y2026 = (distRoot2026 + distX2026 - sideLen + 1) / 2

        val dx1 = 47 - x1
        val dy1 = 30 - y1
        val dx2 = 29 - x2
        val dy2 = 59 - y2
        val dx3 = 56 - x3
        val dy3 = 35 - y3

        if (dx1 == dx2 && dx2 == dx3 && dy1 == dy2 && dy2 == dy3) {
            println("$x2026,$y2026")
        }

        val dx12 = 30 - x1
        val dy12 = 47 - y1
        val dx22 = 59 - x2
        val dy22 = 29 - y2
        val dx32 = 35 - x3
        val dy32 = 56 - y3

        if (dx12 == dx22 && dx22 == dx32 && dy12 == dy22 && dy22 == dy32) {
            println("${y2026+dy12},${x2026+dx12}")
        }
    }

    return 2
}
