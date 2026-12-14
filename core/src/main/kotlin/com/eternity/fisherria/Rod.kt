package com.eternity.fisherria

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils

abstract class Rod: Item() {
    abstract val addMastery: Float
    abstract val bobberTexturePath: String

    var activeBobber: Bobber? = null
        private set

    override fun use(context: ItemUseContext) {
        val current = activeBobber

        if (current != null) {
            if (current.isFlying) return

            // вытаскиваем во время клёва
            if (current.isInWater && current.hasActiveBite) {
                val result = resolveCatch(context.map, current.getX(), current.getY())

                when (result) {
                    is FishingResult.CaughtItem -> {
                        context.player.inventory.addItem(result.item)
                        // TODO: опыт, сообщение, звук
                    }
                    is FishingResult.CaughtEnemy -> {
                        // создаём сущность чуть выше поплавка
                        context.spawnEnemy(result.enemy)
                    }
                    null -> { /* ничего не поймали */ }
                }
            }

            current.dispose()
            activeBobber = null
            return
        }

        val player = context.player
        activeBobber = Bobber(
            texturePath = bobberTexturePath,
            startX = player.getX() + player.width / 2f,
            startY = player.getY() + player.height * 0.7f,
            targetX = context.targetX,
            targetY = context.targetY
        )
    }

    private fun resolveCatch(map: GameMap, x: Float, y: Float): FishingResult? {
        val behavior = map.getBehaviorAt(x, y)

        val candidates = mutableListOf<Pair<FishingResult, Float>>()

        for (id in behavior.getFishableItems()) {
            val item = ItemFactory.create(id)
            if (item.catchChance > 0f) {
                val resultItem = ItemFactory.create(id).also { it.setCount(1) }
                candidates += FishingResult.CaughtItem(resultItem) to item.catchChance
            }
        }

        // сущности
        for (id in behavior.getFishableEnemies()) {
            val temp = EnemyFactory.create(id, 0f, 0f)
            if (temp.catchChance > 0f) {
                val enemy = EnemyFactory.create(id, x, y + 0.6f)
                candidates += FishingResult.CaughtEnemy(enemy) to temp.catchChance
            }
        }

        if (candidates.isEmpty()) return null

        val totalWeight = candidates.sumOf { it.second.toDouble() }.toFloat()
        var roll = MathUtils.random() * totalWeight

        for ((result, weight) in candidates) {
            roll -= weight
            if (roll <= 0f) return result
        }

        return candidates.last().first
    }

    fun updateBobber(delta: Float, map: GameMap) {
        activeBobber?.update(delta, map)
    }

    fun drawBobber(batch: SpriteBatch) {
        activeBobber?.draw(batch)
    }

    fun clearBobber() {
        activeBobber?.dispose()
        activeBobber = null
    }

    override fun dispose() {
        clearBobber()
    }
}
