package com.example.data.db

import com.example.data.presets.Preset3DModels
import com.example.model.GeometryInfo
import com.example.model.MaterialAnalysis
import com.example.model.Mesh3D
import com.example.model.Object3DEntity
import com.example.model.Object3DModel
import com.example.model.ScanAnglePhoto
import com.example.model.SpatialDimensions
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class Object3DRepository(private val dao: Object3DDao) {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val dimensionsAdapter = moshi.adapter(SpatialDimensions::class.java)
    private val geometryAdapter = moshi.adapter(GeometryInfo::class.java)
    private val materialAdapter = moshi.adapter(MaterialAnalysis::class.java)
    private val meshAdapter = moshi.adapter(Mesh3D::class.java)
    private val photosType = Types.newParameterizedType(List::class.java, ScanAnglePhoto::class.java)
    private val photosAdapter = moshi.adapter<List<ScanAnglePhoto>>(photosType)

    val allObjects: Flow<List<Object3DModel>> = dao.getAllObjects().map { list ->
        list.map { entityToModel(it) }
    }

    fun search(query: String): Flow<List<Object3DModel>> = dao.searchObjects(query).map { list ->
        list.map { entityToModel(it) }
    }

    suspend fun getById(id: Long): Object3DModel? {
        val entity = dao.getObjectById(id) ?: return null
        return entityToModel(entity)
    }

    suspend fun insert(model: Object3DModel): Long {
        val entity = modelToEntity(model)
        return dao.insert(entity)
    }

    suspend fun update(model: Object3DModel) {
        val entity = modelToEntity(model)
        dao.update(entity)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun populatePresetsIfEmpty() {
        val presets = Preset3DModels.getAllPresets()
        presets.forEach { model ->
            dao.insert(modelToEntity(model.copy(id = 0)))
        }
    }

    private fun entityToModel(entity: Object3DEntity): Object3DModel {
        val dim = runCatching { dimensionsAdapter.fromJson(entity.dimensionsJson) }.getOrNull()
            ?: SpatialDimensions(10f, 10f, 10f, 1000f, 600f, 500f)
        val geo = runCatching { geometryAdapter.fromJson(entity.geometryJson) }.getOrNull()
            ?: GeometryInfo("Prismatic", "Bilateral", "(0,0,0)", 0, 0, "Planar", 80)
        val mat = runCatching { materialAdapter.fromJson(entity.materialJson) }.getOrNull()
            ?: MaterialAnalysis("Composite", "Matte", 20, 50, 0, "Molded", "Standard")
        val mesh = runCatching { meshAdapter.fromJson(entity.meshJson) }.getOrNull()
            ?: Mesh3D()
        val photos = runCatching { photosAdapter.fromJson(entity.photosJson) }.getOrNull()
            ?: emptyList()

        return Object3DModel(
            id = entity.id,
            name = entity.name,
            category = entity.category,
            timestamp = entity.timestamp,
            summary = entity.summary,
            dimensions = dim,
            geometry = geo,
            material = mat,
            mesh = mesh,
            photos = photos,
            crossSectionNotes = entity.crossSectionNotes,
            placementAdvice = entity.placementAdvice,
            thumbnailBase64 = entity.thumbnailBase64
        )
    }

    private fun modelToEntity(model: Object3DModel): Object3DEntity {
        return Object3DEntity(
            id = model.id,
            name = model.name,
            category = model.category,
            timestamp = model.timestamp,
            summary = model.summary,
            dimensionsJson = dimensionsAdapter.toJson(model.dimensions),
            geometryJson = geometryAdapter.toJson(model.geometry),
            materialJson = materialAdapter.toJson(model.material),
            meshJson = meshAdapter.toJson(model.mesh),
            photosJson = photosAdapter.toJson(model.photos),
            crossSectionNotes = model.crossSectionNotes,
            placementAdvice = model.placementAdvice,
            thumbnailBase64 = model.thumbnailBase64
        )
    }
}
