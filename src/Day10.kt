fun main() {
    val possibleDirections = listOf(IPos(0, 1), IPos(0, -1), IPos(1, 0), IPos(-1, 0))
    fun solveMapBfs(map: MutableList<List<Char>>): Long {
        val starts = map.foldIndexed(mutableSetOf<IPos>()) { y, acc, row ->
            row.forEachIndexed { x, c ->
                if (c == '@') acc.add(IPos(x, y))
            }
            acc
        }
        var res = 0L
        starts.forEach { start ->
            val open = mutableListOf(start to 0)
            val closed = mutableSetOf<IPos>()
            var steps = 0
            while (open.isNotEmpty()) {
                val current = open.removeFirst()
                if (map.get(current.first) == 'S') {
                    steps = current.second
                    break
                }
                possibleDirections.forEach { dir ->
                    val next = current.first + dir
                    if (next !in closed && map.get(next) != '#') {
                        open.add(next to current.second + 1)
                        closed.add(next)
                    }
                }
            }
            res += steps
        }
        return res
    }
    fun part1(input: List<String>): Long {
        var map = mutableListOf<List<Char>>()
        var res = 1L
        for (line in input) {
            if (line.isNotEmpty())
                map.add(line.toList())
            else {
                res *= solveMapBfs(map)
                map = mutableListOf()
            }
        }
        res *= solveMapBfs(map)
        return res
    }
    
    fun solveSync(map: MutableList<List<Char>>): Long{
        val starts = mutableListOf<IPos>()
        val ends = mutableListOf<IPos>()
        map.forEachIndexed() { y, row ->
            row.forEachIndexed { x, c ->
                if (c == '@') starts.add(IPos(x, y))
                else if (c == 'S') ends.add(IPos(x, y))
            }
        }
        val hMap = mutableMapOf<IPos, Int>()

        val open = MutableList(ends.size) { ends[it] to 0 }
        val closed = mutableSetOf<IPos>()

        while (open.isNotEmpty()) {
            val [cP, cD] = open.removeFirst()
            closed.add(cP)
            hMap[cP] = cD
            possibleDirections.forEach { dir ->
                val next = cP + dir
                if (next !in closed && map.get(next) != '#') {
                    open.add(next to cD + 1)
                    closed.add(next)
                }
            }
        }
        
        map.forEachIndexed() { y, row ->
            row.forEachIndexed { x, c ->
                if (c == '.') print(hMap[IPos(x, y)] ?: '.')
                else print(c)
                print('\t')
            }
            println()
        }

        return 0
    }

    fun part2(input: List<String>): Int {
        var map = mutableListOf<List<Char>>()
        var res = 1L
        for (line in input) {
            if (line.isNotEmpty())
                map.add(line.toList())
            else {
                res *= solveSync(map)
                map = mutableListOf()
            }
        }
        res *= solveSync(map)

        return 0
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day10_test")
    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day10")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
