package com.eternity.fisherria.items.fish

import com.eternity.fisherria.items.Item
import com.eternity.fisherria.items.ItemUseContext
import com.eternity.fisherria.items.Rarity

class Shoe: Item() {
    override val id = 12
    override val name = "Ботинок"
    override val description = "Старый ненужный башмак"
    override val iconPath = "shoe.png"
    override val rarity = Rarity.COMMON
    override val catchChance = 1f
    override val maxStack = 20
    override val sellPrice = 1
    override val gainedExp = 5f

    override fun use(context: ItemUseContext) {

    }
}
