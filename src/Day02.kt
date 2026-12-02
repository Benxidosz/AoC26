fun main() {
    fun part1(input: List<String>): Int {
        val pattern = "roygbv"
        var currentPattern = "oygbvr"

        return input[0].fold(0) { acc, it ->
            val distance = currentPattern.indexOf(it) + 1
            currentPattern = pattern.takeLast(pattern.length - pattern.indexOf(it) - 1) + pattern.take(pattern.indexOf(it) + 1)
            acc + distance
        }
    }

    fun part2(input: List<String>): Int {
        val pattern = "roygbv"
        var currentPattern = "oygbvr"

        val instructionMap = mutableMapOf<Char, Int>()

        input[0].forEach {
            instructionMap[it] = instructionMap.getOrDefault(it, 0) + 1
        }

        val instructions = instructionMap.keys.toMutableList()
        val reorderedProgram = StringBuilder().run {
            while (instructions.isNotEmpty()) {
                val nextInstruction = instructions.maxBy {
                    currentPattern.indexOf(it)
                }
                instructions.remove(nextInstruction)
                currentPattern = pattern.takeLast(pattern.length - pattern.indexOf(nextInstruction) - 1) + pattern.take(pattern.indexOf(nextInstruction) + 1)
                repeat(instructionMap.getOrDefault(nextInstruction, 0)) {
                    append(nextInstruction)
                }
            }

            toString()
        }

        currentPattern = "oygbvr"

        return reorderedProgram.fold(0) { acc, it ->
            val distance = currentPattern.indexOf(it) + 1
            currentPattern = pattern.takeLast(pattern.length - pattern.indexOf(it) - 1) + pattern.take(pattern.indexOf(it) + 1)
            acc + distance
        }
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day02_test")

    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day02")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
