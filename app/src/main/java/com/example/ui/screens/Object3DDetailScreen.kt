package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DatasetLinked
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Object3DModel
import com.example.ui.components.ExportDialog
import com.example.ui.components.FrostedGlassBackground
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.FrostedMetricChip
import com.example.ui.components.Viewport3DCanvas
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceDark
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceSubtle
import com.example.ui.theme.SlateDark900
import com.example.ui.theme.SlateDark950
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.Object3DViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun Object3DDetailScreen(
    objectId: Long,
    viewModel: Object3DViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val model = state.selectedObject ?: state.objects.find { it.id == objectId }

    if (model == null) {
        FrostedGlassBackground {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("3D Object not found", color = TextPrimary, fontSize = 16.sp)
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Dimensions", "Topology", "Materials", "Stability", "Photos")

    FrostedGlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = model.name,
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = model.category,
                                color = ElectricBlueLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.prepareObjExport(model) },
                            modifier = Modifier.testTag("export_obj_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Export OBJ",
                                tint = ElectricBlueLight
                            )
                        }
                        IconButton(
                            onClick = { viewModel.prepareReportExport(model) },
                            modifier = Modifier.testTag("export_report_action_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Report",
                                tint = TextSecondary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SlateDark900.copy(alpha = 0.75f)
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 32.dp)
                    .testTag("detail_screen_content")
            ) {
                // Interactive 3D Canvas Viewport (Height 340dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(340.dp)
                ) {
                    Viewport3DCanvas(
                        mesh = model.mesh,
                        renderMode = state.activeRenderMode,
                        onRenderModeChange = { viewModel.setRenderMode(it) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Object Identified Hero Glass Card
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    FrostedGlassCard(
                        cornerRadius = 28.dp,
                        backgroundColor = GlassSurface,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "OBJECT IDENTIFIED",
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.2.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = model.name,
                                        color = TextPrimary,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ElectricBlue.copy(alpha = 0.20f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlueLight.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "98.4% CONF",
                                        color = ElectricBlueLight,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // 3-Column Key Metric Summary
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FrostedMetricChip(
                                    label = "Volume",
                                    value = "${model.dimensions.volumeCm3.toInt()}",
                                    unit = "cm³",
                                    modifier = Modifier.weight(1f)
                                )

                                val vertStr = if (model.geometry.vertexCount > 1000)
                                    String.format(Locale.US, "%.1f", model.geometry.vertexCount / 1000f)
                                else "${model.geometry.vertexCount}"
                                val vertUnit = if (model.geometry.vertexCount > 1000) "k" else "v"

                                FrostedMetricChip(
                                    label = "Vertices",
                                    value = vertStr,
                                    unit = vertUnit,
                                    valueColor = ElectricBlueLight,
                                    modifier = Modifier.weight(1f)
                                )

                                FrostedMetricChip(
                                    label = "S. Area",
                                    value = "${model.dimensions.surfaceAreaCm2.toInt()}",
                                    unit = "cm²",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Main Action Button: Generate / Export 3D Mesh
                            Button(
                                onClick = { viewModel.prepareObjExport(model) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("detail_export_obj_btn"),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricBlue,
                                    contentColor = TextPrimary
                                )
                            ) {
                                Icon(Icons.Default.DatasetLinked, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "EXPORT 3D MESH (.OBJ)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Navigation Tabs
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = ElectricBlueLight,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = ElectricBlueLight
                        )
                    },
                    divider = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(GlassBorderSubtle)
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, tabTitle ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = tabTitle,
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (selectedTab == index) TextPrimary else TextMuted
                                )
                            },
                            modifier = Modifier.testTag("detail_tab_$index")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Content Panels
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    when (selectedTab) {
                        0 -> OverviewPanel(model, viewModel)
                        1 -> DimensionsPanel(model)
                        2 -> TopologyPanel(model)
                        3 -> MaterialsPanel(model)
                        4 -> StabilityPanel(model)
                        5 -> PhotosPanel(model)
                    }
                }
            }
        }
    }

    // Export OBJ Dialog
    if (state.showObjExportDialog) {
        ExportDialog(
            title = "${model.name}.obj",
            subtitle = "Standard 3D Wavefront OBJ Polygonal File",
            content = state.exportData,
            isCode = true,
            onDismiss = { viewModel.dismissExportDialog() }
        )
    }

    // Export Report Dialog
    if (state.showReportDialog) {
        ExportDialog(
            title = "Spatial Engineering Report",
            subtitle = model.name,
            content = state.exportData,
            isCode = false,
            onDismiss = { viewModel.dismissExportDialog() }
        )
    }
}

