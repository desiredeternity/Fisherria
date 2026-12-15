package com.eternity.fisherria

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.files.FileHandle
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.Json
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport
import com.badlogic.gdx.utils.JsonWriter.OutputType
import com.eternity.fisherria.events.EventBus
import com.eternity.fisherria.events.GameEvent
import com.eternity.fisherria.physicsObjects.entities.humans.Player
import com.eternity.fisherria.physicsObjects.entities.humans.PlayerData
import com.eternity.fisherria.physicsObjects.entities.enemies.Enemy
import com.eternity.fisherria.items.ItemFactory
import com.eternity.fisherria.items.ItemUseContext
import com.eternity.fisherria.items.rods.Rod
import com.eternity.fisherria.map.GameMap
import com.eternity.fisherria.map.MapLoader
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator

/** [com.badlogic.gdx.ApplicationListener] implementation shared by all platforms.  */
class Main : ApplicationAdapter() {
    private lateinit var spriteBatch: SpriteBatch // инструмент для отрисовки графики. объединяет все вызовы отрисовки
    private lateinit var viewport: FitViewport    // тип окна просмотра
    private lateinit var uiViewport: FitViewport
    private lateinit var uiCamera: OrthographicCamera
    private lateinit var touchPos: Vector2
    private lateinit var mousePos: Vector2
    private var hoveredSlot = -1
    private lateinit var font: BitmapFont

    private lateinit var map: GameMap
    private lateinit var player: Player
    private lateinit var backgroundTexture: Texture
    private val enemies = mutableListOf<Enemy>()

    private val json = Json().apply {
        setOutputType(OutputType.json)
    }

    override fun create() { // выполняется во время запуска программы
        spriteBatch = SpriteBatch()
        viewport = FitViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
        viewport.update(Gdx.graphics.width, Gdx.graphics.height, true)
        uiViewport = FitViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
        uiViewport.update(Gdx.graphics.width, Gdx.graphics.height, true)
        uiCamera = uiViewport.camera as OrthographicCamera
        touchPos = Vector2()
        mousePos = Vector2()
        val generator = FreeTypeFontGenerator(Gdx.files.internal("fonts/Roboto-Regular.ttf"))
        val params = FreeTypeFontGenerator.FreeTypeFontParameter().apply {
            size = 32
            characters = FreeTypeFontGenerator.DEFAULT_CHARS +
                "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя"
            minFilter = Texture.TextureFilter.Linear   // сглаживание при уменьшении 32px до ~34px на экране
            magFilter = Texture.TextureFilter.Linear
        }
        font = generator.generateFont(params)
        generator.dispose()
        font.data.setScale(0.025f)
        font.setUseIntegerPositions(false)

        map = GameMap(MapLoader.loadFromPng("map.png"))
        map.loadTexture()
        player = createPlayer()

        backgroundTexture = Texture("background.png")
    }

