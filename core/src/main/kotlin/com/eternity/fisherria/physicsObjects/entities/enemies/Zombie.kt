package com.eternity.fisherria.physicsObjects.entities.enemies

import com.eternity.fisherria.items.Rarity

class Zombie(x: Float, y: Float): Enemy() {
    override var name = "Зомби"
    override val texturePath = "zombie.png"
    override val width = 1f * 3/4
    override val height = 1f
    override val catchChance = 1f
    override val rarity = Rarity.RARE
    override val horizontalSpeed = 3.5f
    override val maxHealth = 100f

    init {
        initSprite(x, y)
    }
}
