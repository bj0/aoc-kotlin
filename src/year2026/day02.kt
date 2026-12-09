@file:Suppress("unused", "SpellCheckingInspection")

package year2026

import util.*

fun main() {
    //  Day2.solveAll(InputProvider.raw("obbvb"))
    //  Day2.solveAll(InputProvider.raw("vrvbvg"))
    //  Day2.solveAll(InputProvider.raw("rybryb"))
    Day2.solveAll()
}

object Day2 : Solutions {
    const val WP = "roygbvroygbv"
    val first = solution {
        part1 {
            input
                .fold(0 to 0) { [total, pos], next ->
                    val dist = WP.indexOf(next, pos + 1) - pos
                    (total + dist) to ((pos + dist) % 6)
                }
                .first
        }

        part2 {
            val counts = input.groupingBy { it }.eachCount()
            var lastIndex = 0
            var total = 0
            "rvbgyo"
                .forEachIndexed { index, ch ->
                    if (counts[ch] != null) {
                        total += (6 - (index - lastIndex)) + (counts[ch]!! - 1) * 6
                        lastIndex = index
                    }
                }
            total
        }
    }

    val nice = solution {
        part1 {
            val wp = "roybgv".withIndex().associate { (val index, val value) -> value to index }
            (listOf(0) + input.map { wp[it]!! }).windowed(2).sumOf { [frm, to] ->
                if (to == frm) 6 else (to - frm).mod(6)
            }
        }

        part2 {
            input.length * 6 - 5
        }
    }
}
