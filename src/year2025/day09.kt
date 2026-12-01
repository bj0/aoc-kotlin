package year2025

import util.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

fun main() {
    Day9.solveAll(
        InputProvider.raw(
            """
                7,1
                11,1
                11,7
                9,7
                9,5
                2,5
                2,3
                7,3
            """.trimIndent()
        )
    )
    Day9.solveAll()
}

object Day9 : Solutions {

    fun List<LongPoint>.combinations() = sequence {
        dropLast(1).forEachIndexed { i, point ->
            drop(i + 1).forEach { point2 ->
                yield(point to point2)
            }
        }
    }


    val first = solution {
        part1 {
            val points = lines.map { it.getLongList().let { (x, y) -> x point y } }
            points.combinations().maxOf { (a, b) ->
                (abs(a.x - b.x) + 1) * (abs(a.y - b.y) + 1)
            }
        }

        part2 {
            // this works but takes forever
//            val points = lines.map { it.getLongList().let { (x, y) -> x point y } }
//            val poly = buildSet {
//                (points + points.first()).zipWithNext().forEach { (a, b) ->
//                    when {
//                        a.x == b.x -> addAll((min(a.y, b.y)..max(a.y, b.y)).map { a.x point it })
//                        a.y == b.y -> addAll((min(a.x, b.x)..max(a.x, b.x)).map { it point a.y })
//                    }
//
//                }
//            }
//
//            points.combinations().sortedByDescending { (a, b) ->
//                (abs(a.x - b.x) + 1) * (abs(a.y - b.y) + 1)
//            }.first { (a, b) ->
//                poly.polyCheck(a, b)
//            }.let { (a, b) -> (abs(a.x - b.x) + 1) * (abs(a.y - b.y) + 1) }
        }
    }


    context(pol: Set<LongPoint>)
    fun LongPoint.ptCheck(): Boolean {
        if (this in pol) return true
        val maxx = pol.maxOf { it.x }
        val maxy = pol.maxOf { it.y }

        return generateSequence(this) { p -> (p.x + 1) point (p.y + 1) }.takeWhile { it.x <= maxx + 1 && it.y <= maxy + 1 }
            .count { it in pol } % 2 == 1
    }

    infix fun LongPoint.lineTo(b: LongPoint) = when {
        x == b.x -> (y..b.y).map { x point it }
        y == b.y -> (x..b.x).map { it point y }
        else -> error("dont line up")
    }

    enum class Spot { BORDER, INSIDE }

    context(poly: Set<LongPoint>)
    fun checkLine(a: LongPoint, b: LongPoint): Boolean {
        var last = Spot.BORDER
        for (p in a lineTo b) {
            when {
                p in poly -> last = Spot.BORDER
                else -> {
                    when (last) {
                        Spot.INSIDE -> {}
                        Spot.BORDER -> {
                            if (p.ptCheck())
                                last = INSIDE
                            else
                                return false
                        }
                    }
                }
            }
        }
        return true
    }

    fun Set<LongPoint>.polyCheck(a: LongPoint, b: LongPoint): Boolean {
        val minx = min(a.x, b.x)
        val maxx = max(a.x, b.x)
        val miny = min(a.y, b.y)
        val maxy = max(a.y, b.y)

        return checkLine(minx point miny, minx point maxy) &&
                checkLine(minx point miny, maxx point miny) &&
                checkLine(minx point maxy, maxx point maxy) &&
                checkLine(maxx point miny, maxx point maxy)
    }

    val vcheck = solution {
        fun polyCheck2(points: Set<LongPoint>, a: LongPoint, b: LongPoint): Boolean {
            val minx = min(a.x, b.x)
            val maxx = max(a.x, b.x)
            val miny = min(a.y, b.y)
            val maxy = max(a.y, b.y)

            return points.none { pt -> pt.x in minx + 1..<maxx && pt.y in miny + 1..<maxy }//.debug { "$this: a=$a,b=$b" }
        }

        part2 {
            val points = lines.map { it.getLongList().let { (x, y) -> x point y } }
            val poly = buildSet {
                (points + points.first()).zipWithNext().forEach { (a, b) ->
                    when {
                        a.x == b.x -> addAll((min(a.y, b.y)..max(a.y, b.y)).map { a.x point it })
                        a.y == b.y -> addAll((min(a.x, b.x)..max(a.x, b.x)).map { it point a.y })
                    }

                }
            }

            points.combinations().sortedByDescending { (a, b) ->
                (abs(a.x - b.x) + 1) * (abs(a.y - b.y) + 1)
            }.first { (a, b) ->
                polyCheck2(poly, a, b)
            }.let { (a, b) -> (abs(a.x - b.x) + 1) * (abs(a.y - b.y) + 1) }

        }

    }
}
