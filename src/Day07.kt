import com.microsoft.z3.Status
import com.microsoft.z3.ArithExpr
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealSort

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
//        val instructions = loadOperations(input)
//        val validPoints = mutableSetOf<Pair<String, IPos>>()
//        val parameters = instructions.keys.toList()
//        var minX = Int.MAX_VALUE
//        var minY = Int.MAX_VALUE
//        var maxX = Int.MIN_VALUE
//        var maxY = Int.MIN_VALUE
//        parameters.forEach { p ->
//            resolveOps(instructions[p]!!)?.let {
//                validPoints.add(p to it)
//                minX = minOf(minX, it.x)
//                minY = minOf(minY, it.y)
//                maxX = maxOf(maxX, it.x)
//                maxY = maxOf(maxY, it.y)
//            }
//        }
//
//        Path("resources/Day07Solution.svg").bufferedWriter().use { writer ->
//            writer.write("<svg color=\"white\" width=\"${maxX - minX}\" height=\"${maxY - minY}\" xmlns=\"http://www.w3.org/2000/svg\">\n")
//            validPoints.forEach { p ->
//                val x = p.second.x - minX
//                val y = p.second.y - minY
//                writer.write("<circle cx=\"$x\" cy=\"$y\" r=\"5\" fill=\"black\" />\n")
//                writer.write("<text x=\"$x\" y=\"$y\" fill=\"red\">${p.first}</text>\n")
//            }
//            writer.write("</svg>")
//        }
//
//        validPoints.size.println()
//        resolveOps(instructions["SB"]!!).println()

        val pointToFind = "X"

        z3 {
            val vars = mutableMapOf<String, Pair<ArithExpr<RealSort>, ArithExpr<RealSort>>>()
            fun point(name: String) = vars.getOrPut(name) {
                ctx.mkRealConst("${name}_x") to ctx.mkRealConst("${name}_y")
            }
            fun parse(s: String) = s.replace("+", "").split(',').map { ctx.mkReal(it.toInt()) }
            val two = ctx.mkReal(2)
            val solver = ctx.mkSolver()

            input.forEach { line ->
                val [name, exp] = line.split(" is ")
                val cur = point(name)
                val split = exp.split(" ")
                when (split.size) {
                    // "at x,y"
                    2 -> {
                        val [x, y] = parse(split[1])
                        solver.add(ctx.mkEq(cur.first, x))
                        solver.add(ctx.mkEq(cur.second, y))
                    }
                    // "dx,dy from A"  ->  cur = A + d
                    3 -> {
                        val a = point(split[2])
                        val [dx, dy] = parse(split[0])
                        solver.add(ctx.mkEq(cur.first, ctx.mkAdd(a.first, dx)))
                        solver.add(ctx.mkEq(cur.second, ctx.mkAdd(a.second, dy)))
                    }
                    // "between A and B"  ->  2 * cur = A + B
                    4 -> {
                        val a = point(split[1])
                        val b = point(split[3])
                        solver.add(ctx.mkEq(ctx.mkMul(two, cur.first), ctx.mkAdd(a.first, b.first)))
                        solver.add(ctx.mkEq(ctx.mkMul(two, cur.second), ctx.mkAdd(a.second, b.second)))
                    }
                }
            }

            when (solver.check()) {
                Status.SATISFIABLE -> {
                    val target = vars[pointToFind]!!
                    val m = solver.model
                    val xv = m.eval(target.first, true) as RatNum
                    val yv = m.eval(target.second, true) as RatNum
                    println("$pointToFind = $xv,$yv")

                    // Uniqueness check: is there any other solution for the target?
                    solver.push()
                    solver.add(ctx.mkOr(ctx.mkNot(ctx.mkEq(target.first, xv)), ctx.mkNot(ctx.mkEq(target.second, yv))))
                    when (solver.check()) {
                        Status.UNSATISFIABLE -> println("$pointToFind is unique")
                        Status.SATISFIABLE -> println("NOT unique, e.g. ${solver.model.eval(target.first, true)},${solver.model.eval(target.second, true)}")
                        else -> println("uniqueness unknown")
                    }
                    solver.pop()
                }
                Status.UNSATISFIABLE -> println("No solution exists")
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
