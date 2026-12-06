import kotlin.math.abs
import kotlin.math.min
import kotlin.math.max

fun main() {
    fun createGraph(input: List<String>): MutableMap<Int, MutableList<Int>> =
        input.fold(mutableMapOf<Int, MutableList<Int>>()) { acc, it ->
            val (a, b) = it.split("-")
            val neighbours = b.split(",")
            neighbours.forEach { neighbour ->
                acc.getOrPut(a.toInt()) {
                    mutableListOf()
                }.add(neighbour.toInt())

                acc.getOrPut(neighbour.toInt()) {
                    mutableListOf()
                }.add(a.toInt())
            }
            acc
        }

    fun part1(input: List<String>): Int {
        val graph = createGraph(input)
        val allDistMap = mutableMapOf<Int, MutableMap<Int, Int>>()
        graph.entries.filter{ it.value.size == 2 }.forEach { corner ->
            val start = corner.key
            val open = mutableListOf(start to 0)
            val closed = mutableSetOf<Int>()
            val distMap = mutableMapOf(start to 0)
            while (open.isNotEmpty()) {
                val current = open.removeFirst()
                closed.add(current.first)
                graph[current.first]?.forEach { neighbour ->
                    if (!closed.contains(neighbour) && !open.any { it.first == neighbour }) {
                        val newDist = current.second + 1
                        distMap[neighbour] = newDist
                        open.add(neighbour to newDist)
                    }
                }
            }
            distMap.entries.forEach {
                allDistMap.getOrPut(it.key) {
                    mutableMapOf(start to it.value)
                }[start] = it.value
            }
        }
        return allDistMap.entries.filter { entry ->
            val first = entry.value.values.first()
            entry.value.values.all { it == first }
        }[0].key
    }

    fun part2(input: List<String>): Int {
        val graph = createGraph(input)
        
        val allDistMap = mutableMapOf<Int, MutableMap<Int, Int>>()
        val starts = listOf(1, 2, 3)
        starts.forEach { start ->
            val open = mutableListOf(start to 0)
            val closed = mutableSetOf<Int>()
            val distMap = mutableMapOf(start to 0)
            while (open.isNotEmpty()) {
                val current = open.removeFirst()
                closed.add(current.first)
                graph[current.first]?.forEach { neighbour ->
                    if (!closed.contains(neighbour) && !open.any { it.first == neighbour }) {
                        val newDist = current.second + 1
                        distMap[neighbour] = newDist
                        open.add(neighbour to newDist)
                    }
                }
            }
            distMap.entries.forEach {
                allDistMap.getOrPut(it.key) {
                    mutableMapOf(start to it.value)
                }[start] = it.value
            }
        }
//        val a = IPos(11, 20)
//        val b = IPos(10, 22)
//        val c = IPos(12, 20)
        val a = IPos(47, 30)
        val b = IPos(29, 59)
        val c = IPos(56, 35)
        
//        val goal = 7
        val goal = 2026
        val da = allDistMap[goal]!![1]!!
        val db = allDistMap[goal]!![2]!!
        val dc = allDistMap[goal]!![3]!!
        
        val ua = a.x + a.y
        val ub = b.x + b.y
        val uc = c.x + c.y

        val va = a.x - a.y
        val vb = b.x - b.y
        val vc = c.x - c.y

        val umin = max(ua - da, max(ub - db, uc - dc))
        val umax = min(ua + da, min(ub + db, uc + dc))

        val vmin = max(va - da, max(vb - db, vc - dc))
        val vmax = min(va + da, min(vb + db, vc + dc))

        val candidates = listOf(
            Pair(umin, vmin),
            Pair(umin, vmax),
            Pair(umax, vmin),
            Pair(umax, vmax)
        ).map { (u, v) ->
            Point((u + v) / 2.0, (u - v) / 2.0)
        }

        candidates.minByOrNull { p ->
            val errA = abs(abs(p.x - a.x) + abs(p.y - a.y) - da)
            val errB = abs(abs(p.x - b.x) + abs(p.y - b.y) - db)
            val errC = abs(abs(p.x - c.x) + abs(p.y - c.y) - dc)
            errA + errB + errC
        }.println()
        
        return 0
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day06_test")

    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
//    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day06")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
