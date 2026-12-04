fun main() {
    fun part1(input: List<String>): Int {
        var result = 0

        input.forEach { code ->
            for (i in code.indices) {
                val l = i + 1
                val instruction = MutableList(l) { '?' }
                var valid = true
                code.forEachIndexed { j, c ->
                    val pos = j % l
                    if (instruction[pos] == '?' || instruction[j % l] == c) {
                        if (c != '?') {
                            instruction[pos] = c
                        }
                    }
                    if (c != '?' && instruction[pos] != c) {
                        valid = false
                        return@forEachIndexed
                    }
                }

                if (valid) {
                    result += l
                    break
                }
            }
        }

        return result
    }

    fun part2(input: List<String>): Int {
        var result = 0

        val code = buildString {
            input.forEach { append(it) }
        }

        for (i in code.indices) {
            val l = i + 1
            val instruction = MutableList(l) { '?' }
            var valid = true
            code.forEachIndexed { j, c ->
                val pos = j % l
                if (instruction[pos] == '?' || instruction[j % l] == c) {
                    if (c != '?') {
                        instruction[pos] = c
                    }
                }
                if (c != '?' && instruction[pos] != c) {
                    valid = false
                    return@forEachIndexed
                }
            }

            if (valid) {
                result += l
                break
            }
        }

        return result
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day04_test")

    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day04")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
