package com.eternity.fisherria.items.fish

import com.eternity.fisherria.items.Item
import com.eternity.fisherria.items.ItemUseContext
import com.eternity.fisherria.items.Rarity

class PrismiteFish: Item() {
    override val id = 13
    override val name = "Призмит"
    override val description = "Светится"
    override val iconPath = "Prismite.png"
    override val rarity = Rarity.HOLY
    override val catchChance = 1f
    override val maxStack = 20
    override val sellPrice = 8
    override val gainedExp = 5f

    override fun use(context: ItemUseContext) {

    }
}
