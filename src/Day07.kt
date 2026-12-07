import kotlin.collections.fold

fun main() {
    fun part1(input: List<String>): Int {
        val instructions = mutableMapOf<String, () -> IPos>()
            
        input.forEach{ it ->
            val split = it.split(" ")
            val key = split[0]
            val value = when (split.size) {
                4 -> {
                    {
                        val (x, y) = split[3].split(',').map { it.toInt() }
                        IPos(x, y)
                    }
                }
                5 -> {
                    {
                        val p = instructions.getOrDefault(split[4]) { IPos(0, 0) }()
                        val (x, y) = split[2].replace("+", "").split(',').map { it.toInt() }
                        p + IPos(x, y)
                    }
                }
                6 -> {
                    {
                        val p1 = instructions.getOrDefault(split[3]) { IPos(0, 0) }()
                        val p2 = instructions.getOrDefault(split[5]) { IPos(0, 0) }()
                        ((p2 - p1) / 2) + p1
                    }
                }
                else -> {
                    {
                        IPos(0, 0)
                    }
                }
            }
            instructions[key] = value
        }
        instructions["SHOVEL"]!!().println()
        return 0
    }

    fun part2(input: List<String>): Int {
        val instructionMap = mutableMapOf<String, MutableList<String>>()
        input.forEach { 
            val (key, value) = it.split(" is ")
            instructionMap.getOrPut(key) { mutableListOf() }.add(value)
        }
        
        val parameters = mutableSetOf<String>()
        instructionMap.forEach { (key, value) ->
            parameters.add(key)
            value.forEach { instruction ->
                val split = instruction.split(" ")
                when (split.size) {
                    3 -> {
                        parameters.add(split[2])
                    }
                    4 -> {
                        parameters.add(split[1])
                        parameters.add(split[3])
                    }
                }
            }
        }
        instructionMap.filter { entry -> entry.value.any { it.contains("DTCGGQ") } }.println()
        return 0
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day07_test")
    "Test part1:".println()
    part1(testInput).println()
//    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day07")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
