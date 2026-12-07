package day072

class Point(val x: Int, val y: Int) {
    constructor(pos: List<Int>) : this(pos[0], pos[1]) { }

    fun add(other: Point): Point {
        return Point(x + other.x, y + other.y)
    }

    fun sub(other: Point): Point {
        return Point(x - other.x, y - other.y)
    }

    fun half(): Point {
        return Point((x / 2), (y / 2))
    }

    fun negate(): Point {
        return Point(-x, -y)
    }

    override fun toString(): String {
        return "($x,$y)"
    }

    override fun hashCode(): Int {
        return (x to y).hashCode()
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Point) return false

        return x == other.x && y == other.y
    }
}

typealias PositionMap = MutableMap<String, Point>

interface Condition {
    fun isResolvable(positionMap: PositionMap): Boolean
    fun resolve(positionMap: PositionMap)
    fun tryResolve(positionMap: PositionMap): Boolean {
        val doResolve = isResolvable(positionMap)
        if (doResolve) {
            resolve(positionMap)
        }
        return doResolve
    }
}

class At(val name: String, val pos: Point) : Condition {
    override fun isResolvable(positionMap: PositionMap): Boolean {
        return true
    }

    override fun resolve(positionMap: PositionMap) {
        positionMap[name] = pos
    }
}

class Relative(val name: String, val offset: Point, val root: String) : Condition{
    override fun isResolvable(positionMap: PositionMap): Boolean {
        return positionMap.containsKey(name) || positionMap.containsKey(root)
    }

    override fun resolve(positionMap: PositionMap) {
        if (positionMap.containsKey(name)) {
            positionMap[root] = positionMap[name]!!.sub(offset)
        }
        else {
            positionMap[name] = positionMap[root]!!.add(offset)
        }
    }

    fun reverse(): Relative {
        return Relative(root, offset.negate(), name)
    }

    fun canCombineWith(other: Relative): Boolean {
        return name == other.root
    }

    fun combineWith(other: Relative): Relative {
        return Relative(other.name, offset.add(other.offset), root)
    }

    fun tryCombineWith(other: Relative): Relative? {
        return if (canCombineWith(other)) {
            combineWith(other)
        } else {
            null
        }
    }

    override fun hashCode(): Int {
        return Triple(name, offset, root).hashCode()
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Relative) return false
        return name == other.name && offset == other.offset && root == other.root
    }
}

class Between(val center: String, val edgeA: String, val edgeB: String) : Condition{
    val allPoints = listOf(center, edgeA, edgeB)

    override fun isResolvable(positionMap: PositionMap): Boolean {
        return allPoints.filter { positionMap.containsKey(it) }.size >= 2
    }

    override fun resolve(positionMap: PositionMap) {
        if (positionMap.containsKey(center) && positionMap.containsKey(edgeA)) {
            positionMap[edgeB] = positionMap[center]!!.add(positionMap[center]!!.sub(positionMap[edgeA]!!))
        }
        else if (positionMap.containsKey(center) && positionMap.containsKey(edgeB)) {
            positionMap[edgeA] = positionMap[center]!!.add(positionMap[center]!!.sub(positionMap[edgeB]!!))
        }
        else {
            positionMap[center] = positionMap[edgeA]!!.add(positionMap[edgeB]!!).half()
        }
    }

    fun compatibleWith(other: Relative): Boolean {
        return allPoints.filter { it == other.name || it == other.root }.size >= 2
    }

    fun combineWith(other: Relative): Relative {
        return if (center == other.name) {
            if (edgeA == other.root) {
                Relative(edgeB, other.offset, center)
            } else if (edgeB == other.root) {
                Relative(edgeA, other.offset, center)
            } else {
                throw Error("What? 1")
            }
        } else if (center == other.root) {
            if (edgeA == other.name) {
                Relative(edgeB, other.offset, center)
            } else if (edgeB == other.name) {
                Relative(edgeA, other.offset, center)
            } else {
                throw Error("What? 2")
            }
        } else {
            if (edgeA == other.name && edgeB == other.root) {
                Relative(center, other.offset.half(), edgeB)
            } else if (edgeB == other.name && edgeA == other.root) {
                Relative(center, other.offset.half(), edgeA)
            } else {
                throw Error("What? 3")
            }
        }
    }
}

typealias inputType = MutableList<Condition>

fun parseInput(input: String): inputType {
    val ats: MutableSet<At> = HashSet()
    val betweens: MutableSet<Between> = HashSet()
    val relatives: MutableSet<Relative> = HashSet()

    input.lines().forEach {
            val words = it.split(" ")
            val name = words[0]
            when (words[2][0]) {
                'a' -> ats.add(At(name, Point(words[3].split(",").map { it.toInt() })))
                'b' -> betweens.add(Between(name, words[3], words[5]))
                else -> relatives.add(Relative(name, Point(words[2].split(",").map { it.toInt() }), words[4]))
            }
        }

    var conditions = -1
    while (conditions != (ats.size + betweens.size + relatives.size)) {
        conditions = ats.size + betweens.size + relatives.size

        relatives += relatives.map { it.reverse() }

        betweens.forEach { between ->
            relatives.forEach { relative ->
                if (between.compatibleWith(relative)) {
                    relatives += between.combineWith(relative)
                }
            }
        }
    }

    return (ats + betweens + relatives).toMutableList()
}

fun solvePart1(input: inputType): Point {
    val instructions = ArrayList(input)
    val positionMap: PositionMap = HashMap()

    for (iter in (0..instructions.size)) {
        while (!positionMap.containsKey("SHOVEL")) {
            instructions.filter { !it.tryResolve(positionMap) }
        }
    }

    return positionMap["SHOVEL"]!!
}

fun solvePart2(input: inputType): Point {
    var instructions: inputType = ArrayList(input)
    val positionMap: PositionMap = HashMap()

    while (!positionMap.containsKey("X")) {
        println(instructions.size)
        println(instructions)
        instructions = instructions.filter { !it.tryResolve(positionMap) }.toMutableList()
    }

    return positionMap["X"]!!
}
