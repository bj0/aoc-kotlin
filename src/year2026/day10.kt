@file:Suppress("unused")

package year2026

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import util.Direction
import util.Grid
import util.InputProvider
import util.LongPoint
import util.Solutions
import util.debug
import util.graph.aStar
import util.graph.dijkstra
import util.graph.dijkstraAll
import util.input
import util.mdist
import util.neighbors
import util.parser
import util.part1
import util.part2
import util.plus
import util.solution
import util.solve
import util.solveAll
import util.toGrid

fun main() {
    Day10.solveAll(
        InputProvider.raw(
            """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################

            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################

            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################
            """
                .trimIndent(),
        ),
    )
    //    Day10.solveAll()
    Day10::try2.solve()

    // maybe try eliminating directions are individually duplicates?
}

context(g: Grid<Char>)
fun LongPoint.isOpen() = this in g && g[this] != '#'

context(g: Grid<Char>)
fun LongPoint.isSafe() = g[this] == 'S'

object Day10 : Solutions {

    fun LongPoint.directionTo(other: LongPoint) =
        when {
            other.x > x -> Direction.Right
            x > other.x -> Left
            other.y > y -> Down
            else -> Up
        }

    context(g: Grid<Char>)
    fun LongPoint.findDirs(): Set<Direction> =
        dijkstraAll(
                start = this,
                isEnd = { it.isSafe() },
                cost = { _, _ -> 1 },
                choices = { p ->
                    yieldAll(p.neighbors().filter { it.isOpen() })
                },
            )
            .mapNotNull { sol ->
                sol.path.takeIf { path -> path.size > 1 }?.let { [a, b] -> a.directionTo(b) }
            }
            .toSet()

    context(g: Grid<Char>)
    fun LongPoint.findPath(): List<LongPoint> =
        dijkstra(
                start = this,
                isEnd = { it.isSafe() },
                cost = { _, _ -> 1 },
                choices = { p ->
                    yieldAll(p.neighbors().filter { it.isOpen() })
                },
            )
            .path

    val first = solution {
        val parser = parser {
            input.split("\n\n").map { section -> section.toGrid() }
        }

        part1(parser) { grids ->
            grids
                .map { grid ->
                    val robots = grid.findAll { point, ch -> ch == '@' }

                    context(grid) {
                        robots.sumOf { robot ->
                            dijkstra(
                                    start = robot,
                                    initialCost = 0L,
                                    isEnd = { it.isSafe() },
                                    cost = { _, _ -> 1L },
                                    choices = {
                                        yieldAll(
                                            it.neighbors().filter {
                                                it.isOpen()
                                            },
                                        )
                                    },
                                )
                                .dist
                        }
                    }
                }
                .reduce(Long::times)
        }

        // solves examples in < 400ms but blows up on input
        part2(parser) { grids ->
            data class State(val robots: Set<LongPoint>)
            coroutineScope {
                grids
                    .map { grid ->
                        async(Dispatchers.Default) {
                            val robots = grid.findAll { point, ch -> ch == '@' }
                            context(grid) {
                                    dijkstra(
                                            start = robots,
                                            initialCost = 0L,
                                            isEnd = { it.all { r -> r.isSafe() } },
                                            cost = { _, _ -> 1L },
                                        ) { rs ->
                                            Direction.entries.forEach { direction ->
                                                val step = rs.map { r -> r + direction }
                                                if (step.any { it.isOpen() }) {
                                                    yield(
                                                        step
                                                            .zip(rs)
                                                            .map { [r1, r0] ->
                                                                if (r1.isOpen()) r1 else r0
                                                            }
                                                            .toSet(),
                                                    )
                                                }
                                            }
                                        }
                                        .dist
                                }
                                .debug { "got:$this" }
                        }
                    }
                    .awaitAll()
                    .reduce(Long::times)
            }
        }
    }

    val try2 = solution {
        val parser = parser {
            input.split("\n\n").map { section -> section.toGrid() }
        }

        // takes ~ 30s on input
        part2(parser) { grids ->
            coroutineScope {
                grids
                    .mapIndexed { index, grid ->
                        async(Dispatchers.Default) {
                            val robots = grid.findAll { point, ch -> ch == '@' }.toList()
                            val shelters = grid.findAll { point, ch -> ch == 'S' }.toList()

                            context(grid) {
                                    aStar(
                                            start = robots,
                                            isEnd = { it.all { r -> r.isSafe() } },
                                            cost = { _, _ -> 1L },
                                            heuristic = { rs ->
                                                rs.zip(shelters).sumOf { [r, s] -> r mdist s } /
                                                    rs.size
                                            },
                                        ) { rs ->
                                            Direction.entries.forEach { direction ->
                                                val step = rs.map { r -> r + direction }
                                                if (step.any { it.isOpen() }) {
                                                    yield(
                                                        step.zip(rs).map { [r1, r0] ->
                                                            if (r1.isOpen()) r1 else r0
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                        .dist
                                }
                                .debug { "got $index: $this" }
                        }
                    }
                    .awaitAll()
                    .reduce(Long::times)
            }
        }
    }
}
