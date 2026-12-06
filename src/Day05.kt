fun main() {
    val instructionMap = mapOf(
        "oct" to { n: Int ->
            n.toString(8).toInt()
        },
        "bksp" to { n: Int ->
            n / 10
        }
    )
    
    fun parseInput(input: List<String>): List<(Int) -> Int> =
        input[0].replace("[", "").replace("]", "").split(" ").map { instruction ->
            instructionMap.getOrElse(instruction) {
                if (instruction.contains("->")) {
                    val (a, b) = instruction.split("->")
                    return@getOrElse { n: Int ->
                        n.toString().replace(a, b).toInt()
                    }
                }
                val op = instruction[0]
                if (!op.isDigit()) {
                    val a = instruction.takeLast(instruction.length - 1).toInt()
                    return@getOrElse { n: Int ->
                        when (op) {
                            '*' -> n * a
                            '/' -> n / a
                            else -> 0
                        }
                    }
                }
                return@getOrElse { n: Int ->
                    n * 10 + instruction.toInt()
                }
            }
        }

    fun part1(input: List<String>): Int {
        val instructions = parseInput(input)
        
        val numbers = mutableSetOf(0)
        repeat(3) {
            numbers.toList().forEach { n -> 
                instructions.forEach { instruction ->
                    numbers.add(instruction(n))
                }
            }
        }
        return numbers.sum()
    }

    fun part2(input: List<String>): Int {
        val instructions = parseInput(input)
        
        val open = mutableListOf(0)
        val close = mutableSetOf<Int>()
        while (open.isNotEmpty()) {
            val n = open.removeFirst()
            if (n / 10000 == 0) {
                close.add(n)
            }
            instructions.forEach { 
                val next = it(n)
                if (next !in close && next !in open && next / 10000 == 0) {
                    open.add(next)
                }
            }
        }
        return close.sum()
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day05_test")

    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day05")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
