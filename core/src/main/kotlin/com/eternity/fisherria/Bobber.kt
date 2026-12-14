package com.eternity.fisherria

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils
import kotlin.math.sqrt

class Bobber(
    override val texturePath: String,
    startX: Float,
    startY: Float,
    targetX: Float,
    targetY: Float
): PhysicsObject() {
    override val width = 0.5f * 16/30
    override val height = 0.5f * 1
    override val gravity = -30f

    private var state = State.FLYING
    private var velocityX = 0f

    // Клёв
    private var timeToNextBiteCheck = 1f
    private var biteTimeLeft = 0f
    private var visualOffsetX = 0f
    private var visualOffsetY = 0f

    val isFlying: Boolean get() = state == State.FLYING
    val isInWater: Boolean get() = state == State.IN_WATER
    val isLanded: Boolean get() = state == State.LANDED
    val hasActiveBite: Boolean get() = biteTimeLeft > 0f

    init {
        initSprite(startX, startY)

        val dx = targetX - startX
        val dy = targetY - startY
        val distance = sqrt(dx * dx + dy * dy).coerceAtLeast(0.1f)

        val speed = (8f + distance * 0.9f).coerceIn(8f, 22f)

        velocityX = dx / distance * speed
        verticalSpeed = (dy / distance * speed * 0.6f + 7f).coerceAtLeast(6f)
    }

    override fun update(delta: Float, map: GameMap) {
        when (state) {
            State.FLYING -> updateFlying(delta, map)
            State.IN_WATER -> {
                super.update(delta, map)
                updateBite(delta)
            }
            State.LANDED -> {}
        }
    }

    private fun updateFlying(delta: Float, map: GameMap) {
        setX(getX() + velocityX * delta)

        verticalSpeed += gravity * delta
        setY(getY() + verticalSpeed * delta)

        val centerX = getX() + width / 2f
        val centerY = getY() + height / 2f

        // попали в воду
        if (map.isLiquidAt(centerX, centerY)) {
            state = State.IN_WATER
            verticalSpeed *= 0.35f
            velocityX *= 0.15f
            timeToNextBiteCheck = 1f
            return
        }

        // ударились о землю
        if (collidesAt(getX(), getY(), map)) {
            state = State.LANDED
            verticalSpeed = 0f
            velocityX = 0f
            return
        }

        if (getY() < -5f) {
            state = State.LANDED
        }
    }

    private fun updateBite(delta: Float) {
        if (hasActiveBite) {
            biteTimeLeft -= delta

            if (biteTimeLeft <= 0f) {
                biteTimeLeft = 0f
                visualOffsetX = 0f
                visualOffsetY = 0f
            } else {
                // подёргивание
                visualOffsetX += MathUtils.random(-5f, 5f) * delta
                visualOffsetY += MathUtils.random(-5f, 4f) * delta

                // cила возврата к центру (чем больше коэффициент, тем быстрее возвращается)
                val returnForce = 8f
                visualOffsetX -= visualOffsetX * returnForce * delta
                visualOffsetY -= visualOffsetY * returnForce * delta

                // ограничение максимальной амплитуды
                visualOffsetX = visualOffsetX.coerceIn(-3f, 3f)
                visualOffsetY = visualOffsetY.coerceIn(-3f, 2f)
            }
            return
        }

        // проверяем шанс на новый клёв
        timeToNextBiteCheck -= delta
        if (timeToNextBiteCheck <= 0f) {
            timeToNextBiteCheck = 1f
            if (MathUtils.randomBoolean(0.3f)) { // 10%
                startBite()
            }
        }
    }

    private fun startBite() {
        biteTimeLeft = 3f
        // можно добавить звук / частицы позже
    }

    override fun draw(batch: SpriteBatch) {
        val oldX = sprite.x
        val oldY = sprite.y
        sprite.setPosition(oldX + visualOffsetX, oldY + visualOffsetY)
        sprite.draw(batch)
        sprite.setPosition(oldX, oldY)
    }

    private enum class State {
        FLYING,
        IN_WATER,
        LANDED
    }
}
