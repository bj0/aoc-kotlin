@file:Suppress("unused")

package year2026

import arrow.core.right
import util.Grid
import util.InputProvider
import util.LongPoint
import util.Solutions
import util.down
import util.input
import util.left
import util.neighbors
import util.parser
import util.part1
import util.part2
import util.point
import util.right
import util.solution
import util.solveAll
import util.toGrid
import util.toStringGrid
import util.up

fun main() {
    Day9.solveAll(
        InputProvider.raw(
            """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
            """
                .trimIndent(),
        ),
    )
    //    Day9.solveAll(
    //        InputProvider.raw(
    //            """
    //            F-7
    //            |#|
    //            L-J
    //            """
    //                .trimIndent(),
    //        ),
    //    )
    Day9.solveAll(
        InputProvider.raw(
            """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
            """
                .trimIndent(),
        ),
    )

    //    Day9.solveAll()
}

object Day9 : Solutions {

    fun Char.printTimeAt(point: LongPoint) =
        when (this) {
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> error("Unexpected character $this")
        }.let { n -> (1 + point.y + point.x * 1000) * n }

    context(grid: Grid<Char>)
    fun LongPoint.connectsRight() = grid[right] in "-7J".toList()

    context(grid: Grid<Char>)
    fun LongPoint.connectsDown() = grid[down] in "|LJ".toList()

    context(grid: Grid<Char>)
    fun LongPoint.connectsLeft() = grid[left] in "L-F".toList()

    context(grid: Grid<Char>)
    fun LongPoint.connectsUp() = grid[up] in "|7F".toList()

    context(grid: Grid<Char>)
    fun LongPoint.isOpen() = grid[this] == '.'

    context(grid: Grid<Char>)
    fun LongPoint.noConnections() =
        listOf(connectsUp(), connectsRight(), connectsDown(), connectsLeft()).none { it }

    context(grid: Map<LongPoint, Char>)
    fun LongPoint.connectsRight() = grid[right] in "-7J".toList()

    context(grid: Map<LongPoint, Char>)
    fun LongPoint.connectsDown() = grid[down] in "|LJ".toList()

    context(grid: Map<LongPoint, Char>)
    fun LongPoint.connectsLeft() = grid[left] in "L-F".toList()

    context(grid: Map<LongPoint, Char>)
    fun LongPoint.connectsUp() = grid[up] in "|7F".toList()

    context(grid: Map<LongPoint, Char>)
    fun LongPoint.isOpen() = grid[this] == '.'

    context(grid: Map<LongPoint, Char>)
    fun LongPoint.noConnections() =
        listOf(connectsUp(), connectsRight(), connectsDown(), connectsLeft()).none { it }

    context(grid: Grid<Char>)
    fun LongPoint.getTrace(): Char? {
        val open = neighbors().count { it.isOpen() }
        return when {
            connectsUp() && connectsDown() -> '|'
            connectsLeft() && connectsRight() -> '-'
            connectsDown() && connectsRight() -> 'F'
            connectsDown() && connectsLeft() -> '7'
            connectsUp() && connectsRight() -> 'L'
            connectsUp() && connectsLeft() -> 'J'

            open == 1 && connectsUp() && down.isOpen() -> '|'
            open == 1 && connectsLeft() && right.isOpen() -> '-'
            open == 1 && connectsDown() && right.isOpen() -> 'F'
            open == 1 && connectsDown() && left.isOpen() -> '7'
            open == 1 && connectsUp() && right.isOpen() -> 'L'
            open == 1 && connectsUp() && left.isOpen() -> 'J'

            open == 1 && up.isOpen() && connectsDown() -> '|'
            open == 1 && left.isOpen() && connectsRight() -> '-'
            open == 1 && down.isOpen() && connectsRight() -> 'F'
            open == 1 && down.isOpen() && connectsLeft() -> '7'
            open == 1 && up.isOpen() && connectsRight() -> 'L'
            open == 1 && up.isOpen() && connectsLeft() -> 'J'

            open == 2 && noConnections() && up.isOpen() && down.isOpen() -> '|'
            open == 2 && noConnections() && left.isOpen() && right.isOpen() -> '-'
            open == 2 && noConnections() && down.isOpen() && right.isOpen() -> 'F'
            open == 2 && noConnections() && down.isOpen() && left.isOpen() -> '7'
            open == 2 && noConnections() && up.isOpen() && right.isOpen() -> 'L'
            open == 2 && noConnections() && up.isOpen() && left.isOpen() -> 'J'

            else -> null
        }
    }

