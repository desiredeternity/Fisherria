package com.eternity.fisherria.items.weapons

class Sword: Weapon() {
    override val id = 3
    override val name = "Меч"
    override val iconPath = "sword.png"
    override val damage = 50f
    override val range = 2f
    override val knockback = 15f
}
