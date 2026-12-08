import kotlin.io.path.Path
import kotlin.io.path.bufferedWriter

fun main() {
    fun resolveOps(ops: MutableList<() -> IPos?>) = ops.fold(null as IPos?) { acc, op -> acc ?: op() }
    
    fun loadOperations(
        input: List<String>
    ): MutableMap<String, MutableList<() -> IPos?>> {
        val operations = mutableMapOf<String, MutableList<() -> IPos?>>()
        
        input.forEach { it ->
            val split = it.split(" ")
            val key = split[0]
            val value = when (split.size) {
                4 -> {
                    {
                        val [x, y] = split[3].split(',').map { it.toInt() }
                        IPos(x, y)
                    }
                }

                5 -> {
                    {
                        val p = resolveOps(operations.getOrPut(split[4]) { mutableListOf() })
                        val [x, y] = split[2].split(',').map { it.replace("+", "").toInt() }
                        p?.plus(IPos(x, y))
                    }
                }

                6 -> {
                    {
                        val p1 = resolveOps(operations.getOrPut(split[3]) { mutableListOf() })
                        val p2 = resolveOps(operations.getOrPut(split[5]) { mutableListOf() })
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
            operations.getOrPut(key) { mutableListOf() }.add(value)
        }
        
        return operations
    }

    fun part1(input: List<String>): Int {
        val instructions = loadOperations(input)
        resolveOps(instructions["SHOVEL"]!!).println()
        return 0
    }

    fun part2(input: List<String>): Int {
        val instructions = loadOperations(input)
        val validPoints = mutableSetOf<Pair<String, IPos>>()
        val parameters = instructions.keys.toList()
        var minX = Int.MAX_VALUE
        var minY = Int.MAX_VALUE
        var maxX = Int.MIN_VALUE
        var maxY = Int.MIN_VALUE
        parameters.forEach { p ->
            resolveOps(instructions[p]!!)?.let {
                validPoints.add(p to it) 
                minX = minOf(minX, it.x)
                minY = minOf(minY, it.y)
                maxX = maxOf(maxX, it.x)
                maxY = maxOf(maxY, it.y)
            }
        }

        Path("resources/Day07Solution.svg").bufferedWriter().use { writer ->
            writer.write("<svg color=\"white\" width=\"${maxX - minX}\" height=\"${maxY - minY}\" xmlns=\"http://www.w3.org/2000/svg\">\n")
            validPoints.forEach { p ->
                val x = p.second.x - minX
                val y = p.second.y - minY
                writer.write("<circle cx=\"$x\" cy=\"$y\" r=\"5\" fill=\"black\" />\n")
                writer.write("<text x=\"$x\" y=\"$y\" fill=\"red\">${p.first}</text>\n")
            }
            writer.write("</svg>")
        }
        
        validPoints.size.println()
        resolveOps(instructions["SB"]!!).println()

//        z3 {
//            val parameterMap = mutableMapOf<String, Pair<IntE, IntE>>()
//            val versionMap = mutableMapOf<String, Int>()
//            val solver = ctx.mkSolver()
//            input.forEach { line ->
//                val [pName, exp] = line.split(" is ")
//
//                val pVersion = versionMap.getOrPut(pName) { 0 } + 1
//                versionMap[pName] = pVersion
//                val pVersionName = "$pName#${pVersion}"
//                val current = parameterMap.getOrPut(pVersionName) {
//                    int("${pVersionName}_x") to int("${pVersionName}_y")
//                }
//
//                val split = exp.split(" ")
//                when (split.size) {
//                    2 -> {
//                        val [x, y] = split[1].split(',').map { it.toInt() }
//                        solver.assertAndTrack(current.first eq ctx.mkInt(x), ctx.mkBoolConst("$pVersionName $exp"))
//                        solver.add(current.second eq ctx.mkInt(y))
//                    }
//
//                    3 -> {
//                        val aName = split[2]
//                        val aVersion = versionMap.getOrElse(aName) { 1 }
//                        val aVersionName = "$aName#${aVersion}"
//                        val a = parameterMap.getOrPut(aVersionName ) {
//                            int("${aVersionName}_x") to int("${aVersionName}_y")
//                        }
//
//                        val [x, y] = split[0]
//                            .replace("+", "")
//                            .split(',')
//                            .map { it.toInt() }
//
//                        solver.add(current.first eq a.first + ctx.mkInt(x))
//                        solver.add(current.second eq a.second + ctx.mkInt(y))
//                    }
//
//                    4 -> {
//                        val aName = split[1]
//                        val aVersion = versionMap.getOrElse(aName) { 1 }
//                        val aVersionName = "$aName#${aVersion}"
//                        val a =
//                            parameterMap.getOrPut(aVersionName ) {
//                                int("${aVersionName}_x") to int("${aVersionName}_y")
//                            }
//
//                        val bName = split[3]
//                        val bVersion = versionMap.getOrElse(bName) { 1 }
//                        val bVersionName = "$bName#${bVersion}"
//
//                        val b = parameterMap.getOrPut(bVersionName ) {
//                            int("${bVersionName}_x") to int("${bVersionName}_y")
//                        }
//                        solver.assertAndTrack(b.first - a.first eq (current.first - a.first) * ctx.mkInt(2), ctx.mkBoolConst("$pVersionName $exp"))
//                        solver.add(b.second - a.second eq (current.second - a.second) * ctx.mkInt(2))
//                    }
//                }
//
//            }
//
//            when (solver.check()) {
//                Status.SATISFIABLE -> {
//                    val m = solver.model
//                    val version = versionMap.getOrElse(pointToFind) { 1 }
//                    val versionName = "$pointToFind#${version}"
//
//                    versionName.println()
//                    val xv = (m.eval(parameterMap[versionName]!!.first, true) as IntNum).int64
//                    val yv = (m.eval(parameterMap[versionName]!!.second, true) as IntNum).int64
//                    println("x=$xv y=$yv")
//                    val x = parameterMap[versionName]!!
//                    solver.push()
//                    solver.add((x.first neq ctx.mkInt(xv)) or (x.second neq ctx.mkInt(yv)))
//                    when (solver.check()) {
//                        Status.UNSATISFIABLE -> println("X is unique")
//                        Status.SATISFIABLE -> {
//                            val m2 = solver.model
//                            println("NOT unique, another solution: " +
//                                    "${(m2.eval(x.first, true) as IntNum).int64}, ${(m2.eval(x.second, true) as IntNum).int64}")
//                        }
//                        else -> println("unknown")
//                    }
//                    solver.pop()
//                }
//
//                Status.UNSATISFIABLE -> {
//                    println("No solution exists")
//                    solver.unsatCore.forEach { println(it) }
//                }
//                else -> println("Z3 gave up: ${solver.reasonUnknown}")
//            }
//        }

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
