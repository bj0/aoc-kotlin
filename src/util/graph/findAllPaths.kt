// package util.graph
//
// import java.util.*
// import util.map
//
//// ============================================================================
//// 3. ALL POSSIBLE PATHS (No optimality pruning — includes suboptimal paths)
//// ============================================================================
//
/// **
// * Yields ALL valid paths to any node matching [isEnd] in non-decreasing cost order, including
// * suboptimal paths.
// *
// * @param maxCost Optional upper bound on path cost (essential if the graph contains cycles).
// * @param allowCycles If false (default), prevents revisiting a node already in the current path.
// *   (if T encodes full history [like a path], or on a strict DAG, set = true to skip extra
// checks)
// */
//// 2024 day 10 wants all possible paths
// inline fun <T, reified C : Comparable<C>> findAllPaths(
//    start: T,
//    initialCost: C? = null,
//    maxCost: C? = null,
//    allowCycles: Boolean = false,
//    crossinline isEnd: (v: T) -> Boolean,
//    crossinline cost: (u: T, v: T) -> C,
//    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
// ): Sequence<DijResult<T, C>>  =
//    findAllPathsLong(
//        start = start,
//        initialCost = initialCost.toLongCost<C>(),
//        maxCost = maxCost?.toLongCost<C>() ?: Long.MAX_VALUE,
//        allowCycles = allowCycles,
//        isEnd = isEnd,
//        cost = { u, v -> cost(u, v).toLongCost<C>() },
//        choices = choices
//    ).map { (path, totalLong) -> path to totalLong.fromLongCost<C>()
//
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
// ): Sequence<DijResult<T, Long>> = sequence {
//    if (initialCost > maxCost) return@sequence
//
//    val unvisited = PriorityQueue<DijAllState<T>>(compareBy { it.dist })
//    unvisited.add(DijAllState(start, initialCost, PathNode(start)))
//
//    while (unvisited.isNotEmpty()) {
//        (val current = node, val currentDist = dist, val currentPath = path) = unvisited.poll()
//
//        if (currentDist > maxCost) break
//
//        if (isEnd(current)) {
//            yield(DijResult(currentPath.toList(), currentDist))
//            continue
//        }
//
//        for (next in sequence { choices(current) }) {
//            if (!allowCycles && currentPath.contains(next)) continue
//
//            val newDist = currentDist + cost(current, next)
//            if (newDist <= maxCost) {
//                unvisited.add(DijAllState(next, newDist, PathNode(next, currentPath)))
//            }
//        }
//    }
// }
