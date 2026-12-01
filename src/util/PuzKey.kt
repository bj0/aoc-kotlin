package util

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable

@Serializable
sealed interface PuzKey {
  val year: Int
  val day: Int
  val variant: String
}

@Serializable
data class PuzKeyImpl(
  override val year: Int,
  override val day: Int,
  override val variant: String,
) : PuzKey

fun String.toPuzKey(variantOverride: String = ""): PuzKey {
  val parts = split('.')
  val year = parts.first().substringAfter("year").toInt()
  val className = parts.last().substringBefore('$')
  val day = className.getInts().firstOrNull()
    ?: error("No day number found in qualified name $this")
  val variantRaw = className.substringAfter("Day").dropWhile { it.isDigit() }
  val variant = if (variantOverride.isNotEmpty()) variantOverride
  else variantRaw.takeIf { it.isNotEmpty() } ?: "Default"
  return PuzKeyImpl(year, day, variant)
}

interface Puz<out P1, out P2> : PuzKey {
  context(_: PuzzleInput)
  fun part1(): P1 = TODO()

  context(_: PuzzleInput)
  fun part2(): P2 = TODO()
}

fun PuzDSL.resolvePuzzle(): Puz<Any?, Any?> {
  val key = this::class.qualifiedName!!.toPuzKey()

  return object : Puz<Any?, Any?> {
    override val year: Int = key.year
    override val day: Int = key.day
    override val variant: String = key.variant

    context(_: PuzzleInput)
    override fun part1(): Any? = runBlocking { this@resolvePuzzle.part1() }

    context(_: PuzzleInput)
    override fun part2(): Any? = runBlocking { this@resolvePuzzle.part2() }

    override fun toString() = "Puzzle[year=$year,day=$day,variant=$variant]"
  }
}

fun <P1, P2> Puzzle<P1, P2>.resolvePuzzle(year: Int, day: Int, variant: String): Puz<P1, P2> {
  return object : Puz<P1, P2> {
    override val year: Int = year
    override val day: Int = day
    override val variant: String = variant.takeIf { it.isNotEmpty() } ?: "Default"

    context(_: PuzzleInput)
    override fun part1(): P1 = runBlocking { this@resolvePuzzle.part1() }

    context(_: PuzzleInput)
    override fun part2(): P2 = runBlocking { this@resolvePuzzle.part2() }

    override fun toString() = "Puzzle[year=$year,day=$day,variant=$variant]"
  }
}