    context(grid: Grid<Char>)
    fun LongPoint.canTrace(ch: Char) =
        when (ch) {
            '|' ->
                (connectsUp() || up.isOpen()) &&
                    (connectsDown() || down.isOpen()) &&
                    !connectsLeft() &&
                    !connectsRight()
            '-' ->
                (connectsLeft() || left.isOpen()) &&
                    (connectsRight() || right.isOpen()) &&
                    !connectsUp() &&
                    !connectsDown()
            'F' ->
                (connectsRight() || right.isOpen()) &&
                    (connectsDown() || down.isOpen()) &&
                    !connectsUp() &&
                    !connectsLeft()
            '7' ->
                (connectsDown() || down.isOpen()) &&
                    (connectsLeft() || left.isOpen()) &&
                    !connectsRight() &&
                    !connectsUp()
            'L' ->
                (connectsUp() || up.isOpen()) &&
                    (connectsRight() || right.isOpen()) &&
                    !connectsLeft() &&
                    !connectsDown()
            'J' ->
                (connectsUp() || up.isOpen()) &&
                    (connectsLeft() || left.isOpen()) &&
                    !connectsRight() &&
                    !connectsDown()
            else -> false
        }

    context(grid: Map<LongPoint, Char>)
    fun LongPoint.canTrace(ch: Char) =
        when (ch) {
            '|' ->
                (connectsUp() || up.isOpen()) &&
                    (connectsDown() || down.isOpen()) &&
                    !connectsLeft() &&
                    !connectsRight()
            '-' ->
                (connectsLeft() || left.isOpen()) &&
                    (connectsRight() || right.isOpen()) &&
                    !connectsUp() &&
                    !connectsDown()
            'F' ->
                (connectsRight() || right.isOpen()) &&
                    (connectsDown() || down.isOpen()) &&
                    !connectsUp() &&
                    !connectsLeft()
            '7' ->
                (connectsDown() || down.isOpen()) &&
                    (connectsLeft() || left.isOpen()) &&
                    !connectsRight() &&
                    !connectsUp()
            'L' ->
                (connectsUp() || up.isOpen()) &&
                    (connectsRight() || right.isOpen()) &&
                    !connectsLeft() &&
                    !connectsDown()
            'J' ->
                (connectsUp() || up.isOpen()) &&
                    (connectsLeft() || left.isOpen()) &&
                    !connectsRight() &&
                    !connectsDown()
            else -> false
        }

    fun fillGrid(grid: Grid<Char>): Grid<Char> {
        var spots = grid.findAll { point, ch -> ch == '.' }
        var changed = spots
        var grid0 = grid
        while (changed.isNotEmpty()) {
            val newChanged =
                context(
                    grid0,
                    //                        .debug("g:")
                ) {
                    spots.mapNotNull { p -> p.getTrace()?.let { t -> p to t } }.toMap() // .debug()
                }
            grid0 = grid0.copy(newChanged)
            changed = newChanged.keys
            spots = spots - changed
        }
        return grid0
    }

    context(grid: Grid<Char>)
    fun LongPoint.possibleTraces() = "F7LJ|-".filter { canTrace(it) }

    context(grid: Map<LongPoint, Char>)
    fun LongPoint.possibleTraces2() = "F7LJ|-".filter { canTrace(it) }

