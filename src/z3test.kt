import com.microsoft.z3.*

fun main() {
    z3 {
        val x = int("x")
        val y = int("y")

        val solver = ctx.mkSolver()
        solver.add(x + y eq ctx.mkInt(10))
        solver.add(x - y eq ctx.mkInt(4))

        check(solver.check() == Status.SATISFIABLE)
        when (solver.check()) {
            Status.SATISFIABLE -> {
                val m = solver.model
                val xv = (m.eval(x, true) as IntNum).int64   // true = "make up a value if unconstrained"
                val yv = (m.eval(y, true) as IntNum).int64
                println("x=$xv y=$yv")                       // x=7 y=3
            }
            Status.UNSATISFIABLE -> println("No solution exists")
            else -> println("Z3 gave up: ${solver.reasonUnknown}")
        }
    }
}