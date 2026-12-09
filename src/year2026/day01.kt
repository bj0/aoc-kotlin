@file:Suppress("unused")

package year2026

import util.*

fun main() {
    Day1.solveAll()
}

object Day1 : Solutions {
    val first = solution {
        val ids = parser { input.getInts() }
        part1(ids) { ids ->
            ids.fold(mapOf<Int, Int>()) { map, id ->
                    map + (id to (map[id] ?: 0) + 1)
                }
                .entries
                .sortedBy { it.value }
                .takeLast(3)
                .fold(1) { acc, entry -> acc * entry.key }
        }

        part2(ids) { ids ->
            ids.fold(mapOf<Int, Int>()) { map, id ->
                    map + (id to (map[id] ?: 0) + 1)
                }
                .entries
                .sortedBy { it.value }
                .take(3)
                .fold(1) { acc, entry -> acc * entry.key }
        }
    }

    val grouping = solution {
        val ids = parser { input.getInts() }
        part1(ids) { ids ->
            ids.groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(3)
                .map { it.key }
                .reduce(Int::times)
        }

        part2(ids) { ids ->
            ids.groupingBy { it }
                .eachCount()
                .entries
                .sortedBy { it.value }
                .take(3)
                .map { it.key }
                .reduce(Int::times)
        }
    }
}
