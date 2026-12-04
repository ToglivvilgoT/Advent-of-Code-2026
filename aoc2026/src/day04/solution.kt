package day04

typealias inputType = List<String>;

fun parseInput(input: String): inputType {
    return input.lines()
}

fun solvePart1(input: inputType): Int {
    var answer = 0
    input.forEach {
        for (splitSize in 1..it.length) {
            val ref: MutableList<Char> = (1..splitSize).map { _ -> '?' }.toMutableList()
            var fit = true
            for (i in it.indices) {
                val refI = i % splitSize
                if (ref[refI] == '?' && it[i] != '?') {
                    ref[refI] = it[i]
                }
                if (it[i] != '?' && ref[refI] != it[i]) {
                    fit = false
                    break
                }
            }
            if (fit) {
                answer += splitSize
                break
            }
        }
    }
    return answer
}

fun solvePart2(input: inputType): Int {
    return solvePart1(listOf(input.joinToString(separator = "")))
}
