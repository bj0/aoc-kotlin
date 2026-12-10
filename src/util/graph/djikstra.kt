package util.graph

import java.util.PriorityQueue

// ============================================================================
// 1. SINGLE SHORTEST PATH (Strict '<' pruning — fast on high-tie grids)
// ============================================================================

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
