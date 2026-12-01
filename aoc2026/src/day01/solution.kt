package day01

typealias inputType = List<Int>;

fun parseInput(input: String): inputType {
    return input
        .split("\r\n")
        .map { it.toInt() }
}

fun solvePart1(input: inputType): Int {
    val parts = HashMap<Int, Int>()

    input.forEach { parts.compute(it) { _, v -> v?.inc() ?: 1 } }

    return parts.entries
        .sortedBy { it.value }
        .takeLast(3)
        .fold(1, { answer, curr -> answer * curr.key })
}

fun solvePart2(input: inputType): Int {
    val parts = HashMap<Int, Int>()

    input.forEach { parts.compute(it) { _, v -> v?.inc() ?: 1 } }

    return parts.entries
        .sortedBy { it.value }
        .take(3)
        .fold(1, { answer, curr -> answer * curr.key })
}
