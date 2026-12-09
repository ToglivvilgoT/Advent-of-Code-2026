package day09

enum class Trace {
    UNKNOWN, BLOCKAGE, HORIZONTAL, VERTICAL, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;

    fun directions(): List<Direction> {
        return when (this) {
            UNKNOWN -> listOf()
            BLOCKAGE -> listOf()
            HORIZONTAL -> listOf(Direction.LEFT, Direction.RIGHT)
            VERTICAL -> listOf(Direction.UP, Direction.DOWN)
            TOP_LEFT -> listOf(Direction.UP, Direction.LEFT)
            TOP_RIGHT -> listOf(Direction.UP, Direction.RIGHT)
            BOTTOM_LEFT -> listOf(Direction.DOWN, Direction.LEFT)
            BOTTOM_RIGHT -> listOf(Direction.DOWN, Direction.RIGHT)
        }
    }

    fun score(): Int {
        return when (this) {
            UNKNOWN -> 0
            BLOCKAGE -> 0
            VERTICAL -> 2
            HORIZONTAL -> 3
            BOTTOM_RIGHT -> 5
            BOTTOM_LEFT -> 7
            TOP_RIGHT -> 11
            TOP_LEFT -> 13
        }
    }

    override fun toString(): String {
        return when (this) {
            UNKNOWN -> "."
            BLOCKAGE -> "#"
            HORIZONTAL -> "-"
            VERTICAL -> "|"
            TOP_LEFT -> "J"
            TOP_RIGHT -> "L"
            BOTTOM_LEFT -> "7"
            BOTTOM_RIGHT -> "F"
        }
    }

    companion object {
        fun fromDirs(dirs: List<Direction>): Trace {
            if (dirs.size == 2) {
                val left = dirs.contains(Direction.LEFT)
                val right = dirs.contains(Direction.RIGHT)
                val up = dirs.contains(Direction.UP)
                val down = dirs.contains(Direction.DOWN)

                return when {
                    left && right -> HORIZONTAL
                    up && down -> VERTICAL
                    up && right -> TOP_RIGHT
                    up && left -> TOP_LEFT
                    down && left -> BOTTOM_LEFT
                    down && right -> BOTTOM_RIGHT
                    else -> throw Error("shouldn't happen here 2")
                }
            }
            throw Error("shouldn't happen here 1")
        }
    }
}

typealias inputType = MutableList<MutableList<Trace>>;

fun parseInput(input: String): inputType {
    return input.lines().map { line ->
        line.map {
            when (it) {
                '.' -> Trace.UNKNOWN
                '#' -> Trace.BLOCKAGE
                '|' -> Trace.VERTICAL
                '-' -> Trace.HORIZONTAL
                'J' -> Trace.TOP_LEFT
                'F' -> Trace.BOTTOM_RIGHT
                'L' -> Trace.TOP_RIGHT
                '7' -> Trace.BOTTOM_LEFT
                else -> throw Error("unknown char at parsing")
            }
        }.toMutableList()
    }.toMutableList()
}

enum class Status {
    CANT, CAN, MUST
}

enum class Direction {
    LEFT, RIGHT, UP, DOWN;

    fun delta(): Pair<Int, Int> {
        return when (this) {
            LEFT -> (-1) to 0
            RIGHT -> 1 to 0
            UP -> 0 to (-1)
            DOWN -> 0 to 1
        }
    }
}

