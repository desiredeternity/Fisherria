package com.eternity.fisherria.items.weapons

import com.badlogic.gdx.utils.TimeUtils
import com.eternity.fisherria.events.EventBus
import com.eternity.fisherria.events.GameEvent
import com.eternity.fisherria.items.Item
import com.eternity.fisherria.items.ItemUseContext

abstract class Weapon: Item() {
    abstract val damage: Float
    abstract val range: Float                    // длина зоны удара перед игроком
    open val knockback: Float = 10f
    open val attackCooldown: Float = 0.4f        // секунды

    private var lastAttackTime = 0L

    override fun use(context: ItemUseContext) {
        val now = TimeUtils.millis()
        if (now - lastAttackTime < attackCooldown * 1000f) return
        lastAttackTime = now

        val player = context.player
        val centerX = player.getX() + player.width / 2f
        val attackRight = context.targetX >= centerX // бьём в сторону курсора

        val left = if (attackRight) centerX else centerX - range
        val right = left + range
        val bottom = player.getY()
        val top = bottom + player.height

        for (enemy in context.enemies.toList()) {
            if (enemy.isDead) continue
            val hit = enemy.getX() < right && enemy.getX() + enemy.width > left &&
                enemy.getY() < top && enemy.getY() + enemy.height > bottom
            if (hit) EventBus.emit(GameEvent.EnemyHitByWeapon(enemy, this, player))
        }
    }
}
