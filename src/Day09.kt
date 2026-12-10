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
    
    fun dfs(map: MutableList<MutableList<Char>>, n: Int, pos: IPos, dir: IPos, closed: MutableSet<IPos>): Boolean {
        if (pos == IPos(0, 0)) {
            return closed.size == n - 1
        }
        
        if (!map.isValidIndex(pos)) return false
        
        val open = when (val c = map.get(pos)) { 
            '#' -> mutableListOf<IPos>()
            '.' -> possibleDirs.filter { it != dir }
            else -> {
                if (dir in closeDirs.getOrDefault(c, mutableListOf())) return false
                requiredDirs.getOrDefault(c, mutableListOf()).filter { it != dir }
            }
        }
        
        val to = open.filter {
            if (closed.contains(pos + it)) return@filter false

            val closedClone = closed.toMutableSet()
            closedClone.add(pos)
            dfs(map, n, pos + it, it * -1, closedClone)
        }
        
        if (to.size == 1) {
            map.set(pos, requiredDirs.entries.first {
                it.value.all { d -> d == dir || d == to.first() }
            }.key)
            
            return true
        }
        
        return false
    }

    fun part2(input: List<String>): Long {
        val map = input.map { it.toMutableList() }.toMutableList()

        fillTrivial(map)
        
        dfs(map, map.fold(0) {acc, chars -> acc + chars.size - chars.count { it == '#' }}, IPos(1, 0), IPos(-1, 0), mutableSetOf())
        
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
