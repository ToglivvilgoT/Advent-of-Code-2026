import java.io.File

fun main() {
    val test = false

    val input = File( "input/day03/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day03.parseInput(input)
    val answer = day03.solvePart1(parsedInput)
    println(answer)
    val answer2 = day03.solvePart2(parsedInput)
    println(answer2)
}
