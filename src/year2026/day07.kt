@file:Suppress("unused")

package year2026

import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.plusAssign
import util.*
import util.minus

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

            get("SHOVEL")
        }

        part2(parser) { matches ->
            val grid = buildMap {
                val q = ArrayDeque(matches.sortedBy { it[1] != "at" })
                val seen = mutableMapOf<List<String>, Int>()
                val dead = mutableSetOf<List<String>>()
                while (q.isNotEmpty()) {
                    val line = q.removeFirst()
                    if (seen[line] == 4) {
                        dead.add(line)
                        continue
                    }
                    seen[line] = seen.getOrPut(line) { 0 } + 1
                    val [item, at, f, rhs] = line
                    if (item in this) continue
                    //          line.debug("chk:")
                    when (at) {
                        "at" -> {
                            val [x, y] = rhs.getIntList()
                            put(item, x point y)
                        }
                        "between" -> {
                            val [a, b] = rhs.split(" and ")
                            if (a !in this || b !in this) {
                                q += listOf(b, "times2", "+", "$item and $a")
                                q += listOf(a, "times2", "-", "$b and $item")
                                q += line
                                continue
                            }
                            val pointA = get(a)!!
                            val pointB = get(b)!!
                            (val x, val y) = (pointB - pointA)
                            put(item, pointA + (x / 2 point y / 2))
                        }
                        "times2" -> {
                            val [a, b] = rhs.split(" and ")
                            if (a !in this || b !in this) {
                                q += line
                                continue
                            }
                            val pointA = get(a)!!
                            val pointB = get(b)!!

                            put(
                                item,
                                if (f == "+") (2 * pointA + pointB) else (pointA - 2 * pointB),
                            )
                        }
                        else -> {
                            val [dx, dy] =
                                requireNotNull("""([+-]\d+),([-+]\d+)""".toRegex().find(at))
                                    .destructured
                                    .toList()
                                    .map { it.toInt() }

                            if (rhs !in this) {
                                q += listOf(rhs, "%+d,%+d".format(-dx, -dy), "from", item)
                                q += line
                                continue
                            }

                            val frm = get(rhs)!!
                            put(item, frm + (dx point dy))
                        }
                    }
                }
                dead.map { it[0] }.distinct().size.debug("missin:")
                //        val looking = listOf("X", "RHTC", "QNCRK", "WFFG", "JHM",
                // "GCJDCK","MCBSV","PGKR")
                //        dead.filter { it.any { p -> looking.any { l -> l in p } } }.forEach {
                // it.println()
                // }
                //        looking.any { it in this }.debug("in?")
            }

            grid.debug()
            listOf(grid["X"], grid["QNCRK"], grid["RHTC"])
        }
    }

    enum class OP {
        AT,
        DIFF,
        BETWEEN,
    }

    data class Rule(val locs: List<String>, val op: OP, val pt: IntPoint? = null)

    val wtf = solution {
        val parser = parser {
            lines.map { line ->
                val split = line.split(" ")
                when (split.size) {
                    4 -> Rule(split.take(1), AT, split[3].getIntList().let { [x, y] -> x point y })
                    5 ->
                        Rule(
                            listOf(split.first(), split.last()),
                            DIFF,
                            split[2].getIntList().let { [x, y] -> x point y },
                        )
                    6 -> {
                        val locs = listOf(split[0], split[3], split[5])
                        Rule(locs, BETWEEN)
                    }
                    else -> error("bad input")
                }
            }
        }
        part2(parser) { matches ->
            val grid = buildMap {
                // set points
                val [pts, rest] = matches.partition { it.op == AT }
                pts.forEach { (val locs, val pt) ->
                    put(locs.first(), pt)
                }
                var resolved = pts.toSet()
                var unresolved = rest.toSet()
                while (unresolved.isNotEmpty()) {
                    val newResolved = mutableSetOf<Rule>()
                    // traverse diffs
                    val [difs, tweens] = unresolved.partition { r -> r.op == DIFF }
                    var todo = difs.filter { it.locs.any { it in keys } }
                    while (todo.isNotEmpty()) {
                        todo.forEach { (val locs, val pt) ->
                            val [a, b] = locs
                            if (b in keys && a in keys) continue
                            if (a in keys) {
                                put(b, getValue(a)!! + pt!!)
                            } else {
                                put(a, getValue(b)!! - pt!!)
                            }
                        }
                        newResolved += todo
                        todo = (difs - newResolved).filter { it.locs.any { it in keys } }
                    }

                    //                tweens.firstOrNull { "X" in it.locs }.debug("wtf tween:")
                    // traverse tweens
                    todo = tweens.filter { (it.locs - keys).size == 1 }
                    //                q.firstOrNull { "X" in it.locs }.debug("wtf tween2:")
                    while (todo.isNotEmpty()) {
                        todo.forEach { rule ->
                            val (locs) = rule
                            val (m, a, b) = locs
                            when {
                                a in keys && b in keys -> {
                                    val pointA = get(a)!!
                                    val pointB = get(b)!!
                                    (val x, val y) = (pointB - pointA)
                                    put(m, pointA + (x / 2 point y / 2))
                                }
                                a in keys && m in keys -> {
                                    val pointA = get(a)!!
                                    val pointM = get(m)!!
                                    put(b, pointM + (pointM - pointA))
                                }
                                b in keys && m in keys -> {
                                    val pointB = get(b)!!
                                    val pointM = get(m)!!
                                    put(a, pointM + (pointM - pointB))
                                }
                            }
                        }
                        newResolved += todo
                        todo = (tweens - newResolved).filter { (it.locs - keys).size == 1 }
                    }

                    val circles = (difs - newResolved)
                    fun findPath(start: String, target: String): IntPoint? {
                        val seen = mutableSetOf<String>()
                        fun rec(frm: String, dp: IntPoint): IntPoint? {
                            if (frm == target) return dp
                            seen.add(frm)
                            return circles
                                .filter { c -> frm in c.locs && (c.locs - frm).single() !in seen }
                                .firstNotNullOfOrNull { (val locs, val pt) ->
                                    val [a, b] = locs
                                    if (a == frm) rec(b, dp - pt!!) else rec(a, dp + pt!!)
                                }
                        }

                        return rec(start, Zero)
                    }

                    val newDiffs = mutableSetOf<Rule>()
                    (tweens - newResolved).forEach { rule ->
                        (val locs) = rule
                        val (m, a, b) = locs
                        val ma = findPath(m, a)
                        if (ma != null) {
                            newDiffs += Rule(listOf(a, m), DIFF, ma)
                            newDiffs += Rule(listOf(b, m), DIFF, -1 * ma)
                            newDiffs += Rule(listOf(a, b), DIFF, 2 * ma)
                        } else {
                            val mb = findPath(m, b)
                            if (mb != null) {
                                newDiffs += Rule(listOf(b, m), DIFF, mb)
                                newDiffs += Rule(listOf(a, m), DIFF, -1 * mb)
                                newDiffs += Rule(listOf(b, a), DIFF, 2 * mb)
                            } else {
                                val ab = findPath(a, b)
                                if (ab != null) {
                                    (val x, val y) = ab
                                    newDiffs += Rule(listOf(a, b), DIFF, x point y)
                                    newDiffs += Rule(listOf(a, m), DIFF, x / 2 point y / 2)
                                    newDiffs += Rule(listOf(b, m), DIFF, -x / 2 point -y / 2)
                                }
                            }
                        }
                    }

                    if (newResolved.isEmpty() && (newDiffs - unresolved).isEmpty()) {
                        println("wtf nothing changed")
                        break
                    }
                    resolved = resolved + newResolved
                    unresolved = (unresolved + newDiffs - resolved)
                }

                unresolved.debug("unres[${unresolved.size}]: :")
                unresolved
                    .flatMap { r -> r.locs }
                    .distinct()
                    .debug { "missing[${this.size}]:$this" }
            }
            //
            //            data class Test(val min: IntPoint, val max: IntPoint, val dx: Int) {}
            //            val midR =
            //                grid.values
            //                    .filterNotNull()
            //                    .mapNotNull { (val x, val y) ->
            //                        val max =
            //                            grid.values
            //                                .filterNotNull()
            //                                .filter { (val x2 = x, val y2 = y) ->
            //                                    val dx = (x2 - x)
            //                                    val dy = (y2 - y)
            //                                    (dx == dy)
            //                                }
            //                                .maxByOrNull { (val x2 = x, val y2 = y) ->
            //                                    (x2 - x)
            //                                } ?: return@mapNotNull null
            //                        val min =
            //                            grid.values
            //                                .filterNotNull()
            //                                .filter { (val x2 = x, val y2 = y) ->
            //                                    val dx = (x2 - x)
            //                                    val dy = (y2 - y)
            //                                    (dx == dy)
            //                                }
            //                                .minByOrNull { (val x2 = x, val y2 = y) ->
            //                                    (x2 - x)
            //                                } ?: return@mapNotNull null
            //
            //                        if (min == max) null else Test(min, max, max.x - min.x)
            //                    }
            //                    .distinct()
            //                    .sortedByDescending { (val dx) -> dx }
            //                    .debug { "R[${this.size}]:$this" }
            //
            //            val midL =
            //                grid.values
            //                    .filterNotNull()
            //                    .mapNotNull { (val x, val y) ->
            //                        val max =
            //                            grid.values
            //                                .filterNotNull()
            //                                .filter { (val x2 = x, val y2 = y) ->
            //                                    val dx = (x2 - x)
            //                                    val dy = (y2 - y)
            //                                    (-dx == dy)
            //                                }
            //                                .maxByOrNull { (val x2 = x, val y2 = y) ->
            //                                    (y2 - y)
            //                                } ?: return@mapNotNull null
            //                        val min =
            //                            grid.values
            //                                .filterNotNull()
            //                                .filter { (val x2 = x, val y2 = y) ->
            //                                    val dx = (x2 - x)
            //                                    val dy = (y2 - y)
            //                                    (-dx == dy)
            //                                }
            //                                .minByOrNull { (val x2 = x, val y2 = y) ->
            //                                    (y2 - y)
            //                                } ?: return@mapNotNull null
            //
            //                        if (min == max) null else Test(min, max, max.x - min.x)
            //                    }
            //                    .distinct()
            //                    .sortedByDescending { (val dx) -> dx }
            //                    .debug { "L[${this.size}]:$this" }
            //
            //            midR
            //                .firstNotNullOfOrNull { r ->
            //                    midL
            //                        .firstOrNull { l ->
            //                            r.min.y == l.min.y && r.max.y == l.max.y
            //                        }
            //                        ?.let { r to it }
            //                }
            //                .debug { "same:$this" }
            //
            //            val minx = grid.values.minOf { it!!.x }
            //            val maxx = grid.values.maxOf { it!!.x }
            //            val miny = grid.values.minOf { it!!.y }
            //            val maxy = grid.values.maxOf { it!!.y }
            //            (maxx - minx).debug("dx")
            //            (maxy - miny).debug("dy")
            //            val locs = grid.values.toSet()
            //            (miny..maxy).forEach { y ->
            //                (minx..maxx).forEach { x ->
            //                    val c = if (x point y in locs) "#" else "."
            //                    print(c)
            //                }
            //                print("\n")
            //            }

            grid.values.size
        }
    }

    val wtf2 = solution {
        val parser = parser {
            lines.map { line ->
                val split = line.split(" ")
                when (split.size) {
                    4 -> Rule(split.take(1), AT, split[3].getIntList().let { [x, y] -> x point y })
                    5 ->
                        Rule(
                            listOf(split.first(), split.last()),
                            DIFF,
                            split[2].getIntList().let { [x, y] -> x point y },
                        )
                    6 -> {
                        val locs = listOf(split[0], split[3], split[5])
                        Rule(locs, BETWEEN)
                    }
                    else -> error("bad input")
                }
            }
        }
        part2(parser) { rules ->
            //            val diffs = rules.filter { it.op == DIFF }
            //            val tweens = rules.filter { it.op == BETWEEN }
            //
            //            val difmap = buildMap {
            //                diffs.forEach { rule ->
            //
            //                }
            //            }
            //
            //
            //            (tweens).forEach { rule ->
            //                (val locs) = rule
            //                val (m, a, b) = locs
            //                val ma = findPath(m, a)
            //                if (ma != null) {
            //                    newDiffs += Rule(listOf(a, m), DIFF, ma)
            //                    newDiffs += Rule(listOf(b, m), DIFF, -1 * ma)
            //                    newDiffs += Rule(listOf(a, b), DIFF, 2 * ma)
            //                } else {
            //                    val mb = findPath(m, b)
            //                    if (mb != null) {
            //                        newDiffs += Rule(listOf(b, m), DIFF, mb)
            //                        newDiffs += Rule(listOf(a, m), DIFF, -1 * mb)
            //                        newDiffs += Rule(listOf(b, a), DIFF, 2 * mb)
            //                    } else {
            //                        val ab = findPath(a, b)
            //                        if (ab != null) {
            //                            (val x, val y) = ab
            //                            newDiffs += Rule(listOf(a, b), DIFF, x point y)
            //                            newDiffs += Rule(listOf(a, m), DIFF, x / 2 point y / 2)
            //                            newDiffs += Rule(listOf(b, m), DIFF, -x / 2 point -y / 2)
            //                        }
            //                    }
            //                }
            //            }
        }
    }
}
