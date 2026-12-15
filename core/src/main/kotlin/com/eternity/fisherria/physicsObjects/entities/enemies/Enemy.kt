package com.eternity.fisherria.physicsObjects.entities.enemies

import com.eternity.fisherria.Direction
import com.eternity.fisherria.events.EventBus
import com.eternity.fisherria.events.GameEvent
import com.eternity.fisherria.items.Rarity
import com.eternity.fisherria.items.weapons.Weapon
import com.eternity.fisherria.map.GameMap
import com.eternity.fisherria.physicsObjects.PhysicsObject
import com.eternity.fisherria.physicsObjects.entities.Entity
import com.eternity.fisherria.physicsObjects.entities.humans.Player
import kotlin.math.abs

abstract class Enemy: Entity() {
    abstract val catchChance: Float
    open val rarity: Rarity = Rarity.COMMON
    abstract val maxHealth: Float
    open val knockback = 12f

    private var damageTaken = 0f
    val health: Float get() = maxHealth - damageTaken
    val isDead: Boolean get() = health <= 0f

    private val hitListener: (GameEvent) -> Unit = { event ->
        if (event is GameEvent.EnemyHitByWeapon && event.enemy === this) {
            onHitByWeapon(event.weapon, event.attacker)
        }
    }

    init {
        EventBus.subscribe(hitListener)
    }

    private fun onHitByWeapon(weapon: Weapon, attacker: Player) {
        if (isDead) return
        damageTaken += weapon.damage
        val dir = if (getX() + width / 2f >= attacker.getX() + attacker.width / 2f) 1f else -1f
        addHorizontalForce(dir * weapon.knockback)
    }

    private var hitCooldown = 0f
    private var jumpCooldown = 0f

    private var stuckTimer = 0f

    open fun update(delta: Float, map: GameMap, player: Player) {
        hitCooldown = (hitCooldown - delta).coerceAtLeast(0f)
        jumpCooldown = (jumpCooldown - delta).coerceAtLeast(0f)

        val myCenterX = getX() + width / 2f
        val playerCenterX = player.getX() + player.width / 2f
        val dx = playerCenterX - myCenterX

        val dir = if (dx > 0f) Direction.RIGHT else Direction.LEFT

        // запоминаем X до движения, чтобы потом понять, сдвинулись ли
        val xBefore = getX()

        if (abs(dx) > 0.7f) {
            move(dir, delta, map.width, map)
        }

        // определяем, упёрся ли враг в препятствие
        val moved = abs(getX() - xBefore)
        if (moved < 0.01f && abs(dx) > 0.7f) {
            stuckTimer += delta
        } else {
            stuckTimer = 0f
        }

        // прыжок: кулдаун прошёл, и либо застрял, либо перед ним препятствие
        if (jumpCooldown <= 0f) {
            val shouldJump = stuckTimer > 0.15f || obstacleAhead(dir, map)
            if (shouldJump) {
                jump(map)
                if (!isOnGround) {
                    jumpCooldown = 0.6f
                    stuckTimer = 0f
                }
            }
        }

        super.update(delta, map)

        // атака-толчок
        if (hitCooldown <= 0f && overlaps(player)) {
            EventBus.emit(GameEvent.PlayerHitByEnemy(this))
            hitCooldown = 0.8f
        }
    }

    private fun obstacleAhead(dir: Direction, map: GameMap): Boolean {
        val probeX = when (dir) {
            Direction.RIGHT -> getX() + width + 0.1f
            Direction.LEFT  -> getX() - 0.1f
        }
        val feetY = getY() + 0.1f
        val headY = getY() + height * 0.6f

        // проверяем несколько точек по высоте: если хоть одна твёрдая — препятствие
        var y = feetY
        while (y <= headY) {
            if (map.isSolidAt(probeX, y)) return true
            y += 0.25f
        }
        return false
    }

    private fun overlaps(other: PhysicsObject): Boolean {
        return getX() < other.getX() + other.width &&
            getX() + width > other.getX() &&
            getY() < other.getY() + other.height &&
            getY() + height > other.getY()
    }

    override fun dispose() {
        EventBus.unsubscribe(hitListener)
        super.dispose()
    }
}
