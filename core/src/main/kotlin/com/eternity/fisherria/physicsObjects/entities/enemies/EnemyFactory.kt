package com.eternity.fisherria.physicsObjects.entities.enemies

object EnemyFactory {
    fun create(id: Int, x: Float, y: Float): Enemy {
        return when (id) {
            1 -> Zombie(x, y)
            else -> Zombie(x, y)
        }
    }
}
