package com.eternity.fisherria.items.fish

import com.eternity.fisherria.items.Rarity
import com.eternity.fisherria.items.Item
import com.eternity.fisherria.items.ItemUseContext

class FlounderFish: Item() {
    override val id = 11
    override val name = "Камбала"
    override val description = "Довольно плоская"
    override val iconPath = "fish_flounder.png"
    override val rarity = Rarity.UNCOMMON
    override val catchChance = 1f
    override val maxStack = 20
    override val sellPrice = 8
    override val gainedExp = 5f

    override fun use(context: ItemUseContext) {

    }
}