    val first = solution {
        val parser = parser {
            input.toGrid()
        }

        part1(parser) { grid ->
            var grid0 = fillGrid(grid)

            //            grid0.println()
            grid0.indices
                .map { point -> grid0[point]!! to point }
                .filter { [ch] -> ch != '.' && ch != '#' }
                .sumOf { [ch, point] -> ch.printTimeAt(point) }
        }

        //        part2(input) { grid ->
        //            var spots = grid.findAll { point, ch -> ch == '.' }
        //            var changed = spots
        //            var grid0 = grid
        //            while (changed.isNotEmpty()) {
        //                val newChanged =
        //                    context(
        //                        grid0,
        //                        //                        .debug("g:")
        //                    ) {
        //                        spots
        //                            .mapNotNull { p -> p.getTrace()?.let { t -> p to t } }
        //                            .toMap() // .debug()
        //                    }
        //                grid0 = grid0.copy(newChanged)
        //                changed = newChanged.keys
        //                spots = spots - changed
        //            }
        //
        //            context(grid: Grid<Char>)
        //            fun LongPoint.possibleTraces() = "|-F7LJ".filter { canTrace(it) }
        //
        //            fun Grid<Char>.findTraces(): Grid<Char>? {
        //                val spots = findAll { point, ch ->
        //                    ch == '.'
        //                }
        //                    .sortedBy { it.possibleTraces().length }
        //                data class State(val spots: List<LongPoint>, val grid: Grid<Char>)
        //                val q = ArrayDeque(listOf(State(spots, this)))
        //                while (q.isNotEmpty()) {
        //                    (val spots, val grid) = q.removeFirst()
        //                    if (spots.isEmpty()) return grid
        //                    val p = spots.first()
        //                    val traces = context(grid) { "|-F7LJ".filter { p.canTrace(it) } }
        //                    if (traces.isEmpty()) continue
        //                    traces.forEach { t ->
        //                        q.addFirst(State(spots.drop(1), grid.copy(mapOf(p to t))))
        //                    }
        //                }
        //                return null
        //            }
        //
        //            grid0.debug("sta:").findTraces().debug("end:")?.let { grid ->
        //                grid.indices
        //                    .map { point -> grid[point]!! to point }
        //                    .filter { [ch] -> ch != '.' && ch != '#' }
        //                    .sumOf { [ch, point] -> ch.printTimeAt(point) }
        //            }
        //        }

        part2() {
            val grid = lines.toStringGrid()
            var spots = grid.findAll { point, ch -> ch == '.' }
            var changed = spots
            var grid0 = grid
            while (changed.isNotEmpty()) {
                val newChanged =
                    context(
                        grid0,
                        //                        .debug("g:")
                    ) {
                        spots
                            .mapNotNull { p -> p.getTrace()?.let { t -> p to t } }
                            .toMap() // .debug()
                    }
                grid0 = grid0.copy(newChanged)
                changed = newChanged.keys
                spots = spots - changed
            }

            //            (grid0 as StringGrid).data.joinToString("\n").debug()

            fun next(last: LongPoint, pos: LongPoint, trace: Char) =
                when (trace) {
                    '|' -> if (last.y < pos.y) pos.down else pos.up
                    '-' -> if (last.x < pos.x) pos.right else pos.left
                    'F' -> if (last.y > pos.y) pos.right else pos.down
                    '7' -> if (last.x < pos.x) pos.down else pos.left
                    'L' -> if (last.y < pos.y) pos.right else pos.up
                    'J' -> if (last.x < pos.x) pos.up else pos.left
                    else -> error("Unknown trace for $trace")
                }

            fun Grid<Char>.findTraces(): Grid<Char>? {
                val spots = findAll { point, ch ->
                    ch == '.'
                }
                val start = 0L point 0
                data class State(
                    val last: LongPoint,
                    val pos: LongPoint,
                    val grid: Grid<Char>,
                )
                val q = ArrayDeque(listOf(State(start, start.right, this)))
                //                val dedupe = mutableSetOf<State>()
                while (q.isNotEmpty()) {
                    val state = q.removeLast()
                    (val last, val pos, val grid) = state
                    if (pos == start) {
                        // solution
                        if (
                            grid.find { point, ch ->
                                ch == '.'
                            } == null
                        ) {
                            //                            (grid as
                            // StringGrid).data.joinToString("\n").debug()
                            return grid
                        }
                        // early loop
                        continue
                    }
                    //                    if (state in dedupe) {
                    //                        "hit a dupe!".debug()
                    //                        continue
                    //                    }
                    //                    dedupe.add(state)
                    val trace = grid[pos]!!
                    if (trace != '.') {
                        val next = next(last, pos, trace)
                        q += State(pos, next, grid.copy(mapOf(pos to trace)))
                    } else {
                        val traces = context(grid) { pos.possibleTraces() }
                        if (traces.isEmpty()) continue
                        traces.forEach { t ->
                            val next = next(last, pos, t)
                            q += State(pos, next, grid.copy(mapOf(pos to t)))
                        }
                    }
                }
                return null
            }

            grid0.findTraces()?.let { grid ->
                grid.indices
                    .map { point -> grid[point]!! to point }
                    .filter { [ch] -> ch != '.' && ch != '#' }
                    .sumOf { [ch, point] -> ch.printTimeAt(point) }
            }
        }
    }

