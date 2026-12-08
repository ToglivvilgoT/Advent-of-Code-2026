package day08

class Input(val seed: String, val start: Int, val length: Int) {
    val end = start + length
}

typealias inputType = Input;

fun parseInput(input: String): inputType {
    val (seed, start, length) = input.lines()
    val seed2 = seed.split(": ").last()
    val start2 = start.split(":").last().removePrefix(" ").toInt()
    val length2 = length.split(":").last().removePrefix(" ").toInt()
    return Input(seed2, start2, length2)
}

fun solvePart1(input: inputType): String {
    var seq = input.seed
    var i = 1;
    while (input.end > seq.length) {
        seq += seq.substring(i - 1, 2 * i - 1).reversed()
        i++
    }
    return seq.substring(input.start - 1, input.end - 1)
}

fun stepValue(step: Long, seed: String): Long {
    return ((step + 1) * step) / 2 + seed.length
}

fun findStep(index: Long, seed: String): Long {
    var n = 0L
    while (true) {
        val stepValue = stepValue(n, seed)
        if (stepValue > index) {
            return n
        }
        n++
    }
}

fun findChar(index: Long, seed: String): Char {
    if (seed.indices.contains(index)) {
        return seed[index.toInt()]
    }

    val step = findStep(index, seed)
    if (step == 0L) throw Error("should not happen 1")

    val stepValue = stepValue(step, seed)
    val prevStepValue = stepValue(step-1L, seed)

    val currIndex = index - prevStepValue
    val nextIndex = (step-1L)*2L - currIndex
    return findChar(nextIndex, seed)
}

fun solvePart2(input: inputType): String {
    var password = ""
    for (i in (100000000000000L + input.start.toLong()-1L..100000000000000L + input.end.toLong()-2L)) {
        password += findChar(i, input.seed)
    }
    return password
}
