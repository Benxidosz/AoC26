import com.microsoft.z3.*

typealias IntE = ArithExpr<IntSort>

/**
 * Thin Kotlin DSL over the Z3 Java API.
 *
 * Usage:
 * ```
 * z3 {
 *     val x = int("x"); val y = int("y")
 *     val s = ctx.mkSolver()
 *     s.add((x + y) eq 10L)
 *     s.add((x - y) eq 4L)
 *     check(s.check() == Status.SATISFIABLE)
 *     println("${s.model.long(x)} ${s.model.long(y)}")
 * }
 * ```
 */
class Z3 : AutoCloseable {
    val ctx = Context()

    // --- Constants / literals ---
    fun int(name: String): IntE = ctx.mkIntConst(name)
    fun bool(name: String): BoolExpr = ctx.mkBoolConst(name)
    val Int.z: IntE get() = ctx.mkInt(this)
    val Long.z: IntE get() = ctx.mkInt(this)

    // --- Arithmetic ---
    operator fun IntE.plus(o: IntE): IntE = ctx.mkAdd(this, o)
    operator fun IntE.minus(o: IntE): IntE = ctx.mkSub(this, o)
    operator fun IntE.times(o: IntE): IntE = ctx.mkMul(this, o)
    operator fun IntE.div(o: IntE): IntE = ctx.mkDiv(this, o)
    operator fun IntE.rem(o: IntE): IntE = ctx.mkMod(this, o)
    operator fun IntE.unaryMinus(): IntE = ctx.mkUnaryMinus(this)

    operator fun IntE.plus(o: Long): IntE = this + o.z
    operator fun IntE.minus(o: Long): IntE = this - o.z
    operator fun IntE.times(o: Long): IntE = this * o.z
    operator fun Long.plus(o: IntE): IntE = this.z + o
    operator fun Long.minus(o: IntE): IntE = this.z - o
    operator fun Long.times(o: IntE): IntE = this.z * o

    // --- Comparisons ---
    infix fun IntE.eq(o: IntE): BoolExpr = ctx.mkEq(this, o)
    infix fun IntE.neq(o: IntE): BoolExpr = ctx.mkNot(ctx.mkEq(this, o))
    infix fun IntE.lt(o: IntE): BoolExpr = ctx.mkLt(this, o)
    infix fun IntE.le(o: IntE): BoolExpr = ctx.mkLe(this, o)
    infix fun IntE.gt(o: IntE): BoolExpr = ctx.mkGt(this, o)
    infix fun IntE.ge(o: IntE): BoolExpr = ctx.mkGe(this, o)

    infix fun IntE.eq(o: Long): BoolExpr = this eq o.z
    infix fun IntE.neq(o: Long): BoolExpr = this neq o.z
    infix fun IntE.lt(o: Long): BoolExpr = this lt o.z
    infix fun IntE.le(o: Long): BoolExpr = this le o.z
    infix fun IntE.gt(o: Long): BoolExpr = this gt o.z
    infix fun IntE.ge(o: Long): BoolExpr = this ge o.z

    // --- Boolean logic ---
    infix fun BoolExpr.and(o: BoolExpr): BoolExpr = ctx.mkAnd(this, o)
    infix fun BoolExpr.or(o: BoolExpr): BoolExpr = ctx.mkOr(this, o)
    infix fun BoolExpr.implies(o: BoolExpr): BoolExpr = ctx.mkImplies(this, o)
    operator fun BoolExpr.not(): BoolExpr = ctx.mkNot(this)

    // --- Helpers ---
    fun sum(xs: List<IntE>): IntE = if (xs.isEmpty()) 0L.z else ctx.mkAdd(*xs.toTypedArray())
    fun ite(c: BoolExpr, a: IntE, b: IntE): IntE = ctx.mkITE(c, a, b) as IntE
    fun distinct(xs: List<IntE>): BoolExpr = ctx.mkDistinct(*xs.toTypedArray())
    fun count(conds: List<BoolExpr>): IntE = sum(conds.map { ite(it, 1L.z, 0L.z) })

    // --- Reading the model ---
    fun Model.long(e: IntE): Long = (eval(e, true) as IntNum).int64
    fun Model.big(e: IntE): java.math.BigInteger = (eval(e, true) as IntNum).bigInteger
    fun Model.bool(e: BoolExpr): Boolean = eval(e, true).isTrue

    override fun close() = ctx.close()
}

fun <T> z3(block: Z3.() -> T): T = Z3().use { it.block() }
