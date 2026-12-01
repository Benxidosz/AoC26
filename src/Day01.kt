fun main() {
    fun part1(input: List<String>): UInt {
        val countMap = mutableMapOf<UInt, UInt>()
        input.map { it.toUInt() }.forEach {
            countMap[it] = countMap.getOrDefault(it, 0u) + 1u
        }

        val sortedEntries = countMap.entries.sortedByDescending { it.value }

        sortedEntries.take(3).println()

        return sortedEntries.take(3).fold(1u) { acc, it -> acc * it.key }
    }

    fun part2(input: List<String>): UInt {
        val countMap = mutableMapOf<UInt, UInt>()
        input.map { it.toUInt() }.forEach {
            countMap[it] = countMap.getOrDefault(it, 0u) + 1u
        }

        val sortedEntries = countMap.entries.sortedBy { it.value }

        sortedEntries.take(3).println()

        return sortedEntries.take(3).fold(1u) { acc, it -> acc * it.key }
    }

    // Test if implementation meets criteria from the description, like:
//    check(part1(listOf("test_input")) == 1)

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day01_test")
//    check(part1(testInput) == 1)
    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
