package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.FrostedGlassBackground
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.FrostedTechBrackets
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueDark
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.SlateDark900
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.Object3DViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScannerCaptureScreen(
    viewModel: Object3DViewModel,
    onNavigateBack: () -> Unit,
    onAnalysisComplete: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selectedAngleTag by remember { mutableStateOf("Front (0°)") }

    // Camera Capture Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.addCapturedPhoto(bitmap, selectedAngleTag)
        }
    }

    // Gallery Picker Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        uris.forEachIndexed { index, uri ->
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) {
                        val angle = when (index) {
                            0 -> "Front (0°)"
                            1 -> "Side (90°)"
                            2 -> "Top (45°)"
                            3 -> "Back (180°)"
                            else -> "Angle ${index + 1}"
                        }
                        viewModel.addCapturedPhoto(bmp, angle)
                    }
                }
            }
        }
    }

    val standardAngles = listOf(
        "Front (0°)",
        "Right (90°)",
        "Back (180°)",
        "Left (270°)",
        "Top View",
        "Isometric 45°"
    )

    FrostedGlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Photogrammetry Studio", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Text("Multi-Angle 3D Object Reconstruction", color = ElectricBlueLight, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.testTag("scanner_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateDark900.copy(alpha = 0.75f))
                )
            }
        ) { innerPadding ->
            if (state.isAnalyzing) {
                // Analyzing HUD view
                AnalyzingStateOverlay(state.analysisProgressText)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("scanner_screen_content"),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Holographic Viewfinder Reticle Card
                    HolographicScanReticleCard()

                    // Angle Selector Guidance Card
                    FrostedGlassCard(cornerRadius = 24.dp) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.ViewInAr, contentDescription = null, tint = ElectricBlueLight, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Target Angle Checklist",
                                        color = TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Text(
                                    text = "${state.capturedScanPhotos.size} / 6",
                                    color = ElectricBlueLight,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                standardAngles.forEach { angle ->
                                    val isSelected = selectedAngleTag == angle
                                    val hasPhoto = state.capturedScanPhotos.any { it.angleName == angle }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isSelected -> ElectricBlue
                                            hasPhoto -> EmeraldPulse.copy(alpha = 0.15f)
                                            else -> GlassSurfaceDark
                                        },
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            when {
                                                isSelected -> ElectricBlueLight
                                                hasPhoto -> EmeraldPulse.copy(alpha = 0.5f)
                                                else -> GlassBorderSubtle
                                            }
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedAngleTag = angle }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (hasPhoto) {
                                                Icon(
                                                    Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = if (isSelected) Color.White else EmeraldPulse,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                            Text(
                                                text = angle,
                                                color = if (isSelected) Color.White else TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Capture Action Buttons (Camera / Gallery)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { cameraLauncher.launch(null) },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("launch_camera_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue,
                                contentColor = TextPrimary
                            )
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Camera", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Capture Angle", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("launch_gallery_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = GlassSurfaceDark,
                                contentColor = TextPrimary
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
                        ) {
                            Icon(Icons.Default.Collections, contentDescription = "Gallery", modifier = Modifier.size(18.dp), tint = ElectricBlueLight)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import Photos", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Quick Sample Multi-Angle Set Button
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GlassSurfaceDark,
                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                val bmp1 = createDummyAngleBitmap("Front View", 0xFF0284C7.toInt())
                                val bmp2 = createDummyAngleBitmap("Side View", 0xFF0369A1.toInt())
                                val bmp3 = createDummyAngleBitmap("Top View", 0xFF075985.toInt())
                                viewModel.addCapturedPhoto(bmp1, "Front (0°)")
                                viewModel.addCapturedPhoto(bmp2, "Right (90°)")
                                viewModel.addCapturedPhoto(bmp3, "Top View")
                                viewModel.setUserScanNote("Smart Ceramic Flask with Temperature LED")
                            }
                            .testTag("load_sample_scan_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricBlueLight, modifier = Modifier.size(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Load Sample Multi-Angle Set", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Instantly test 3D analysis with pre-captured photos", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }

                    // Captured Photos Carousel
                    if (state.activeBitmaps.isNotEmpty()) {
                        FrostedGlassCard(cornerRadius = 24.dp) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Scanned Checkpoints (${state.activeBitmaps.size})",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Clear All",
                                        color = Color(0xFFEF4444),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.clickable { viewModel.clearCapturedPhotos() }
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    itemsIndexed(state.activeBitmaps) { idx, bmp ->
                                        val angleName = state.capturedScanPhotos.getOrNull(idx)?.angleName ?: "Angle $idx"
                                        Box(
                                            modifier = Modifier
                                                .size(105.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(GlassSurfaceDark)
                                                .border(1.dp, GlassBorderSubtle, RoundedCornerShape(16.dp))
                                        ) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = angleName,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            // Tag pill
                                            Surface(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth(),
                                                color = SlateDark950.copy(alpha = 0.80f)
                                            ) {
                                                Text(
                                                    text = angleName,
                                                    color = TextPrimary,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(3.dp)
                                                )
                                            }
                                            // Remove button
                                            IconButton(
                                                onClick = { viewModel.removeCapturedPhoto(idx) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(24.dp)
                                                    .background(Color(0xAA000000), CircleShape)
                                            ) {
                                                Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Optional Object Description / Note
                    OutlinedTextField(
                        value = state.userScanNote,
                        onValueChange = { viewModel.setUserScanNote(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scan_note_input"),
                        label = { Text("Object Name or Details (Optional)", color = TextMuted, fontSize = 12.sp) },
                        placeholder = { Text("e.g. Ergonomic Bluetooth Mouse, Ceramic Teapot...", color = TextMuted, fontSize = 12.sp) },
                        shape = RoundedCornerShape(18.dp),
                        singleLine = false,
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = GlassSurfaceDark,
                            unfocusedContainerColor = GlassSurfaceDark,
                            focusedBorderColor = ElectricBlueLight,
                            unfocusedBorderColor = GlassBorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    // Photogrammetry Tips Card
                    FrostedGlassCard(cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                            Column {
                                Text("Best 3D Reconstruction Tips", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "• Capture 3 to 5 photos revolving around the object.\n• Place on a plain, textured, or contrasting surface.\n• Ensure uniform ambient lighting to minimize harsh shadows.",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Start 3D AI Analysis Button
                    Button(
                        onClick = {
                            viewModel.start3DAnalysis { newId ->
                                onAnalysisComplete(newId)
                            }
                        },
                        enabled = state.activeBitmaps.isNotEmpty() || state.capturedScanPhotos.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_analysis_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue,
                            contentColor = TextPrimary,
                            disabledContainerColor = GlassSurfaceDark,
                            disabledContentColor = TextMuted
                        )
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.activeBitmaps.isEmpty()) "ADD AT LEAST 1 PHOTO" else "RECONSTRUCT 3D OBJECT (${state.activeBitmaps.size} PHOTOS)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun HolographicScanReticleCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "reticle_rot")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cube_rotation"
    )

    FrostedGlassCard(
        cornerRadius = 28.dp,
        backgroundColor = GlassSurface,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            // Corner tech brackets
            FrostedTechBrackets(
                modifier = Modifier.fillMaxSize(),
                bracketColor = ElectricBlueLight.copy(alpha = 0.6f),
                bracketLength = 24.dp,
                strokeWidth = 2.dp,
                showScanLine = true
            )

            // Center rotating holographic reticle boxes
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .rotate(rotation)
                    .border(1.dp, ElectricBlueLight.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .rotate(-rotation * 1.5f)
                        .border(1.dp, ElectricBlue.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                )
            }

            Icon(
                imageVector = Icons.Default.ViewInAr,
                contentDescription = null,
                tint = ElectricBlueLight,
                modifier = Modifier.size(36.dp)
            )

            // Top-left status badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                shape = RoundedCornerShape(8.dp),
                color = SlateDark950.copy(alpha = 0.7f),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(EmeraldPulse, CircleShape)
                    )
                    Text(
                        text = "AI OPTICAL CALIBRATION ACTIVE",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Bottom prompt
            Text(
                text = "CENTER TARGET OBJECT IN FRAME",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun AnalyzingStateOverlay(progressText: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_laser")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        FrostedGlassCard(
            cornerRadius = 32.dp,
            contentPadding = PaddingValues(32.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Animated Hologram Scanner Cube
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(GlassSurfaceDark)
                        .border(1.dp, ElectricBlueLight.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ViewInAr,
                        contentDescription = null,
                        tint = ElectricBlueLight,
                        modifier = Modifier.size(64.dp)
                    )

                    // Laser scan line across box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .align(Alignment.TopCenter)
                            .padding(top = (laserProgress * 136).dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF22D3EE),
                                        ElectricBlueLight,
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                CircularProgressIndicator(
                    color = ElectricBlueLight,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(36.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Generating 3D Neural Mesh",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = progressText,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

private fun createDummyAngleBitmap(label: String, bgColor: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        color = bgColor
        isAntiAlias = true
    }
    canvas.drawRect(0f, 0f, 300f, 300f, paint)

    val textPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 28f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }
    canvas.drawText(label, 150f, 160f, textPaint)
    return bitmap
}
