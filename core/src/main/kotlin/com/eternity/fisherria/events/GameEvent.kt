package com.eternity.fisherria.events

import com.eternity.fisherria.items.weapons.Weapon
import com.eternity.fisherria.physicsObjects.entities.enemies.Enemy
import com.eternity.fisherria.physicsObjects.entities.humans.Player

sealed class GameEvent {
    data class PlayerHitByEnemy(val enemy: Enemy) : GameEvent()
    data class EnemyHitByWeapon(val enemy: Enemy, val weapon: Weapon, val attacker: Player) : GameEvent()
}
