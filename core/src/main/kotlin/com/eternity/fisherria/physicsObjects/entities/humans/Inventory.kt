package com.eternity.fisherria.physicsObjects.entities.humans

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.eternity.fisherria.items.Item
import com.eternity.fisherria.items.ItemData
import com.eternity.fisherria.items.ItemFactory

class Inventory(capacity: Int) {
    private val slots: Array<Item?> = arrayOfNulls(capacity)
    private val iconCache = mutableMapOf<Int, Texture>() // кэширование через хэш-таблицу
    private val slotSize: Float = 1f
    private val slotPadding: Float = 0.1f
    private val slotTexture: Texture = Texture("slot.png")
    private val currentSlotTexture: Texture = Texture("slot_selected.png")

    var isOpen: Boolean = false
        private set

    fun toggle() { isOpen = !isOpen }
    fun close() { isOpen = false }

    private val layout = GlyphLayout()

    private val step: Float get() = slotSize + slotPadding
    private val rows: Int get() = (slots.size + COLUMNS - 1) / COLUMNS

    private fun gridLeft(vw: Float) = (vw - (COLUMNS * step - slotPadding)) / 2f
    private fun gridBottom(vh: Float) = (vh - (rows * step - slotPadding)) / 2f
    private fun slotX(i: Int, vw: Float) = gridLeft(vw) + (i % COLUMNS) * step
    private fun slotY(i: Int, vh: Float) = gridBottom(vh) + (rows - 1 - i / COLUMNS) * step

    // индекс слота под точкой в координатах UI или -1
    fun slotAt(uiX: Float, uiY: Float, vw: Float, vh: Float): Int {
        for (i in slots.indices) {
            val sx = slotX(i, vw)
            val sy = slotY(i, vh)
            if (uiX in sx..(sx + slotSize) && uiY in sy..(sy + slotSize)) return i
        }
        return -1
    }

    // белый пиксель для затемнения и подложки (цвет задаётся через batch.setColor)
    private val pixelTexture: Texture = Pixmap(1, 1, Pixmap.Format.RGBA8888).let { pm ->
        pm.setColor(Color.WHITE)
        pm.fill()
        Texture(pm).also { pm.dispose() }
    }

    var currentSlot: Int = 0
        private set

    fun selectNextSlot() {
        currentSlot = (currentSlot + 1) % VISIBLE_SLOTS
    }

    fun selectPreviousSlot() {
        currentSlot = (currentSlot - 1 + VISIBLE_SLOTS) % VISIBLE_SLOTS
    }

    fun selectSlot(index: Int) {
        if (index in 0 until VISIBLE_SLOTS) {
            currentSlot = index
        }
    }

    fun getCurrentItem(): Item? {
        return slots.getOrNull(currentSlot)
    }

    fun addItem(item: Item): Boolean {
        for (slot in slots) { // пытаемся положить в существующий стак
            if (slot != null && slot.canStackWith(item)) {
                val leftover = slot.addCount(item.count)
                if (leftover == 0) return true
                item.setCount(leftover)
            }
        }

        for (i in slots.indices) { // ищем пустой слот
            if (slots[i] == null) {
                slots[i] = item
                return true
            }
        }

        return false // инвентарь полон
    }

    fun removeItem(item: Item, amount: Int = 1): Boolean {
        var remaining = amount
        for (i in slots.indices) {
            val slot = slots[i] ?: continue
            if (slot.id != item.id) continue
            val toRemove = minOf(remaining, slot.count)
            slot.removeCount(toRemove)
            remaining -= toRemove
            if (slot.isEmpty()) slots[i] = null
            if (remaining <= 0) return true
        }
        return false
    }

    fun isFull(): Boolean {
        return slots.none { it == null }
    }

    fun getItem(index: Int): Item? {
        return slots.getOrNull(index)
    }

    fun clear() {
        for (i in slots.indices) {
            slots[i]?.dispose()
            slots[i] = null
        }
    }

    fun getAllItems(): List<Item> {
        return slots.filterNotNull()
    }

    fun getVisibleItems(): List<Item?> {
        return slots.take(VISIBLE_SLOTS).toList()
    }

    fun removeFromSlot(index: Int, amount: Int = 1): Boolean {
        val slot = slots.getOrNull(index) ?: return false
        if (!slot.removeCount(amount)) return false
        if (slot.isEmpty()) {
            slot.dispose() // у удочки сбросит поплавок
            slots[index] = null
        }
        return true
    }

    fun toData(): MutableList<ItemData> {
        return getAllItems().map { ItemData(it.id, it.count) }.toMutableList()
    }

    fun applyData(data: List<ItemData>) {
        clear()

        for (itemData in data) {
            val item = ItemFactory.create(itemData.id)
            item.setCount(itemData.count)
            addItem(item)
        }
    }

    private fun getIcon(item: Item): Texture {
        var texture = iconCache[item.id]
        if (texture == null) {
            texture = Texture(item.iconPath)
            iconCache[item.id] = texture
        }
        return texture
    }

