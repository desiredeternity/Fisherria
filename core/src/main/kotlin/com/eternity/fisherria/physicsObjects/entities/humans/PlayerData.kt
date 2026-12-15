package com.eternity.fisherria.physicsObjects.entities.humans

import com.eternity.fisherria.items.ItemData

data class PlayerData (
    var name: String = "None",
    var x: Float = 0f,
    var y: Float = 0f,
    var exp: Int = 0,
    var items: MutableList<ItemData> = mutableListOf(),
    var coins: Int = 0
)
