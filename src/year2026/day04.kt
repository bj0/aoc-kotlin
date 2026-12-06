@file:Suppress("unused")

package year2026

import util.*

fun main() {
  //  Day4.solveAll(
  //    InputProvider.raw(
  //      """
  // rgbrgbrgbr
  // """,
  //    ),
  //  )
  //  Day4.solveAll(
  //    InputProvider.raw(
  //      """
  // rro??
  // ?g
  // ?g???
  // ??r?????
  // ??g?
  // ??
  // yy?v?o
  // ???v
  // b?g??
  // ?y??v?or
  // ????r?o
  // ??
  // ?????
  // ?r??v?r
  // """,
  //    ),
  //  )
  Day4.solveAll()
}

object Day4 : Solutions {
  // tried recursive brute force... only works on short barcodes
  val first = solution {
    fun proc(line: String): Long {
      val chars = line.filter { it != '?' }
      if (chars.length <= 1) return 1
      fun rec(ins: String): Long {
        if (ins.length == line.length) return line.length.toLong()
        if (
          ins.isNotEmpty() &&
            line.withIndex().all { [i, ch] -> ch == '?' || ch == ins[i % ins.length] }
        )
          return ins.length.toLong()

        val next = line[ins.length]
        if (next == '?') {
          return chars.minOf { n -> rec(ins + n) }
        }
        return rec(ins + next)
      }
      return rec("")
    }

    part1 {
      input.lines().sumOf { line ->
        proc(line)
      }
    }

    // find all the modulos for each color and make sure they are disjoint sets
    part2 {
      val line = input.lines().joinToString("")
      val chars = line.toSet() - '?'
      val indexes = chars.associateWith { ch -> line.indices.filter { i -> line[i] == ch } }

      (chars.size..line.length).first { len ->
        val modulos = indexes.map { (val value) ->
          value.map { it % len }.toSet()
        }
        // make sure they're all disjoint
        val seen = mutableSetOf<Int>()
        for (s in modulos) {
          for (i in s) {
            if (i in seen) return@first false
            seen.add(i)
          }
        }
        true
      }
    }
  }

  // Marcin solution, very simple checking and not caring what the '?' are until they're needed
  val simpler = solution {
    fun solve(barcode: String): Int {
      length@ for (length in 1..barcode.length) {
        val solution = MutableList(length) { '?' }
        barcode.forEachIndexed { index, ch ->
          val idx = index % length
          if (solution[idx] == '?') solution[idx] = ch
          else if (solution[idx] != ch && ch != '?') continue@length
        }
        return length
      }
      return 0
    }
    part1 {
      lines.sumOf { barcode ->
        solve(barcode)
      }
    }

    part2 {
      solve(
        input.filterNot { it.isWhitespace() },
      )
    }
  }

  // Michael solution, same idea as disjoint sets but prettier
  val periods = solution {
    fun String.shortestPeriod() =
      (1..length).first { period ->
        withIndex()
          .filter { [_, c] -> c != '?' }
          .groupBy({ [i] -> i % period }, { (val value) -> value })
          .all { (val value) -> value.toSet().size == 1 }
      }

    part1 {
      input.lines().sumOf(String::shortestPeriod)
    }

    part2 {
      input.lines().joinToString("").shortestPeriod()
    }
  }

  val simpler2 = solution {
    fun solve(barcode: String): Int {
      length@ for (length in 1..barcode.length) {
        val seen = mutableMapOf<Int, Char>()
        barcode.forEachIndexed { index, ch ->
          if (ch != '?') {
            val idx = index % length
            if (idx in seen && seen[idx] != ch) continue@length
            seen[idx] = ch
          }
        }
        return length
      }
      return 0
    }

    part1 {
      lines.sumOf { barcode -> solve(barcode) }
    }

    part2 {
      solve(
        input.filterNot { it.isWhitespace() },
      )
    }
  }

  @OptIn(ExperimentalStdlibApi::class)
  val simpler3 = solution {
    fun solve(barcode: String): Int =
      (1..barcode.length).firstOrNull { length ->
        barcode
          .withIndex()
          .filterNot { it.value == '?' }
          .groupBy({ [i] -> i % length }, { (val value) -> value })
          .all { (val value) -> value.allEqual() }
      } ?: 0
    part1 {
      lines.sumOf { barcode -> solve(barcode) }
    }

    part2 {
      solve(
        input.filterNot { it.isWhitespace() },
      )
    }
  }

  @OptIn(ExperimentalStdlibApi::class)
  val eph = solution {
    fun solve(barcode: String): Int =
      (1..barcode.length).firstOrNull { x ->
        (0..<x).all { i ->
          (i..barcode.lastIndex step x)
            .mapNotNull { barcode[it].takeUnless('?'::equals) }
            .allEqual()
        }
      } ?: 0

    part1 {
      lines.sumOf { barcode ->
        solve(barcode)
      }
    }

    part2 {
      solve(input.filterNot { it == '\n' })
    }
  }
}
