import java.io.File

fun main() {
    val test = false

    val input = File( "input/day04/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day04.parseInput(input)
    val answer = day04.solvePart1(parsedInput)
    println(answer)
    val answer2 = day04.solvePart2(parsedInput)
    println(answer2)
}
