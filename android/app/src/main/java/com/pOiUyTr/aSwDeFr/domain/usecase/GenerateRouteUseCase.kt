package com.pOiUyTr.aSwDeFr.domain.usecase

import com.pOiUyTr.aSwDeFr.core.config.GameConfig
import com.pOiUyTr.aSwDeFr.domain.model.DIRECTIONS
import com.pOiUyTr.aSwDeFr.domain.model.Direction
import com.pOiUyTr.aSwDeFr.domain.model.GeneratedRoute
import com.pOiUyTr.aSwDeFr.domain.model.RouteSpec
import kotlin.random.Random

fun legLengthAt(stepIndex: Int, spec: RouteSpec): Int {
    val base = when {
        stepIndex < 2 -> 1
        stepIndex < 5 -> 2
        else -> 3
    }
    return base
        .coerceAtMost(spec.maxChain)
        .coerceAtMost(spec.steps - stepIndex)
        .coerceAtLeast(1)
}

fun legStarts(spec: RouteSpec): List<Int> {
    val starts = mutableListOf<Int>()
    var index = 0
    while (index < spec.steps) {
        starts.add(index)
        index += legLengthAt(index, spec)
    }
    return starts
}

class GenerateRouteUseCase {

    operator fun invoke(spec: RouteSpec, runIndex: Int): GeneratedRoute {
        val previous = if (runIndex > 1) build(spec, runIndex - 1, 0)?.safeDirections else null
        var salt = 0
        while (salt < GameConfig.MAX_ROUTE_REGEN) {
            val candidate = build(spec, runIndex, salt)
            if (candidate != null && candidate.safeDirections != previous) {
                return candidate
            }
            salt += 1
        }
        return fallback(spec, seedOf(spec, runIndex))
    }

    private fun seedOf(spec: RouteSpec, runIndex: Int): Long =
        spec.id * GameConfig.SEED_A xor (runIndex.toLong() * GameConfig.SEED_B)

    private fun build(spec: RouteSpec, runIndex: Int, salt: Int): GeneratedRoute? {
        val seed = seedOf(spec, runIndex) + salt * 4096L
        var attempt = 0
        while (attempt < GameConfig.MAX_ROUTE_REGEN) {
            val random = Random(seed + attempt * 31L)
            val directions = buildDirections(spec, random)
            val marked = buildMarks(spec, random)
            if (isValid(spec, directions, marked)) {
                return GeneratedRoute(
                    spec = spec,
                    seed = seed + attempt * 31L,
                    safeDirections = directions,
                    marked = marked,
                    jitterX = List(spec.steps) { random.nextInt(-6, 7) },
                    jitterY = List(spec.steps) { random.nextInt(-10, 11) }
                )
            }
            attempt += 1
        }
        return null
    }

    private fun buildDirections(spec: RouteSpec, random: Random): List<Direction> {
        val result = mutableListOf<Direction>()
        repeat(spec.steps) {
            val previous = result.lastOrNull()
            val choices = DIRECTIONS.filter { it != previous }
            result.add(choices[random.nextInt(choices.size)])
        }
        return result
    }

    private fun buildMarks(spec: RouteSpec, random: Random): List<Boolean> {
        val marked = MutableList(spec.steps) { false }
        marked[spec.steps - 1] = true
        val pool = (0 until spec.steps - 1).toMutableList()
        var left = (spec.marks - 1).coerceAtLeast(0)
        while (left > 0 && pool.isNotEmpty()) {
            val pick = pool.removeAt(random.nextInt(pool.size))
            marked[pick] = true
            left -= 1
        }
        return marked
    }

    private fun isValid(spec: RouteSpec, directions: List<Direction>, marked: List<Boolean>): Boolean {
        if (directions.size != spec.steps) return false
        for (index in 1 until directions.size) {
            if (directions[index] == directions[index - 1]) return false
        }
        for (direction in DIRECTIONS) {
            if (directions.count { it == direction } < 2) return false
        }
        if (marked.count { it } != spec.marks) return false
        if (!marked[spec.steps - 1]) return false
        for (start in legStarts(spec)) {
            val length = legLengthAt(start, spec)
            val slice = directions.subList(start, start + length)
            for (direction in DIRECTIONS) {
                if (slice.count { it == direction } >= 3) return false
            }
        }
        return true
    }

    private fun fallback(spec: RouteSpec, seed: Long): GeneratedRoute {
        val cycle = listOf(Direction.AHEAD, Direction.LEFT, Direction.RIGHT, Direction.AHEAD, Direction.RIGHT, Direction.LEFT)
        val directions = List(spec.steps) { cycle[it % cycle.size] }
        val marked = MutableList(spec.steps) { false }
        marked[spec.steps - 1] = true
        var left = (spec.marks - 1).coerceAtLeast(0)
        var index = 0
        while (left > 0 && index < spec.steps - 1) {
            marked[index] = true
            left -= 1
            index += 1
        }
        return GeneratedRoute(
            spec = spec,
            seed = seed,
            safeDirections = directions,
            marked = marked,
            jitterX = List(spec.steps) { 0 },
            jitterY = List(spec.steps) { 0 }
        )
    }
}
