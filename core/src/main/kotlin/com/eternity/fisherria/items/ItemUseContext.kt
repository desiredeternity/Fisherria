package com.eternity.fisherria.items

import com.eternity.fisherria.physicsObjects.entities.enemies.Enemy
import com.eternity.fisherria.map.GameMap
import com.eternity.fisherria.physicsObjects.entities.humans.Player

data class ItemUseContext(
    val player: Player,
    val targetX: Float,
    val targetY: Float,
    val map: GameMap,
    val enemies: List<Enemy>,
    val spawnEnemy: (Enemy) -> Unit = {}
)
