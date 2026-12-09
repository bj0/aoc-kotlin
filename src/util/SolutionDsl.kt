package util

import kotlin.reflect.KProperty
import kotlin.reflect.KProperty0
import kotlin.reflect.KProperty1
import kotlin.reflect.full.isSubtypeOf
import kotlin.reflect.full.memberProperties
import kotlin.reflect.typeOf
import kotlin.time.Duration
import kotlin.time.TimedValue
import kotlin.time.measureTimedValue

@DslMarker annotation class SolutionDsl

fun interface Parser<T> {
    context(_: PuzzleInput)
    fun parse(): T

    fun <R> map(f: (T) -> R) = Parser { f(parse()) }

    context(_: PuzzleInput)
    operator fun invoke() = parse()

    operator fun invoke(input: String) = context(PuzzleInput.of(input)) { parse() }
}

fun <R> lineParser(mapper: (line: String) -> R) = Parser { lines.map(mapper) }

fun <T, R> Parser<List<T>>.map(mapper: (T) -> R) = map { it.map(mapper) }

fun <K, V> mapParser(mapper: MutableMap<K, V>.(line: String) -> Any?) = Parser {
    buildMap { lines.forEach { mapper(it) } }
}

@SolutionDsl
interface SolutionsScope<P1, P2> {
    fun <R> parser(block: Parser<R>) = block

    fun part1(solution: Solution<P1>)

    fun part2(solution: Solution<P2>)

    fun <R> part1(parser: Parser<R>, solution: suspend (R) -> P1) = part1 {
        solution(parser.parse())
    }

    fun <R> part2(parser: Parser<R>, solution: suspend (R) -> P2) = part2 {
        solution(parser.parse())
    }
}

@SolutionDsl
fun interface PuzzleDefinition<P1, P2> {
    context(_: SolutionsScope<P1, P2>)
    fun build()
}

@SolutionDsl
fun interface Solution<T> {
    suspend fun PuzzleInput.solve(): T
}

data class SolutionPair<P1, P2>(val part1: Solution<P1>, val part2: Solution<P2>)

private operator fun <P1, P2> PuzzleDefinition<P1, P2>.provideDelegate(
    thisRef: Any?,
    property: KProperty<*>,
) = lazy {
    var part1 = Solution<P1> { TODO() }
    var part2 = Solution<P2> { TODO() }
    context(
        object : SolutionsScope<P1, P2> {
            override fun part1(solution: Solution<P1>) {
                part1 = solution
            }

            override fun part2(solution: Solution<P2>) {
                part2 = solution
            }
        },
    ) {
        this@provideDelegate.build()
    }
    SolutionPair(part1, part2)
}

fun solution(body: PuzzleDefinition<*, *>): Puzzle<out Any?, out Any?> {
    val solution by body
    return Puzzle(solution.part1, solution.part2)
}

class Puzzle<P1, P2>(private val solution1: Solution<P1>, private val solution2: Solution<P2>) {
    context(pi: PuzzleInput)
    suspend fun part1() = with(solution1) { pi.solve() }

    context(pi: PuzzleInput)
    suspend fun part2() = with(solution2) { pi.solve() }
}

abstract class PuzDSL(body: PuzzleDefinition<*, *>) {
    private val solutions by body

    context(pi: PuzzleInput)
    suspend fun part1() = with(solutions.part1) { pi.solve() }

    context(pi: PuzzleInput)
    suspend fun part2() = with(solutions.part2) { pi.solve() }
}

fun KProperty0<Puzzle<*, *>>.solve(
    input: InputProvider = InputProvider.Default,
) = listOf(this).solveAll(input)

fun List<KProperty0<Puzzle<*, *>>>.solveAll(input: InputProvider = InputProvider.Default) =
    with(input) {
        map { it.resolvePuzzle() }.solveAll()
    }

// use reflection to pull out the solutions from an object
interface Solutions

fun <T : Solutions> T.solveAll(input: InputProvider = InputProvider.Default) {
    val solutions =
        this::class
            .memberProperties
            .filter {
                it.returnType.isSubtypeOf(typeOf<Puzzle<*, *>>())
            }
            .map {
                val key = javaClass.name.resolvePuzzleKey(it.name)
                (it as KProperty1<T, Puzzle<*, *>>)
                    .get(this)
                    .resolvePuzzle(key.year, key.day, key.variant)
            }
    context(input) { solutions.solveAllWithInput() }
}

// pull year and day out of property0 name and then get it
private fun KProperty0<Puzzle<*, *>>.resolvePuzzle(): Puz<Any?, Any?> {
    val key = javaClass.name.resolvePuzzleKey(name)
    return get().resolvePuzzle(key.year, key.day, key.variant)
}

// pull out year and day from a string, pass in variant
private fun String.resolvePuzzleKey(variant: String): PuzKey = this.toPuzKey(variant)

fun PuzDSL.solveAll(
    input: InputProvider = InputProvider.Default,
) = listOf(this@solveAll).solveAll(input)

fun Iterable<PuzDSL>.solveAll(
    input: InputProvider = InputProvider.Default,
) = with(input) { map { it.resolvePuzzle() }.solveAll() }

context(ip: InputProvider)
fun Iterable<Puz<*, *>>.solveAllWithInput(runIterations: Int = 1) =
    sortedWith(compareBy<Puz<*, *>> { it.year }.thenBy { it.day })
        .groupBy { it.year to it.day }
        .forEach { (year, day), puzzles ->
            with(ip.forPuzzle(year, day)) {
                fun runPart(part: Puz<*, *>.() -> Any?) {
                    val results =
                        puzzles
                            .map { puz ->
                                puz.variant to
                                    runCatching {
                                        measureTimedValue {
                                            repeat(runIterations - 1) { puz.part() }
                                            puz.part()
                                        }
                                            .let { it.copy(duration = it.duration / runIterations) }
                                    }
                                        .getOrElse {
                                            TimedValue(
                                                it as? NotImplementedError
                                                    ?: it.stackTraceToString(),
                                                Duration.INFINITE,
                                            )
                                        }
                            }
                            .sortedBy { (_, it) -> it.duration }
                    val fastest = results.minOf { it.second.duration }
                    results.forEach { (variant, it) ->
                        val result = it.value.toResultString()
                        println(
                            "\t $variant took ${it.duration} (${"%.2f".format(it.duration / fastest)}x): $result",
                        )
                    }
                }

                println("year $year day $day part 1")
                runPart { part1() }
                println("year $year day $day part 2")
                runPart { part2() }
            }
            println("")
        }

private fun Any?.repr() =
    when (this) {
        null -> "<null>"
        is Array<*> -> contentDeepToString()
        is BooleanArray -> contentToString()
        is ByteArray -> contentToString() // TODO: hex/base64?
        is ShortArray -> contentToString()
        is IntArray -> contentToString()
        is LongArray -> contentToString()
        is FloatArray -> contentToString()
        is DoubleArray -> contentToString()
        else -> toString()
    }

private fun Any?.toResultString() =
    repr().let {
        if ('\n' in it) "\n" + it.lines().joinToString("\n") { line -> "\t\t$line" } else it
    }

// default inputs
fun Iterable<Puz<*, *>>.solveAll(runIterations: Int = 1) =
    context(InputProvider) { solveAllWithInput(runIterations) }
