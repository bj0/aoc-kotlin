// package util.graph
//
// import java.util.*
//
//// ============================================================================
//// 2. ALL TIED SHORTEST PATHS ('<=' pruning + PathNode)
//// ============================================================================
//
/// ** Edge-cost all tied shortest paths. */
// inline fun <T, reified C : Comparable<C>> dijkstraAll(
//    start: T,
//    initialCost: C? = null,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> C,
//    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<Pair<List<T>, C>> =
//    dijkstraAllLong(
//            start = start,
//            initialCost = initialCost.toLongCost<C>(),
//            isEnd = isEnd,
//            cost = { u, v -> cost(u, v).toLongCost<C>() },
//            choices = choices,
//        )
//        .map { (path, totalLong) -> path to totalLong.fromLongCost<C>() }
//
/// ** State-cost all tied shortest paths. */
// @JvmName("dijkstraAllStateCost")
// inline fun <T, reified C : Comparable<C>> dijkstraAll(
//    start: T,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (v: T) -> C,
//    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<Pair<List<T>, C>> =
//    dijkstraAllStateLong(
//            start = start,
//            isEnd = isEnd,
//            cost = { v -> cost(v).toLongCost<C>() },
//            choices = choices,
//        )
//        .map { (path, totalLong) -> path to totalLong.fromLongCost<C>() }
//
// @PublishedApi
// internal inline fun <T> dijkstraAllLong(
//    start: T,
//    initialCost: Long,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> Long,
//    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<Pair<List<T>, Long>> = sequence {
//    val best = mutableMapOf(start to initialCost)
//    val unvisited = PriorityQueue<DijAllState<T>>(compareBy { it.dist })
//    unvisited.add(DijAllState(start, initialCost, PathNode(start)))
//
//    var bestEndDist = Long.MAX_VALUE
//
//    while (unvisited.isNotEmpty()) {
//        (val current = node, val currentDist = dist, val currentPath = path) = unvisited.poll()
//
//        if (currentDist > bestEndDist) break
//        if (currentDist > (best[current] ?: Long.MAX_VALUE)) continue
//
//        if (isEnd(current)) {
//            bestEndDist = currentDist
//            yield(currentPath.toList() to currentDist)
//            continue
//        }
//
//        for (next in sequence { choices(current) }) {
//            val newDist = currentDist + cost(current, next)
//            if (newDist <= (best[next] ?: Long.MAX_VALUE)) {
//                best[next] = newDist
//                unvisited.add(DijAllState(next, newDist, PathNode(next, currentPath)))
//            }
//        }
//    }
// }
//
// @PublishedApi
// internal inline fun <T> dijkstraAllStateLong(
//    start: T,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (v: T) -> Long,
//    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<Pair<List<T>, Long>> = sequence {
//    val startCost = cost(start)
//    val best = mutableMapOf(start to startCost)
//    val unvisited = PriorityQueue<DijAllState<T>>(compareBy { it.dist })
//    unvisited.add(DijAllState(start, startCost, PathNode(start)))
//
//    var bestEndDist = Long.MAX_VALUE
//
//    while (unvisited.isNotEmpty()) {
//        (val current = node, val currentDist = dist, val currentPath = path) = unvisited.poll()
//
//        if (currentDist > bestEndDist) break
//        if (currentDist > (best[current] ?: Long.MAX_VALUE)) continue
//
//        if (isEnd(current)) {
//            bestEndDist = currentDist
//            yield(currentPath.toList() to currentDist)
//            continue
//        }
//
//        for (next in sequence { choices(current) }) {
//            val newDist = cost(next)
//            if (newDist <= (best[next] ?: Long.MAX_VALUE)) {
//                best[next] = newDist
//                unvisited.add(DijAllState(next, newDist, PathNode(next, currentPath)))
//            }
//        }
//    }
// }
//
// @PublishedApi
// internal inline fun <T> findAllPathsLong(
//    start: T,
//    initialCost: Long,
//    maxCost: Long,
//    allowCycles: Boolean,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> Long,
//    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<Pair<List<T>, Long>> = sequence {
//    if (initialCost > maxCost) return@sequence
//    val unvisited = PriorityQueue<DijAllState<T>>(compareBy { it.dist })
//    unvisited.add(DijAllState(start, initialCost, PathNode(start)))
//    while (unvisited.isNotEmpty()) {
//        (val current = node, val currentDist = dist, val currentPath = path) = unvisited.poll()
//        if (currentDist > maxCost) break
//        if (isEnd(current)) {
//            yield(currentPath.toList() to currentDist)
//            continue
//        }
//        for (next in sequence { choices(current) }) {
//            if (!allowCycles && currentPath.contains(next)) continue
//            val newDist = currentDist + cost(current, next)
//            if (newDist <= maxCost) {
//                unvisited.add(DijAllState(next, newDist, PathNode(next, currentPath)))
//            }
//        }
//    }
// }
/// **
// * State-cost overload of [dijkstraAll]: [cost] reads the accumulated cost directly from [T].
// Yields
// * all tied shortest paths to any state matching [isEnd] in non-decreasing cost order.
// */
//// @JvmName("dijkstraAllStateCost")
//// inline fun <T, reified C : Comparable<C>> dijkstraAll(
////    start: T,
////    crossinline isEnd: (v: T) -> Boolean,
////    crossinline cost: (v: T) -> C,
////    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
//// ): Sequence<DijResult<T, C>> =
////    dijkstraAllStateLong(
////            start = start,
////            isEnd = isEnd,
////            cost = { v ->
////                when (C::class) {
////                    Int::class -> (cost(v) as Int).toLong()
////                    Long::class -> cost(v) as Long
////                    else -> error("Unsupported numeric type for dijkstra: ${C::class}")
////                }
////            },
////            choices = choices,
////        )
////        .map { (val path, val totalLong = dist) ->
////            @Suppress("UNCHECKED_CAST")
////            val convertedCost: C =
////                when (C::class) {
////                    Int::class -> totalLong.toInt() as C
////                    Long::class -> totalLong as C
////                    else -> error("Unsupported numeric type: ${C::class}")
////                }
////            DijResult(path, convertedCost)
////        }
//
/// ** State-cost overload of [dijkstra]: [cost] reads the accumulated cost directly from [T]. */
//// @JvmName("dijkstraStateCost")
//// inline fun <T, reified C : Comparable<C>> dijkstra(
////    start: T,
////    crossinline isEnd: (v: T) -> Boolean,
////    crossinline cost: (v: T) -> C,
////    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
//// ): DijResult<T, C> =
////    dijkstraAll(start, isEnd, cost, choices).firstOrNull() ?: error("No route found from
// $start")
////
//// @PublishedApi
//// internal inline fun <T> dijkstraAllStateLong(
////    start: T,
////    crossinline isEnd: (v: T) -> Boolean,
////    crossinline cost: (v: T) -> Long,
////    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
//// ): Sequence<DijResult<T, Long>> = sequence {
////    val startCost = cost(start)
////    val best = mutableMapOf(start to startCost)
////    val unvisited = PriorityQueue<DijAllState<T>>(compareBy { it.dist })
////    unvisited.add(DijAllState(start, startCost, PathNode(start)))
////
////    var bestEndDist = Long.MAX_VALUE
////
////    while (unvisited.isNotEmpty()) {
////        (val current = node, val currentDist = dist, val currentPath = path) = unvisited.poll()
////
////        if (currentDist > bestEndDist) break
////        if (currentDist > (best[current] ?: Long.MAX_VALUE)) continue
////
////        if (isEnd(current)) {
////            bestEndDist = currentDist
////            yield(DijResult(currentPath.toList(), currentDist))
////            continue
////        }
////
////        for (next in sequence { choices(current) }) {
////            val newDist = cost(next)
////            val prevBest = best[next]
////            if (prevBest == null || newDist <= prevBest) {
////                best[next] = newDist
////                unvisited.add(DijAllState(next, newDist, PathNode(next, currentPath)))
////            }
////        }
////    }
//// }
