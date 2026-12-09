package year2026

import util.*

fun main() {
    //  Day3.solveAll(
    //    InputProvider.raw(
    //      """
    // #.#.#
    // .....
    // #.#.#
    // .....
    // #.#.#
    // """,
    //    ),
    //  )
    Day3.solveAll(
        InputProvider.raw(
            """
#.###
.##.#
##.##
.#.#.
.##.#
""",
        ),
    )
    Day3.solveAll(
        InputProvider.raw(
            """
#######
#######
#######
#######
#######
#######
#######
""",
        ),
    )
    Day3.solveAll()
}

object Day3 : Solutions {
    val first = solution {
        part1() {
            val grid = input.toGrid().findAll { _, ch -> ch == '#' }
            // look at all diagonals and see if there are matching corners
            grid.sumOf { (val x, val y) ->
                grid
                    .filter { (val x1 = x, val y1 = y) -> x1 > x && y1 > y && (x - x1) == (y - y1) }
                    .count { (val x1 = x, val y1 = y) ->
                        (x point y1 in grid && x1 point y in grid)
                    }
            }
        }

        part2 {
            val grid = input.toGrid().findAll { _, ch -> ch == '#' }.toList()
            fun count(grid: List<LongPoint>): Long {
                if (grid.isEmpty()) return 0L

                val p = grid.first()
                // for each point, find each pair and see if they form a square by walking clockwise
                // using recursion just to drop used pts so no dupes
                return grid.drop(1).count { p2 ->
                    val dx = p2.x - p.x
                    val dy = p2.y - p.y
                    val p3 = (p2.x - dy) point (p2.y + dx)
                    val p4 = (p3.x - dx) point (p3.y - dy)
                    (p3 in grid && p4 in grid)
                } + count(grid.drop(1))
            }

            count(grid)
        }
    }
}