fun placeForced(input: inputType) {
    var changed = true
    while(changed) {
        changed = false
        for (y in input.indices) {
            for (x in input[y].indices) {
                if (input[y][x] != Trace.UNKNOWN) {
                    continue
                }

                val left = when(input.getOrNull(y)?.getOrNull(x - 1)) {
                    Trace.HORIZONTAL, Trace.TOP_RIGHT, Trace.BOTTOM_RIGHT -> Status.MUST
                    Trace.BLOCKAGE, Trace.TOP_LEFT, Trace.BOTTOM_LEFT, Trace.VERTICAL, null -> Status.CANT
                    Trace.UNKNOWN -> Status.CAN
                }
                val right = when(input.getOrNull(y)?.getOrNull(x + 1)) {
                    Trace.HORIZONTAL, Trace.TOP_LEFT, Trace.BOTTOM_LEFT -> Status.MUST
                    Trace.BLOCKAGE, Trace.BOTTOM_RIGHT, Trace.TOP_RIGHT, Trace.VERTICAL, null -> Status.CANT
                    Trace.UNKNOWN -> Status.CAN
                }
                val up = when(input.getOrNull(y - 1)?.getOrNull(x)) {
                    Trace.VERTICAL, Trace.BOTTOM_RIGHT, Trace.BOTTOM_LEFT -> Status.MUST
                    Trace.BLOCKAGE, Trace.TOP_LEFT, Trace.TOP_RIGHT, Trace.HORIZONTAL, null -> Status.CANT
                    Trace.UNKNOWN -> Status.CAN
                }
                val down = when(input.getOrNull(y + 1)?.getOrNull(x)) {
                    Trace.VERTICAL, Trace.TOP_RIGHT, Trace.TOP_LEFT -> Status.MUST
                    Trace.BLOCKAGE, Trace.BOTTOM_RIGHT, Trace.BOTTOM_LEFT, Trace.HORIZONTAL, null -> Status.CANT
                    Trace.UNKNOWN -> Status.CAN
                }

                val sides = listOf(Direction.RIGHT to right, Direction.LEFT to left, Direction.UP to up, Direction.DOWN to down)
                val musts = sides.filter { (dir, status) -> status == Status.MUST }
                val cans = sides.filter { (dir, status) -> status == Status.CAN }

                if (musts.size == 2) {
                    input[y][x] = Trace.fromDirs(musts.map { (dir, status) -> dir })
                    changed = true
                }
                else if (musts.size + cans.size == 2)  {
                    input[y][x] = Trace.fromDirs((musts + cans).map { (dir, status) -> dir })
                    changed = true
                }
            }
        }
    }
}

fun getAnswer(input: inputType): Long {
    var answer = 0L
    for (y in input.indices) {
        val line = input[y]
        for (x in line.indices) {
            val trace = line[x]
            val factor = 1 + y + x * 1000
            val score = factor * trace.score()
            answer += score
            print(trace)
        }
        println()
    }
    return answer
}

fun solvePart1(input: inputType): Long {
    placeForced(input)
    return getAnswer(input)
}

fun isPathClosed(input: inputType, x: Int, y: Int, visited: MutableSet<Pair<Int, Int>>, start: Pair<Int, Int>): Boolean {
    var prevX = x
    var prevY = y
    var currX = x + start.first
    var currY = y + start.second
    visited.add(x to y)
    while (currX != x || currY != y) {
        val deltas = input[currY][currX].directions().map { it.delta() }
        if (deltas.isEmpty()) {
            return false
        }
        val next = deltas.map { (dx, dy) -> currX + dx to currY + dy }
            .first { (newX, newY) -> newX != prevX || newY != prevY}
        prevX = currX
        prevY = currY
        currX = next.first
        currY = next.second
        visited.add(currX to currY)
    }
    return true
}

fun areAllPathsValid(input: inputType): Boolean {
    val visited = HashSet<Pair<Int, Int>>()
    var closedPaths = 0

    for (y in input.indices) {
        for (x in input[y].indices) {
            if (visited.contains(x to y)) {
                continue
            }
            if (listOf(Trace.UNKNOWN, Trace.BLOCKAGE).contains(input[y][x])) {
                continue
            }
            val isClosed = input[y][x].directions().map { it.delta() }.map { isPathClosed(input, x, y, visited, it) }.first()
            if (isClosed) {
                closedPaths++
            }
        }
    }
    return closedPaths <= 1
}

