package day02

typealias inputType = String;

fun parseInput(input: String): inputType {
    return input
}

fun solvePart1(input: inputType): Int {
    val ref = "roygbv"
    var total = 0
    for (instruction in input) {
        do {
            total += 1
        } while (ref[total%6] != instruction)
    }
    return total
}

fun solvePart2(input: inputType): Int {
    val r = input.count { it == 'r' }
    val o = input.count { it == 'o' }
    val y = input.count { it == 'y' }
    val g = input.count { it == 'g' }
    val b = input.count { it == 'b' }
    val v = input.count { it == 'v' }
    val sb = StringBuilder();
    for (par in listOf(Pair('r', r), Pair('v', v),Pair('b', b),Pair('g', g),Pair('y', y),Pair('o', o))) {
        for (i in (1..par.second)) {
            sb.append(par.first)
        }
    }
    return solvePart1(sb.toString())
}