@Composable
private fun OverviewPanel(model: Object3DModel, viewModel: Object3DViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FrostedGlassCard(cornerRadius = 24.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = ElectricBlueLight, modifier = Modifier.size(18.dp))
                    Text("Executive Summary", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Text(
                    text = model.summary,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }

        FrostedGlassCard(cornerRadius = 24.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Assessment, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                    Text("Physical Blueprint", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }

                MetricRow("Bounding Box", "${model.dimensions.widthCm.toInt()} × ${model.dimensions.heightCm.toInt()} × ${model.dimensions.depthCm.toInt()} cm", "Width × Height × Depth")
                MetricRow("Primary Material", model.material.primaryMaterial, model.material.finishType)
                MetricRow("Estimated Weight", "${model.dimensions.estimatedWeightGrams.toInt()} grams", String.format(Locale.US, "%.2f kg", model.dimensions.estimatedWeightGrams / 1000f))
                MetricRow("Structural Integrity", "${model.geometry.structuralIntegrityScore} / 100", model.geometry.curvatureProfile)
            }
        }

        Button(
            onClick = { viewModel.prepareReportExport(model) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_export_report_btn"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GlassSurfaceElevated,
                contentColor = TextPrimary
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
        ) {
            Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(18.dp), tint = ElectricBlueLight)
            Spacer(modifier = Modifier.width(8.dp))
            Text("GENERATE DETAILED PDF/TEXT REPORT", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        }
    }
}

