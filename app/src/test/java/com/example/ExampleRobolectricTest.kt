package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.presets.Preset3DModels
import com.example.engine3d.Engine3D
import com.example.engine3d.ObjExporter
import com.example.model.Vertex3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("3D Object Analyzer", appName)
    }

    @Test
    fun `verify 3D model presets contain valid geometry and topology`() {
        val presets = Preset3DModels.getAllPresets()
        assertTrue(presets.isNotEmpty())
        assertEquals(6, presets.size)

        presets.forEach { model ->
            assertTrue("Model ${model.name} has no vertices", model.mesh.vertices.isNotEmpty())
            assertTrue("Model ${model.name} has no faces", model.mesh.faces.isNotEmpty())
            assertTrue("Model ${model.name} has zero volume", model.dimensions.volumeCm3 > 0f)
            assertTrue("Model ${model.name} has zero mass", model.dimensions.estimatedWeightGrams > 0f)
            assertNotNull(model.material.primaryMaterial)
        }
    }

    @Test
    fun `verify 3D engine math and projection calculation`() {
        val rot = Engine3D.rotatePoint(1f, 0f, 0f, 90f, 0f)
        assertEquals(0f, rot.x, 0.001f)
        assertEquals(0f, rot.y, 0.001f)
        assertEquals(1f, rot.z, 0.001f)
    }

    @Test
    fun `verify OBJ exporter outputs standard Wavefront format`() {
        val presets = Preset3DModels.getAllPresets()
        val vase = presets.first()
        val objText = ObjExporter.generateObjContent(vase)

        assertTrue(objText.contains("v "))
        assertTrue(objText.contains("f "))
        assertTrue(objText.contains("vn "))
        assertTrue(objText.contains("o "))
    }
}
