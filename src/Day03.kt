import kotlin.math.min

fun main() {
    fun part1(input: List<String>): Int {
        val map = input.toList().map { it.toList() }

        return map.foldIndexed(0) { y, acc, row ->
            acc + row.foldIndexed(0) { x, acc, it ->
                if (it == '#') {
                    val maxSize = min(map.size - 1 - y, map[y].size - x - 1)

                    var countRect = 0
                    for (i in 1..maxSize) {
                        if (
                            map.get(IPos(x + i, y)) == '#' &&
                            map.get(IPos(x, y + i)) == '#' &&
                            map.get(IPos(x + i, y + i)) == '#'
                        ) {
                            countRect++
                        }
                    }
                    acc + countRect
                } else {
                    acc
                }
            }
        }
    }

    fun part2(input: List<String>): Int {
        val map = input.toList().map { it.toList() }

        return map.foldIndexed(0) { y, acc, row ->
            acc + row.foldIndexed(0) { x, acc, it ->
                if (it == '#') {
                    var countRect = 0
                    for (iy in y + 1..< map.size) {
                        for (ix in x..< map[y].size) {
                            val dv = Pair((ix.toDouble() - x.toDouble()) / 2.0, (iy.toDouble() - y.toDouble()) / 2.0)
                            val c = Pair((x + dv.first), (y + dv.second))
                            val dvCW = Pair(dv.second, -dv.first)
                            val dvCCW = Pair(-dv.second, dv.first)
                            val points = listOf(
                                IPos(x, y),
                                IPos((c.first + dvCCW.first).toInt(), (c.second + dvCCW.second).toInt()),
                                IPos(ix, iy),
                                IPos((c.first + dvCW.first).toInt(), (c.second + dvCW.second).toInt()),
                                IPos(x, y)
                            )
                            if (
                                points.all { p -> map.isValidIndex(p) && map.get(p) == '#' }
                            ) {
                                val sides = points.zipWithNext().map {distance(it.first, it.second)}
                                if (sides.all { it == sides[0] }) {
                                    countRect++
                                }
                            }
                        }
                    }
                    acc + countRect
                } else {
                    acc
                }
            }
        }
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day03_test")

    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day03")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
