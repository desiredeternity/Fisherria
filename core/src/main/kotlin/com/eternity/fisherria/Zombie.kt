package com.eternity.fisherria

class Zombie(x: Float, y: Float): Enemy() {
    override var name = "Зомби"
    override val texturePath = "zombie.png"
    override val width = 1f * 3/4
    override val height = 1f
    override val catchChance = 1f
    override val horizontalSpeed = 3.5f

    init {
        initSprite(x, y)
    }
}
