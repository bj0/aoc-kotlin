package util.graph

import java.util.*

//
/// ** Finds a single shortest path and its total cost. Throws if no route exists. */
// inline fun <T, reified C : Comparable<C>> dijkstra(
//    start: T,
//    initialCost: C? = null,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> C,
//    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): DijResult<T, C> =
//    dijkstraAll(start, initialCost, isEnd, cost, choices).firstOrNull()
//        ?: error("No route found from $start")

// @PublishedApi
// internal inline fun <T> dijkstraAllLong(
//    start: T,
//    initialCost: Long,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> Long,
//    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<DijResult<T, Long>> = sequence {
//    val best = mutableMapOf(start to initialCost)
//    val unvisited = PriorityQueue<DijAllState<T>>(compareBy { it.dist })
//    unvisited.add(DijAllState(start, initialCost, PathNode(start)))
//
//    var bestEndDist = Long.MAX_VALUE
//
//    while (unvisited.isNotEmpty()) {
//        val (current = node, currentDist = dist, currentPath = path) = unvisited.poll()
//
//        if (currentDist > bestEndDist) break
//        if (currentDist > (best[current] ?: Long.MAX_VALUE)) continue
//
//        if (isEnd(current)) {
//            bestEndDist = currentDist
//            yield(DijResult(currentPath.toList(), currentDist))
//            continue
//        }
//
//        for (next in sequence { choices(current) }) {
//            val newDist = currentDist + cost(current, next)
//            val prevBest = best[next]
//            if (prevBest == null || newDist <= prevBest) {
//                best[next] = newDist
//                unvisited.add(DijAllState(next, newDist, PathNode(next, currentPath)))
//            }
//        }
//    }
// }

// inline fun <T, C : Comparable<C>> dijkstraC(
//    start: T,
//    isEnd: (T) -> Boolean,
//    crossinline cost: (T) -> C,
//    crossinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): T {
//    val bests = mutableMapOf<T, C>()
//    val pending = PriorityQueue<T & Any>(compareBy { cost(it) })
//    pending += start
//    while (pending.isNotEmpty()) {
//        val current = pending.poll()
//        if (isEnd(current)) return current
//        val opts = sequence { choices(current) }.toList()
//        for (next in opts) {
//            val c = cost(next)
//            if (next !in bests || bests[next]!! > c) {
//                bests[next] = c
//                pending += next
//            }
//        }
//    }
//    error("no route")
// }

// https://en.wikipedia.org/wiki/Dijkstra%27s_algorithm#Using_a_priority_queue
// using map lookups for dist seems to be slower than just pushing it into the queue...
// That happens because PriorityQueue calls its Comparator \(O(\log N)\) times on every single add()
// and poll():
// • compareBy { it.dist } reads a direct field on the object (it.dist).
// • compareBy { dist[it.value] } performs a hash calculation + hash table bucket lookup + Integer
// unboxing on every single heap swap during sift-up and sift-down!
// inline fun <T> dijkstra2(
//    start: T,
//    initialCost: Int = 0,
//    isEnd: (v: T) -> Boolean,
//    cost: (u: T, v: T) -> Int,
//    crossinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Pair<List<T>, Int> {
//    val dist = mutableMapOf(start to initialCost)
//    val prev = mutableMapOf<T, T>()
//    val pending = PriorityQueue<T & Any>(compareBy { dist[it]!! })
//    pending += start
//    while (pending.isNotEmpty()) {
//        val current = pending.remove()
//
//        if (isEnd(current))
//            return generateSequence(current) { prev[it] }.toList().reversed() to dist[current]!!
//
//        for (next in sequence { choices(current) }) {
//            val c = dist[current]!! + cost(current, next)
//            if (next !in dist || dist[next]!! > c) {
//                dist[next] = c
//                prev[next] = current
//                pending += next
//            }
//        }
//    }
//    error("no route")
// }

// data class DijStateL<T>(val value: T, val dist: Long)

// inline is kinda wasted when returning a sequence, for speed a separate, 1-only can be used
// inline fun <T> dijkstraAllL(
//    start: T,
//    initialCost: Long = 0,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> Long,
//    crossinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<DijResult<T, Long>> = sequence {
//    val prev = mutableMapOf<T, T>()
//    // needed for not 'consistent' cost function
//    val dist = mutableMapOf(start to initialCost)
//    // using it.dist instead of dist[it.value] makes it almost twice as fast, not sure why
//    val unvisited = PriorityQueue<DijStateL<T>>(compareBy { it.dist })
//    unvisited += DijStateL(start, initialCost)
//    while (unvisited.isNotEmpty()) {
//        (val current = value, val currentDist = dist) = unvisited.remove()
//        if (isEnd(current)) {
//            yield(
//                DijResult(
//                    path = generateSequence(seed = current) { prev[it] }.toList().reversed(),
//                    dist = currentDist,
//                ),
//            )
//            continue
//        }
//        for (next in sequence { choices(current) }) {
//            val nd = currentDist + cost(current, next)
//            // best[next]?.let { it > nd } != true
//            if (next !in dist || dist[next]!! > nd) {
//                dist[next] = nd
//                prev[next] = current
//                unvisited += DijStateL(next, nd)
//            }
//        }
//    }
// }

