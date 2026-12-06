@file:Suppress("unused")

package year2026

import util.*

fun main() {
  //  Day5.solveAll(InputProvider.raw("[9] [*9] [/2] [1->9] [oct] [bksp]"))
  Day5.solveAll()
}

object Day5 : Solutions {
  val first = solution {
    fun op(num: String, op: String): String =
      when {
        op == "[bksp]" -> return if (num.length == 1) "0" else num.dropLast(1)
        op == "[oct]" -> return num.toInt().toString(8)
        "->" in op -> return num.replace(op[1], op[4])
        "/" in op -> return (num.toInt() / op[2].toString().toInt()).toString()
        "*" in op -> return (num.toInt() * op[2].toString().toInt()).toString()
        else -> return if (num == "0") op[1].toString() else num + op[1]
      }
    part1 {
      val buttons = input.split(" ")
      buildSet {
        buttons.forEach { op0 ->
          buttons.forEach { op1 ->
            buttons.forEach { op2 ->
              add(op(op(op("0", op0), op1), op2).toInt())
            }
          }
        }
      }
        .sum()
    }

    part2 {
      val buttons = input.split(" ")
      val q = ArrayDeque(listOf("0"))
      val seen = mutableSetOf<String>()
      while (q.isNotEmpty()) {
        val display = q.removeFirst()
        if (display.length > 4 || display in seen) continue
        seen.add(display)
        buttons.forEach { button ->
          q += op(display, button)
        }
      }
      seen.sumOf { it.toInt() }
    }
  }
}
