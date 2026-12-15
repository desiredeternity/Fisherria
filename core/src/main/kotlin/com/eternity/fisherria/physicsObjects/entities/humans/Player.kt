package com.eternity.fisherria.physicsObjects.entities.humans

import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.eternity.fisherria.events.EventBus
import com.eternity.fisherria.events.GameEvent
import com.eternity.fisherria.items.rods.Rod
import com.eternity.fisherria.physicsObjects.entities.enemies.Enemy

class Player(x: Float, y: Float): Human() {
    override var name = "Игрок"
    override val texturePath = "player.png"
    override val height = 1f * 16/9
    override val width = 1f
    private var exp: Int = 0
    val inventory = Inventory(INVENTORY_CAPACITY)
    var coins: Int = 0
        private set

    private val hitListener: (GameEvent) -> Unit = { event ->
        if (event is GameEvent.PlayerHitByEnemy) onHit(event.enemy)
    }

    init {
        initSprite(x, y)
        EventBus.subscribe(hitListener)
    }

    private fun onHit(enemy: Enemy) {
        clearActiveRods()
        val dir = if (getX() + width / 2f > enemy.getX() + enemy.width / 2f) 1f else -1f
        addHorizontalForce(dir * enemy.knockback)
    }

    fun trySetName(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_NAME_LENGTH) return false
        this.name = trimmed
        return true
    }

    fun addCoins(amount: Int) {
        if (amount > 0) coins += amount
    }

    fun sellFromSlot(slot: Int, wholeStack: Boolean): Boolean {
        val item = inventory.getItem(slot) ?: return false
        if (item.sellPrice <= 0) return false
        val amount = if (wholeStack) item.count else 1
        val earned = item.sellPrice * amount
        if (!inventory.removeFromSlot(slot, amount)) return false
        coins += earned
        return true
    }

    fun toData(): PlayerData {
        return PlayerData(
            name = name,
            x = getX(),
            y = getY(),
            exp = exp,
            items = inventory.toData(),
            coins = coins
        )
    }

    fun applyData(data: PlayerData) {
        trySetName(data.name)
        setX(data.x)
        setY(data.y)
        exp = data.exp
        inventory.applyData(data.items)
        coins = data.coins
    }

    // сбрасывает поплавок на всех удочках в инвентаре
    fun clearActiveRods() {
        inventory.getAllItems()
            .filterIsInstance<Rod>()
            .forEach { it.clearBobber() }
    }

    fun drawHeldItem(batch: SpriteBatch) {
        val item = inventory.getCurrentItem() ?: return
        val handX = if (facingRight) getX() + width * 0.7f
        else getX() + width * 0.3f - HELD_ITEM_SIZE
        val handY = getY() + height * 0.25f
        inventory.drawItemIcon(batch, item, handX, handY, HELD_ITEM_SIZE, flipX = !facingRight)
    }

    override fun dispose() {
        EventBus.unsubscribe(hitListener)
        super.dispose()
    }

    companion object {
        private const val INVENTORY_CAPACITY = 20
        private const val HELD_ITEM_SIZE = 0.9f
    }
}
