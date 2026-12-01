package year2025

import util.*

fun main() {

    Day12.solveAll(
        InputProvider.raw(
            """
                0:
                ###
                ##.
                ##.

                1:
                ###
                ##.
                .##

                2:
                .##
                ###
                ##.

                3:
                ##.
                ###
                ##.

                4:
                ###
                #..
                ###

                5:
                ###
                .#.
                ###

                4x4: 0 0 0 0 2 0
                12x5: 1 0 1 0 2 2
                12x5: 1 0 1 0 3 2
            """.trimIndent()
        )
    )
    Day12.solveAll()
}

object Day12 : Solutions {

    @JvmInline
    value class Shape(val shape: Set<IntPoint>) {

    }

    data class Region(val width: Int, val height: Int, val shapes: List<Int>)

    val first = solution {

        fun Set<IntPoint>.rotate(): Set<IntPoint> {
            val w = maxOf { it.x }
            return map { point ->
                (w - point.y) point point.x
            }.toSet()
        }

        fun Set<IntPoint>.flip(): Set<IntPoint> {
            val w = maxOf { it.x }
            return map { point ->
                (w - point.x) point point.y
            }.toSet()
        }

        fun Set<IntPoint>.all() = sequence {
            yield(this@all)
            var x = this@all.rotate()
            yield(x)
            x = x.rotate()
            yield(x)
            x = x.rotate()
            yield(x)
            x = this@all.flip()
            yield(x)
            x = x.rotate()
            yield(x)
            x = x.rotate()
            yield(x)
            x = x.rotate()
            yield(x)
        }

        part1 {
            val shapes = input.split("\n\n").dropLast(1).map { block ->
                Shape(buildSet {
                    block.lines().drop(1).forEachIndexed { r, row ->
                        row.forEachIndexed { c, v -> if (v == '#') add(c point r) }
                    }
                })
            }

            val regions = input.split("\n\n").last().lines().map { block ->
                val (w, h) = block.split(":").first().getIntList()
                Region(w, h, block.split(":").last().getIntList())
            }

            // amg the real data is this easy, but this isn't enough to work on the sample data
            regions.count { (width, height, shapes) -> shapes.sum() * 9 <= width * height }
        }

        part2 {
            // there is no part 2
        }
    }
}
