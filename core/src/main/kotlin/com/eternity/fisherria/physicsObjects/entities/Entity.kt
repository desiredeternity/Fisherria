package com.eternity.fisherria.physicsObjects.entities

import com.badlogic.gdx.math.MathUtils
import com.eternity.fisherria.Direction
import com.eternity.fisherria.map.GameMap
import com.eternity.fisherria.physicsObjects.PhysicsObject

abstract class Entity: PhysicsObject() {
    abstract var name: String
        protected set

    protected open val horizontalSpeed: Float = 8f
    open val jumpPower: Float = 12f

    var isOnGround: Boolean = true
        private set

    var facingRight: Boolean = false
        private set

    fun move(direction: Direction, delta: Float, worldWidth: Float, map: GameMap) {
        val behavior = map.getBehaviorAt(sprite.x + width / 2f, sprite.y + height / 2f)
        val speedMultiplier = behavior.getHorizontalSpeedMultiplier(this)

        val newX = when (direction) {
            Direction.LEFT -> {
                if (facingRight) {
                    sprite.flip(true, false)
                    facingRight = false
                }
                sprite.x - horizontalSpeed * speedMultiplier * delta
            }
            Direction.RIGHT -> {
                if (!facingRight) {
                    sprite.flip(true, false)
                    facingRight = true
                }
                sprite.x + horizontalSpeed * speedMultiplier * delta
            }
        }

        if (!collidesAt(newX, sprite.y, map)) {
            sprite.x = newX
        }

        sprite.x = MathUtils.clamp(sprite.x, 0f, worldWidth - width)
    }

    fun jump(map: GameMap) {
        // Смотрим тайл прямо под ногами
        val feetBehavior = map.getBehaviorAt(
            sprite.x + width / 2f,
            sprite.y - 0.05f
        )

        val force = feetBehavior.getJumpForce(this) ?: return

        verticalSpeed = force
        setJustJumped(feetBehavior.liquid)
        isOnGround = false
    }

    override fun onAfterVerticalMove(map: GameMap) {
        val feetY = sprite.y - 0.1f
        val onSolid = collidesAt(sprite.x, feetY, map)
        isOnGround = onSolid && currentBehavior.canBeOnGround(this)
    }

    companion object {
        protected const val MAX_NAME_LENGTH = 20
    }
}
