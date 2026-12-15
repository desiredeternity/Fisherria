package com.eternity.fisherria.items

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils
import com.eternity.fisherria.map.GameMap
import kotlin.math.sqrt

class LightOrb(
    private var x: Float,
    private var y: Float,
    val rarity: Rarity,
    private val radius: Float,
    private val maxAlpha: Float,
    private var lifeLeft: Float,
    private val hunting: Boolean = false   // true: кружок добычи, плывёт к поплавку
) {
    private var age = 0f
    private var alpha = 0f
    private var fadingOut = false
    private var angle = MathUtils.random(MathUtils.PI2)
    private val speed = MathUtils.random(0.4f, 1f)
    private var turnTimer = 0f

    var arrived = false
        private set
    var isFinished = false
        private set

    fun update(delta: Float, map: GameMap, targetX: Float, targetY: Float) {
        age += delta
        if (hunting) {
            if (!arrived) {
                val dx = targetX - x
                val dy = targetY - y
                val dist = sqrt(dx * dx + dy * dy)
                if (dist < ARRIVE_DISTANCE) {
                    arrived = true
                    fadingOut = true
                } else {
                    x += dx / dist * HUNT_SPEED * delta
                    y += dy / dist * HUNT_SPEED * delta
                }
            }
        } else {
            wander(delta, map)
            lifeLeft -= delta
            if (lifeLeft <= 0f) fadingOut = true
        }

        alpha = if (fadingOut) alpha - delta * 2f else minOf(alpha + delta * 2f, 1f)
        if (fadingOut && alpha <= 0f) isFinished = true
    }

    private fun wander(delta: Float, map: GameMap) {
        turnTimer -= delta
        if (turnTimer <= 0f) {
            angle += MathUtils.random(-1f, 1f)
            turnTimer = MathUtils.random(0.5f, 1.5f)
        }
        val nx = x + MathUtils.cos(angle) * speed * delta
        val ny = y + MathUtils.sin(angle) * speed * delta
        if (map.isLiquidAt(nx, ny)) {
            x = nx; y = ny
        } else {
            angle += MathUtils.PI + MathUtils.random(-0.5f, 0.5f) // развернулись от берега
        }
    }

    fun draw(batch: SpriteBatch) {
        val c = rarity.color
        val r = radius * (1f + 0.1f * MathUtils.sin(age * 4f)) // лёгкая пульсация
        batch.setColor(c.r, c.g, c.b, alpha.coerceIn(0f, 1f) * maxAlpha)
        batch.draw(GlowTexture.instance, x - r, y - r, r * 2f, r * 2f)
    }

    companion object {
        private const val HUNT_SPEED = 3.5f
        private const val ARRIVE_DISTANCE = 0.25f
    }
}
