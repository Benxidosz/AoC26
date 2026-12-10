fun main() {
    fun part1(input: List<String>): String {
        val seed = input[0].split(" ")[1]
        val start = input[1].split(" ")[2].toInt()
        val length = input[2].split(" ")[2].toInt()
        
        val minLength = start + length
        
        return buildString {
            append(seed)
            var step = 1
            while (this.length < minLength) {
                append(slice(step - 1 until 2 * step - 1).reversed())
                step++
            }
            step.println()
        }.slice(start - 1 until start - 1 + length)
    }

    fun part2(input: List<String>): String {
//        val seed = input[0].split(" ")[1]
//        val start = input[1].split(" ")[2].toInt()
//        val length = input[2].split(" ")[2].toInt()
//
//        val minLength = start + length
//
//        return buildString {
//            append(seed)
//            var step = 1
//            var currentLength = seed.length.toLong()
//            while (currentLength < minLength) {
//                append(take(step).reversed())
//                currentLength += step
//                val _ = removeRange(0, step++)
//                println("Progression: ${(currentLength.toFloat() / minLength.toFloat()) * 100.0f}%")
//            }
//        }
        return ""
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day08_test")
    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day08")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