    override fun render() {
        val delta = Gdx.graphics.deltaTime
        input()
        enemies.removeAll { if (it.isDead) { it.dispose(); true } else false }
        player.update(delta, map)
        enemies.forEach { it.update(delta, map, player) }

        val currentRod = player.inventory.getCurrentItem() as? Rod
        currentRod?.updateBobber(delta, map)

        logic()
        draw()
    }

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, true)
        uiViewport.update(width, height, true)
    }

    override fun pause() {
        savePlayer(player)
    }

    override fun dispose() {
        savePlayer(player)
        enemies.forEach { it.dispose() }
        enemies.clear()
        spriteBatch.dispose()
        player.inventory.dispose()
        player.dispose()
        backgroundTexture.dispose()
        font.dispose()
        map.dispose()
    }

    private fun input() {
        val delta: Float = Gdx.graphics.deltaTime

        if (Gdx.input.isKeyPressed(Input.Keys.A)) player.move(Direction.LEFT, delta, map.width, map)
        if (Gdx.input.isKeyPressed(Input.Keys.D)) player.move(Direction.RIGHT, delta, map.width, map)
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) player.jump(map)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) player.inventory.selectSlot(0)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) player.inventory.selectSlot(1)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) player.inventory.selectSlot(2)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) player.inventory.selectSlot(3)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) player.inventory.selectSlot(4)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) player.inventory.selectSlot(5)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7)) player.inventory.selectSlot(6)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_8)) player.inventory.selectSlot(7)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_9)) player.inventory.selectSlot(8)
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_0)) player.inventory.selectSlot(9)
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) player.inventory.toggle()
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) player.inventory.close()
        hoveredSlot = if (player.inventory.isOpen) {
            mousePos.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat())
            uiViewport.unproject(mousePos) // экран -> координаты UI
            player.inventory.slotAt(mousePos.x, mousePos.y, VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
        } else -1

        if (hoveredSlot >= 0 && Gdx.input.isButtonJustPressed(Input.Buttons.RIGHT)) {
            val shift = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) ||
                Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT)
            player.sellFromSlot(hoveredSlot, shift)
        }

        if (Gdx.input.justTouched() && !player.inventory.isOpen) {
            touchPos.set(Gdx.input.x.toFloat(), Gdx.input.y.toFloat()) // узнать где произошёл клик по экрану
            viewport.unproject(touchPos) // конвертировать координаты окна в координаты мира

            val context = ItemUseContext(
                player,
                touchPos.x,
                touchPos.y,
                map,
                enemies,
                { enemy -> enemies.add(enemy) }
            )
            player.inventory.getCurrentItem()?.use(context) // если метод вернёт null, ничего не произойдёт (оператор ?.)
        }
    }

    private fun logic() {
        viewport.camera.position.set(player.getX(), player.getY(), 0f)
        viewport.camera.update()
    }

    private fun draw() {
        ScreenUtils.clear(Color.BLACK) // очистка экрана

        // мир
        viewport.apply()
        spriteBatch.projectionMatrix = viewport.camera.combined
        spriteBatch.begin()
        spriteBatch.draw(backgroundTexture, 0f, 0f, map.width, map.height)
        player.draw(spriteBatch)
        player.drawHeldItem(spriteBatch)
        enemies.forEach { it.draw(spriteBatch) }
        map.draw(spriteBatch)

        val currentRod = player.inventory.getCurrentItem() as? Rod
        currentRod?.drawBobber(spriteBatch)


        spriteBatch.end()

        // ui
        uiViewport.apply()
        spriteBatch.projectionMatrix = uiViewport.camera.combined
        spriteBatch.begin()
        if (player.inventory.isOpen) {
            player.inventory.drawFull(spriteBatch, font, VIEWPORT_WIDTH, VIEWPORT_HEIGHT, hoveredSlot)
        } else {
            player.inventory.drawVisible(spriteBatch, font, 0.25f, VIEWPORT_HEIGHT - 1.25f)
        }
        drawCoins()
        spriteBatch.end()
    }

    private fun createPlayer(): Player {
        val data = loadPlayer()
        return if (data != null) {
            val p = Player(data.x, data.y)
            p.applyData(data)
            p
        } else {
            val p = Player(map.width / 2f, 20f)
            p.inventory.addItem(ItemFactory.create(1))
            p.inventory.addItem(ItemFactory.create(2))
            p.inventory.addItem(ItemFactory.create(3))
            p
        }
    }

    private fun savePlayer(player: Player) {
        val file: FileHandle = Gdx.files.local("player.json")
        try {
            val data = player.toData()
            val jsonString = json.prettyPrint(data)
            file.writeString(jsonString, false, "UTF-8")
            Gdx.app.log("Save", "Player saved: ${file.path()}")
        } catch (e: Exception) {
            Gdx.app.error("Save", "Failed to save player: ${e.message}")
        }
    }

    private fun loadPlayer(): PlayerData? {
        val file: FileHandle = Gdx.files.local("player.json")

        if (!file.exists()) {
            Gdx.app.log("Load", "No player file found")
            return null
        }

        return try {
            val jsonString = file.readString("UTF-8")
            val data = json.fromJson(PlayerData::class.java, jsonString)
            Gdx.app.log("Load", "Player loaded")
            data
        } catch (e: Exception) {
            Gdx.app.error("Load", "Failed to load player: ${e.message}")
            null
        }
    }

    private fun drawCoins() {
        // правый верхний угол: блок шириной COINS_WIDTH, текст прижат вправо
        font.draw(
            spriteBatch, "Монеты: ${player.coins}",
            VIEWPORT_WIDTH - COINS_WIDTH - 0.25f, VIEWPORT_HEIGHT - 0.35f,
            COINS_WIDTH, Align.right, false
        )
    }

    companion object {
        private const val VIEWPORT_WIDTH: Float = 30f
        private const val VIEWPORT_HEIGHT: Float = 15f
        private const val COINS_WIDTH: Float = 6f
    }
}
