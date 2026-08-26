package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine3d.Engine3D
import com.example.engine3d.Vec3
import com.example.model.Mesh3D
import com.example.model.StandardView
import com.example.model.ViewRenderMode
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceSubtle
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun Viewport3DCanvas(
    mesh: Mesh3D,
    modifier: Modifier = Modifier,
    renderMode: ViewRenderMode = ViewRenderMode.SOLID,
    onRenderModeChange: (ViewRenderMode) -> Unit = {},
    showAxesAndGrid: Boolean = true,
    accentColor: Color = ElectricBlue
) {
    var yaw by remember { mutableFloatStateOf(35f) }
    var pitch by remember { mutableFloatStateOf(20f) }
    var zoom by remember { mutableFloatStateOf(1.0f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var isAutoSpinning by remember { mutableStateOf(false) }
    var showStatsOverlay by remember { mutableStateOf(true) }

    // Auto-spin animation loop
    LaunchedEffect(isAutoSpinning) {
        while (isAutoSpinning) {
            delay(16)
            yaw = (yaw + 0.65f) % 360f
        }
    }

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        zoom = (zoom * zoomChange).coerceIn(0.4f, 4.5f)
        pan += panChange
    }

    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0F1B38).copy(alpha = 0.85f),
                        Color(0xFF090E1F).copy(alpha = 0.95f),
                        SlateDark950
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.20f),
                        GlassBorder,
                        Color.White.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(28.dp)
            )
            .transformable(transformableState)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    isAutoSpinning = false
                    yaw = (yaw + dragAmount.x * 0.45f) % 360f
                    pitch = (pitch - dragAmount.y * 0.45f).coerceIn(-89f, 89f)
                }
            }
            .testTag("viewport_3d_canvas")
    ) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            // 1. Draw 3D Isometric Floor Grid
            if (showAxesAndGrid) {
                drawFloorGrid(yaw, pitch, zoom, pan, width, height)
            }

            // 2. Project 3D Mesh
            val (projVerts, projFaces) = Engine3D.project(
                mesh = mesh,
                yaw = yaw,
                pitch = pitch,
                zoom = zoom,
                pan = pan,
                viewportWidth = width,
                viewportHeight = height,
                baseColor = accentColor
            )

            // 3. Render according to selected Render Mode
            when (renderMode) {
                ViewRenderMode.SOLID -> {
                    // Sort faces by depth (Painter's algorithm: draw farthest first)
                    val sortedFaces = projFaces.sortedByDescending { it.avgDepth }
                    sortedFaces.forEach { face ->
                        val path = Path().apply {
                            moveTo(face.p1.screenX, face.p1.screenY)
                            lineTo(face.p2.screenX, face.p2.screenY)
                            lineTo(face.p3.screenX, face.p3.screenY)
                            close()
                        }
                        // Shaded Face
                        drawPath(path, color = face.color, style = Fill)
                        // Subtle wireframe edge
                        drawPath(
                            path,
                            color = face.color.copy(alpha = 0.4f),
                            style = Stroke(width = 1f, join = StrokeJoin.Round)
                        )
                    }
                }

                ViewRenderMode.WIREFRAME -> {
                    // Draw edges of faces with glowing holographic color
                    projFaces.forEach { face ->
                        val path = Path().apply {
                            moveTo(face.p1.screenX, face.p1.screenY)
                            lineTo(face.p2.screenX, face.p2.screenY)
                            lineTo(face.p3.screenX, face.p3.screenY)
                            close()
                        }
                        // Glow shadow
                        drawPath(
                            path,
                            color = accentColor.copy(alpha = 0.18f),
                            style = Stroke(width = 3.5f)
                        )
                        // Sharp line
                        drawPath(
                            path,
                            color = accentColor.copy(alpha = 0.85f),
                            style = Stroke(width = 1.2f, cap = StrokeCap.Round)
                        )
                    }

                    // Vertex dots
                    projVerts.forEach { v ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f),
                            radius = 2.2f,
                            center = Offset(v.screenX, v.screenY)
                        )
                    }
                }

                ViewRenderMode.POINT_CLOUD -> {
                    val points = if (mesh.pointCloud.isNotEmpty()) {
                        // Project point cloud
                        mesh.pointCloud.map { v ->
                            val r = Engine3D.rotatePoint(v.x, v.y, v.z, yaw, pitch)
                            val zCam = r.z + 3.5f
                            val invZ = if (zCam > 0.1f) 1f / zCam else 1f / 0.1f
                            val fov = kotlin.math.min(width, height) * 0.85f * zoom
                            val sx = width / 2f + pan.x + r.x * fov * invZ
                            val sy = height / 2f + pan.y - r.y * fov * invZ
                            Triple(sx, sy, zCam)
                        }
                    } else {
                        projVerts.map { Triple(it.screenX, it.screenY, it.depth) }
                    }

                    points.forEach { (sx, sy, depth) ->
                        val size = (5.5f / depth.coerceAtLeast(0.5f) * zoom).coerceIn(1.5f, 7.5f)
                        // Glow halo
                        drawCircle(
                            color = accentColor.copy(alpha = 0.35f),
                            radius = size * 1.6f,
                            center = Offset(sx, sy)
                        )
                        // Bright core
                        drawCircle(
                            color = Color.White,
                            radius = size * 0.7f,
                            center = Offset(sx, sy)
                        )
                    }
                }

                ViewRenderMode.DEPTH_MAP -> {
                    val minDepth = projFaces.minOfOrNull { it.avgDepth } ?: 1f
                    val maxDepth = projFaces.maxOfOrNull { it.avgDepth } ?: 5f
                    val depthRange = (maxDepth - minDepth).coerceAtLeast(0.01f)

                    val sortedFaces = projFaces.sortedByDescending { it.avgDepth }
                    sortedFaces.forEach { face ->
                        val norm = ((face.avgDepth - minDepth) / depthRange).coerceIn(0f, 1f)
                        // Thermal Color grading: Near = Cyan/White, Mid = Blue, Far = Dark Violet/Black
                        val depthColor = Color(
                            red = (1f - norm) * 0.3f,
                            green = (1f - norm) * 0.8f + 0.1f,
                            blue = 1f,
                            alpha = 0.9f
                        )
                        val path = Path().apply {
                            moveTo(face.p1.screenX, face.p1.screenY)
                            lineTo(face.p2.screenX, face.p2.screenY)
                            lineTo(face.p3.screenX, face.p3.screenY)
                            close()
                        }
                        drawPath(path, color = depthColor, style = Fill)
                        drawPath(path, color = Color.White.copy(alpha = 0.25f), style = Stroke(width = 0.8f))
                    }
                }

                ViewRenderMode.X_RAY -> {
                    // Transparent additive translucent rendering
                    projFaces.forEach { face ->
                        val path = Path().apply {
                            moveTo(face.p1.screenX, face.p1.screenY)
                            lineTo(face.p2.screenX, face.p2.screenY)
                            lineTo(face.p3.screenX, face.p3.screenY)
                            close()
                        }
                        drawPath(path, color = accentColor.copy(alpha = 0.12f), style = Fill)
                        drawPath(
                            path,
                            color = accentColor.copy(alpha = 0.5f),
                            style = Stroke(width = 1f)
                        )
                    }
                    projVerts.forEach { v ->
                        drawCircle(
                            color = Color(0xFF60A5FA),
                            radius = 2.5f,
                            center = Offset(v.screenX, v.screenY)
                        )
                    }
                }

                ViewRenderMode.BOUNDING_BOX -> {
                    // Wireframe mesh
                    projFaces.forEach { face ->
                        val path = Path().apply {
                            moveTo(face.p1.screenX, face.p1.screenY)
                            lineTo(face.p2.screenX, face.p2.screenY)
                            lineTo(face.p3.screenX, face.p3.screenY)
                            close()
                        }
                        drawPath(path, color = Color(0xFF475569).copy(alpha = 0.4f), style = Stroke(width = 0.8f))
                    }

                    // Compute Bounding Box 8 corners in 3D
                    val (minX, maxX) = (mesh.vertices.minOfOrNull { it.x } ?: -1f) to (mesh.vertices.maxOfOrNull { it.x } ?: 1f)
                    val (minY, maxY) = (mesh.vertices.minOfOrNull { it.y } ?: -1f) to (mesh.vertices.maxOfOrNull { it.y } ?: 1f)
                    val (minZ, maxZ) = (mesh.vertices.minOfOrNull { it.z } ?: -1f) to (mesh.vertices.maxOfOrNull { it.z } ?: 1f)

                    val corners = listOf(
                        Vec3(minX, minY, minZ), Vec3(maxX, minY, minZ),
                        Vec3(maxX, maxY, minZ), Vec3(minX, maxY, minZ),
                        Vec3(minX, minY, maxZ), Vec3(maxX, minY, maxZ),
                        Vec3(maxX, maxY, maxZ), Vec3(minX, maxY, maxZ)
                    )

                    val fov = kotlin.math.min(width, height) * 0.85f * zoom
                    val projCorners = corners.map { c ->
                        val r = Engine3D.rotatePoint(c.x, c.y, c.z, yaw, pitch)
                        val zCam = r.z + 3.5f
                        val invZ = if (zCam > 0.1f) 1f / zCam else 1f / 0.1f
                        Offset(width / 2f + pan.x + r.x * fov * invZ, height / 2f + pan.y - r.y * fov * invZ)
                    }

                    val boxEdges = listOf(
                        0 to 1, 1 to 2, 2 to 3, 3 to 0, // bottom
                        4 to 5, 5 to 6, 6 to 7, 7 to 4, // top
                        0 to 4, 1 to 5, 2 to 6, 3 to 7  // verticals
                    )

                    boxEdges.forEach { (a, b) ->
                        drawLine(
                            color = Color(0xFF38BDF8),
                            start = projCorners[a],
                            end = projCorners[b],
                            strokeWidth = 2f
                        )
                    }

                    // Caliper distance labels
                    val midW = (projCorners[0] + projCorners[1]) / 2f
                    val midH = (projCorners[1] + projCorners[2]) / 2f
                    val midD = (projCorners[1] + projCorners[5]) / 2f

                    val labelStyle = TextStyle(color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    drawText(textMeasurer, "${(maxX - minX).toInt()}cm W", topLeft = midW + Offset(0f, 6f), style = labelStyle)
                    drawText(textMeasurer, "${(maxY - minY).toInt()}cm H", topLeft = midH + Offset(6f, 0f), style = labelStyle)
                    drawText(textMeasurer, "${(maxZ - minZ).toInt()}cm D", topLeft = midD + Offset(-20f, -14f), style = labelStyle)
                }
            }

            // 4. Orientation Compass Gizmo in top-left
            drawOrientationGizmo(yaw, pitch, originX = 48.dp.toPx(), originY = 48.dp.toPx())
        }

        // Frosted Tech Corner Brackets & Scanline
        FrostedTechBrackets(
            modifier = Modifier.fillMaxSize(),
            bracketColor = ElectricBlueLight.copy(alpha = 0.5f),
            bracketLength = 20.dp,
            strokeWidth = 2.dp,
            showScanLine = isAutoSpinning
        )

        // Top Control Actions (Spin, Center, Overlay Toggles)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(GlassSurfaceDark)
                .border(1.dp, GlassBorderSubtle, RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Auto Spin Toggle
            IconButton(
                onClick = { isAutoSpinning = !isAutoSpinning },
                modifier = Modifier
                    .size(34.dp)
                    .testTag("auto_spin_button")
            ) {
                Icon(
                    imageVector = if (isAutoSpinning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Auto Spin",
                    tint = if (isAutoSpinning) EmeraldPulse else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Reset Camera
            IconButton(
                onClick = {
                    yaw = 35f
                    pitch = 20f
                    zoom = 1f
                    pan = Offset.Zero
                    isAutoSpinning = false
                },
                modifier = Modifier
                    .size(34.dp)
                    .testTag("reset_camera_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CenterFocusStrong,
                    contentDescription = "Reset View",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Top Standard Views Bar (ISO, Front, Top, Right)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(GlassSurfaceDark)
                .border(1.dp, GlassBorderSubtle, RoundedCornerShape(16.dp))
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StandardView.entries.forEach { view ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    FilterChip(
                        selected = false,
                        onClick = {
                            isAutoSpinning = false
                            yaw = view.yaw
                            pitch = view.pitch
                        },
                        label = {
                            Text(
                                text = view.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.Transparent,
                            labelColor = TextSecondary
                        ),
                        border = null,
                        modifier = Modifier.height(28.dp)
                    )
                }
            }
        }

        // Bottom Render Mode Selector Bar - Frosted Glass Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .fillMaxWidth(0.92f),
            shape = RoundedCornerShape(20.dp),
            color = GlassSurfaceDark,
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ViewRenderMode.entries.forEach { mode ->
                    val isSelected = renderMode == mode
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) ElectricBlue.copy(alpha = 0.25f) else Color.Transparent,
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, ElectricBlueLight.copy(alpha = 0.6f)) else null,
                        modifier = Modifier.clip(RoundedCornerShape(14.dp))
                    ) {
                        IconButton(
                            onClick = { onRenderModeChange(mode) },
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("render_mode_${mode.name.lowercase()}"),
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = if (isSelected) ElectricBlueLight else TextSecondary
                            )
                        ) {
                            val icon = when (mode) {
                                ViewRenderMode.SOLID -> Icons.Default.Layers
                                ViewRenderMode.WIREFRAME -> Icons.Default.GridOn
                                ViewRenderMode.POINT_CLOUD -> Icons.Default.Grain
                                ViewRenderMode.DEPTH_MAP -> Icons.Default.Visibility
                                ViewRenderMode.X_RAY -> Icons.Default.Straighten
                                ViewRenderMode.BOUNDING_BOX -> Icons.Default.CropFree
                            }
                            Icon(imageVector = icon, contentDescription = mode.title, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Floating Stats Badge (bottom-left)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 64.dp),
            shape = RoundedCornerShape(12.dp),
            color = GlassSurfaceDark,
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "V: ${mesh.vertices.size}",
                    style = TextStyle(color = ElectricBlueLight, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "F: ${mesh.faces.size}",
                    style = TextStyle(color = EmeraldPulse, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${yaw.toInt()}° / ${pitch.toInt()}°",
                    style = TextStyle(color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                )
            }
        }
    }
}

private fun DrawScope.drawFloorGrid(
    yaw: Float,
    pitch: Float,
    zoom: Float,
    pan: Offset,
    viewportWidth: Float,
    viewportHeight: Float
) {
    val gridExtent = 1.6f
    val gridLines = 6
    val floorY = -1.1f
    val fov = kotlin.math.min(viewportWidth, viewportHeight) * 0.85f * zoom
    val centerX = viewportWidth / 2f + pan.x
    val centerY = viewportHeight / 2f + pan.y

    for (i in -gridLines..gridLines) {
        val t = (i.toFloat() / gridLines) * gridExtent
        // Line along Z (from -gridExtent to +gridExtent at fixed X = t)
        val p1 = Engine3D.rotatePoint(t, floorY, -gridExtent, yaw, pitch)
        val p2 = Engine3D.rotatePoint(t, floorY, gridExtent, yaw, pitch)

        val z1 = p1.z + 3.5f
        val z2 = p2.z + 3.5f

        if (z1 > 0.1f && z2 > 0.1f) {
            val sx1 = centerX + p1.x * fov / z1
            val sy1 = centerY - p1.y * fov / z1
            val sx2 = centerX + p2.x * fov / z2
            val sy2 = centerY - p2.y * fov / z2
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(sx1, sy1),
                end = Offset(sx2, sy2),
                strokeWidth = 1f
            )
        }

        // Line along X (from -gridExtent to +gridExtent at fixed Z = t)
        val p3 = Engine3D.rotatePoint(-gridExtent, floorY, t, yaw, pitch)
        val p4 = Engine3D.rotatePoint(gridExtent, floorY, t, yaw, pitch)

        val z3 = p3.z + 3.5f
        val z4 = p4.z + 3.5f

        if (z3 > 0.1f && z4 > 0.1f) {
            val sx3 = centerX + p3.x * fov / z3
            val sy3 = centerY - p3.y * fov / z3
            val sx4 = centerX + p4.x * fov / z4
            val sy4 = centerY - p4.y * fov / z4
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(sx3, sy3),
                end = Offset(sx4, sy4),
                strokeWidth = 1f
            )
        }
    }
}

private fun DrawScope.drawOrientationGizmo(
    yaw: Float,
    pitch: Float,
    originX: Float,
    originY: Float
) {
    val axisLen = 22f
    val xRot = Engine3D.rotatePoint(1f, 0f, 0f, yaw, pitch)
    val yRot = Engine3D.rotatePoint(0f, 1f, 0f, yaw, pitch)
    val zRot = Engine3D.rotatePoint(0f, 0f, 1f, yaw, pitch)

    // X Axis (Red)
    drawLine(
        color = Color(0xFFEF4444),
        start = Offset(originX, originY),
        end = Offset(originX + xRot.x * axisLen, originY - xRot.y * axisLen),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )
    // Y Axis (Green)
    drawLine(
        color = Color(0xFF10B981),
        start = Offset(originX, originY),
        end = Offset(originX + yRot.x * axisLen, originY - yRot.y * axisLen),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )
    // Z Axis (Blue)
    drawLine(
        color = Color(0xFF38BDF8),
        start = Offset(originX, originY),
        end = Offset(originX + zRot.x * axisLen, originY - zRot.y * axisLen),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )
    // Center point
    drawCircle(
        color = Color.White,
        radius = 2.5f,
        center = Offset(originX, originY)
    )
}
