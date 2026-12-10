package com.sw.cyberscape

import com.sw.cyberscape.model.World
import com.sw.cyberscape.model.grid.Point3DGrid
import javafx.scene.AmbientLight
import javafx.scene.DirectionalLight
import javafx.scene.Group
import javafx.scene.PerspectiveCamera
import javafx.scene.SceneAntialiasing
import javafx.scene.SubScene
import javafx.scene.image.WritableImage
import javafx.scene.layout.StackPane
import javafx.scene.paint.Color
import javafx.scene.paint.PhongMaterial
import javafx.scene.shape.CullFace
import javafx.scene.shape.DrawMode
import javafx.scene.shape.MeshView
import javafx.scene.shape.TriangleMesh
import javafx.scene.shape.VertexFormat
import javafx.scene.transform.Rotate
import javafx.geometry.Point3D as FxPoint3D

/**
 * The view that renders a [World] with the JavaFX 3D stack. The terrain is
 * built into a [TriangleMesh] and lit by an [AmbientLight] and a
 * [DirectionalLight]. Before it is colored the terrain is shown as a
 * wireframe. As the model generates each level of detail the view refreshes to
 * reveal the finer geometry. The camera orbits, pans and zooms around the
 * landscape.
 **/
class SceneView : StackPane() {
    private var world: World? = null

    private val terrain3D = Group()
    private val pitchRig = Group()
    private val yawRig = Group()

    private val camera =
        PerspectiveCamera(true).apply {
            nearClip = 0.1
            farClip = 10000.0
            fieldOfView = 35.0
            isVerticalFieldOfView = true
        }

    private val ambient = AmbientLight(Color.gray(0.6))
    private val sun = DirectionalLight(Color.gray(0.4))

    private var meshView: MeshView? = null
    var colored = false
    private var lighting: LightingData? = null
    private var sunHour = 9.0

    private var yaw = 0.0
    private val pitch = 40.0
    private var distance = SIZE * 1.9
    private var panX = 0.0
    private var panY = 0.0

    init {
        pitchRig.children.add(camera)
        // The sun rides the yaw rig so it stays put relative to the view as the
        // camera orbits, matching the screen-fixed sun indicator.
        yawRig.children.addAll(pitchRig, sun)

        val root3D = Group(yawRig, terrain3D, ambient)
        val subScene = SubScene(root3D, 0.0, 0.0, true, SceneAntialiasing.BALANCED)
        subScene.camera = camera
        subScene.fill = BACKGROUND
        subScene.widthProperty().bind(widthProperty())
        subScene.heightProperty().bind(heightProperty())
        children.add(subScene)

        updateCamera()
    }

    /**
     * Applies the lighting parameters and renders the landscape as a solid,
     * colored, lit surface.
     **/
    fun color(data: LightingData) {
        if (meshView == null) return
        lighting = data
        sunHour = data.hour.toDouble()
        applyLighting()
        colored = true
        applyMaterial()
    }

    /**
     * Moves the sun to a new hour, re-lighting the landscape without rebuilding
     * its texture. The hour may be fractional for smooth animation.
     **/
    fun setSunHour(hour: Double) {
        if (lighting == null) return
        sunHour = hour
        applyLighting()
    }

    private fun applyLighting() {
        val theta = Math.toRadians(15 * sunHour)
        sun.direction = FxPoint3D(-Math.sin(theta), -Math.cos(theta), 0.0).normalize()
        val current = lighting!!
        ambient.color = Color.gray(clamp(current.ambient))
        sun.color = Color.gray(clamp(current.strength * current.diffuse))
    }

    /**
     * Pans the camera across the landscape.
     **/
    fun pan(direction: Direction) {
        when (direction) {
            Direction.LEFT -> panX += PAN_STEP
            Direction.RIGHT -> panX -= PAN_STEP
            Direction.UP -> panY += PAN_STEP
            Direction.DOWN -> panY -= PAN_STEP
        }
        updateCamera()
    }

    /**
     * Moves the camera towards or away from the landscape.
     **/
    fun zoom(zoomIn: Boolean) {
        distance *= if (zoomIn) ZOOM_STEP else 1 / ZOOM_STEP
        distance = Math.max(MIN_DISTANCE, Math.min(MAX_DISTANCE, distance))
        updateCamera()
    }

    /**
     * Orbits the camera around the landscape.
     **/
    fun orbit(direction: Direction) {
        yaw += if (direction == Direction.LEFT) ORBIT_STEP else -ORBIT_STEP
        updateCamera()
    }

