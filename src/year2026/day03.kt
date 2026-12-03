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
      grid.sumOf { p ->
        grid
          .filter { it.x > p.x && it.y > p.y && (p.x - it.x) == (p.y - it.y) }
          .count { p2 ->
            (p.x point p2.y in grid && p2.x point p.y in grid)
          }
      }
    }

    part2 {
      val grid = input.toGrid().findAll { _, ch -> ch == '#' }.toList()
      fun count(grid: List<LongPoint>): Long {
        if (grid.isEmpty()) return 0L

        val p = grid.first()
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
