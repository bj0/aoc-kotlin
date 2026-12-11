@file:Suppress("unused")

package year2026

import kotlin.collections.buildList
import kotlin.collections.lastOrNull
import util.InputProvider
import util.Solutions
import util.component1
import util.component2
import util.getLongList
import util.lines
import util.parser
import util.part1
import util.part2
import util.size
import util.solution
import util.solve
import util.solveAll
import year2026.Op.Add
import year2026.Op.Sub

fun main() {
    Day11.solveAll(
        InputProvider.raw(
            """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
            """
                .trimIndent(),
        ),
    )
    //    Day11.solveAll()
    Day11::try3.solve()
}

enum class Op {
    Add,
    Sub,
}

enum class Cond {
    LT,
    GT,
    None,
}

value class Instruction(val op: Op, val value: Long, val cond: Cond, val limit: Long)

fun Long.apply(op: Op, value: Long) =
    when (op) {
        Add -> this + value
        Sub -> value - this
    }

fun Long.compute(instruction: Instruction): Long {
    (val op, val value, val cond, val limit) = instruction
    return if (this.passes(cond, limit)) apply(op, value) else this
}

fun List<Instruction>.operate(reg: Long) =
    fold(reg) { acc, instruction -> acc.compute(instruction) }

fun Long.passes(cond: Cond, limit: Long) =
    when (cond) {
        None -> true
        LT -> this < limit
        GT -> this > limit
    }

fun Long.prev(op: Op, value: Long) =
    when (op) {
        Add -> this - value
        Sub -> value - this
    }

value class Block(val range: LongRange, val count: Long)

object Day11 : Solutions {
    val first = solution {
        val parser = parser {
            lines.map { line ->
                val op = if ("+" in line) Op.Add else Op.Sub
                val cond =
                    if ("if" in line) {
                        if ("<" in line) Cond.LT else Cond.GT
                    } else None
                val [value, limit] = line.getLongList() + 0
                Instruction(op, value, cond, limit)
            }
        }
        part1(parser) { instructions -> instructions.operate(2026) }

        part2(parser) { instructions ->
            //
            //            listOf(
            //                instructions.operate(Long.MIN_VALUE),
            //                instructions.operate(7346167470907),
            //                instructions.operate(7346167470908),
            //                instructions.operate(-96540282382242),
            //                instructions.operate(-96540282382243),
            //                instructions.operate(Long.MAX_VALUE),
            //            )

            var i = 1
            var N = instructions.size
            instructions
                .reversed()
                .fold(setOf(2026L)) { accs, instruction ->
                    buildSet {
                        accs.forEach { acc ->
                            (val op, val value, val cond, val limit) = instruction
                            // prev value if condition is true
                            val prev =
                                when (op) {
                                    Add -> acc - value
                                    Sub -> value - acc
                                }
                            //                            buildSet {
                            when (cond) {
                                None -> add(prev)
                                LT -> {
                                    // if it was false, it still must be, which limits if acc
                                    // can be
                                    // a previous step
                                    if (acc >= limit) add(acc)
                                    // prev only possible if cond would have been true
                                    if (prev < limit) add(prev)
                                }
                                GT -> {
                                    // if it was false, it still must be, which limits if acc
                                    // can be
                                    // a previous step
                                    if (acc <= limit) add(acc)
                                    // prev only possible if cond would have been true
                                    if (prev > limit) add(prev)
                                }
                            }
                            //                            }
                            //                            .debug("wtf:")
                        }
                    }
                    //                        .debug { "finished ${i++} / $N [num=${size}]" }
                }
                //                .debug { this.size to this }
                .size
        }
    }

    val try3 = solution {
        val parser = parser {
            lines.map { line ->
                val op = if ("+" in line) Op.Add else Op.Sub
                val cond =
                    if ("if" in line) {
                        if ("<" in line) Cond.LT else Cond.GT
                    } else None
                val [value, limit] = line.getLongList() + 0
                Instruction(op, value, cond, limit)
            }
        }

        fun LongRange.prev(op: Op, value: Long): LongRange {
            val b = last.prev(op, value)
            val a = first.prev(op, value)
            return minOf(a, b)..maxOf(a, b)
        }

        fun LongRange.intersect(cond: Cond, limit: Long): LongRange =
            when (cond) {
                None -> this
                LT -> first..minOf(last, limit - 1)
                GT -> maxOf(first, limit + 1)..last
            }
        fun LongRange.intersectNot(cond: Cond, limit: Long): LongRange =
            when (cond) {
                None -> LongRange.EMPTY
                LT -> maxOf(first, limit)..last
                GT -> first..minOf(last, limit)
            }

        fun List<LongRange>.merge() = buildList {
            for (curr in this@merge.sortedBy { it.first }) {
                val last: LongRange? = lastOrNull()
                if (last == null || curr.first > last.last + 1) add(curr)
                else this[lastIndex] = last.first..maxOf(last.last, curr.last)
            }
        }

        part2(parser) { instructions ->
            instructions
                .reversed()
                .fold(listOf(2026L..2026L)) { ranges, instruction ->
                    (val op, val value, val cond, val limit) = instruction
                    buildList {
                        for (range in ranges) {
                            add(range.prev(op, value).intersect(cond, limit))
                            add(range.intersectNot(cond, limit))
                        }
                    }
                        .filter { !it.isEmpty() }
                        .merge()
                }
                .sumOf { it.size }
        }
    }

