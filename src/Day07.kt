import kotlin.collections.fold
import kotlin.collections.mutableListOf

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
        val instructions = mutableMapOf<String, MutableList<() -> (IPos?)>>()

        fun resolveOps(ops: MutableList<() -> IPos?>): IPos? = ops.fold(null as IPos?) { acc, op ->
            acc ?: op()
        }

        input.forEach { line ->
            val (key, value) = line.split(" is ")
            instructionMap.getOrPut(key) { mutableListOf() }.add(value)

            val split = line.split(" ")
            val op: () -> IPos? = when (split.size) {
                4 -> {
                    {
                        val (x, y) = split[3].split(',').map { it.toInt() }
                        IPos(x, y)
                    }
                }
                5 -> {
                    {
                        val p = resolveOps(instructions.getOrElse(split[4]) { mutableListOf() })
                        val (x, y) = split[2]
                            .replace("+", "")
                            .split(',')
                            .map { it.toInt() }
                        if (p != null) {
                            p + IPos(x, y)
                        } else {
                            null as IPos?
                        }
                    }
                }
                6 -> {
                    {
                        val p1 = resolveOps(instructions.getOrElse(split[3]) { mutableListOf() })
                        val p2 = resolveOps(instructions.getOrElse(split[5]) { mutableListOf() })
                        if (p1 != null && p2 != null) {
                            ((p2 - p1) / 2) + p1
                        } else {
                            null as IPos?
                        }
                    }
                }
                else -> {
                    {
                        null as IPos?
                    }
                }
            }
            instructions.getOrPut(key) { mutableListOf() }.add(op)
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

        val test = "TJ"
        instructionMap[test].println()
        resolveOps(instructions.getOrElse(test) {mutableListOf()}).println()

        return 0
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day07_test")
    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
//    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day07")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
