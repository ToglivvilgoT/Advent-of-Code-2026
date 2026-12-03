package day03

import kotlin.math.min

typealias inputType = List<List<Boolean>>;

fun parseInput(input: String): inputType {
    return input.lines()
        .map { it.map { it == '#' } }
}

fun solvePart1(input: inputType): Int {
    var squares = 0
    for (startY in 0..<input.size) {
        for (startX in 0..<input[startY].size) {
            if (!input[startY][startX]) { continue }
            for (size in 1..<min(input.size - startY, input[startY].size - startX)) {
                val endX = startX + size
                val endY = startY + size
                if (!input[endY][startX]) { continue }
                if (!input[startY][endX] || !input[endY][endX]) { continue }
                squares += 1
            }
        }
    }
    return squares
}

fun solvePart2(input: inputType): Int {
    var squares = 0
    for (startY in 0..<input.size) {
        for (startX in 0..<input[startY].size) {
            if (!input[startY][startX]) { continue }
            for (sizeY in 0..<input.size-startY) {
                for (sizeX in 1..<input[startY].size-startX) {
                    val point1 = startX to startY
                    val point2 = startX + sizeX to startY + sizeY
                    val point3 = point2.first - sizeY to point2.second + sizeX
                    val point4 = startX - sizeY to startY + sizeX

                    if (input.getOrNull(point2.second)?.getOrNull(point2.first) != true) { continue }
                    if (input.getOrNull(point3.second)?.getOrNull(point3.first) != true) { continue }
                    if (input.getOrNull(point4.second)?.getOrNull(point4.first) != true) { continue }

                    //println("$point1, $point2, $point3, $point4")

                    squares += 1
                }
            }
        }
    }
    return squares
}