    private fun buildMesh() {
        terrain3D.children.clear()
        meshView = null
        val world = world ?: return

        val view = MeshView()
        view.cullFace = CullFace.NONE
        view.mesh = geometry(world.map)
        terrain3D.children.add(view)
        meshView = view
        applyMaterial()
    }

    /**
     * Shows the given world and rebuilds the terrain mesh from its current
     * geometry, keeping the camera where it is. Called as the model generates
     * each level of detail.
     **/
    fun updateTerrain(world: World) {
        this.world = world
        buildMesh()
    }

    /**
     * Builds a TriangleMesh from a vertex map, one texture texel per grid point.
     **/
    private fun geometry(map: Point3DGrid): TriangleMesh {
        val rows = map.size
        val cols = map.size

        val points = FloatArray(rows * cols * 3)
        val texCoords = FloatArray(rows * cols * 2)
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                val vertex = map[i, j]
                val p = i * cols + j
                points[p * 3] = ((vertex.x - 0.5) * SIZE).toFloat()
                points[p * 3 + 1] = (-(vertex.y - CENTER_ALTITUDE) * SIZE).toFloat()
                points[p * 3 + 2] = ((vertex.z - 0.5) * SIZE).toFloat()
                texCoords[p * 2] = ((i + 0.5) / rows).toFloat()
                texCoords[p * 2 + 1] = ((j + 0.5) / cols).toFloat()
            }
        }

        val faces = (rows - 1) * (cols - 1) * 2
        val indices = IntArray(faces * 6)
        val smoothing = IntArray(faces)
        var f = 0
        for (i in 0 until rows - 1) {
            for (j in 0 until cols - 1) {
                val p00 = i * cols + j
                val p10 = (i + 1) * cols + j
                val p01 = i * cols + (j + 1)
                val p11 = (i + 1) * cols + (j + 1)
                indices[f++] = p00
                indices[f++] = p00
                indices[f++] = p10
                indices[f++] = p10
                indices[f++] = p11
                indices[f++] = p11
                smoothing[f / 6 - 1] = 1
                indices[f++] = p00
                indices[f++] = p00
                indices[f++] = p11
                indices[f++] = p11
                indices[f++] = p01
                indices[f++] = p01
                smoothing[f / 6 - 1] = 1
            }
        }

        val mesh = TriangleMesh(VertexFormat.POINT_TEXCOORD)
        mesh.points.setAll(*points)
        mesh.texCoords.setAll(*texCoords)
        mesh.faces.setAll(*indices)
        mesh.faceSmoothingGroups.setAll(*smoothing)
        return mesh
    }

    /**
     * Builds the material for the current render mode: a wireframe before
     * coloring, a lit texture afterward.
     **/
    private fun applyMaterial() {
        val view = meshView ?: return
        val material = PhongMaterial()
        material.specularColor = Color.BLACK
        if (colored) {
            colorMap()?.let { material.diffuseMap = it }
            view.drawMode = DrawMode.FILL
        } else {
            material.diffuseColor = Color.WHITE
            view.drawMode = DrawMode.LINE
        }
        view.material = material
    }

    /**
     * Bakes the terrain's per-vertex colors into an image used as the diffuse
     * map, one texel per grid point.
     **/
    private fun colorMap(): WritableImage? {
        val world = world ?: return null
        val steps = world.steps
        val image = WritableImage(steps, steps)
        val writer = image.pixelWriter
        for (i in 0 until steps) {
            for (j in 0 until steps) {
                val color = world.colors[i, j]
                writer.setColor(i, j, Color.color(clamp(color.r), clamp(color.g), clamp(color.b)))
            }
        }
        return image
    }

    /**
     * Positions the camera from the current orbit, pan and zoom state.
     **/
    private fun updateCamera() {
        pitchRig.transforms.setAll(Rotate(-pitch, Rotate.X_AXIS))
        yawRig.transforms.setAll(Rotate(yaw, Rotate.Y_AXIS))
        camera.translateX = panX
        camera.translateY = panY
        camera.translateZ = -distance
    }

    private companion object {
        val BACKGROUND: Color = Color.web("#17181a")

        /**
         * The width and depth of the square landscape, in JavaFX 3D units.
         **/
        const val SIZE = 200.0

        /**
         * The altitude the mesh is centred on, so it sits about the origin.
         **/
        const val CENTER_ALTITUDE = 0.42

        const val ORBIT_STEP = 15.0
        const val PAN_STEP = 12.0
        const val ZOOM_STEP = 0.85
        const val MIN_DISTANCE = SIZE * 0.3
        const val MAX_DISTANCE = SIZE * 8.0

        fun clamp(value: Double): Double = Math.max(0.0, Math.min(1.0, value))
    }
}
