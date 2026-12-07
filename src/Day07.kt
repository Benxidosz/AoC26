import com.microsoft.z3.IntNum
import com.microsoft.z3.Status
import kotlin.to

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
        val expMap = mutableMapOf<String, MutableList<String>>()

        val pointToFind = "X"

        z3 {
            val parameterMap = mutableMapOf<String, Pair<IntE, IntE>>()
            val versionMap = mutableMapOf<String, Int>()
            val solver = ctx.mkSolver()
            input.forEach { line ->
                val [pName, exp] = line.split(" is ")

                val pVersion = versionMap.getOrPut(pName) { 0 } + 1
                versionMap[pName] = pVersion
                val pVersionName = "$pName#${pVersion}"
                val current = parameterMap.getOrPut(pVersionName) {
                    int("${pVersionName}_x") to int("${pVersionName}_y")
                }

                val split = exp.split(" ")
                when (split.size) {
                    2 -> {
                        val [x, y] = split[1].split(',').map { it.toInt() }
                        solver.assertAndTrack(current.first eq ctx.mkInt(x), ctx.mkBoolConst("$pVersionName $exp"))
                        solver.add(current.second eq ctx.mkInt(y))
                    }

                    3 -> {
                        val aName = split[2]
                        val aVersion = versionMap.getOrElse(aName) { 1 }
                        val aVersionName = "$aName#${aVersion}"
                        val a = parameterMap.getOrPut(aVersionName ) {
                            int("${aVersionName}_x") to int("${aVersionName}_y")
                        }

                        val [x, y] = split[0]
                            .replace("+", "")
                            .split(',')
                            .map { it.toInt() }

                        solver.add(current.first eq a.first + ctx.mkInt(x))
                        solver.add(current.second eq a.second + ctx.mkInt(y))
                    }

                    4 -> {
                        val aName = split[1]
                        val aVersion = versionMap.getOrElse(aName) { 1 }
                        val aVersionName = "$aName#${aVersion}"
                        val a =
                            parameterMap.getOrPut(aVersionName ) {
                                int("${aVersionName}_x") to int("${aVersionName}_y")
                            }

                        val bName = split[3]
                        val bVersion = versionMap.getOrElse(bName) { 1 }
                        val bVersionName = "$bName#${bVersion}"

                        val b = parameterMap.getOrPut(bVersionName ) {
                            int("${bVersionName}_x") to int("${bVersionName}_y")
                        }
                        solver.assertAndTrack(b.first - a.first eq (current.first - a.first) * ctx.mkInt(2), ctx.mkBoolConst("$pVersionName $exp"))
                        solver.add(b.second - a.second eq (current.second - a.second) * ctx.mkInt(2))
                    }
                }

            }

            when (solver.check()) {
                Status.SATISFIABLE -> {
                    val m = solver.model
                    val version = versionMap.getOrElse(pointToFind) { 1 }
                    val versionName = "$pointToFind#${version}"

                    versionName.println()
                    val xv = (m.eval(parameterMap[versionName]!!.first, true) as IntNum).int64
                    val yv = (m.eval(parameterMap[versionName]!!.second, true) as IntNum).int64
                    println("x=$xv y=$yv")
                    val x = parameterMap[versionName]!!
                    solver.push()
                    solver.add((x.first neq ctx.mkInt(xv)) or (x.second neq ctx.mkInt(yv)))
                    when (solver.check()) {
                        Status.UNSATISFIABLE -> println("X is unique")
                        Status.SATISFIABLE -> {
                            val m2 = solver.model
                            println("NOT unique, another solution: " +
                                    "${(m2.eval(x.first, true) as IntNum).int64}, ${(m2.eval(x.second, true) as IntNum).int64}")
                        }
                        else -> println("unknown")
                    }
                    solver.pop()
                }

                Status.UNSATISFIABLE -> {
                    println("No solution exists")
                    solver.unsatCore.forEach { println(it) }
                }
                else -> println("Z3 gave up: ${solver.reasonUnknown}")
            }
        }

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
