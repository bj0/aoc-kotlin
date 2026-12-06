@file:Suppress("unused")

package year2026

import kotlin.math.max
import kotlin.math.sqrt
import util.*

fun main() {
  //  Day6.solveAll(
  //    InputProvider.raw(
  //      """
  //      7-8
  //      6-9,8
  //      1-4,6
  //      5-7,6,2
  //      9-2,4
  //      3-1
  //      8-3
  //      """
  //        .trimIndent(),
  //    ),
  //  )
  Day6.solveAll()
}

object Day6 : Solutions {
  val first = solution {
    // build map of connection
    val map = parser {
      buildMap {
        lines.forEach { line ->
          val [frm, group] = line.split("-")
          group.split(",").forEach { to ->
            getOrPut(frm) { mutableSetOf() }.add(to)
            getOrPut(to) { mutableSetOf() }.add(frm)
          }
        }
      }
    }

    part1(map) { map ->
      // create a copy and strip away outer layers until only one left
      val state = map.toMutableMap()
      while (state.size > 1) {
        val remove = state.filterValues { it.size != 4 }.keys
        state -= remove
        state.values.forEach { it.removeAll(remove) }
      }
      state.keys.single()
    }

    part2(map) { map ->
      val grid = mutableMapOf<String, IntPoint>()
      val corners = map.filterValues { it.size == 2 }
      val start = corners.keys.first()
      grid[start] = 0 point 0
      val [down, right] = map[start]!!.toList()
      // walk down top side
      var curr: String? = right
      var dn = 1
      while (curr != null) {
        grid[curr] = dn point 0
        dn += 1
        val last = curr
        // find next edge
        curr =
          (map[curr]!!.filter {
              ((map[it]!!.size == 3) && (it !in grid))
            })
            .singleOrNull()
        if (curr == null) {
          // no more edges, at a corner
          map[last]!!.first { it in corners }.let { grid[it] = dn point 0 }
        }
      }
      // walk down left side
      curr = down
      dn = 1
      while (curr != null) {
        grid[curr] = 0 point dn
        dn += 1
        val last = curr
        // find next edge
        curr =
          (map[curr]!!.filter {
              ((map[it]!!.size == 3) && (it !in grid))
            })
            .singleOrNull()
        if (curr == null) {
          // no more edges, hit a corner
          map[last]!!.first { it in corners }.let { grid[it] = dn point 0 }
        }
      }

      // fill in center a diagonal at a time
      var diagonal = map[start]!!.flatMap { map[it]!! }.toSet() - grid.keys
      while (diagonal.isNotEmpty()) {
        diagonal.forEach { item ->
          // find adjoining points already set (up and left)
          map[item]!!
            .filter { neighbor -> neighbor in grid.keys }
            .let { [a, b] ->
              val ap = grid[a]!!
              val bp = grid[b]!!
              // point always moves down & right
              grid[item] = max(ap.x, bp.x) point max(ap.y, bp.y)
            }
        }
        // next diagonal
        diagonal = diagonal.flatMap { map[it]!! - grid.keys }.toSet()
      }
      val p1 = grid["1"]!!
      val p1r = 47 point 30

      // our input appears to be properly aligned already, otherwise need to check (p2-p1) & (p3-p2)
      val ptarget = grid["2026"]!!
      ((ptarget - p1) + p1r).let { "${it.x},${it.y}" }
    }
  }

  val simpler = solution {
    val map = parser {
      buildMap {
        lines.forEach { line ->
          val [frm, group] = line.split("-")
          group.split(",").forEach { to ->
            getOrPut(frm) { mutableSetOf() }.add(to)
            getOrPut(to) { mutableSetOf() }.add(frm)
          }
        }
      }
    }

    part2(map) { map ->
      val grid = mutableMapOf<String, IntPoint>()
      val start = map.filterValues { it.size == 2 }.keys.first()
      val [down, right] = map[start]!!.toList()
      grid[start] = 0 point 0
      grid[right] = 1 point 0
      grid[down] = 0 point 1

      var diagonal = (map[right]!! - grid.keys) intersect (map[down]!! - grid.keys)
      // flood walk from corner
      while (diagonal.isNotEmpty()) {
        // next diagonal
        diagonal = buildSet {
          diagonal.forEach { item ->
            // grab values on prev diagonal
            val setNeighbors = map[item]!!.filter { neighbor -> neighbor in grid.keys }
            if (setNeighbors.size == 1) {
              // on edge
              val prev = grid[setNeighbors.single()]!!
              grid[item] = prev + if (prev.x == 0) 0 point 1 else 1 point 0
            } else {
              val [a, b] = setNeighbors.map { grid[it]!! }
              val x = max(a.x, b.x)
              val y = max(b.y, b.y)
              grid[item] = x point y
            }
            // add next diagonal items
            addAll(map[item]!!.filter { it !in setNeighbors })
          }
        }
      }

      val p1 = grid["1"]!!
      val p1r = 47 point 30

      // our input appears to be properly aligned already, otherwise need to check (p2-p1) &
      // (p3-p2)
      val ptarget = grid["2026"]!!
      ((ptarget - p1) + p1r).let { "${it.x},${it.y}" }
    }
  }

