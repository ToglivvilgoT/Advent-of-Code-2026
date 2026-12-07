package day07

import kotlin.math.min

typealias inputType = MutableList<Pair<String, Pair<Char, Pair<List<Int>, List<String>>>>>

fun parseInput(input: String): inputType {
    val parsed = input
        .lines().map {
            val words = it.split(" ")
            words[0] to when (words[2][0]) {
                'a' -> 'a' to (words[3].split(",").map { it.toInt() } to listOf())
                'b' -> 'b' to (listOf<Int>() to listOf(words[3], words[5]))
                else -> 'c' to (words[2].split(",").map { it.toInt() } to listOf(words[4]))
            }
        }.toMutableSet()

    var prevSize = parsed.size - 1
    while (prevSize != parsed.size) {
        prevSize = parsed.size

        parsed += parsed
            .filter { it.second.first == 'c' }
            .map { it.second.second.second.first() to (it.second.first to (it.second.second.first.map { -it } to listOf(it.first))) }

        parsed
            .filter { it.second.first == 'c' }
            .forEach {
                parsed
                    .filter { it.second.first == 'c' }
                    .forEach { other ->
                        if (it.second.second.second.first() == other.first) {
                            val dx = it.second.second.first[0] + other.second.second.first[0]
                            val dy = it.second.second.first[1] + other.second.second.first[1]
                            parsed += it.first to ('c' to (listOf(dx, dy) to other.second.second.second))
                        }
                    }
            }

        parsed
            .filter { it.second.first == 'c' }
            .forEach {
                parsed
                    .filter { other -> other.second.first == 'b' && other.first == it.first }
                    .forEach { other ->
                        if (it.second.second.second.first() == other.second.second.second.first()) {
                            parsed += other.second.second.second.last() to (it.second.first to (it.second.second.first to listOf(
                                it.first
                            )))
                        }
                        if (it.second.second.second.first() == other.second.second.second.last()) {
                            parsed += other.second.second.second.first() to (it.second.first to (it.second.second.first to listOf(
                                it.first
                            )))
                        }
                    }
            }
    }

    return parsed.toMutableList()
}

fun solvePart1(input: inputType): Pair<Int, Int> {
    val instructions = ArrayList(input)
    val known = HashMap<String, Pair<Int, Int>>()

    for (iter in (0..instructions.size)) {
        while (!known.containsKey("SHOVEL")) {
            instructions.filter {
                when (it.second.first) {
                    'a' -> {
                        known[it.first] = Pair(it.second.second.first[0], it.second.second.first[1])
                        false
                    }
                    'b' -> {
                        if (it.second.second.second.all { known.containsKey(it) }) {
                            val p1 = known[it.second.second.second[0]]!!
                            val p2 = known[it.second.second.second[1]]!!
                            val pos = ((p1.first + p2.first) / 2) to ((p1.second + p2.second) / 2)
                            known[it.first] = pos
                            false
                        } else {
                            true
                        }
                    }
                    else -> {
                        val rel = it.second.second.second.first()
                        if (known.containsKey(rel)) {
                            val p = known[rel]!!
                            val pos = (p.first + it.second.second.first[0]) to (p.second + it.second.second.first[1])
                            known[it.first] = pos
                            false
                        } else {
                            true
                        }
                    }
                }
            }
        }
    }

    // part 2

    val minX = known.minBy { it.value.first }.value.first
    val maxX = known.maxBy { it.value.first }.value.first
    val minY = known.minBy { it.value.second }.value.second
    val maxY = known.maxBy { it.value.second }.value.second
    val sizeX = maxX - minX
    val sizeY = maxY - minY

    val map: MutableList<MutableList<Char>> = (0..120).map {
        (0..120).map {
            ' '
        }.toMutableList()
    }.toMutableList()

    known.forEach {
        val pos = it.value
        val x = min((pos.first - minX) * 120 / sizeX, 120)
        val y = min((pos.second - minY) * 120 / sizeY, 120)
        map[y][x] = 'O'
    }

    //println(map.joinToString(separator = "\n") { it.joinToString(separator = "") })

    return known["SHOVEL"]!!
}

