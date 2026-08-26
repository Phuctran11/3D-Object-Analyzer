package com.example.data.db

import androidx.room.TypeConverter
import com.example.model.GeometryInfo
import com.example.model.MaterialAnalysis
import com.example.model.Mesh3D
import com.example.model.ScanAnglePhoto
import com.example.model.SpatialDimensions
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val dimensionsAdapter = moshi.adapter(SpatialDimensions::class.java)
    private val geometryAdapter = moshi.adapter(GeometryInfo::class.java)
    private val materialAdapter = moshi.adapter(MaterialAnalysis::class.java)
    private val meshAdapter = moshi.adapter(Mesh3D::class.java)
    private val photosType = Types.newParameterizedType(List::class.java, ScanAnglePhoto::class.java)
    private val photosAdapter = moshi.adapter<List<ScanAnglePhoto>>(photosType)

    @TypeConverter
    fun fromDimensions(dim: SpatialDimensions?): String = dim?.let { dimensionsAdapter.toJson(it) } ?: ""

    @TypeConverter
    fun toDimensions(json: String): SpatialDimensions = runCatching {
        dimensionsAdapter.fromJson(json)
    }.getOrNull() ?: SpatialDimensions(10f, 10f, 10f, 1000f, 600f, 500f)

    @TypeConverter
    fun fromGeometry(geo: GeometryInfo?): String = geo?.let { geometryAdapter.toJson(it) } ?: ""

    @TypeConverter
    fun toGeometry(json: String): GeometryInfo = runCatching {
        geometryAdapter.fromJson(json)
    }.getOrNull() ?: GeometryInfo("Prismatic", "Bilateral", "(0,0,0)", 0, 0, "Planar", 80)

    @TypeConverter
    fun fromMaterial(mat: MaterialAnalysis?): String = mat?.let { materialAdapter.toJson(it) } ?: ""

    @TypeConverter
    fun toMaterial(json: String): MaterialAnalysis = runCatching {
        materialAdapter.fromJson(json)
    }.getOrNull() ?: MaterialAnalysis("Composite", "Matte", 20, 50, 0, "Molded", "Standard")

    @TypeConverter
    fun fromMesh(mesh: Mesh3D?): String = mesh?.let { meshAdapter.toJson(it) } ?: ""

    @TypeConverter
    fun toMesh(json: String): Mesh3D = runCatching {
        meshAdapter.fromJson(json)
    }.getOrNull() ?: Mesh3D()

    @TypeConverter
    fun fromPhotos(photos: List<ScanAnglePhoto>?): String = photos?.let { photosAdapter.toJson(it) } ?: "[]"

    @TypeConverter
    fun toPhotos(json: String): List<ScanAnglePhoto> = runCatching {
        photosAdapter.fromJson(json)
    }.getOrNull() ?: emptyList()
}
