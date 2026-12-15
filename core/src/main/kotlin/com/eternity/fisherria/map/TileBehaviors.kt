package com.eternity.fisherria.map

import com.eternity.fisherria.physicsObjects.PhysicsObject.Companion.WATER_BUOYANCY_COEFFICIENT
import com.eternity.fisherria.physicsObjects.PhysicsObject.Companion.WATER_DRAG_COEFFICIENT
import com.eternity.fisherria.physicsObjects.PhysicsObject.Companion.WATER_GRAVITY_MULTIPLIER
import com.eternity.fisherria.physicsObjects.PhysicsObject.Companion.WATER_MAX_VERTICAL_SPEED
import com.eternity.fisherria.physicsObjects.entities.Entity
import com.eternity.fisherria.physicsObjects.PhysicsObject

object EmptyBehavior: TileBehavior {
    override val solid = false
    override val liquid = false

    override fun getJumpForce(obj: PhysicsObject): Float? = null
}

object GrassBehavior: TileBehavior {
    override val solid = true
    override val liquid = false
}

object GroundBehavior: TileBehavior {
    override val solid = true
    override val liquid = false
}

object WaterBehavior: TileBehavior {
    override val solid = false
    override val liquid = true

    override fun getHorizontalSpeedMultiplier(obj: PhysicsObject) = 0.5f
    override fun getGravityMultiplier(obj: PhysicsObject) = WATER_GRAVITY_MULTIPLIER
    override fun getMaxVerticalSpeed(obj: PhysicsObject) = WATER_MAX_VERTICAL_SPEED

    override fun getJumpForce(obj: PhysicsObject): Float? {
        return if (obj is Entity) obj.jumpPower * 0.8f else null
    }

    override fun canBeOnGround(obj: PhysicsObject) = false

    override fun onEntityStay(obj: PhysicsObject, delta: Float, map: GameMap, gravity: Float) {
        val waterGravity = gravity * WATER_GRAVITY_MULTIPLIER
        val surfaceY = map.getLiquidLevelAt(obj.getX() + obj.width / 2f) ?: return

        val submergedDepth = surfaceY - obj.getY()
        if (submergedDepth > 0f) {
            // постоянное выталкивание
            obj.addVerticalForce(-waterGravity * WATER_BUOYANCY_COEFFICIENT * delta)

            // сопротивление воды
            val drag = 1f - WATER_DRAG_COEFFICIENT * delta
            obj.multiplyVerticalSpeed(drag.coerceAtLeast(0f))
        }
    }

    override fun getFishableItems(): List<Int> = listOf(
        10, // CommonFish
        11, // FlounderFish
        12, // Shoe
    )

    override fun getFishableEnemies(): List<Int> = listOf(
        1
    )
}

object IceBehavior: TileBehavior {
    override val solid = true
    override val liquid = false

    override fun getHorizontalSpeedMultiplier(obj: PhysicsObject) = 2.5f
}

object SandBehavior: TileBehavior {
    override val solid = true
    override val liquid = false
}

object WaterDesertBehavior: TileBehavior {
    override val solid = false
    override val liquid = true

    override fun getHorizontalSpeedMultiplier(obj: PhysicsObject) = 0.5f
    override fun getGravityMultiplier(obj: PhysicsObject) = WATER_GRAVITY_MULTIPLIER
    override fun getMaxVerticalSpeed(obj: PhysicsObject) = WATER_MAX_VERTICAL_SPEED

    override fun getJumpForce(obj: PhysicsObject): Float? {
        return if (obj is Entity) obj.jumpPower * 0.8f else null
    }

    override fun canBeOnGround(obj: PhysicsObject) = false

    override fun onEntityStay(obj: PhysicsObject, delta: Float, map: GameMap, gravity: Float) {
        val waterGravity = gravity * WATER_GRAVITY_MULTIPLIER
        val surfaceY = map.getLiquidLevelAt(obj.getX() + obj.width / 2f) ?: return

        val submergedDepth = surfaceY - obj.getY()
        if (submergedDepth > 0f) {
            // постоянное выталкивание
            obj.addVerticalForce(-waterGravity * WATER_BUOYANCY_COEFFICIENT * delta)

            // сопротивление воды
            val drag = 1f - WATER_DRAG_COEFFICIENT * delta
            obj.multiplyVerticalSpeed(drag.coerceAtLeast(0f))
        }
    }

    override fun getFishableItems(): List<Int> = listOf(
        13 // PrismiteFish
    )

    override fun getFishableEnemies(): List<Int> = listOf(

    )
}

object TileBehaviors {
    fun of(type: TileType): TileBehavior {
        return when (type) {
            TileType.EMPTY -> EmptyBehavior
            TileType.GRASS -> GrassBehavior
            TileType.GROUND -> GroundBehavior
            TileType.WATER -> WaterBehavior
            TileType.ICE -> IceBehavior
            TileType.SAND -> SandBehavior
            TileType.WATER_DESERT -> WaterDesertBehavior
        }
    }
}