  val marcin = solution {
    // build map of connection
    val map = parser {
      buildMap {
        lines.forEach { line ->
          val [frm, group] = line.split("-")
          group.split(",").forEach { to ->
            getOrPut(frm) { mutableListOf() }.add(to)
            getOrPut(to) { mutableListOf() }.add(frm)
          }
        }
      }
    }

    part2(map) { map ->
      val size = sqrt(map.size.toDouble()).toInt()
      val grid = mutableMapOf<IntPoint, String?>()

      val corner = map.entries.first { it.value.size == 2 }
      grid[0 point 0] = corner.key
      grid[1 point 0] = corner.value[1]
      grid[0 point 1] = corner.value[0]

      for (y in 0 until size) {
        for (x in 0 until size) {
          val point = x point y
          if (grid[point] != null) continue
          val isHoSide = x == 0 || x == size - 1
          val isVertSide = y == 0 || y == size - 1
          val neighborCount =
            if (isHoSide && isVertSide) 2 else if (isHoSide || isVertSide) 3 else 4
          val existingNeighbors = point.neighbors().mapNotNull { grid[it] } // .filter { it != "0" }

          grid[point] =
            map
              .asSequence()
              .filter { it.value.size == neighborCount }
              .filter { it.key !in grid.values }
              .filter { existingNeighbors.all { n -> n in it.value } }
              .map { it.key }
              .firstOrNull()
        }
      }

      val offset = (47 point 30) - grid.entries.first { it.value == "1" }.key

      val target = grid.entries.first { it.value == "2026" }.key
      (val x, val y) = target + offset
      "$x,$y"
    }
  }

  val simplerM = solution {
    // build map of connection
    val map = parser {
      buildMap {
        lines.forEach { line ->
          val [frm, group] = line.split("-")
          group.split(",").forEach { to ->
            getOrPut(frm) { mutableListOf() }.add(to)
            getOrPut(to) { mutableListOf() }.add(frm)
          }
        }
      }
    }

    part2(map) { map ->
      val size = sqrt(map.size.toDouble()).toInt()
      val grid = mutableMapOf<IntPoint, String?>()

      val corner = map.entries.first { it.value.size == 2 }
      grid[0 point 0] = corner.key
      grid[1 point 0] = corner.value[1]
      grid[0 point 1] = corner.value[0]

      // fill grid step by step
      for (y in 0 until size) {
        for (x in 0 until size) {
          val point = x point y
          if (grid[point] != null) continue
          val isHoSide = x == 0 || x == size - 1
          val isVertSide = y == 0 || y == size - 1
          val neighborCount =
            if (isHoSide && isVertSide) 2 else if (isHoSide || isVertSide) 3 else 4
          val existingNeighbors = point.neighbors().mapNotNull { grid[it] } // .filter { it != "0" }

          // search only those connected to a previously set ajoining point
          val prev = grid[if (y == 0) (x - 1 point y) else (x point y - 1)]
          val pool = map[prev!!]!!.map { it to map[it]!! }

          grid[point] =
            pool
              .asSequence()
              .filter { it.second.size == neighborCount }
              .filter { it.first !in grid.values }
              .filter { existingNeighbors.all { n -> n in it.second } }
              .map { it.first }
              .firstOrNull()
        }
      }
      val offset = (47 point 30) - grid.entries.first { it.value == "1" }.key

      val target = grid.entries.first { it.value == "2026" }.key
      (val x, val y) = target + offset
      "$x,$y"
    }
  }
}
