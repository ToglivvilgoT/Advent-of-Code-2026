import java.io.File

fun main() {
    val test = false

    val input = File( "input/day01/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day01.parseInput(input)
    val answer = day01.solvePart1(parsedInput)
    println(answer)
    val answer2 = day01.solvePart2(parsedInput)
    println(answer2)
}
