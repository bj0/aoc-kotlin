package util.graph

@PublishedApi
internal class PathNode<T>(val value: T, val prev: PathNode<T>? = null) {
    fun contains(target: T): Boolean {
        var curr: PathNode<T>? = this
        while (curr != null) {
            if (curr.value == target) return true
            curr = curr.prev
        }
        return false
    }

    fun toList(): List<T> = buildList {
        var curr: PathNode<T>? = this@PathNode
        while (curr != null) {
            add(curr.value)
            curr = curr.prev
        }
        reverse()
    }
}

// Note: Remove @JvmInline when declaring a multi-property full value class
@PublishedApi
internal value class DijAllState<T>(
    val node: T,
    val dist: Long,
    val path: PathNode<T>,
)

@PublishedApi
internal value class DijState<T>(
    val node: T,
    val dist: Long,
)

// Requires -Xfull-value-classes in Kotlin 2.5.0
value class DijResult<T, C>(
    val path: List<T>,
    val dist: C,
) {
    /** The starting node of the path. */
    val start: T
        get() = path.first()

    /** The destination node reached at the end of the path. */
    val end: T
        get() = path.last()

    /** Number of transitions/edges taken (excluding the start node). */
    val steps: Int
        get() = path.size - 1
}

/**
 * Collects all unique nodes/states visited across all yielded paths. Ideal for AoC Part 2 problems
 * like "how many tiles sit on at least one best path?"
 */
fun <T, C> Sequence<DijResult<T, C>>.uniqueNodes(): Set<T> = flatMapTo(mutableSetOf()) { it.path }

@PublishedApi
internal inline fun <reified C> C?.toLongCost(): Long =
    when (C::class) {
        Int::class -> (this as? Int)?.toLong() ?: 0L
        Long::class -> (this as? Long) ?: 0L
        else -> error("Unsupported numeric type for dijkstra: ${C::class}")
    }

@PublishedApi
internal inline fun <reified C> Long.fromLongCost(): C {
    @Suppress("UNCHECKED_CAST")
    return when (C::class) {
        Int::class -> this.toInt() as C
        Long::class -> this as C
        else -> error("Unsupported numeric type for dijkstra: ${C::class}")
    }
}
