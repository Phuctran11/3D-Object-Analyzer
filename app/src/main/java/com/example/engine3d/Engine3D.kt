package com.example.engine3d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.model.Face3D
import com.example.model.Mesh3D
import com.example.model.Vertex3D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vec3(x * scalar, y * scalar, z * scalar)

    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z

    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )

    fun length(): Float = sqrt(x * x + y * y + z * z)

    fun normalize(): Vec3 {
        val l = length()
        return if (l > 0.00001f) Vec3(x / l, y / l, z / l) else Vec3(0f, 1f, 0f)
    }
}

data class ProjectedVertex(
    val screenX: Float,
    val screenY: Float,
    val depth: Float,
    val worldX: Float,
    val worldY: Float,
    val worldZ: Float,
    val originalIdx: Int
)

data class ProjectedFace(
    val p1: ProjectedVertex,
    val p2: ProjectedVertex,
    val p3: ProjectedVertex,
    val avgDepth: Float,
    val normal: Vec3,
    val color: Color,
    val isVisible: Boolean
)

object Engine3D {
    private val LIGHT_DIR = Vec3(0.5f, 0.8f, -0.7f).normalize()

    fun rotatePoint(x: Float, y: Float, z: Float, yawDeg: Float, pitchDeg: Float, rollDeg: Float = 0f): Vec3 {
        val yawRad = (yawDeg * PI / 180.0).toFloat()
        val pitchRad = (pitchDeg * PI / 180.0).toFloat()
        val rollRad = (rollDeg * PI / 180.0).toFloat()

        // Rotate around Y axis (Yaw)
        val cosY = cos(yawRad)
        val sinY = sin(yawRad)
        val x1 = x * cosY + z * sinY
        val y1 = y
        val z1 = -x * sinY + z * cosY

        // Rotate around X axis (Pitch)
        val cosP = cos(pitchRad)
        val sinP = sin(pitchRad)
        val x2 = x1
        val y2 = y1 * cosP - z1 * sinP
        val z2 = y1 * sinP + z1 * cosP

        // Rotate around Z axis (Roll)
        val cosR = cos(rollRad)
        val sinR = sin(rollRad)
        val x3 = x2 * cosR - y2 * sinR
        val y3 = x2 * sinR + y2 * cosR
        val z3 = z2

        return Vec3(x3, y3, z3)
    }

    fun project(
        mesh: Mesh3D,
        yaw: Float,
        pitch: Float,
        zoom: Float,
        pan: Offset,
        viewportWidth: Float,
        viewportHeight: Float,
        cameraDistance: Float = 3.5f,
        baseColor: Color = Color(0xFF00E5FF)
    ): Pair<List<ProjectedVertex>, List<ProjectedFace>> {
        val fov = min(viewportWidth, viewportHeight) * 0.85f * zoom
        val centerX = viewportWidth / 2f + pan.x
        val centerY = viewportHeight / 2f + pan.y

        // 1. Rotate and project all vertices
        val projectedVertices = mesh.vertices.mapIndexed { idx, v ->
            val rotated = rotatePoint(v.x, v.y, v.z, yaw, pitch)
            // Camera space: camera is at (0, 0, -cameraDistance) looking along +Z
            val zCam = rotated.z + cameraDistance
            val invZ = if (zCam > 0.1f) 1f / zCam else 1f / 0.1f

            val screenX = centerX + rotated.x * fov * invZ
            val screenY = centerY - rotated.y * fov * invZ // invert Y for screen coords

            ProjectedVertex(
                screenX = screenX,
                screenY = screenY,
                depth = zCam,
                worldX = rotated.x,
                worldY = rotated.y,
                worldZ = rotated.z,
                originalIdx = idx
            )
        }

        // 2. Project faces and compute normals + lighting
        val projectedFaces = mesh.faces.mapNotNull { face ->
            if (face.v1 >= projectedVertices.size ||
                face.v2 >= projectedVertices.size ||
                face.v3 >= projectedVertices.size
            ) {
                return@mapNotNull null
            }

            val pv1 = projectedVertices[face.v1]
            val pv2 = projectedVertices[face.v2]
            val pv3 = projectedVertices[face.v3]

            // World-space vertices after rotation
            val w1 = Vec3(pv1.worldX, pv1.worldY, pv1.worldZ)
            val w2 = Vec3(pv2.worldX, pv2.worldY, pv2.worldZ)
            val w3 = Vec3(pv3.worldX, pv3.worldY, pv3.worldZ)

            val edge1 = w2 - w1
            val edge2 = w3 - w1
            val normal = edge1.cross(edge2).normalize()

            // Backface culling: Dot product with view vector (from camera along +Z)
            // Normal.z < 0 means facing away from camera in our coordinate system
            val avgDepth = (pv1.depth + pv2.depth + pv3.depth) / 3f

            // Lighting calculation
            val diffuse = max(0.18f, normal.dot(LIGHT_DIR))
            val specular = max(0f, normal.dot(LIGHT_DIR))
            val specFactor = specular * specular * specular * 0.35f

            val r = (baseColor.red * diffuse + specFactor).coerceIn(0f, 1f)
            val g = (baseColor.green * diffuse + specFactor).coerceIn(0f, 1f)
            val b = (baseColor.blue * diffuse + specFactor).coerceIn(0f, 1f)
            val faceColor = Color(r, g, b, baseColor.alpha)

            ProjectedFace(
                p1 = pv1,
                p2 = pv2,
                p3 = pv3,
                avgDepth = avgDepth,
                normal = normal,
                color = faceColor,
                isVisible = normal.z < 0.2f // slight margin for double-sided meshes
            )
        }

        return Pair(projectedVertices, projectedFaces)
    }

