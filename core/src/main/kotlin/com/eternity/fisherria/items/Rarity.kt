package com.eternity.fisherria.items

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.MathUtils

enum class Rarity(val color: Color, val orbWeight: Float) {
    COMMON(Color(1f, 1f, 1f, 1f), 60f),
    UNCOMMON(Color(0.4f, 0.8f, 1f, 1f), 25f),
    RARE(Color(0.3f, 1f, 0.4f, 1f), 12f),
    HOLY(Color(1f, 0.6f, 0.1f, 1f), 3f);

    companion object {
        fun roll(): Rarity {
            val all = entries.toTypedArray()
            var r = MathUtils.random() * all.sumOf { it.orbWeight.toDouble() }.toFloat()
            for (rarity in all) {
                r -= rarity.orbWeight
                if (r <= 0f) return rarity
            }
            return COMMON
        }
    }
}
