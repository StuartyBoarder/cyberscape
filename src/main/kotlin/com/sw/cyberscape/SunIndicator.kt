package com.sw.cyberscape

import javafx.scene.Cursor
import javafx.scene.canvas.Canvas
import javafx.scene.canvas.GraphicsContext
import javafx.scene.control.Tooltip
import javafx.scene.input.MouseEvent
import javafx.scene.paint.Color
import javafx.scene.text.Font
import java.util.function.IntConsumer

/**
 * A small overlay that shows where the sun sits for the current time of day.
 * The sun travels a circular path: over the horizon during the day and below it
 * at night. Dragging the sun around the path changes the time.
 **/
internal class SunIndicator : Canvas() {
    private var hour = 0
    private var dragging = false
    private var onHourChanged: IntConsumer = IntConsumer { }

    init {
        width = WIDTH
        height = HEIGHT
        cursor = Cursor.HAND
        setOnMousePressed { event ->
            dragging = onDial(event)
            if (dragging) drag(event)
        }
        setOnMouseReleased { dragging = false }
        setOnMouseDragged { drag(it) }
        Tooltip.install(this, Tooltip("Drag the sun to set the time of day"))
        draw()
    }

    fun setHour(hour: Int) {
        this.hour = hour
        draw()
    }

    fun getHour(): Int = hour

    fun setOnHourChanged(handler: IntConsumer) {
        onHourChanged = handler
    }

    private fun onDial(event: MouseEvent): Boolean = Math.hypot(ux(event), uy(event)) <= 1.25

    private fun drag(event: MouseEvent) {
        if (!dragging || Math.hypot(ux(event), uy(event)) < 0.25) return
        val selected = SunPosition.hourAt(ux(event), uy(event))
        if (selected == hour) return
        setHour(selected)
        onHourChanged.accept(selected)
    }

    private fun draw() {
        val g = graphicsContext2D
        g.clearRect(0.0, 0.0, WIDTH, HEIGHT)

        g.fill = PANEL
        g.fillRoundRect(0.0, 0.0, WIDTH, HEIGHT, 12.0, 12.0)
        g.stroke = BORDER
        g.lineWidth = 1.0
        g.strokeRoundRect(0.5, 0.5, WIDTH - 1, HEIGHT - 1, 12.0, 12.0)

        val cx = WIDTH / 2
        g.strokeOval(cx - RADIUS, CENTER_Y - RADIUS, RADIUS * 2, RADIUS * 2)
        g.strokeLine(cx - RADIUS - 6, CENTER_Y, cx + RADIUS + 6, CENTER_Y)

        val sun = SunPosition.at(hour)
        val sx = cx + sun.x * RADIUS
        val sy = CENTER_Y - sun.y * RADIUS
        val day = sun.y > 0
        if (day) {
            g.fill = DAY.deriveColor(0.0, 1.0, 1.0, 0.25)
            g.fillOval(sx - 9, sy - 9, 18.0, 18.0)
        }
        g.fill = if (day) DAY else NIGHT
        g.fillOval(sx - 5, sy - 5, 10.0, 10.0)

        g.fill = TEXT
        g.font = HOUR_FONT
        g.fillText(String.format("%02d:00", hour), cx - 14, HEIGHT - 9)
    }

    private companion object {
        const val WIDTH = 120.0
        const val HEIGHT = 116.0
        const val RADIUS = 38.0
        const val CENTER_Y = 54.0

        val PANEL: Color = Color.web("#17181a", 0.8)
        val BORDER: Color = Color.web("#3a3d42")
        val DAY: Color = Color.web("#ffd24a")
        val NIGHT: Color = Color.web("#6b6f76")
        val TEXT: Color = Color.web("#c8ccd2")

        val HOUR_FONT: Font = Font.font(11.0)

        fun ux(event: MouseEvent): Double = (event.x - WIDTH / 2) / RADIUS

        fun uy(event: MouseEvent): Double = (CENTER_Y - event.y) / RADIUS
    }
}