    fun normalizeAndCenter(mesh: Mesh3D): Mesh3D {
        if (mesh.vertices.isEmpty()) return mesh

        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var minZ = Float.MAX_VALUE
        var maxZ = -Float.MAX_VALUE

        mesh.vertices.forEach { v ->
            if (v.x < minX) minX = v.x
            if (v.x > maxX) maxX = v.x
            if (v.y < minY) minY = v.y
            if (v.y > maxY) maxY = v.y
            if (v.z < minZ) minZ = v.z
            if (v.z > maxZ) maxZ = v.z
        }

        val centerX = (minX + maxX) / 2f
        val centerY = (minY + maxY) / 2f
        val centerZ = (minZ + maxZ) / 2f

        val spanX = maxX - minX
        val spanY = maxY - minY
        val spanZ = maxZ - minZ
        val maxSpan = max(spanX, max(spanY, spanZ)).coerceAtLeast(0.001f)
        val scale = 1.8f / maxSpan

        val normalizedVertices = mesh.vertices.map { v ->
            Vertex3D(
                x = (v.x - centerX) * scale,
                y = (v.y - centerY) * scale,
                z = (v.z - centerZ) * scale,
                colorHex = v.colorHex,
                label = v.label
            )
        }

        val normalizedPointCloud = mesh.pointCloud.map { v ->
            Vertex3D(
                x = (v.x - centerX) * scale,
                y = (v.y - centerY) * scale,
                z = (v.z - centerZ) * scale,
                colorHex = v.colorHex,
                label = v.label
            )
        }

        return mesh.copy(
            vertices = normalizedVertices,
            pointCloud = if (normalizedPointCloud.isNotEmpty()) normalizedPointCloud else normalizedVertices,
            boundingMinX = -spanX / 2f * scale,
            boundingMaxX = spanX / 2f * scale,
            boundingMinY = -spanY / 2f * scale,
            boundingMaxY = spanY / 2f * scale,
            boundingMinZ = -spanZ / 2f * scale,
            boundingMaxZ = spanZ / 2f * scale
        )
    }

    // Depth to Heatmap color (Z depth visualization)
    fun depthToThermalColor(depth: Float, minD: Float, maxD: Float): Color {
        val range = (maxD - minD).coerceAtLeast(0.01f)
        val t = ((depth - minD) / range).coerceIn(0f, 1f)
        // 0.0 (near) = Bright Magenta/Cyan, 0.5 = Green/Yellow, 1.0 (far) = Dark Blue/Purple
        val hue = (1.0f - t) * 240f // 240 (Blue) down to 0 (Red)
        return Color.hsl(hue, 0.9f, 0.55f)
    }
}