    // this was dumb
    //    val try2 = solution {
    //        val parser = parser {
    //            lines.map { line ->
    //                val op = if ("+" in line) Op.Add else Op.Sub
    //                val cond =
    //                    if ("if" in line) {
    //                        if ("<" in line) Cond.LT else Cond.GT
    //                    } else None
    //                val [value, limit] = line.getLongList() + 0
    //                Instruction(op, value, cond, limit)
    //            }
    //        }
    //        part2(parser) { instructions ->
    //            operator fun LongRange.contains(other: LongRange): Boolean {
    //                return other.isEmpty() || (other.first in this && other.last in this)
    //            }
    //
    //            fun LongRange.apply(op: Op, value: Long): LongRange {
    //                val a = first.apply(op, value)
    //                val b = last.apply(op, value)
    //                return min(a, b)..max(a, b)
    //            }
    //
    //            fun tryMerge(
    //                a: Block,
    //                b: Block,
    //            ): List<Block> {
    //                if (a.range.last == b.range.first - 1 && a.count == b.count)
    //                    return listOf(Block(a.range.first..b.range.last, a.count)).debug {
    //                        "we merged!"
    //                    }
    //                return listOf(a, b)
    //            }
    //
    //            fun Block.compute(instruction: Instruction): List<Block> {
    //                (val op, val value, val cond, val limit) = instruction
    //                return when {
    //                    cond == None -> listOf(range.apply(op, value))
    //                    limit !in this.range ->
    //                        if (range.first.passes(cond, limit)) listOf(range.apply(op, value))
    //                        else listOf(range)
    //                    cond == GT -> {
    //                        val left = range.first..limit
    //                        val right = (limit + 1..range.last).apply(op, value)
    //                        listOf(left, right)
    //                    }
    //                    cond == LT -> {
    //                        val left = (range.first..<limit).apply(op, value)
    //                        val right = limit..range.last
    //                        listOf(left, right)
    //                    }
    //                    else -> error("bad condition")
    //                }.map { Block(it, count) }
    //            }
    //            val start = Block(Long.MIN_VALUE..Long.MAX_VALUE, 1)
    //
    //            instructions
    //                .fold(listOf(start)) { accs, instruction ->
    //                    (val op, val value, val cond, val limit) = instruction
    //                    val computed =
    //                        accs.flatMap { acc -> acc.compute(instruction) }.debug { "comp:$this"
    // }
    //                    if (cond == None) {
    //                        computed
    //                    } else {
    //                        val q = PriorityQueue<Block>(compareBy { it.range.first })
    //                        q += computed
    //                        buildList {
    //                                while (q.debug { "q: $this" }.isNotEmpty()) {
    //                                    val start = q.remove().debug { "pop : $this" }
    //                                    if (q.isEmpty()) {
    //                                        add(start)
    //                                        continue
    //                                    }
    //                                    val next = q.remove().debug { "pop2: $this" }
    //                                    if (next.range.first > start.range.last) {
    //                                        add(start)
    //                                        q += next.debug { "push: $this" }
    //                                        continue
    //                                    }
    //                                    val left =
    //                                        Block(start.range.first until next.range.first,
    // start.count)
    //                                    val overlap =
    //                                        Block(
    //                                            next.range.first..min(
    //                                                    start.range.last,
    //                                                    next.range.last,
    //                                                ),
    //                                            start.count + next.count,
    //                                        )
    //                                    val right =
    //                                        Block(
    //                                            min(start.range.last, next.range.last) + 1..max(
    //                                                    start.range.last,
    //                                                    next.range.last,
    //                                                ),
    //                                            if (next.range.last > start.range.last) next.count
    //                                            else start.count,
    //                                        )
    //                                    if (!left.range.isEmpty()) add(left)
    //                                    q += overlap.debug { "push ol: $this" }
    //                                    if (!right.range.isEmpty()) q += right.debug { "pushr:
    // $this" }
    //                                }
    //                            }
    //                            .debug("bld:")
    //                            .fold(emptyList()) { acc, block ->
    //                                if (acc.isEmpty()) listOf(block)
    //                                else {
    //                                    acc.dropLast(1) + tryMerge(acc.last(), block)
    //                                }
    //                            }
    //                    }
    //                }
    //                .first { (val range, val count) -> (2026L in range) }
    //                .count
    //        }
    //
    //        //        part2(parser) { instructions ->
    //        //            var i = 1
    //        //            var N = instructions.size
    //        //            instructions
    //        //                .reversed()
    //        //                .fold(listOf(2026L, 2026L)) { accs, instruction ->
    //        //                    (val op, val value, val cond, val limit) = instruction
    //        //                    val [min, max] = accs
    //        //
    //        //                    fun prev(acc: Long) =
    //        //                        when (op) {
    //        //                            Add -> acc - value
    //        //                            Sub -> value - acc
    //        //                        }
    //        //
    //        //                    val prevMin = prev(min)
    //        //                    val prevMax = prev(max)
    //        //                    if (cond == None) listOf(prevMin, prevMax)
    //        //                    else {
    //        //                        val newMin = buildList {
    //        //                            when (cond) {
    //        //                                LT -> {
    //        //                                    // if it was false, it still must be, which
    // limits if
    //        // acc
    //        //                                    // can be
    //        //                                    // a previous step
    //        //                                    if (min >= limit) add(min)
    //        //                                    // prev only possible if cond would have been
    // true
    //        //                                    if (prevMin < limit) add(prevMin)
    //        //                                }
    //        //                                GT -> {
    //        //                                    // if it was false, it still must be, which
    // limits if
    //        // acc
    //        //                                    // can be
    //        //                                    // a previous step
    //        //                                    if (min <= limit) add(min)
    //        //                                    // prev only possible if cond would have been
    // true
    //        //                                    if (prevMin > limit) add(prevMin)
    //        //                                }
    //        //                            }
    //        //                        }.min()
    //        //                        val newMax = buildList {
    //        //                            when (cond) {
    //        //                                LT -> {
    //        //                                    // if it was false, it still must be, which
    // limits if
    //        // acc
    //        //                                    // can be
    //        //                                    // a previous step
    //        //                                    if (max >= limit) add(max)
    //        //                                    // prev only possible if cond would have been
    // true
    //        //                                    if (prevMax < limit) add(prevMax)
    //        //                                }
    //        //                                GT -> {
    //        //                                    // if it was false, it still must be, which
    // limits if
    //        // acc
    //        //                                    // can be
    //        //                                    // a previous step
    //        //                                    if (max <= limit) add(max)
    //        //                                    // prev only possible if cond would have been
    // true
    //        //                                    if (prevMax > limit) add(prevMax)
    //        //                                }
    //        //                            }
    //        //                        }
    //        //                            .max()
    //        //
    //        //                        listOf(newMin, newMax)
    //        //                    }
    //        //
    //        //                    //                        for(acc in accs){
    //        //                    //                            (val op, val value, val cond, val
    // limit)
    //        // =
    //        //                    // instruction
    //        //                    //                            // prev value if condition is true
    //        //                    //                            val prev =
    //        //                    //                                when (op) {
    //        //                    //                                    Add -> acc - value
    //        //                    //                                    Sub -> value - acc
    //        //                    //                                }
    //        //                    //                            //
    // buildSet {
    //        //                    //                            when (cond) {
    //        //                    //                                None -> add(prev)
    //        //                    //                                LT -> {
    //        //                    //                                    when{
    //        //                    //                                        limit in (prev +
    // 1)..acc ->
    //        //                    // add(min(acc, prev))
    //        //                    //
    //        //                    //                                    }
    //        //                    //                                    if (acc >= limit) add(acc)
    //        //                    //                                    if (prev < limit)
    // add(prev)
    //        //                    //                                }
    //        //                    //
    //        //                    //                                GT -> {
    //        //                    //                                    // if it was false, it
    // still
    //        // must be,
    //        //                    // which limits if acc
    //        //                    //                                    // can be
    //        //                    //                                    // a previous step
    //        //                    //                                    if (acc <= limit) add(acc)
    //        //                    //                                    // prev only possible if
    // cond
    //        // would have
    //        //                    // been true
    //        //                    //                                    if (prev > limit)
    // add(prev)
    //        //                    //                                }
    //        //                    //                            }
    //        //                    //                            }
    //        //                    //                            .debug("wtf:")
    //        //                }
    //        //                .debug { "finished ${i++} / $N [num=${size}]" }
    //        //            //                }
    //        //            //                .debug { this.size to this }
    //        //
    //        //        }
    //    }
}
