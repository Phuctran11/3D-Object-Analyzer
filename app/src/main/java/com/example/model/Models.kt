package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Vertex3D(
    val x: Float,
    val y: Float,
    val z: Float,
    val colorHex: String? = null,
    val label: String? = null
)

@JsonClass(generateAdapter = true)
data class Face3D(
    val v1: Int,
    val v2: Int,
    val v3: Int,
    val normalX: Float = 0f,
    val normalY: Float = 0f,
    val normalZ: Float = 1f,
    val colorHex: String? = null
)

@JsonClass(generateAdapter = true)
data class Measurement3D(
    val label: String,
    val startVertexIdx: Int,
    val endVertexIdx: Int,
    val distanceCm: Float
)

@JsonClass(generateAdapter = true)
data class Mesh3D(
    val vertices: List<Vertex3D> = emptyList(),
    val faces: List<Face3D> = emptyList(),
    val pointCloud: List<Vertex3D> = emptyList(),
    val measurements: List<Measurement3D> = emptyList(),
    val boundingMinX: Float = -1f,
    val boundingMaxX: Float = 1f,
    val boundingMinY: Float = -1f,
    val boundingMaxY: Float = 1f,
    val boundingMinZ: Float = -1f,
    val boundingMaxZ: Float = 1f
)

@JsonClass(generateAdapter = true)
data class SpatialDimensions(
    val widthCm: Float,
    val heightCm: Float,
    val depthCm: Float,
    val volumeCm3: Float,
    val surfaceAreaCm2: Float,
    val estimatedWeightGrams: Float
)

@JsonClass(generateAdapter = true)
data class GeometryInfo(
    val primaryShape: String,
    val symmetryType: String, // Bilateral, Radial, Cylindrical, Asymmetric
    val centerOfMass: String, // e.g. "(0.0, -1.2, 0.0) cm"
    val vertexCount: Int,
    val faceCount: Int,
    val curvatureProfile: String,
    val structuralIntegrityScore: Int // 1-100
)

@JsonClass(generateAdapter = true)
data class MaterialAnalysis(
    val primaryMaterial: String,
    val finishType: String, // Matte, Glossy, Metallic, Satin, Brushed, Textured
    val estimatedReflectivity: Int, // 0-100%
    val estimatedRoughness: Int, // 0-100%
    val metallicPercentage: Int, // 0-100%
    val manufacturingMethod: String, // Injection Molded, CNC Milled, Handcrafted, 3D Printed, Cast, etc.
    val durabilityNotes: String
)

@JsonClass(generateAdapter = true)
data class ScanAnglePhoto(
    val angleName: String, // "Front", "Right", "Back", "Left", "Top", "Isometric"
    val base64Data: String? = null,
    val uriString: String? = null
)

@Entity(tableName = "analyzed_objects")
data class Object3DEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val summary: String,
    val dimensionsJson: String,
    val geometryJson: String,
    val materialJson: String,
    val meshJson: String,
    val photosJson: String,
    val crossSectionNotes: String,
    val placementAdvice: String,
    val thumbnailBase64: String? = null
)

data class Object3DModel(
    val id: Long = 0,
    val name: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val summary: String,
    val dimensions: SpatialDimensions,
    val geometry: GeometryInfo,
    val material: MaterialAnalysis,
    val mesh: Mesh3D,
    val photos: List<ScanAnglePhoto>,
    val crossSectionNotes: String,
    val placementAdvice: String,
    val thumbnailBase64: String? = null
)

enum class ViewRenderMode(val title: String, val iconName: String) {
    SOLID("Solid Surface", "Layers"),
    WIREFRAME("Wireframe", "Grid"),
    POINT_CLOUD("Point Cloud", "Grain"),
    DEPTH_MAP("Depth Thermal", "Gradient"),
    X_RAY("Cross-Section X-Ray", "Visibility"),
    BOUNDING_BOX("Dimensions & Box", "CropFree")
}

enum class StandardView(val label: String, val yaw: Float, val pitch: Float) {
    ISOMETRIC("ISO", 45f, 30f),
    FRONT("Front", 0f, 0f),
    TOP("Top", 0f, 89f),
    RIGHT("Right", 90f, 0f),
    LEFT("Left", -90f, 0f),
    BACK("Back", 180f, 0f)
}
