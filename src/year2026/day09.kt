@file:Suppress("unused")

package year2026

import java.util.PriorityQueue
import kotlin.collections.mutableListOf
import kotlin.comparisons.compareBy
import kotlin.to
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import util.Grid
import util.InputProvider
import util.LongPoint
import util.Solutions
import util.StringGrid
import util.debug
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
import util.solve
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

    //    Day9::try3.solve()
    Day9::try4.solve()
    //    Day9.solveAll()

    //    Day9_2.solveAll(
    //        InputProvider.raw(
    //            """
    //            ..........
    //            .|.F..|...
    //            ..|....-..
    //            ...L.F-..J
    //            L...#...-.
    //            .....-...|
    //            ..7#L..|..
    //            |.........
    //            ..||..-.-.
    //            ..........
    //            """
    //                .trimIndent(),
    //        ),
    //    )

    //    Day9_2.solveAll()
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

        part2 {
            val grid = fillGrid(lines.toStringGrid())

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
                //                val dof = findAll { point, ch ->
                //                    ch == '.'
                //                }
                //                    .associateWith { it.possibleTraces().count() }
                val start = 0L point 0
                data class State(
                    val last: LongPoint,
                    val pos: LongPoint,
                    val grid: Grid<Char>,
                    //                    val dof: Map<LongPoint, Int>,
                )
                //                val q = ArrayDeque(listOf(State(start, start.right, this)))
                val q =
                    PriorityQueue<State>(
                        compareBy { (val grid, val pos) ->
                            context(grid) { pos.possibleTraces().count() }
                        },
                    )
                q += listOf(State(start, start.right, this))
                //                val dedupe = mutableSetOf<State>()
                while (q.isNotEmpty()) {
                    val state = q.remove()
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

            //            (grid as StringGrid).data.joinToString("\n").debug()
            grid.findTraces()?.let { grid ->
                (grid as StringGrid).data.joinToString("\n").debug("\nfinal:\n")
                grid.indices
                    .map { point -> grid[point]!! to point }
                    .filter { [ch] -> ch != '.' && ch != '#' }
                    .sumOf { [ch, point] -> ch.printTimeAt(point) }
            }
        }
    }

    val try2 = solution {
        part2() {
            val grid =
                fillGrid(lines.toStringGrid())
                    .let { grid -> grid.indices.associateWith { grid[it]!! } }
                    .toMutableMap()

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

            fun MutableMap<LongPoint, Char>.findTraces(): Boolean {
                val start = 0L point 0
                data class State(
                    val last: LongPoint,
                    val pos: LongPoint,
                    val path: List<LongPoint>,
                )

                val fullLenth = this.count { it.value != '#' }

                return DeepRecursiveFunction<State, Boolean> { state ->
                    (val last, val pos, val path) = state
                    if (pos == start) {
                        // solution
                        if (path.size == fullLenth) {
                            //                            (grid as
                            // StringGrid).data.joinToString("\n").debug()
                            return@DeepRecursiveFunction true
                        }
                        // early loop
                        return@DeepRecursiveFunction false
                    }

                    if (pos in path) {
                        error("should never happen!: $pos in $path")
                    }

                    val trace = grid[pos]!!
                    if (trace != '.') {
                        val next = next(last, pos, trace)
                        return@DeepRecursiveFunction callRecursive(State(pos, next, path + pos))
                    }

                    val traces = context(grid) { pos.possibleTraces2() }
                    if (traces.isEmpty()) return@DeepRecursiveFunction false
                    traces.forEach { t ->
                        val next = next(last, pos, t)
                        grid[pos] = t
                        val ret = callRecursive(State(pos, next, path + pos))
                        if (ret) return@DeepRecursiveFunction true
                        grid[pos] = '.'
                    }

                    return@DeepRecursiveFunction false
                }(State(start, start.right, listOf(start)))
            }

            if (grid.findTraces())
                grid.entries
                    .filter { (val ch = value) -> ch != '.' && ch != '#' }
                    .sumOf { [point, ch] -> ch.printTimeAt(point) }
            else 0
        }

        //        part2() {
        //            val grid = fillGrid(lines.toStringGrid())
        //
        //
        //            //            (grid0 as StringGrid).data.joinToString("\n").debug()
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
        //
        //            fun Grid<Char>.findTraces(): Grid<Char>? {
        //                val start = 0L point 0
        //                data class State(
        //                    val last: LongPoint,
        //                    val pos: LongPoint,
        //                    val grid: Grid<Char>,
        //                )
        //
        //                return DeepRecursiveFunction<State, Grid<Char>?> { state ->
        //                    (val last, val pos, val grid) = state
        //                    if (pos == start) {
        //                        // solution
        //                        if (
        //                            grid.find { point, ch ->
        //                                ch == '.'
        //                            } == null
        //                        ) {
        //                            //                            (grid as
        //                            // StringGrid).data.joinToString("\n").debug()
        //                            return@DeepRecursiveFunction grid
        //                        }
        //                        // early loop
        //                        return@DeepRecursiveFunction null
        //                    }
        //                    val trace = grid[pos]!!
        //                    if (trace != '.') {
        //                        val next = next(last, pos, trace)
        //                        return@DeepRecursiveFunction callRecursive(
        //                            State(pos, next, grid.copy(mapOf(pos to trace))),
        //                        )
        //                    }
        //
        //                    val traces = context(grid) { pos.possibleTraces() }
        //                    if (traces.isEmpty()) return@DeepRecursiveFunction null
        //                    return@DeepRecursiveFunction traces.firstNotNullOfOrNull { t ->
        //                        val next = next(last, pos, t)
        //                        callRecursive(State(pos, next, grid.copy(mapOf(pos to trace))))
        //                    }
        //                }(State(start, start.right, grid))
        //            }
        //
        //            grid.findTraces()?.let { grid ->
        //                grid.indices
        //                    .map { point -> grid[point]!! to point }
        //                    .filter { [ch] -> ch != '.' && ch != '#' }
        //                    .sumOf { [ch, point] -> ch.printTimeAt(point) }
        //            }
        //        }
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

    val try3 = solution {
        part2() {
            val grid = fillGrid(lines.toStringGrid())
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

            fun Grid<Char>.isFilled() = find { point, ch -> ch == '.' } == null
            fun Grid<Char>.hasLoops(): Boolean {
                var toCheck =
                    (this.indices - this.findAll { point, ch -> ch == '.' || ch == '#' }).toSet()
                fun anyNext(pos: LongPoint) =
                    when (get(pos)!!) {
                        '|' -> pos.up
                        '-' -> pos.right
                        'F' -> pos.right
                        '7' -> pos.down
                        'L' -> pos.right
                        'J' -> pos.left
                        else -> error("Unknown trace for $this: $pos -> ${get(pos)!!}")
                    }
                val seen = mutableSetOf<LongPoint>()
                fun isLoop(pos: LongPoint): Boolean {
                    seen.add(pos)
                    var last = pos
                    var curr = anyNext(pos)
                    while (curr !in seen && curr in toCheck) {
                        seen.add(curr)
                        val next = next(last, curr, get(curr)!!)
                        last = curr
                        curr = next
                    }
                    return curr == pos
                }

                for (pos in toCheck) {
                    if (pos in seen) continue
                    if (isLoop(pos)) return true
                }
                return false
            }
            fun Grid<Char>.countLoop(): Int {
                var toCheck =
                    (this.indices - this.findAll { point, ch -> ch == '.' || ch == '#' }).toSet()
                fun anyNext(pos: LongPoint) =
                    when (get(pos)!!) {
                        '|' -> pos.up
                        '-' -> pos.right
                        'F' -> pos.right
                        '7' -> pos.down
                        'L' -> pos.right
                        'J' -> pos.left
                        else -> error("Unknown trace for $this: $pos -> ${get(pos)!!}")
                    }
                val seen = mutableSetOf<LongPoint>()
                fun isLoop(pos: LongPoint): Boolean {
                    seen.add(pos)
                    var last = pos
                    var curr = anyNext(pos)
                    while (curr !in seen && curr in toCheck) {
                        seen.add(curr)
                        val next = next(last, curr, get(curr)!!)
                        last = curr
                        curr = next
                    }
                    return curr == pos
                }

                return toCheck.count { p -> p !in seen && isLoop(p) }
            }

            fun Grid<Char>.findTraces(): Grid<Char>? {
                val start = 0L point 0
                data class State(
                    val last: LongPoint,
                    val pos: LongPoint,
                    val grid: Grid<Char>,
                )

                val fullLength = this.indices.count { this[it] != '#' }

                val q =
                    PriorityQueue<State>(
                        compareBy { (val grid, val pos) ->
                            context(grid) { pos.possibleTraces().count() }
                        },
                    )
                q += listOf(State(start, start.right, this))
                //                val dedupe = mutableSetOf<State>()
                while (q.isNotEmpty()) {
                    val state = q.remove()
                    (val last, val pos, val grid) = state
                    if (pos == start) {
                        // solution
                        if (grid.isFilled()) {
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
                            val newGrid = fillGrid(grid.copy(mapOf(pos to t)))
                            if (newGrid.hasLoops()) {
                                if (newGrid.isFilled() && newGrid.countLoop() == 1) return newGrid
                                return@forEach
                            }

                            val next = next(last, pos, t)
                            q += State(pos, next, newGrid)
                        }
                    }
                }
                return null
            }

            //                return DeepRecursiveFunction<State, Grid<Char>?> { (val last, val pos,
            // val grid) ->
            //                    if (pos == start) {
            //                        // solution
            //                        if (grid.isFilled()) {
            //                            //                            (grid as
            //                            // StringGrid).data.joinToString("\n").debug()
            //                            return@DeepRecursiveFunction grid
            //                        }
            //                        // early loop
            //                        return@DeepRecursiveFunction null
            //                    }
            //
            //                    //                    if (pos in path) {
            //                    //                        error("should never happen!: $pos in
            // $path")
            //                    //                    }
            //
            //                    val trace = grid[pos]!!
            //                    if (trace != '.') {
            //                        val next = next(last, pos, trace)
            //                        return@DeepRecursiveFunction callRecursive(State(pos, next,
            // grid))
            //                    }
            //
            //                    val traces = context(grid) { pos.possibleTraces() }
            //                    if (traces.isEmpty()) return@DeepRecursiveFunction null
            //                    return@DeepRecursiveFunction traces.firstNotNullOfOrNull { t ->
            //                        val newGrid = fillGrid(grid.copy(mapOf(pos to t)))
            //                        if (newGrid.hasLoops()) {
            //                            if (newGrid.isFilled() && newGrid.countLoop() == 1)
            //                                return@firstNotNullOfOrNull newGrid
            //                            return@firstNotNullOfOrNull null
            //                        }
            //
            //                        val next = next(last, pos, t)
            //                        return@firstNotNullOfOrNull callRecursive(
            //                            State(pos, next, newGrid),
            //                        )
            //                    }
            //                }(State(start, start.right, this))
            //            }

            //            (grid as StringGrid).data.joinToString("\n").debug()
            grid.findTraces()?.let { grid ->
                //                (grid as StringGrid).data.joinToString("\n").debug("\nfinal:\n")
                //                grid.hasLoops().debug("wtf:")
                grid.indices
                    .map { point -> grid[point]!! to point }
                    .filter { [ch] -> ch != '.' && ch != '#' }
                    .sumOf { [ch, point] -> ch.printTimeAt(point) }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val try4 = solution {
        part2() {
            val grid = fillGrid(lines.toStringGrid())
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

            fun Grid<Char>.isFilled() = find { point, ch -> ch == '.' } == null
            fun Grid<Char>.hasLoops(): Boolean {
                var toCheck =
                    (this.indices - this.findAll { point, ch -> ch == '.' || ch == '#' }).toSet()
                fun anyNext(pos: LongPoint) =
                    when (get(pos)!!) {
                        '|' -> pos.up
                        '-' -> pos.right
                        'F' -> pos.right
                        '7' -> pos.down
                        'L' -> pos.right
                        'J' -> pos.left
                        else -> error("Unknown trace for $this: $pos -> ${get(pos)!!}")
                    }
                val seen = mutableSetOf<LongPoint>()
                fun isLoop(pos: LongPoint): Boolean {
                    seen.add(pos)
                    var last = pos
                    var curr = anyNext(pos)
                    while (curr !in seen && curr in toCheck) {
                        seen.add(curr)
                        val next = next(last, curr, get(curr)!!)
                        last = curr
                        curr = next
                    }
                    return curr == pos
                }

                for (pos in toCheck) {
                    if (pos in seen) continue
                    if (isLoop(pos)) return true
                }
                return false
            }
            fun Grid<Char>.countLoop(): Int {
                var toCheck =
                    (this.indices - this.findAll { point, ch -> ch == '.' || ch == '#' }).toSet()
                fun anyNext(pos: LongPoint) =
                    when (get(pos)!!) {
                        '|' -> pos.up
                        '-' -> pos.right
                        'F' -> pos.right
                        '7' -> pos.down
                        'L' -> pos.right
                        'J' -> pos.left
                        else -> error("Unknown trace for $this: $pos -> ${get(pos)!!}")
                    }
                val seen = mutableSetOf<LongPoint>()
                fun isLoop(pos: LongPoint): Boolean {
                    seen.add(pos)
                    var last = pos
                    var curr = anyNext(pos)
                    while (curr !in seen && curr in toCheck) {
                        seen.add(curr)
                        val next = next(last, curr, get(curr)!!)
                        last = curr
                        curr = next
                    }
                    return curr == pos
                }

                return toCheck.count { p -> p !in seen && isLoop(p) }
            }

            suspend fun Grid<Char>.findTraces(): Grid<Char>? {
                val start = 0L point 0
                data class State(
                    val last: LongPoint,
                    val pos: LongPoint,
                    val grid: Grid<Char>,
                )

                val fullLength = this.indices.count { this[it] != '#' }
                val result = CompletableDeferred<Grid<Char>?>()
                coroutineScope {
                    val job =
                        launch(Dispatchers.Default) {
                            var level = listOf(State(start, start.right, this@findTraces))
                            //                val dedupe = mutableSetOf<State>()
                            while (level.isNotEmpty()) {
                                level =
                                    level
                                        .map { state ->
                                            async {
                                                (val last, val pos, val grid) = state
                                                if (pos == start) {
                                                    // solution
                                                    if (grid.isFilled()) {
                                                        //                            (grid as
                                                        // StringGrid).data.joinToString("\n").debug()
                                                        println("wtfRESULT")
                                                        result.complete(grid)
                                                    }
                                                    // early loop
                                                    return@async emptyList()
                                                }
                                                val trace = grid[pos]!!
                                                if (trace != '.') {
                                                    val next = next(last, pos, trace)
                                                    listOf(State(pos, next, grid))
                                                } else {
                                                    val traces =
                                                        context(grid) { pos.possibleTraces() }
                                                    traces.mapNotNull { t ->
                                                        val newGrid =
                                                            fillGrid(grid.copy(mapOf(pos to t)))
                                                        if (newGrid.hasLoops()) {
                                                            if (
                                                                newGrid.isFilled() &&
                                                                    newGrid.countLoop() == 1
                                                            ) {
                                                                result.complete(newGrid)
                                                            }
                                                            null
                                                        } else {

                                                            val next = next(last, pos, t)
                                                            State(pos, next, newGrid)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        .awaitAll()
                                        .flatten()
                                //                                println("chk:${level.size}")
                            }
                            result.complete(null)
                        }

                    result.await()
                    job.cancel()
                }
                return result.getCompleted()
            }

            grid.findTraces()?.let { grid ->
                //                (grid as StringGrid).data.joinToString("\n").debug("\nfinal:\n")
                //                grid.hasLoops().debug("wtf:")
                grid.indices
                    .map { point -> grid[point]!! to point }
                    .filter { [ch] -> ch != '.' && ch != '#' }
                    .sumOf { [ch, point] -> ch.printTimeAt(point) }
            }
        }
    }
}

object Day9_2 : Solutions {
    enum class Tile(val ch: Char, val baseCost: Int) {
        Obstruction('#', 0),
        Damaged('.', 0),
        Vertical('|', 2),
        Horizontal('-', 3),
        BelowLeft('7', 7),
        BelowRight('F', 5),
        AboveLeft('J', 13),
        AboveRight('L', 11);

        val hasBelow: Boolean
            get() = this == Vertical || this == BelowLeft || this == BelowRight

        val hasAbove: Boolean
            get() = this == Vertical || this == AboveLeft || this == AboveRight

        val hasLeft: Boolean
            get() = this == Horizontal || this == AboveLeft || this == BelowLeft

        val hasRight: Boolean
            get() = this == Horizontal || this == AboveRight || this == BelowRight

        val blocksBelow: Boolean
            get() =
                this == Obstruction || this == Horizontal || this == AboveLeft || this == AboveRight

        val blocksAbove: Boolean
            get() =
                this == Obstruction || this == Horizontal || this == BelowLeft || this == BelowRight

        val blocksLeft: Boolean
            get() =
                this == Obstruction || this == Vertical || this == BelowRight || this == AboveRight

        val blocksRight: Boolean
            get() =
                this == Obstruction || this == Vertical || this == AboveLeft || this == BelowLeft

        companion object {
            fun parse(ch: Char): Tile =
                when (ch) {
                    '#' -> Obstruction
                    '.' -> Damaged
                    '|' -> Vertical
                    '-' -> Horizontal
                    '7' -> BelowLeft
                    'F' -> BelowRight
                    'J' -> AboveLeft
                    'L' -> AboveRight
                    else -> throw IllegalArgumentException("Invalid tile: $ch")
                }
        }
    }

    val test = solution {
        part2 {
            val grid = lines.map { line ->
                line.mapTo(mutableListOf()) { Tile.parse(it) }
            }

            val obstructionCount = grid.sumOf { row ->
                row.count { tile -> tile == Tile.Obstruction }
            }
            val singleLoopLength = (grid.size * grid[0].size) - obstructionCount

            fun cell(r: Int, c: Int): Tile =
                if (r < 0 || r >= grid.size || c < 0 || c >= grid[0].size) Tile.Obstruction
                else grid[r][c]

            fun connectBelow(r: Int, c: Int): Boolean = cell(r + 1, c).hasAbove
            fun connectAbove(r: Int, c: Int): Boolean = cell(r - 1, c).hasBelow
            fun connectLeft(r: Int, c: Int): Boolean = cell(r, c - 1).hasRight
            fun connectRight(r: Int, c: Int): Boolean = cell(r, c + 1).hasLeft
            fun blockedBelow(r: Int, c: Int): Boolean = cell(r + 1, c).blocksAbove
            fun blockedAbove(r: Int, c: Int): Boolean = cell(r - 1, c).blocksBelow
            fun blockedLeft(r: Int, c: Int): Boolean = cell(r, c - 1).blocksRight
            fun blockedRight(r: Int, c: Int): Boolean = cell(r, c + 1).blocksLeft

            fun singleLoopPossible(startR: Int, startC: Int): Boolean {
                var curR =
                    when (grid[startR][startC]) {
                        Tile.Obstruction -> error("Should not happen")
                        Tile.Damaged -> error("Should not happen")
                        Tile.Vertical -> startR - 1
                        Tile.Horizontal -> startR
                        Tile.BelowLeft -> startR + 1
                        Tile.BelowRight -> startR + 1
                        Tile.AboveLeft -> startR - 1
                        Tile.AboveRight -> startR - 1
                    }
                var curC = if (grid[startR][startC] == Tile.Horizontal) startC - 1 else startC
                var prevR = startR
                var prevC = startC
                var loopLength = 1
                while (curR != startR || curC != startC) {
                    val [nextR, nextC] =
                        when (grid[curR][curC]) {
                            Tile.Obstruction -> error("Should not happen")
                            Tile.Damaged -> return true
                            Tile.Vertical ->
                                if (prevR == curR + 1) curR - 1 to curC else curR + 1 to curC
                            Tile.Horizontal ->
                                if (prevC == curC + 1) curR to curC - 1 else curR to curC + 1
                            Tile.BelowLeft ->
                                if (prevR == curR + 1) curR to curC - 1 else curR + 1 to curC
                            Tile.BelowRight ->
                                if (prevR == curR + 1) curR to curC + 1 else curR + 1 to curC
                            Tile.AboveLeft ->
                                if (prevR == curR - 1) curR to curC - 1 else curR - 1 to curC
                            Tile.AboveRight ->
                                if (prevR == curR - 1) curR to curC + 1 else curR - 1 to curC
                        }
                    loopLength++
                    prevR = curR
                    prevC = curC
                    curR = nextR
                    curC = nextC
                }
                return loopLength == singleLoopLength
            }

            fun impossibleTile(r: Int, c: Int, tile: Tile): Boolean =
                when (tile) {
                    Tile.Obstruction -> true
                    Tile.Damaged -> true
                    Tile.Vertical ->
                        connectLeft(r, c) ||
                            connectRight(r, c) ||
                            blockedAbove(r, c) ||
                            blockedBelow(r, c)
                    Tile.Horizontal ->
                        blockedLeft(r, c) ||
                            blockedRight(r, c) ||
                            connectAbove(r, c) ||
                            connectBelow(r, c)
                    Tile.BelowLeft ->
                        blockedLeft(r, c) ||
                            connectRight(r, c) ||
                            connectAbove(r, c) ||
                            blockedBelow(r, c)
                    Tile.BelowRight ->
                        connectLeft(r, c) ||
                            blockedRight(r, c) ||
                            connectAbove(r, c) ||
                            blockedBelow(r, c)
                    Tile.AboveLeft ->
                        blockedLeft(r, c) ||
                            connectRight(r, c) ||
                            blockedAbove(r, c) ||
                            connectBelow(r, c)
                    Tile.AboveRight ->
                        connectLeft(r, c) ||
                            blockedRight(r, c) ||
                            blockedAbove(r, c) ||
                            connectBelow(r, c)
                }

            fun fillSingleLoopFrom(r: Int, c: Int): Boolean {
                if (r >= grid.size) return true
                if (c >= grid[r].size) return fillSingleLoopFrom(r + 1, 0)
                if (grid[r][c] != Tile.Damaged) return fillSingleLoopFrom(r, c + 1)
                for (tile in Tile.entries) {
                    if (impossibleTile(r, c, tile)) continue
                    grid[r][c] = tile
                    if (singleLoopPossible(r, c) && fillSingleLoopFrom(r, c + 1)) return true
                    grid[r][c] = Tile.Damaged
                }
                return false
            }

            fun calculateCost(): Long =
                grid.indices.sumOf { r ->
                    val row = grid[r]
                    row.indices.sumOf { c ->
                        val positionFactor = 1L + r + (c * 1000)
                        row[c].baseCost * positionFactor
                    }
                }

            fun fillKnown() {
                do {
                    var added = 0
                    for (r in grid.indices) {
                        val row = grid[r]
                        for (c in row.indices) {
                            if (row[c] != Tile.Damaged) continue
                            added++
                            if (connectAbove(r, c) && connectBelow(r, c)) row[c] = Tile.Vertical
                            else if (connectLeft(r, c) && connectRight(r, c))
                                row[c] = Tile.Horizontal
                            else if (connectBelow(r, c) && connectLeft(r, c))
                                row[c] = Tile.BelowLeft
                            else if (connectBelow(r, c) && connectRight(r, c))
                                row[c] = Tile.BelowRight
                            else if (connectAbove(r, c) && connectLeft(r, c))
                                row[c] = Tile.AboveLeft
                            else if (connectAbove(r, c) && connectRight(r, c))
                                row[c] = Tile.AboveRight
                            else if (blockedLeft(r, c) && blockedRight(r, c)) row[c] = Tile.Vertical
                            else if (blockedAbove(r, c) && blockedBelow(r, c))
                                row[c] = Tile.Horizontal
                            else if (blockedAbove(r, c) && blockedRight(r, c))
                                row[c] = Tile.BelowLeft
                            else if (blockedAbove(r, c) && blockedLeft(r, c))
                                row[c] = Tile.BelowRight
                            else if (blockedBelow(r, c) && blockedRight(r, c))
                                row[c] = Tile.AboveLeft
                            else if (blockedBelow(r, c) && blockedLeft(r, c))
                                row[c] = Tile.AboveRight
                            else added--
                        }
                    }
                } while (added > 0)
            }

            fillSingleLoopFrom(0, 0)
            calculateCost()
        }
    }
}
