package com.eternity.fisherria.map

interface TileCatch {
    // список id вещей, которые можно выловить в этой жидкости. вес дропа берётся из Item.catchChance
    fun getFishableItems(): List<Int> = emptyList()
    fun getFishableEnemies(): List<Int> = emptyList()
}