    fun drawFull(batch: SpriteBatch, font: BitmapFont, vw: Float, vh: Float, hoveredSlot: Int) {
        val gridW = COLUMNS * step - slotPadding
        val gridH = rows * step - slotPadding
        val left = gridLeft(vw)
        val bottom = gridBottom(vh)

        batch.setColor(0f, 0f, 0f, 0.45f)
        batch.draw(pixelTexture, 0f, 0f, vw, vh)
        batch.setColor(0.1f, 0.1f, 0.12f, 0.85f)
        batch.draw(
            pixelTexture,
            left - PANEL_PADDING, bottom - PANEL_PADDING,
            gridW + 2 * PANEL_PADDING, gridH + 2 * PANEL_PADDING
        )
        batch.setColor(Color.WHITE)

        for (i in slots.indices) {
            val sx = slotX(i, vw)
            val sy = slotY(i, vh)
            batch.draw(if (i == currentSlot) currentSlotTexture else slotTexture, sx, sy, slotSize, slotSize)

            val item = slots[i] ?: continue
            batch.draw(getIcon(item), sx, sy, slotSize, slotSize)
            if (item.count > 1) font.draw(batch, item.count.toString(), sx + 0.6f, sy + 0.4f)
        }

        // подсветка и подсказка рисуются поверх всех слотов
        if (hoveredSlot in slots.indices) {
            val sx = slotX(hoveredSlot, vw)
            val sy = slotY(hoveredSlot, vh)
            batch.setColor(1f, 1f, 1f, 0.25f)
            batch.draw(pixelTexture, sx, sy, slotSize, slotSize)
            batch.setColor(Color.WHITE)
            slots[hoveredSlot]?.let { drawTooltip(batch, font, it, sx, sy, vw) }
        }
    }

    private fun drawTooltip(batch: SpriteBatch, font: BitmapFont, item: Item, slotX: Float, slotY: Float, vw: Float) {
        val lines = mutableListOf<Pair<String, Color>>()
        lines += item.name to item.rarity.color
        if (item.description.isNotEmpty()) lines += item.description to Color.LIGHT_GRAY
        if (item.sellPrice > 0) {
            lines += "Цена продажи: ${item.sellPrice}" to Color.GOLD
            lines += "ПКМ - продать 1" to Color.WHITE
            if (item.count > 1) lines += "Shift+ПКМ - продать все (${item.sellPrice * item.count})" to Color.WHITE
        } else {
            lines += "Нельзя продать" to Color.GRAY
        }

        var textW = 0f
        for ((text, _) in lines) {
            layout.setText(font, text)
            textW = maxOf(textW, layout.width)
        }
        val w = textW + 2 * TOOLTIP_PADDING
        val h = lines.size * font.lineHeight + 2 * TOOLTIP_PADDING

        var x = slotX + slotSize + 0.15f
        if (x + w > vw) x = slotX - w - 0.15f           // не вылезаем за правый край
        val top = (slotY + slotSize).coerceAtLeast(h)   // и за нижний

        batch.setColor(0f, 0f, 0f, 0.9f)
        batch.draw(pixelTexture, x, top - h, w, h)
        batch.setColor(Color.WHITE)

        var textY = top - TOOLTIP_PADDING
        for ((text, color) in lines) {
            font.color = color
            font.draw(batch, text, x + TOOLTIP_PADDING, textY)
            textY -= font.lineHeight
        }
        font.color = Color.WHITE
    }

    fun drawVisible(batch: SpriteBatch, font: BitmapFont, x: Float, y: Float) {
        val visibleItems = getVisibleItems()
        for (i in 0 until VISIBLE_SLOTS) {
            val slotX = x + i * (slotSize + slotPadding)

            val isSelected = (i == currentSlot)
            if (isSelected) batch.draw(currentSlotTexture, slotX, y, slotSize, slotSize)
            else batch.draw(slotTexture, slotX, y, slotSize, slotSize)

            val item = visibleItems.getOrNull(i) ?: continue
            val icon = getIcon(item)
            batch.draw(icon, slotX, y, slotSize, slotSize)

            if (item.count > 1) {
                font.draw(batch, item.count.toString(), slotX + 0.6f, y + 0.4f)
            }
        }
    }

    fun drawItemIcon(batch: SpriteBatch, item: Item, x: Float, y: Float, size: Float, flipX: Boolean = false) {
        val icon = getIcon(item)
        batch.draw(
            icon, x, y, size, size,
            0, 0, icon.width, icon.height,
            flipX, false
        )
    }

    fun dispose() {
        clear()
        iconCache.values.forEach { it.dispose() }
        iconCache.clear()
        slotTexture.dispose()
        currentSlotTexture.dispose()
    }

    companion object {
        private const val VISIBLE_SLOTS = 10
        private const val INVENTORY_CAPACITY = 40
        private const val COLUMNS = 10
        private const val PANEL_PADDING = 0.3f
        private const val TOOLTIP_PADDING = 0.2f
    }
}
