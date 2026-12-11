fun main() {
    val costMap = mapOf(
        '|' to 2,
        '-' to 3,
        'F' to 5,
        '7' to 7,
        'L' to 11,
        'J' to 13
    )
    val openForMap = mapOf(
        '|' to mutableListOf(IPos(0, -1), IPos(0, 1)),
        '-' to mutableListOf(IPos(-1, 0), IPos(1, 0)),
        'F' to mutableListOf(IPos(0, -1), IPos(-1, 0)),
        '7' to mutableListOf(IPos(0, -1), IPos(1, 0)),
        'L' to mutableListOf(IPos(0, 1), IPos(-1, 0)),
        'J' to mutableListOf(IPos(0, 1), IPos(1, 0)),
        '.' to mutableListOf(IPos(0, -1), IPos(0, 1), IPos(-1, 0), IPos(1, 0))
    )
    val requiredDirs = mapOf(
        '|' to mutableListOf(IPos(0, -1), IPos(0, 1)),
        '-' to mutableListOf(IPos(-1, 0), IPos(1, 0)),
        'F' to mutableListOf(IPos(0, 1), IPos(1, 0)),
        '7' to mutableListOf(IPos(0, 1), IPos(-1, 0)),
        'L' to mutableListOf(IPos(0, -1), IPos(1, 0)),
        'J' to mutableListOf(IPos(0, -1), IPos(-1, 0))
    )
    val blockedByMap = mapOf(
        '|' to mutableListOf(IPos(0, -1), IPos(0, 1)),
        '-' to mutableListOf(IPos(-1, 0), IPos(1, 0)),
        'F' to mutableListOf(IPos(0, -1), IPos(-1, 0)),
        '7' to mutableListOf(IPos(0, -1), IPos(1, 0)),
        'L' to mutableListOf(IPos(0, 1), IPos(-1, 0)),
        'J' to mutableListOf(IPos(0, 1), IPos(1, 0))
    )
    val closeDirs = mapOf(
        '|' to mutableListOf(IPos(-1, 0), IPos(1, 0)),
        '-' to mutableListOf(IPos(0, -1), IPos(0, 1)),
        'F' to mutableListOf(IPos(-1, 0), IPos(0, -1)),
        '7' to mutableListOf(IPos(0, -1), IPos(1, 0)),
        'L' to mutableListOf(IPos(0, 1), IPos(-1, 0)),
        'J' to mutableListOf(IPos(0, 1), IPos(1, 0))
    )
    val possibleDirs = listOf(IPos(0, -1), IPos(0, 1), IPos(-1, 0), IPos(1, 0))

    fun fillTrivial(map: List<MutableList<Char>>) {
        var process = true
        while (process) {
            process = false
            map.forEachIndexed { y, row ->
                row.forEachIndexed { x, c ->
                    if (c == '.') {
                        val pos = IPos(x, y)
                        val openDirs = possibleDirs.filter { dir ->
                            val tmpPos = pos + dir
                            map.isValidIndex(tmpPos) && openForMap.getOrDefault(map.get(tmpPos), mutableListOf())
                                .contains(dir)
                        }
                        val possibleTile = requiredDirs.entries.filter { entry ->
                            entry.value.all { dir -> openDirs.contains(dir) }
                        }.map { entry -> entry.key }.filter { candidate ->
                            closeDirs.getOrDefault(candidate, mutableListOf()).all { dir ->
                                val closePos = pos + dir
                                !(map.isValidIndex(closePos) && dir in blockedByMap.getOrDefault(
                                    map.get(closePos),
                                    mutableListOf()
                                ))
                            }
                        }

                        if (possibleTile.size == 1) {
                            map.set(IPos(x, y), possibleTile.first())
                            process = true
                        }
                    }
                }
            }
        }
    }

    fun part1(input: List<String>): Long {
        val map = input.toMutableList().map { it.toMutableList() }

        fillTrivial(map)

        return map.foldIndexed(0L) { y, acc, row ->
            row.foldIndexed(acc) { x, acc, c ->
                acc + costMap.getOrDefault(c, 0) * (1 + y + x * 1000)
            }
        }
    }
    data class DfsArg (
        val map: MutableList<MutableList<Char>>, val n: Int, val pos: IPos, val dir: IPos, val closed: MutableSet<IPos>
    )
    val dfs = DeepRecursiveFunction<DfsArg, Boolean> { data ->
        if (data.pos == IPos(0, 0)) {
            return@DeepRecursiveFunction data.closed.size == data.n - 1
        }
        
        if (!data.map.isValidIndex(data.pos)) return@DeepRecursiveFunction false
        
        val open = when (val c = data.map.get(data.pos)) { 
            '#' -> mutableListOf<IPos>()
            '.' -> possibleDirs.filter { it != data.dir }
            else -> {
                if (data.dir in closeDirs.getOrDefault(c, mutableListOf())) return@DeepRecursiveFunction false
                requiredDirs.getOrDefault(c, mutableListOf()).filter { it != data.dir }
            }
        }
        
        val to = open.filter {
            if (data.closed.contains(data.pos + it)) return@filter false

            val closedClone = data.closed.toMutableSet()
            closedClone.add(data.pos)
            callRecursive(DfsArg(data.map, data.n, data.pos + it, it * -1, closedClone))
        }
        
        if (to.size == 1) {
            data.map.set(data.pos, requiredDirs.entries.first {
                it.value.all { d -> d == data.dir || d == to.first() }
            }.key)
            
            return@DeepRecursiveFunction true
        }
        
        return@DeepRecursiveFunction false
    }

    fun part2(input: List<String>): Long {
        val map = input.map { it.toMutableList() }.toMutableList()

        fillTrivial(map)
        
        dfs(DfsArg(map, map.fold(0) {acc, chars -> acc + chars.size - chars.count { it == '#' }}, IPos(1, 0), IPos(-1, 0), mutableSetOf()))
        
        return map.foldIndexed(0L) { y, acc, row ->
            row.foldIndexed(acc) { x, acc, c ->
                acc + costMap.getOrDefault(c, 0) * (1 + y + x * 1000)
            }
        }
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day09_test")
    "Test part1:".println()
    part1(testInput).println()
    "Test part2:".println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day09")
    "Part1:".println()
    part1(input).println()
    "Part2:".println()
    part2(input).println()
}
