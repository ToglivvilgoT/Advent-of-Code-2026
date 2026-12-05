package day05

import java.util.HashSet

enum class Button {
    APPEND, MUL, DIV, REPLACE, OCT, BACK_SPACE
}

typealias inputType = List<Pair<Button, List<Int>>>;

fun parseInput(input: String): inputType {
    return input
        .split(" ")
        .map {
            if (it[2] == ']') {
                Button.APPEND to listOf(it[1].digitToInt())
            } else if (it[1] == '*') {
                Button.MUL to listOf(it[2].digitToInt())
            } else if (it[1] == '/') {
                Button.DIV to listOf(it[2].digitToInt())
            } else if (it[1] == 'o') {
                Button.OCT to listOf()
            } else if (it[1] == 'b') {
                Button.BACK_SPACE to listOf()
            } else {
                Button.REPLACE to listOf(it[1].digitToInt(), it[4].digitToInt())
            }
        }
}

fun dfs(buttons: inputType, max_depth: Int, nums: MutableSet<Int>, current: Int) {
    if (nums.contains(current)) {
        return
    }
    nums.add(current)
    if (max_depth == 0) {
        return
    }

    for (button in buttons) {
        val next: Int = when (button.first) {
            Button.APPEND -> if (current == 0) button.second[0] else (current.toString() + button.second[0].toString()).toInt()
            Button.MUL -> current * button.second[0]
            Button.DIV -> current / button.second[0]
            Button.REPLACE -> current.toString().replace(button.second[0].toString(), button.second[1].toString()).toInt()
            Button.OCT -> current.toString(8).toInt()
            Button.BACK_SPACE -> (current.toString().dropLast(1).ifEmpty { "0" }).toInt()
        }
        if (next.toString().length <= 4) {
            dfs(buttons, max_depth - 1, nums, next)
        }
    }
}

fun solvePart1(input: inputType): Int {
    val set = HashSet<Int>()
    dfs(input, 3, set, 0)
    set.sorted().forEach { println(it )}
    return set.sum()
}

fun solvePart2(input: inputType): Int {
    val set = HashSet<Int>()
    dfs(input, 999999, set, 0)
    set.sorted().forEach { println(it )}
    return set.sum()
}
