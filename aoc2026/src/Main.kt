import java.io.File

fun main() {
    val test = false

    val input = File( "input/day09/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day09.parseInput(input)
    val answer = day09.solvePart1(parsedInput)
    println(answer)
    val answer2 = day09.solvePart2(parsedInput)
    println(answer2)
}
