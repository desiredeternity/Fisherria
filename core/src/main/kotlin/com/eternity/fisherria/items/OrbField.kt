package com.eternity.fisherria.items

import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils
import com.eternity.fisherria.map.GameMap

class OrbField(private val onBite: (Rarity) -> Unit) {
    private val orbs = mutableListOf<LightOrb>()
    private var hunter: LightOrb? = null
    private var spawnTimer = 0.3f
    private var biteTimer = MathUtils.random(MIN_BITE_DELAY, MAX_BITE_DELAY)

    fun update(delta: Float, map: GameMap, bobberX: Float, bobberY: Float, biteActive: Boolean) {
        // декоративные кружки
        spawnTimer -= delta
        if (spawnTimer <= 0f && orbs.size < MAX_ORBS) {
            spawnTimer = MathUtils.random(0.4f, 1.2f)
            spawnDecoy(map, bobberX, bobberY)
        }

        // определяем редкость добычи и запускаем кружок
        if (hunter == null && !biteActive) {
            biteTimer -= delta
            if (biteTimer <= 0f) {
                hunter = spawnHunter(map, bobberX, bobberY, Rarity.roll())
            }
        }

        orbs.forEach { it.update(delta, map, bobberX, bobberY) }

        hunter?.let {
            if (it.arrived) {
                hunter = null
                biteTimer = MathUtils.random(MIN_BITE_DELAY, MAX_BITE_DELAY)
                onBite(it.rarity)
            }
        }
        orbs.removeAll { it.isFinished }
    }

    private fun spawnDecoy(map: GameMap, bx: Float, by: Float) {
        val x = bx + MathUtils.random(-SPAWN_RADIUS, SPAWN_RADIUS)
        val surface = map.getLiquidLevelAt(x) ?: return
        val y = surface - MathUtils.random(0.6f, 3f)
        if (!map.isLiquidAt(x, y)) return
        orbs += LightOrb(x, y, Rarity.roll(), MathUtils.random(0.15f, 0.3f), 0.5f, MathUtils.random(3f, 6f))
    }

    private fun spawnHunter(map: GameMap, bx: Float, by: Float, rarity: Rarity): LightOrb {
        var x = bx
        var y = by - 0.5f // запасной вариант: прямо под поплавком
        for (attempt in 0 until 10) {
            val cx = bx + (if (MathUtils.randomBoolean()) 1f else -1f) * MathUtils.random(2f, 7f)
            val surface = map.getLiquidLevelAt(cx) ?: continue
            val cy = surface - MathUtils.random(0.6f, 3f)
            if (map.isLiquidAt(cx, cy)) { x = cx; y = cy; break }
        }
        return LightOrb(x, y, rarity, 0.4f, 1f, Float.MAX_VALUE, hunting = true)
            .also { orbs += it }
    }

    fun draw(batch: SpriteBatch) {
        val src = batch.blendSrcFunc
        val dst = batch.blendDstFunc
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE) // аддитивно: «светятся»
        orbs.forEach { it.draw(batch) }
        batch.setBlendFunction(src, dst)
        batch.setColor(1f, 1f, 1f, 1f)
    }

    companion object {
        private const val MAX_ORBS = 8
        private const val SPAWN_RADIUS = 8f
        private const val MIN_BITE_DELAY = 3f
        private const val MAX_BITE_DELAY = 8f
    }
}