// convenience wrapper to support both int and long without having to cast
// inline fun <T, reified C : Comparable<C>> dijkstraAll(
//    start: T,
//    initialCost: C? = null,
//    crossinline isEnd: (T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> C,
//    crossinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<Pair<List<T>, C>> = sequence {
//    val seq =
//        when (C::class) {
//            Int::class ->
//                dijkstraAllL(
//                    start = start,
//                    initialCost = (initialCost as Int?)?.toLong() ?: 0L,
//                    isEnd = isEnd,
//                    cost = { u, v -> (cost(u, v) as Int).toLong() },
//                    choices = choices,
//                )
//            Long::class ->
//                dijkstraAllL(
//                    start = start,
//                    initialCost = (initialCost as Long?) ?: 0L,
//                    isEnd = isEnd,
//                    cost = { u, v -> cost(u, v) as Long },
//                    choices = choices,
//                )
//            else -> error("Unsupported numeric type: ${C::class}")
//        }
//    for ((val path, val totalDist) in seq) {
//        val finalCost =
//            when (C::class) {
//                Int::class -> totalDist.toInt() as C
//                Long::class -> totalDist as C
//                else -> error("Unsupported numeric type: ${C::class}")
//            }
//        yield(path to finalCost)
//    }
// }

// just returning one lets us inline and is a tiny bit faster
// inline fun <T> dijkstraL(
//    start: T,
//    initialCost: Long = 0,
//    isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> Long,
//    crossinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): DijResult<T> {
//    val prev = mutableMapOf<T, T>()
//    // needed for not 'consistent' cost function
//    val dist = mutableMapOf(start to initialCost)
//    // using it.dist instead of dist[it.value] makes it almost twice as fast, not sure why
//    val unvisited = PriorityQueue<DijStateL<T>>(compareBy { it.dist })
//    unvisited += DijStateL(start, initialCost)
//    while (unvisited.isNotEmpty()) {
//        (val current = value, val currentDist = dist) = unvisited.remove()
//        if (isEnd(current)) {
//            return DijResult(
//                path = generateSequence(seed = current) { prev[it] }.toList().reversed(),
//                totalDist = currentDist,
//            )
//        }
//        for (next in sequence { choices(current) }) {
//            val nd = currentDist + cost(current, next)
//            // best[next]?.let { it > nd } != true
//            if (next !in dist || dist[next]!! > nd) {
//                dist[next] = nd
//                prev[next] = current
//                unvisited += DijStateL(next, nd)
//            }
//        }
//    }
//    error("no route")
// }

// convenience wrapper to support both int and long without having to cast
// inline fun <T, reified C : Comparable<C>> dijkstra(
//    start: T,
//    initialCost: C? = null,
//    isEnd: (T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> C,
//    crossinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Pair<List<T>, C> {
//    // delegate to the fast Long engine with zero overload ambiguity
//    (val path, val totalDist) =
//        when (C::class) {
//            Int::class ->
//                dijkstraL(
//                    start = start,
//                    initialCost = (initialCost as Int?)?.toLong() ?: 0L,
//                    isEnd = isEnd,
//                    cost = { u, v -> (cost(u, v) as Int).toLong() },
//                    choices = choices,
//                )
//            Long::class ->
//                dijkstraL(
//                    start = start,
//                    initialCost = (initialCost as Long?) ?: 0L,
//                    isEnd = isEnd,
//                    cost = { u, v -> cost(u, v) as Long },
//                    choices = choices,
//                )
//            else -> error("Unsupported numeric type: ${C::class}")
//        }
//
//    val finalCost: C =
//        when (C::class) {
//            Int::class -> totalDist.toInt() as C
//            Long::class -> totalDist as C
//            else -> error("Unsupported numeric type: ${C::class}")
//        }
//    return path to finalCost
// }

// data class DijState<T>(val value: T, val dist: Int)

// data class DijPath<T>(val state: DijState<T>, val prev: List<T>)

// inline fun <T> dijkstraAllOld(
//    start: T,
//    initialCost: Int = 0,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> Int,
//    crossinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<Pair<List<T>, Int>> = sequence {
//    val unvisited = PriorityQueue<DijPath<T>>(compareBy { it.state.dist })
//    val best = mutableMapOf<T, Int>()
//    var bestDist = Int.MAX_VALUE
//    unvisited += DijPath(DijState(start, initialCost), emptyList())
//    while (unvisited.isNotEmpty()) {
//        (val current = state, val prev) = unvisited.remove()
//
//        if (isEnd(current.value)) {
//            if (current.dist <= bestDist) {
//                bestDist = current.dist
//                yield((prev + current.value) to current.dist)
//            }
//            continue
//        }
//
//        for (next in sequence { choices(current.value) }) {
//            val nd = current.dist + cost(current.value, next)
//            if (best[next]?.let { it < nd } != true) {
//                best[next] = nd
//                unvisited += DijPath(DijState(next, nd), prev + current.value)
//            }
//        }
//    }
// }