fun solvePart2(input: inputType): Pair<Int, Int> {
    var instructions: inputType = ArrayList(input)
    val known = HashMap<String, Pair<Int, Int>>()

    for (iter in (0..instructions.size)) {
        while (!known.containsKey("X")) {
            println(instructions.size)
            println(instructions)
            instructions = instructions.filter {
                when (it.second.first) {
                    'a' -> {
                        known[it.first] = Pair(it.second.second.first[0], it.second.second.first[1])
                        false
                    }

                    'b' -> {
                        if (it.second.second.second.all { known.containsKey(it) }) {
                            val p1 = known[it.second.second.second[0]]!!
                            val p2 = known[it.second.second.second[1]]!!
                            val pos = ((p1.first + p2.first) / 2) to ((p1.second + p2.second) / 2)
                            known[it.first] = pos
                            false
                        }
                        else if (known.containsKey(it.first) && known.containsKey(it.second.second.second.first())) {
                            var x = known[it.first]!!.first
                            var y = known[it.first]!!.second
                            val dx = x - known[it.second.second.second.first()]!!.first
                            val dy = y - known[it.second.second.second.first()]!!.second
                            x += dx
                            y += dy
                            known[it.second.second.second.last()] = x to y
                            false
                        }
                        else if (known.containsKey(it.first) && known.containsKey(it.second.second.second.last())) {
                            var x = known[it.first]!!.first
                            var y = known[it.first]!!.second
                            val dx = x - known[it.second.second.second.last()]!!.first
                            val dy = y - known[it.second.second.second.last()]!!.second
                            x += dx
                            y += dy
                            known[it.second.second.second.first()] = x to y
                            false
                        }
                        else {
                            true
                        }
                    }

                    else -> {
                        val rel = it.second.second.second.first()
                        if (known.containsKey(rel)) {
                            val p = known[rel]!!
                            val pos = (p.first + it.second.second.first[0]) to (p.second + it.second.second.first[1])
                            known[it.first] = pos
                            false
                        } else {
                            true
                        }
                    }
                }
            }.toMutableList()
        }
    }

    return known["X"]!!
    /*
    var instructions: inputType = ArrayList(input)
    val known = HashMap<String, Pair<Int, Int>>()

    instructions = instructions.map {
        if (it.second.first == 'b') {
            it.first to ('b' to (listOf<Int>() to listOf(it.second.second.second[0], it.first, it.second.second.second[1])))
        } else {
            it
        }
    }.toMutableList()

    while (!known.containsKey("X")) {
        val instToAdd: inputType = ArrayList()
        instructions = instructions.filter {
            println(instructions.size)
            println(instructions)
            when (it.second.first) {
                'a' -> {
                    known[it.first] = Pair(it.second.second.first[0], it.second.second.first[1])
                    false
                }
                'b' -> {
                    val key1 = it.second.second.second.firstOrNull { known.containsKey(it) } ?: "not-a-key"
                    val key2 = it.second.second.second.asReversed().firstOrNull { known.containsKey(it) } ?: "not-a-key"
                    val p1 = known[key1]
                    val p2 = known[key2]
                    if (p1 != null && p2 != null && p1 != p2) {
                        val p1i = it.second.second.second.indexOf(key1)
                        val p2i = it.second.second.second.indexOf(key2)
                        val stepX = (p2.first - p1.first) / (it.second.second.second.size - p2i + p1i + 1)
                        val stepY = (p2.second - p1.second) / (it.second.second.second.size - p2i + p1i + 1)
                        var x = p1.first + stepX
                        var y = p1.second + stepY
                        for (key in it.second.second.second.drop(p1i + 1).dropLast(it.second.second.second.size - p2i)) {
                            known[key] = x to y
                            x += stepX
                            y += stepY
                        }
                        false
                    } else {
                        true
                    }
                }
                else -> {
                    val rel = it.second.second.second.first()
                    if (known.containsKey(rel)) {
                        val p = known[rel]!!
                        val pos = (p.first + it.second.second.first[0]) to (p.second + it.second.second.first[1])
                        known[it.first] = pos
                        false
                    } else {
                        true
                    }
                }
            }
        }.toMutableList()
        instructions += instToAdd

        /*
        var done = false
        for ((i, iItem) in instructions) {
            if (iItem.first == 'a' || iItem.first == 'c') {
                continue
            }

            val iL = iItem.second.second.first()
            val iR = iItem.second.second.last()

            for ((j, jItem) in instructions) {
                if (jItem.first == 'a' || jItem.first == 'c' || i == j) {
                    continue
                }

                val jL = jItem.second.second.first()
                val jR = jItem.second.second.last()

                if  (iL == jL) {
                    done = true
                    instructions.add("$i-$j" to ('b' to (listOf<Int>() to iItem.second.second.asReversed().dropLast(1) + jItem.second.second)))
                    instructions.remove(i to iItem)
                    instructions.remove(j to jItem)
                    break
                }
                if  (iL == jR) {
                    done = true
                    instructions.add("$i-$j" to ('b' to (listOf<Int>() to jItem.second.second.dropLast(1) + iItem.second.second)))
                    instructions.remove(i to iItem)
                    instructions.remove(j to jItem)
                    break
                }
                if  (iR == jL) {
                    done = true
                    instructions.add("$i-$j" to ('b' to (listOf<Int>() to iItem.second.second.dropLast(1) + jItem.second.second)))
                    instructions.remove(i to iItem)
                    instructions.remove(j to jItem)
                    break
                }
                if  (iR == jR) {
                    done = true
                    instructions.add("$i-$j" to ('b' to (listOf<Int>() to iItem.second.second.dropLast(1) + jItem.second.second.asReversed())))
                    instructions.remove(i to iItem)
                    instructions.remove(j to jItem)
                    break
                }
            }
            if (done) {
                break
            }
        }
         */
    }

    return known["X"]!!
     */
}
