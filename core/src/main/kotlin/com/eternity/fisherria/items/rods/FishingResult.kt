package com.eternity.fisherria.items.rods

import com.eternity.fisherria.physicsObjects.entities.enemies.Enemy
import com.eternity.fisherria.items.Item

sealed class FishingResult {
    data class CaughtItem(val item: Item): FishingResult()
    data class CaughtEnemy(val enemy: Enemy): FishingResult()
}
