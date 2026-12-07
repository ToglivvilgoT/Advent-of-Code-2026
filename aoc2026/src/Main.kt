import java.io.File

fun main() {
    val test = false

    val input = File( "input/day07/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day072.parseInput(input)
    val answer = day072.solvePart1(parsedInput)
    println(answer)
    val answer2 = day072.solvePart2(parsedInput)
    println(answer2)
}