@Composable
private fun DimensionsPanel(model: Object3DModel) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Primary 3D Dimensions Grid
        FrostedGlassCard(cornerRadius = 24.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Straighten, contentDescription = null, tint = ElectricBlueLight, modifier = Modifier.size(18.dp))
                    Text("Spatial Bounding Enclosure", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DimensionBadge("Width (X)", "${model.dimensions.widthCm} cm", String.format(Locale.US, "%.1f in", model.dimensions.widthCm / 2.54f), Color(0xFFEF4444))
                    DimensionBadge("Height (Y)", "${model.dimensions.heightCm} cm", String.format(Locale.US, "%.1f in", model.dimensions.heightCm / 2.54f), EmeraldPulse)
                    DimensionBadge("Depth (Z)", "${model.dimensions.depthCm} cm", String.format(Locale.US, "%.1f in", model.dimensions.depthCm / 2.54f), ElectricBlue)
                }
            }
        }

        // Mass, Volume & Surface Area
        FrostedGlassCard(cornerRadius = 24.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricRow("Displaced Volume", "${model.dimensions.volumeCm3.toInt()} cm³", String.format(Locale.US, "%.2f Liters", model.dimensions.volumeCm3 / 1000f))
                MetricRow("Total Surface Area", "${model.dimensions.surfaceAreaCm2.toInt()} cm²", String.format(Locale.US, "%.2f sq ft", model.dimensions.surfaceAreaCm2 / 929f))
                MetricRow("Estimated Physical Mass", "${model.dimensions.estimatedWeightGrams.toInt()} g", String.format(Locale.US, "%.2f kg / %.1f lbs", model.dimensions.estimatedWeightGrams / 1000f, model.dimensions.estimatedWeightGrams / 453.6f))
                MetricRow("Center of Mass (Local)", model.geometry.centerOfMass, "Equilibrium centroid")
            }
        }

        // Linear Calipers
        if (model.mesh.measurements.isNotEmpty()) {
            FrostedGlassCard(cornerRadius = 24.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Geometric Caliper Measurements", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))
                    model.mesh.measurements.forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(m.label, color = TextSecondary, fontSize = 12.sp)
                            Text(
                                text = "${m.distanceCm} cm",
                                color = Color(0xFFF59E0B),
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopologyPanel(model: Object3DModel) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FrostedGlassCard(cornerRadius = 24.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Layers, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                    Text("3D Polygon Topology", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }

                MetricRow("Primary Shape Form", model.geometry.primaryShape, "Geometric Class")
                MetricRow("Symmetry Profile", model.geometry.symmetryType, "Reflection/Rotational")
                MetricRow("Mesh Vertex Nodes", "${model.geometry.vertexCount} Vertices", "Coordinate vectors")
                MetricRow("Triangle Polygons", "${model.geometry.faceCount} Faces", "Planar primitives")
            }
        }

        // Structural Integrity Bar
        FrostedGlassCard(cornerRadius = 24.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Structural Integrity Score", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${model.geometry.structuralIntegrityScore}/100",
                        color = EmeraldPulse,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { model.geometry.structuralIntegrityScore / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = EmeraldPulse,
                    trackColor = GlassSurfaceDark
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = model.geometry.curvatureProfile,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun MaterialsPanel(model: Object3DModel) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FrostedGlassCard(cornerRadius = 24.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                    Text("Material & Surface Optics", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }

                MetricRow("Identified Material", model.material.primaryMaterial, "Core Substance")
                MetricRow("Surface Finish", model.material.finishType, "Optical texture")
                MetricRow("Fabrication Process", model.material.manufacturingMethod, "Manufacturing tooling")
            }
        }

        // PBR Optical Sliders (Reflectivity, Roughness, Metallic)
        FrostedGlassCard(cornerRadius = 24.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PhysicsBar("Specular Reflectivity", model.material.estimatedReflectivity, ElectricBlueLight)
                PhysicsBar("Surface Roughness", model.material.estimatedRoughness, Color(0xFFF59E0B))
                PhysicsBar("Metallic Ratio", model.material.metallicPercentage, Color(0xFFA78BFA))
            }
        }

        // Durability notes
        FrostedGlassCard(cornerRadius = 24.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = ElectricBlueLight, modifier = Modifier.size(20.dp))
                Column {
                    Text("Durability & Mechanical Properties", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(model.material.durabilityNotes, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}

@Composable
private fun StabilityPanel(model: Object3DModel) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FrostedGlassCard(cornerRadius = 24.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.Balance, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(20.dp))
                Column {
                    Text("Equilibrium & Placement Advice", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(model.placementAdvice, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }

        FrostedGlassCard(cornerRadius = 24.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.PrecisionManufacturing, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                Column {
                    Text("Internal Cross-Section Analysis", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(model.crossSectionNotes, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}

@Composable
private fun PhotosPanel(model: Object3DModel) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Multi-Angle Scanned Photos (${model.photos.size})", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

        if (model.photos.isEmpty()) {
            Text("No external photo angles saved for this scan.", color = TextMuted, fontSize = 12.sp)
        } else {
            model.photos.forEach { photo ->
                FrostedGlassCard(cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ElectricBlue.copy(alpha = 0.2f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.ViewInAr, contentDescription = null, tint = ElectricBlueLight, modifier = Modifier.size(20.dp))
                            }
                        }
                        Column {
                            Text(photo.angleName, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Photogrammetry Vector Checkpoint", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DimensionBadge(title: String, primary: String, secondary: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GlassSurfaceDark,
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle),
        modifier = Modifier.width(96.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(title, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(primary, color = TextPrimary, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Text(secondary, color = TextMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = TextMuted, fontSize = 10.sp)
        }
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PhysicsBar(label: String, percentage: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextPrimary, fontSize = 12.sp)
            Text("$percentage%", color = color, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { percentage / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = GlassSurfaceDark
        )
    }
}
