import java.io.File

fun main() {
    val test = false

    val input = File( "input/day08/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day08.parseInput(input)
    val answer = day08.solvePart1(parsedInput)
    println(answer)
    val answer2 = day08.solvePart2(parsedInput)
    println(answer2)
}
