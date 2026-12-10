import java.io.File

fun main() {
    val test = false

    val input = File( "input/day10/${if (test) "test" else "real"}.txt").readText()
    val parsedInput = day10.parseInput(input)
    val answer = day10.solvePart1(parsedInput)
    println(answer)
    val answer2 = day10.solvePart2(parsedInput)
    println(answer2)
}
/*
45164500992
28
25
31
84
520
947856000


28
25
31
84
519
*/