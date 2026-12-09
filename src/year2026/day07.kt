@file:Suppress("unused")

package year2026

import io.ksmt.KContext
import io.ksmt.expr.KExpr
import io.ksmt.solver.KSolverStatus
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.sort.KRealSort
import util.IntPoint
import util.Solutions
import util.getIntList
import util.lines
import util.minus
import util.parser
import util.part1
import util.part2
import util.plus
import util.point
import util.solution
import util.solveAll

fun main() {
    //  Day7.solveAll(
    //    InputProvider.raw(
    //      """
    //      A is at 10606,13707
    //      B is +17,-161 from A
    //      C is -91,+60 from D
    //      E is at 10379,13888
    //      G is +0,-0 from H
    //      SHOVEL is between F and C
    //      F is at 9960,13817
    //      D is between E and B
    //      """
    //        .trimIndent(),
    //    ),
    //  )
    Day7.solveAll()
}

object Day7 : Solutions {
    val first = solution {
        val parser = parser {
            val pat = """(\w+) is (at|between|\S+) (from )?(.+)""".toRegex()
            lines.map { line ->
                pat.find(line)!!.destructured.toList()
            }
        }

        part1(parser) { matches ->
            val grid = mutableMapOf<String, IntPoint>()
            fun get(target: String): IntPoint {
                if (target in grid) return grid[target]!!
                val [item, at, _, rhs] = matches.first { [item] -> item == target }
                when (at) {
                    "at" -> {
                        val [x, y] = rhs.getIntList()
                        return (x point y).also { grid[item] = it }
                    }

                    "between" -> {
                        val [a, b] = rhs.split(" and ")
                        val pointA = get(a)
                        val pointB = get(b)
                        val diff = (pointB - pointA)
                        return (pointA + (diff.x / 2 point diff.y / 2)).also { grid[item] = it }
                    }

                    else -> {
                        val [dx, dy] =
                            requireNotNull("""([+-]\d+),([-+]\d+)""".toRegex().find(at))
                                .destructured
                                .toList()
                                .map { it.toInt() }
                        val frm = get(rhs)
                        return (frm + (dx point dy)).also { grid[item] = it }
                    }
                }
            }

            get("SHOVEL").let { (val x, val y) -> "$x,$y" }
        }
        // none of my manual solvers worked so i broke down and used ksmt
    }

    val ksmt = solution {
        part2 {
            val atRegex = Regex("""^(\w+) is at (-?\d+),(-?\d+)$""")
            val fromRegex = Regex("""^(\w+) is ([+-]\d+),([+-]\d+) from (\w+)$""")
            val betweenRegex = Regex("""^(\w+) is between (\w+) and (\w+)$""")

            val ctx = KContext()
            with(ctx) {
                val vars = mutableMapOf<String, Pair<KExpr<KRealSort>, KExpr<KRealSort>>>()
                fun getVars(name: String): Pair<KExpr<KRealSort>, KExpr<KRealSort>> {
                    return vars.getOrPut(name) {
                        val x = mkConst("x_$name", realSort)
                        val y = mkConst("y_$name", realSort)
                        x to y
                    }
                }

                KZ3Solver(this).use { solver ->
                    for (line in lines) {
                        atRegex.find(line)?.let { m ->
                            val name = m.groupValues[1]
                            val x0 = m.groupValues[2].toLong()
                            val y0 = m.groupValues[3].toLong()
                            val (x, y) = getVars(name)
                            solver.assert(x eq mkRealNum(x0))
                            solver.assert(y eq mkRealNum(y0))
                        }
                        fromRegex.find(line)?.let { m ->
                            val name = m.groupValues[1]
                            val dx = m.groupValues[2].toLong()
                            val dy = m.groupValues[3].toLong()
                            val ref = m.groupValues[4]
                            val (x, y) = getVars(name)
                            val (xr, yr) = getVars(ref)
                            solver.assert(x eq (xr + mkRealNum(dx)))
                            solver.assert(y eq (yr + mkRealNum(dy)))
                        }
                        betweenRegex.find(line)?.let { m ->
                            val name = m.groupValues[1]
                            val a = m.groupValues[2]
                            val b = m.groupValues[3]
                            val (x, y) = getVars(name)
                            val (xa, ya) = getVars(a)
                            val (xb, yb) = getVars(b)
                            // exactly halfway: 2*x = xa + xb
                            solver.assert(mkRealNum(2) * x eq (xa + xb))
                            solver.assert(mkRealNum(2) * y eq (ya + yb))
                        }
                    }

                    val status = solver.check()
                    if (status != KSolverStatus.SAT) {
                        error("Unsatisfiable: $status")
                    }
                    val model = solver.model()
                    val (xX, yX) = getVars("X")
                    fun evalReal(expr: KExpr<KRealSort>): Double {
                        val v = model.eval(expr)
                        val s = v.toString()
                        return if (s.contains('/')) {
                            val parts = s.split('/')
                            parts[0].toDouble() / parts[1].toDouble()
                        } else {
                            s.toDouble()
                        }
                    }
                    val xVal = evalReal(xX).toLong()
                    val yVal = evalReal(yX).toLong()
                    "$xVal,$yVal"
                }
            }
        }
    }
}
