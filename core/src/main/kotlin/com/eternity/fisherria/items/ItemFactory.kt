package com.eternity.fisherria.items

import com.eternity.fisherria.items.fish.CommonFish
import com.eternity.fisherria.items.fish.FlounderFish
import com.eternity.fisherria.items.fish.PrismiteFish
import com.eternity.fisherria.items.fish.Shoe
import com.eternity.fisherria.items.rods.AmateurRod
import com.eternity.fisherria.items.rods.StartRod
import com.eternity.fisherria.items.weapons.Sword

object ItemFactory {
    fun create(id: Int): Item {
        return when (id) {
            1 -> StartRod()
            2 -> AmateurRod()
            3 -> Sword()
            10 -> CommonFish()
            11 -> FlounderFish()
            12 -> Shoe()
            13 -> PrismiteFish()
            else -> StartRod()
        }
    }
}
