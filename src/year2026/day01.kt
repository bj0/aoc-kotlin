package year2026

import util.*

fun main() {
  Day1.solveAll()
}

object Day1 : Solutions {
  val first = solution {
    part1 {
      lines
        .fold(mapOf<String, Int>()) { map, id ->
          map + (id to (map[id] ?: 0) + 1)
        }
        .entries
        .sortedBy { it.value }
        .takeLast(3)
        .fold(1) { acc, entry -> acc * entry.key.toInt() }
    }

    part2 {
      lines
        .fold(mapOf<String, Int>()) { map, id ->
          map + (id to (map[id] ?: 0) + 1)
        }
        .entries
        .sortedBy { it.value }
        .take(3)
        .fold(1) { acc, entry -> acc * entry.key.toInt() }
    }
  }

  val grouping = solution {
    part1 {
      input
        .getInts()
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(3)
        .map { it.key }
        .reduce(Int::times)
    }

    part2 {
      input
        .getInts()
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedBy { it.value }
        .take(3)
        .map { it.key }
        .reduce(Int::times)
    }
  }
}
