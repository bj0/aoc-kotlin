@file:Suppress("unused")

package year2026

import java.util.LinkedList
import kotlin.math.sqrt
import util.InputProvider
import util.Solutions
import util.getIntList
import util.input
import util.lines
import util.minus
import util.parser
import util.part1
import util.part2
import util.plus
import util.solution
import util.solveAll
import year2023.Day03.part2

fun main() {
    Day8.solveAll(
        InputProvider.raw(
            """
            Seed: abcde
            Password start: 60
            Password length: 8
            """
                .trimIndent(),
        ),
    )
    Day8.solveAll()
}

object Day8 : Solutions {
    data class Params(val seed: String, val start: Int, val length: Int)

    val first = solution {
        val input = parser {
            val seed = lines.first().split(" ").last()
            val start = lines[1].getIntList().last()
            val length = lines[2].getIntList().last()
            Params(seed, start, length)
        }

        part1(input) { (val seed, val start, val length) ->
            // brute force
            sequence {
                    var curr = seed
                    var i = 0
                    while (true) {
                        yield(curr)
                        curr += curr.drop(i).take(i + 1).reversed()
                        i += 1
                    }
                }
                .dropWhile { it.length < start + length }
                .first()
                .drop(start - 1)
                .take(length)
        }

        part2(input) { (val seed, val start, val length) ->
            // build a "source" series that gets used to pull the target area from
            val try2 = sequence {
                var curr = LinkedList(seed.toList())
                var i = 0
                var j = 0
                while (true) {
                    yieldAll(curr.slice(j until curr.size))
                    j += curr.size - j - 1
                    curr.addAll(
                        curr.slice(0..i).reversed(),
                    )
                    curr.removeFirst()
                    i += 1
                }
            }

            fun <T> Sequence<T>.drop(n: Long): Sequence<T> {
                require(n >= 0L) { "Requested element count $n is less than zero." }
                if (n == 0L) return this

                return sequence {
                    var remaining = n
                    for (element in this@drop) {
                        if (remaining > 0L) {
                            remaining--
                        } else {
                            yield(element)
                        }
                    }
                }
            }

            // each step adds n*(n+1)/2 new chars on, so end of string after each step is n*(n+3)/2
            // + seed.length
            // want the end because it's reversed
            val seedLength = seed.length
            val T = 100_000_000_000_000L
            val [idx, n] =
                sequence {
                    var i = 0L
                    while (true) {
                        yield(i to i * (i + 3) / 2 + seedLength)
                        i += 1
                    }
                }
                // grab the end of the block that includes the password
                .dropWhile { it.second < T }
                    .first()

            // move back from the end of the block (beginning of the source)
            try2
                .drop(
                    (idx + (n - T) - start - length + 2),
                )
                .take(length)
                .toList()
                .reversed()
                .joinToString("")
        }
    }

    // this solution follows the same math idea but doesn't generate a seed sequence, just follows
    // indices back (much faster)
    val mk = solution {
        val input = parser {
            val seed = lines.first().split(" ").last()
            val start = lines[1].getIntList().last()
            val length = lines[2].getIntList().last()
            Params(seed, start, length)
        }

        // start of block at nth step (end of n-1 step) (n-1)*n/2
        fun Params.blockStart(step: Long): Long = seed.length + step * (step - 1) / 2

        // quadratic equation to find n^2 + n - 2(j-seed),
        fun Params.stepOf(index: Long): Long =
            ((1 + sqrt(8.0 * (index - seed.length) + 1)) / 2).toLong()

        // depth into block (i - block), but from the end (reversed): 2*(n-1) is the last pos
        fun Params.sourceOf(index: Long): Long =
            stepOf(index).let { step -> 2 * step - 2 - index + blockStart(step) }

        fun Params.letterAt(index: Long): Char =
            generateSequence(index, ::sourceOf).first { it < seed.length }.let { seed[it.toInt()] }

        fun Params.password(offset: Long = 0L): String =
            (start + offset - 1..<start + offset - 1 + length).map(::letterAt).joinToString("")

        part1(input) { params ->
            params.password()
        }
        part2(input) { params ->
            params.password(100_000_000_000_000)
        }
    }
}
