import java.io.File

fun main() {
    val test = false

    val input = File( "input/day05/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day05.parseInput(input)
    val answer = day05.solvePart1(parsedInput)
    println(answer)
    val answer2 = day05.solvePart2(parsedInput)
    println(answer2)
}
