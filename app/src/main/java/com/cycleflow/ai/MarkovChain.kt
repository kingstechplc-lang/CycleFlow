package com.cycleflow.ai

import kotlin.random.Random

class MarkovChain(private val order: Int = 4) {

    private val chain = mutableMapOf<String, MutableList<String>>()
    private var trained = false

    fun train(text: String) {
        val cleaned = text.lowercase().replace(Regex("\\s+"), " ").trim()
        if (cleaned.length <= order) return

        for (i in 0..cleaned.length - order) {
            val key = cleaned.substring(i, i + order)
            val next = if (i + order < cleaned.length) cleaned.substring(i + order, i + order + 1) else ""
            chain.getOrPut(key) { mutableListOf() }.add(next)
        }
        trained = chain.isNotEmpty()
    }

    fun generate(seed: String, maxLength: Int = 150, temperature: Float = 0.5f): String {
        if (!trained || chain.isEmpty()) return ""

        var current = seed.lowercase().takeLast(order).padStart(order, ' ')
        if (current.length < order) current = current.padStart(order, ' ')

        val result = StringBuilder(seed.take(20))

        for (i in 0 until maxLength) {
            val candidates = chain[current]
            if (candidates.isNullOrEmpty()) break

            val next = if (temperature <= 0f) {
                candidates.first()
            } else {
                val counts = candidates.groupingBy { it }.eachCount()
                val total = counts.values.sum().toFloat()
                val weighted = counts.mapValues { (_, c) ->
                    val prob = c / total
                    val adjusted = if (temperature != 1f) {
                        val logProb = kotlin.math.log(prob.coerceAtLeast(1e-10f))
                        kotlin.math.exp(logProb / temperature)
                    } else prob
                    adjusted
                }
                val totalWeight = weighted.values.sum()
                var r = Random.nextFloat() * totalWeight
                var chosen = ""
                for ((char, weight) in weighted) {
                    r -= weight.toFloat()
                    if (r <= 0f) { chosen = char; break }
                }
                chosen.ifEmpty { candidates.random() }
            }

            if (next.isEmpty()) break
            result.append(next)

            current = (current + next).takeLast(order)
        }

        return result.toString()
    }

    fun isTrained(): Boolean = trained
}
