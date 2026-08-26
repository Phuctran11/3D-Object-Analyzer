package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.Gemini3DService
import com.example.data.db.AppDatabase
import com.example.data.db.Object3DRepository
import com.example.engine3d.ObjExporter
import com.example.model.Object3DModel
import com.example.model.ScanAnglePhoto
import com.example.model.ViewRenderMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

data class Object3DUiState(
    val objects: List<Object3DModel> = emptyList(),
    val selectedObject: Object3DModel? = null,
    val isAnalyzing: Boolean = false,
    val analysisProgressText: String = "",
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val activeRenderMode: ViewRenderMode = ViewRenderMode.SOLID,
    val capturedScanPhotos: List<ScanAnglePhoto> = emptyList(),
    val activeBitmaps: List<Bitmap> = emptyList(),
    val userScanNote: String = "",
    val showObjExportDialog: Boolean = false,
    val showReportDialog: Boolean = false,
    val exportData: String = "",
    val errorMessage: String? = null
)

class Object3DViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: Object3DRepository
    private val _uiState = MutableStateFlow(Object3DUiState())
    val uiState: StateFlow<Object3DUiState> = _uiState.asStateFlow()

    private val _rawObjects = MutableStateFlow<List<Object3DModel>>(emptyList())

    init {
        val db = AppDatabase.getDatabase(application)
        repository = Object3DRepository(db.object3dDao())

        viewModelScope.launch {
            repository.allObjects.collect { list ->
                if (list.isEmpty()) {
                    repository.populatePresetsIfEmpty()
                } else {
                    _rawObjects.value = list
                    updateFilteredList()
                    if (_uiState.value.selectedObject == null && list.isNotEmpty()) {
                        _uiState.update { it.copy(selectedObject = list.first()) }
                    }
                }
            }
        }
    }

    fun selectObject(model: Object3DModel) {
        _uiState.update { it.copy(selectedObject = model) }
    }

    fun setRenderMode(mode: ViewRenderMode) {
        _uiState.update { it.copy(activeRenderMode = mode) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        updateFilteredList()
    }

    fun setCategoryFilter(category: String?) {
        _uiState.update { it.copy(selectedCategory = if (it.selectedCategory == category) null else category) }
        updateFilteredList()
    }

    private fun updateFilteredList() {
        val all = _rawObjects.value
        val query = _uiState.value.searchQuery.trim().lowercase()
        val cat = _uiState.value.selectedCategory

        val filtered = all.filter { obj ->
            val matchesQuery = query.isEmpty() ||
                    obj.name.lowercase().contains(query) ||
                    obj.category.lowercase().contains(query) ||
                    obj.material.primaryMaterial.lowercase().contains(query)
            val matchesCat = cat == null || obj.category == cat
            matchesQuery && matchesCat
        }
        _uiState.update { it.copy(objects = filtered) }
    }

    fun addCapturedPhoto(bitmap: Bitmap, angleName: String = "Angle Photo") {
        val base64 = bitmapToBase64(bitmap)
        val photo = ScanAnglePhoto(angleName = angleName, base64Data = base64)
        _uiState.update {
            it.copy(
                capturedScanPhotos = it.capturedScanPhotos + photo,
                activeBitmaps = it.activeBitmaps + bitmap
            )
        }
    }

    fun removeCapturedPhoto(index: Int) {
        _uiState.update {
            val newPhotos = it.capturedScanPhotos.toMutableList().apply { if (index in indices) removeAt(index) }
            val newBitmaps = it.activeBitmaps.toMutableList().apply { if (index in indices) removeAt(index) }
            it.copy(capturedScanPhotos = newPhotos, activeBitmaps = newBitmaps)
        }
    }

    fun clearCapturedPhotos() {
        _uiState.update { it.copy(capturedScanPhotos = emptyList(), activeBitmaps = emptyList(), userScanNote = "") }
    }

    fun setUserScanNote(note: String) {
        _uiState.update { it.copy(userScanNote = note) }
    }

    fun start3DAnalysis(onSuccess: (Long) -> Unit) {
        val photos = _uiState.value.capturedScanPhotos
        val bitmaps = _uiState.value.activeBitmaps
        val note = _uiState.value.userScanNote

        if (photos.isEmpty() && bitmaps.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please take or upload at least 1 photo to analyze.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analysisProgressText = "Calibrating multi-angle photogrammetry contours..."
                )
            }

            delay(600)
            _uiState.update {
                it.copy(analysisProgressText = "Extracting 3D geometry normals & surface curvature...")
            }

            val result = Gemini3DService.analyzeObject3D(
                photos = photos,
                bitmaps = bitmaps,
                userNote = note.ifBlank { null }
            )

            delay(500)
            _uiState.update {
                it.copy(analysisProgressText = "Synthesizing polygon mesh & computing metric spatial bounds...")
            }

            result.onSuccess { analyzedModel ->
                val newId = repository.insert(analyzedModel)
                val savedModel = analyzedModel.copy(id = newId)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        selectedObject = savedModel,
                        capturedScanPhotos = emptyList(),
                        activeBitmaps = emptyList(),
                        userScanNote = ""
                    )
                }
                onSuccess(newId)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = "Analysis failed: ${error.message}"
                    )
                }
            }
        }
    }

    fun deleteObject(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
            if (_uiState.value.selectedObject?.id == id) {
                val remaining = _rawObjects.value.filter { it.id != id }
                _uiState.update { it.copy(selectedObject = remaining.firstOrNull()) }
            }
        }
    }

    fun prepareObjExport(model: Object3DModel) {
        val objText = ObjExporter.generateObjContent(model)
        _uiState.update {
            it.copy(
                showObjExportDialog = true,
                exportData = objText
            )
        }
    }

    fun prepareReportExport(model: Object3DModel) {
        val reportText = ObjExporter.generateTechnicalReport(model)
        _uiState.update {
            it.copy(
                showReportDialog = true,
                exportData = reportText
            )
        }
    }

    fun dismissExportDialog() {
        _uiState.update { it.copy(showObjExportDialog = false, showReportDialog = false, exportData = "") }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }
}
