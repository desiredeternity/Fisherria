package com.eternity.fisherria.items.rods

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.MathUtils
import com.eternity.fisherria.physicsObjects.entities.enemies.EnemyFactory
import com.eternity.fisherria.map.GameMap
import com.eternity.fisherria.items.Item
import com.eternity.fisherria.items.ItemFactory
import com.eternity.fisherria.items.ItemUseContext
import com.eternity.fisherria.items.Rarity
import com.eternity.fisherria.physicsObjects.Bobber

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
                val result = resolveCatch(context.map, current.getX(), current.getY(), current.biteRarity)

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

    private fun resolveCatch(map: GameMap, x: Float, y: Float, orbRarity: Rarity?): FishingResult? {
        val behavior = map.getBehaviorAt(x, y)
        val candidates = mutableListOf<Candidate>()

        for (id in behavior.getFishableItems()) {
            val item = ItemFactory.create(id)
            if (item.catchChance > 0f) candidates += Candidate(id, false, item.catchChance, item.rarity)
        }
        for (id in behavior.getFishableEnemies()) {
            val temp = EnemyFactory.create(id, 0f, 0f)
            if (temp.catchChance > 0f) candidates += Candidate(id, true, temp.catchChance, temp.rarity)
            temp.dispose() // временный враг нужен только для чтения параметров
        }
        if (candidates.isEmpty()) return null

        // с шансом RARITY_MATCH_CHANCE выбираем среди предметов редкости кружка, иначе среди всех
        val pool = orbRarity
            ?.takeIf { MathUtils.randomBoolean(RARITY_MATCH_CHANCE) }
            ?.let { r -> candidates.filter { it.rarity == r } }
            ?.takeIf { it.isNotEmpty() }
            ?: candidates

        val picked = pickWeighted(pool)
        return if (picked.isEnemy) {
            FishingResult.CaughtEnemy(EnemyFactory.create(picked.id, x, y + 0.6f))
        } else {
            FishingResult.CaughtItem(ItemFactory.create(picked.id).also { it.setCount(1) })
        }
    }

    private fun pickWeighted(list: List<Candidate>): Candidate {
        var roll = MathUtils.random() * list.sumOf { it.weight.toDouble() }.toFloat()
        for (c in list) {
            roll -= c.weight
            if (roll <= 0f) return c
        }
        return list.last()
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

    private companion object {
        const val RARITY_MATCH_CHANCE = 0.65f
    }

    private class Candidate(val id: Int, val isEnemy: Boolean, val weight: Float, val rarity: Rarity)
}