fun isValid(input: inputType, x: Int, y: Int): Boolean {
    val left = when(input.getOrNull(y)?.getOrNull(x - 1)) {
        Trace.HORIZONTAL, Trace.TOP_RIGHT, Trace.BOTTOM_RIGHT -> Status.MUST
        Trace.BLOCKAGE, Trace.TOP_LEFT, Trace.BOTTOM_LEFT, Trace.VERTICAL, null -> Status.CANT
        Trace.UNKNOWN -> Status.CAN
    }
    val right = when(input.getOrNull(y)?.getOrNull(x + 1)) {
        Trace.HORIZONTAL, Trace.TOP_LEFT, Trace.BOTTOM_LEFT -> Status.MUST
        Trace.BLOCKAGE, Trace.BOTTOM_RIGHT, Trace.TOP_RIGHT, Trace.VERTICAL, null -> Status.CANT
        Trace.UNKNOWN -> Status.CAN
    }
    val up = when(input.getOrNull(y - 1)?.getOrNull(x)) {
        Trace.VERTICAL, Trace.BOTTOM_RIGHT, Trace.BOTTOM_LEFT -> Status.MUST
        Trace.BLOCKAGE, Trace.TOP_LEFT, Trace.TOP_RIGHT, Trace.HORIZONTAL, null -> Status.CANT
        Trace.UNKNOWN -> Status.CAN
    }
    val down = when(input.getOrNull(y + 1)?.getOrNull(x)) {
        Trace.VERTICAL, Trace.TOP_RIGHT, Trace.TOP_LEFT -> Status.MUST
        Trace.BLOCKAGE, Trace.BOTTOM_RIGHT, Trace.BOTTOM_LEFT, Trace.HORIZONTAL, null -> Status.CANT
        Trace.UNKNOWN -> Status.CAN
    }

    val trace = input[y][x]

    if (listOf(Trace.VERTICAL, Trace.TOP_LEFT, Trace.TOP_RIGHT).contains(trace)) {
        if (up == Status.CANT) {
            return false
        }
    }
    else if (up == Status.MUST) {
        return false
    }

    if (listOf(Trace.VERTICAL, Trace.BOTTOM_LEFT, Trace.BOTTOM_RIGHT).contains(trace)) {
        if (down == Status.CANT) {
            return false
        }
    }
    else if (down == Status.MUST) {
        return false
    }

    if (listOf(Trace.HORIZONTAL, Trace.BOTTOM_RIGHT, Trace.TOP_RIGHT).contains(trace)) {
        if (right == Status.CANT) {
            return false
        }
    }
    else if (right == Status.MUST) {
        return false
    }

    if (listOf(Trace.HORIZONTAL, Trace.BOTTOM_LEFT, Trace.TOP_LEFT).contains(trace)) {
        if (left == Status.CANT) {
            return false
        }
    }
    else if (left == Status.MUST) {
        return false
    }

    return true
}

fun copy(input: inputType): inputType {
    return input.map { line -> line.map { it }.toMutableList() }.toMutableList()
}

fun solvePart2CompleteSearch(input: inputType, depth: Int = 0): Long {
    // this takes like 15 minutes but it gives the answer so I guess epic win?
    if (input.sumOf { line -> line.count { it == Trace.UNKNOWN }} != 0) {
        placeForced(input)

        if (!areAllPathsValid(input)) {
            return -1L
        }

        for (y in input.indices) {
            val line = input[y]
            for (x in line.indices) {
                val trace = line[x]
                if (trace != Trace.UNKNOWN) {
                    continue
                }

                for (newTrace in listOf(Trace.HORIZONTAL, Trace.VERTICAL, Trace.TOP_LEFT, Trace.TOP_RIGHT, Trace.BOTTOM_LEFT, Trace.BOTTOM_RIGHT)) {
                    input[y][x] = newTrace
                    if (depth == 0 && false) {
                        println(newTrace)
                        for (y in input.indices) {
                            for (x in input[y].indices) {
                                print(input[y][x])
                            }
                            println()
                        }
                    }
                    if (isValid(input, x, y)) {
                        if (depth < 10 || depth % 50 == 0) println("$depth - $newTrace - ($x, $y)")
                        if (depth == 0) println(newTrace)
                        val answer = solvePart2CompleteSearch(copy(input), depth + 1)
                        if (answer != -1L) {
                            return answer
                        }
                    }
                }
                return -1L
            }
        }

    }

    return getAnswer(input)
}

fun solvePart2(input: inputType): Long {
    return solvePart2CompleteSearch(input)
}