    val try2 = solution {
        part2() {
            val grid = fillGrid(lines.toStringGrid())

            val mgrid = grid.indices.associateWith { pos -> grid[pos]!! }.toMutableMap()

            //            (grid0 as StringGrid).data.joinToString("\n").debug()

            fun next(last: LongPoint, pos: LongPoint, trace: Char) =
                when (trace) {
                    '|' -> if (last.y < pos.y) pos.down else pos.up
                    '-' -> if (last.x < pos.x) pos.right else pos.left
                    'F' -> if (last.y > pos.y) pos.right else pos.down
                    '7' -> if (last.x < pos.x) pos.down else pos.left
                    'L' -> if (last.y < pos.y) pos.right else pos.up
                    'J' -> if (last.x < pos.x) pos.up else pos.left
                    else -> error("Unknown trace for $trace")
                }

            fun MutableMap<LongPoint, Char>.findTraces(): MutableMap<LongPoint, Char>? {
                val start = 0L point 0
                data class State(
                    val last: LongPoint,
                    val pos: LongPoint,
                    val grid: MutableMap<LongPoint, Char>,
                )
                //                val q = ArrayDeque(listOf(State(start, start.right, this)))
                //                val dedupe = mutableSetOf<State>()

                fun rec(state: State): MutableMap<LongPoint, Char>? {
                    (val last, val pos, val grid) = state
                    if (pos == start) {
                        // solution
                        if (grid.values.none { it == '.' }) {
                            //                            (grid as
                            // StringGrid).data.joinToString("\n").debug()
                            return grid
                        }
                        // early loop
                        return null
                    }
                    val trace = grid[pos]!!
                    if (trace != '.') {
                        val next = next(last, pos, trace)
                        grid[pos] = trace
                        val res = rec(State(pos, next, grid))
                        grid.remove(pos)
                        return res
                    }

                    val traces = context(grid) { pos.possibleTraces2() }
                    if (traces.isEmpty()) return null
                    return traces.firstNotNullOf { t ->
                        val next = next(last, pos, t)
                        grid[pos] = trace
                        val res = rec(State(pos, next, grid))
                        grid.remove(pos)
                        res
                    }
                }
                return rec(State(start, start.right, this))
            }

            mgrid.findTraces()?.let { grid ->
                grid.entries
                    .filter { (val ch = value) -> ch != '.' && ch != '#' }
                    .sumOf { [point, ch] -> ch.printTimeAt(point) }
            }
        }

        //        part2() {
        //            val grid = input.toGrid()
        //            fun Grid<Char>.findSpots() = findAll { point, ch ->
        //                ch == '.'
        //            }
        //                .sortedBy { p -> p.possibleTraces().length }
        //
        //            val spots = grid.findSpots()
        //
        //            fun next(last: LongPoint, pos: LongPoint, trace: Char) =
        //                when (trace) {
        //                    '|' -> if (last.y < pos.y) pos.down else pos.up
        //                    '-' -> if (last.x < pos.x) pos.right else pos.left
        //                    'F' -> if (last.y > pos.y) pos.right else pos.down
        //                    '7' -> if (last.x < pos.x) pos.down else pos.left
        //                    'L' -> if (last.y < pos.y) pos.right else pos.up
        //                    'J' -> if (last.x < pos.x) pos.up else pos.left
        //                    else -> error("Unknown trace for $trace")
        //                }
        //            fun Grid<Char>.checkTrace(): Boolean {
        //                val start = 0L point 0
        //                val seen = mutableSetOf(start)
        //                var curr = start.right
        //                var last = start
        //                while (curr != start) {
        //                    seen.add(curr)
        //                    val next = next(last, curr, get(curr)!!)
        //                    last = curr
        //                    curr = next
        //                }
        //                return seen.size == this.indices.count()
        //            }
        //
        //            fun go(): Grid<Char>? {
        //                data class State(val spots: List<LongPoint>, val grid: Grid<Char>)
        //                val q = ArrayDeque(listOf(State(spots, grid)))
        //                while (q.isNotEmpty()) {
        //                    (val spots, val grid) = q.removeFirst()
        //                    if (spots.isEmpty() && grid.checkTrace()) {
        //                        return grid
        //                    }
        //
        //                    spots.forEach { spot ->
        //                        with(grid) { spot.possibleTraces() }
        //                            .forEach { trace ->
        //                                val newGrid = fillGrid(grid.copy(mapOf(spot to trace)))
        //                                val newSpots = newGrid.findSpots()
        //                                q += State(newSpots, newGrid)
        //                            }
        //                    }
        //                }
        //                return null
        //            }
        //
        //            go()?.let { grid ->
        //                grid.indices
        //                    .map { point -> grid[point]!! to point }
        //                    .filter { [ch] -> ch != '.' && ch != '#' }
        //                    .sumOf { [ch, point] -> ch.printTimeAt(point) }
        //            }
        //        }
    }
}
