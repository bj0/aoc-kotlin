package util.graph

import java.util.PriorityQueue

// Requires -Xfull-value-classes in Kotlin 2.5.0
@PublishedApi
internal value class AStarState<T>(
    val value: T,
    val gScore: Long, // Actual accumulated cost from start
    val fScore: Long, // Estimated total cost: gScore + heuristic(value)
)

/**
 * Finds a single shortest path using A* search.
 *
 * A* is Dijkstra with a heuristic guiding the priority queue. It is faster than [dijkstra] on large graphs
 * when a good admissible heuristic is available, e.g. Manhattan distance on a grid.
 * [heuristic] must be admissible — never overestimate remaining cost — to guarantee optimality.
 * If you have no useful heuristic, use [dijkstra] instead.
 *
 * @param heuristic Estimated remaining cost from [v] to the goal. Must be admissible.
 */
inline fun <T, reified C : Comparable<C>> aStar(
    start: T,
    initialCost: C? = null,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (u: T, v: T) -> C,
    crossinline heuristic: (v: T) -> C,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): DijResult<T, C> {
    val res =
        aStarLong(
            start = start,
            initialCost = initialCost.toLongCost<C>(),
            isEnd = isEnd,
            cost = { u, v -> cost(u, v).toLongCost<C>() },
            heuristic = { v -> heuristic(v).toLongCost<C>() },
            choices = choices,
        )
    return DijResult(res.path, res.dist.fromLongCost<C>())
}

@PublishedApi
internal inline fun <T> aStarLong(
    start: T,
    initialCost: Long,
    crossinline isEnd: (v: T) -> Boolean,
    crossinline cost: (u: T, v: T) -> Long,
    crossinline heuristic: (v: T) -> Long,
    noinline choices: suspend SequenceScope<T>.(T) -> Unit,
): DijResult<T, Long> {
    val prev = mutableMapOf<T, T>()
    val bestG = mutableMapOf(start to initialCost)
    val unvisited = PriorityQueue<AStarState<T>>(compareBy { it.fScore })
    unvisited.add(AStarState(start, initialCost, initialCost + heuristic(start)))

    while (unvisited.isNotEmpty()) {
        (val current = value, val currentG = gScore) = unvisited.poll()

        // Skip stale queue entries superseded by a cheaper path to `current`
        if (currentG > (bestG[current] ?: Long.MAX_VALUE)) continue

        if (isEnd(current)) {
            val path = generateSequence(current) { prev[it] }.toList().reversed()
            return DijResult(path, currentG)
        }

        for (next in sequence { choices(current) }) {
            val newG = currentG + cost(current, next)
            if (newG < (bestG[next] ?: Long.MAX_VALUE)) {
                bestG[next] = newG
                prev[next] = current
                unvisited.add(AStarState(next, newG, newG + heuristic(next)))
            }
        }
    }
    error("No route found from $start")
}
