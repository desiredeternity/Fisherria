package com.eternity.fisherria

sealed class FishingResult {
    data class CaughtItem(val item: Item): FishingResult()
    data class CaughtEnemy(val enemy: Enemy): FishingResult()
}
