package com.eternity.fisherria.items.fish

import com.eternity.fisherria.items.Rarity
import com.eternity.fisherria.items.Item
import com.eternity.fisherria.items.ItemUseContext

class CommonFish: Item() {
    override val id = 10
    override val name = "Обычная рыба"
    override val description = "Самая обычная рыба"
    override val iconPath = "fish_common.png"
    override val rarity = Rarity.COMMON
    override val catchChance = 1f
    override val maxStack = 20
    override val sellPrice = 8
    override val gainedExp = 5f

    override fun use(context: ItemUseContext) {

    }
}
