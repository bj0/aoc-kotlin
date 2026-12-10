package util.graph

import java.util.PriorityQueue

// ============================================================================
// 1. SINGLE SHORTEST PATH (Strict '<' pruning — fast on high-tie grids)
// ============================================================================

/**
 * Finds **one** shortest path from [start] to any node satisfying [isEnd].
 *
 * Edge-cost version. Use this when you only need the optimal path, e.g. minimum steps to reach a goal.
 * The algorithm prunes strictly `<` so the first time an end node is popped it is optimal.
 * For the state-cost variant where the cost is a property of the node, see [dijkstra] with `cost:(v)->C`.
 *
 * @param start Starting node.
 * @param initialCost Optional starting cost, defaults to zero.
 * @param isEnd Predicate for goal nodes.
 * @param cost Cost of traversing an edge `u -> v`.
 * @param choices Suspended sequence of successors for a node.
 * @return A [DijResult] with the optimal path and its total cost.
 */
inline fun <T, reified C : Comparable<C>> dijkstra(
    start: T,
    initialCost: C? = null,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (u: T, v: T) -> C,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): DijResult<T, C> {
    val res =
        dijkstraSingleLong(
            start = start,
            initialCost = initialCost.toLongCost<C>(),
            isEnd = isEnd,
            cost = { u, v -> cost(u, v).toLongCost<C>() },
            choices = choices,
        )
    return DijResult(res.path, res.dist.fromLongCost<C>())
}

@JvmName("dijkstraStateCost")
/**
 * Finds **one** shortest path where the cost is a property of the destination node.
 *
 * State-cost version. Use this when the cost to *enter* a node is known, e.g. entering a cell costs the digit in that cell.
 * This is equivalent to edge-cost with `cost(u,v)=cost(v)`. It avoids the `initialCost` parameter because the start node's cost is taken from `cost(start)`.
 *
 * Prefer the edge-cost overload when the cost depends on the transition `u -> v`.
 */
inline fun <T, reified C : Comparable<C>> dijkstra(
    start: T,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (v: T) -> C,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): DijResult<T, C> {
    val res =
        dijkstraSingleStateLong(
            start = start,
            isEnd = isEnd,
            cost = { v -> cost(v).toLongCost<C>() },
            choices = choices,
        )
    return DijResult(res.path, res.dist.fromLongCost<C>())
}

// ============================================================================
// 2. ALL TIED SHORTEST PATHS ('<=' pruning + PathNode)
// ============================================================================

/**
 * Finds **all** tied shortest paths from [start] to any node satisfying [isEnd].
 *
 * Edge-cost version. Uses `<=` pruning so every distinct optimal path is yielded.
 * The search stops expanding once a strictly longer distance than the best end distance is dequeued.
 * Use this for AoC Part 2 questions like “how many different shortest ways” or “which tiles are on any shortest path”.
 * For a single best path, use [dijkstra] which is faster due to strict `<` pruning.
 */
inline fun <T, reified C : Comparable<C>> dijkstraAll(
    start: T,
    initialCost: C? = null,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (u: T, v: T) -> C,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): Sequence<DijResult<T, C>> =
    dijkstraAllLong(
            start = start,
            initialCost = initialCost.toLongCost<C>(),
            isEnd = isEnd,
            cost = { u, v -> cost(u, v).toLongCost<C>() },
            choices = choices,
        )
        .map { DijResult(it.path, it.dist.fromLongCost<C>()) }

@JvmName("dijkstraAllStateCost")
/**
 * Finds **all** tied shortest paths where the cost is a property of the destination node.
 *
 * State-cost variant of [dijkstraAll]. The cost to enter a node is `cost(v)`. No explicit [initialCost] is needed;
 * the start node's cost is taken from `cost(start)`. Use when the graph is defined by node weights.
 */
inline fun <T, reified C : Comparable<C>> dijkstraAll(
    start: T,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (v: T) -> C,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): Sequence<DijResult<T, C>> =
    dijkstraAllStateLong(
            start = start,
            isEnd = isEnd,
            cost = { v -> cost(v).toLongCost<C>() },
            choices = choices,
        )
        .map { DijResult(it.path, it.dist.fromLongCost<C>()) }

// ============================================================================
// 3. ALL POSSIBLE PATHS (No optimality pruning — includes suboptimal paths)
// ============================================================================

/**
 * Enumerates **all** paths from [start] to any node satisfying [isEnd], not only optimal ones.
 *
 * Use this when you need to count or inspect every feasible route, e.g. “count all paths with cost ≤ K”.
 * The search is bounded by [maxCost] and can optionally forbid revisiting nodes via [allowCycles].
 * This is exponential in the worst case and should only be used on small graphs or with a tight [maxCost].
 * For shortest-path only queries, use [dijkstra] or [dijkstraAll].
 */
inline fun <T, reified C : Comparable<C>> findAllPaths(
    start: T,
    initialCost: C? = null,
    maxCost: C? = null,
    allowCycles: Boolean = false,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (u: T, v: T) -> C,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): Sequence<DijResult<T, C>> =
    findAllPathsLong(
            start = start,
            initialCost = initialCost.toLongCost<C>(),
            maxCost = maxCost?.toLongCost<C>() ?: Long.MAX_VALUE,
            allowCycles = allowCycles,
            isEnd = isEnd,
            cost = { u, v -> cost(u, v).toLongCost<C>() },
            choices = choices,
        )
        .map { DijResult(it.path, it.dist.fromLongCost<C>()) }

