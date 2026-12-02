import java.io.File

fun main() {
    val test = true

    val input = File( "input/day02/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day02.parseInput(input)
    val answer = day02.solvePart1(parsedInput)
    println(answer)
    val answer2 = day02.solvePart2(parsedInput)
    println(answer2)
}
