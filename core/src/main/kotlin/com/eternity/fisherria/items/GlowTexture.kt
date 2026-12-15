package com.eternity.fisherria.items

import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import kotlin.math.sqrt

object GlowTexture {
    private var texture: Texture? = null
    val instance: Texture get() = texture ?: create().also { texture = it }

    private fun create(): Texture {
        val size = 64
        val pm = Pixmap(size, size, Pixmap.Format.RGBA8888)
        pm.blending = Pixmap.Blending.None
        val c = size / 2f
        for (py in 0 until size) for (px in 0 until size) {
            val dx = px + 0.5f - c
            val dy = py + 0.5f - c
            val a = (1f - sqrt(dx * dx + dy * dy) / c).coerceIn(0f, 1f)
            pm.setColor(1f, 1f, 1f, a * a)
            pm.drawPixel(px, py)
        }
        val t = Texture(pm)
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
        pm.dispose()
        return t
    }

    fun dispose() { texture?.dispose(); texture = null }
}