// ============================================================================
// INTERNAL LONG ENGINES
// ============================================================================

@PublishedApi
internal inline fun <T> dijkstraSingleLong(
    start: T,
    initialCost: Long,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (u: T, v: T) -> Long,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): DijResult<T, Long> =
    dijkstraSingleCore(start, initialCost, isEnd, choices) { u, d, v ->
        d + cost(u, v)
    }

@PublishedApi
internal inline fun <T> dijkstraSingleStateLong(
    start: T,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (v: T) -> Long,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): DijResult<T, Long> =
    dijkstraSingleCore(start, cost(start), isEnd, choices) { _, _, v ->
        cost(v)
    }

@PublishedApi
internal inline fun <T> dijkstraSingleCore(
    start: T,
    initialCost: Long,
    crossinline isEnd: (v: T) -> Boolean,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
    crossinline nextDist: (u: T, currentDist: Long, v: T) -> Long,
): DijResult<T, Long> {
    val prev = mutableMapOf<T, T>()
    val dist = mutableMapOf(start to initialCost)
    val unvisited = PriorityQueue<DijState<T>>(compareBy { it.dist })
    unvisited.add(DijState(start, initialCost))

    while (unvisited.isNotEmpty()) {
        (val current = node, val currentDist = dist) = unvisited.poll()

        if (currentDist > (dist[current] ?: Long.MAX_VALUE)) continue

        if (isEnd(current)) {
            val path = generateSequence(current) { prev[it] }.toList().reversed()
            return DijResult(path, currentDist)
        }

        for (next in sequence { choices(current) }) {
            val newDist = nextDist(current, currentDist, next)
            if (newDist < (dist[next] ?: Long.MAX_VALUE)) {
                dist[next] = newDist
                prev[next] = current
                unvisited.add(DijState(next, newDist))
            }
        }
    }
    error("No route found from $start")
}

@PublishedApi
internal inline fun <T> dijkstraAllLong(
    start: T,
    initialCost: Long,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (u: T, v: T) -> Long,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): Sequence<DijResult<T, Long>> =
    dijkstraAllCore(start, initialCost, isEnd, choices) { u, d, v ->
        d + cost(u, v)
    }

@PublishedApi
internal inline fun <T> dijkstraAllStateLong(
    start: T,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (v: T) -> Long,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): Sequence<DijResult<T, Long>> =
    dijkstraAllCore(start, cost(start), isEnd, choices) { _, _, v ->
        cost(v)
    }

@PublishedApi
internal inline fun <T> dijkstraAllCore(
    start: T,
    initialCost: Long,
    crossinline isEnd: (v: T) -> Boolean,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
    crossinline nextDist: (u: T, currentDist: Long, v: T) -> Long,
): Sequence<DijResult<T, Long>> = sequence {
    val best = mutableMapOf(start to initialCost)
    val unvisited = PriorityQueue<DijAllState<T>>(compareBy { it.dist })
    unvisited.add(DijAllState(start, initialCost, PathNode(start)))

    var bestEndDist = Long.MAX_VALUE

    while (unvisited.isNotEmpty()) {
        (val current = node, val currentDist = dist, val currentPath = path) = unvisited.poll()

        if (currentDist > bestEndDist) break
        if (currentDist > (best[current] ?: Long.MAX_VALUE)) continue

        if (isEnd(current)) {
            bestEndDist = currentDist
            yield(DijResult(currentPath.toList(), currentDist))
            continue
        }

        for (next in sequence { choices(current) }) {
            val newDist = nextDist(current, currentDist, next)
            if (newDist <= (best[next] ?: Long.MAX_VALUE)) {
                best[next] = newDist
                unvisited.add(DijAllState(next, newDist, PathNode(next, currentPath)))
            }
        }
    }
}

@PublishedApi
internal inline fun <T> findAllPathsLong(
    start: T,
    initialCost: Long,
    maxCost: Long,
    allowCycles: Boolean,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (u: T, v: T) -> Long,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): Sequence<DijResult<T, Long>> = sequence {
    if (initialCost > maxCost) return@sequence

    val unvisited = PriorityQueue<DijAllState<T>>(compareBy { it.dist })
    unvisited.add(DijAllState(start, initialCost, PathNode(start)))

    while (unvisited.isNotEmpty()) {
        (val current = node, val currentDist = dist, val currentPath = path) = unvisited.poll()

        if (currentDist > maxCost) break

        if (isEnd(current)) {
            yield(DijResult(currentPath.toList(), currentDist))
            continue
        }

        for (next in sequence { choices(current) }) {
            if (!allowCycles && currentPath.contains(next)) continue

            val newDist = currentDist + cost(current, next)
            if (newDist <= maxCost) {
                unvisited.add(DijAllState(next, newDist, PathNode(next, currentPath)))
            }
        }
    }
}
