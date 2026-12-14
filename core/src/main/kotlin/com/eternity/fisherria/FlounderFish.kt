package com.eternity.fisherria

class FlounderFish: Item() {
    override val id = 11
    override val name = "Камбала"
    override val description = "Довольно плоская"
    override val iconPath = "fish_flounder.png"
    override val rarity = Rarity.COMMON
    override val catchChance = 0f
    override val maxStack = 20
    override val sellPrice = 8
    override val gainedExp = 5f

    override fun use(context: ItemUseContext) {

    }
}
