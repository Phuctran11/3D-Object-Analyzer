package com.example.data.presets

import com.example.engine3d.Engine3D
import com.example.model.Face3D
import com.example.model.GeometryInfo
import com.example.model.MaterialAnalysis
import com.example.model.Measurement3D
import com.example.model.Mesh3D
import com.example.model.Object3DModel
import com.example.model.ScanAnglePhoto
import com.example.model.SpatialDimensions
import com.example.model.Vertex3D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object Preset3DModels {

    fun getAllPresets(): List<Object3DModel> {
        return listOf(
            createAmphoraVase(),
            createExplorationDrone(),
            createLoungeChair(),
            createRangefinderCamera(),
            createGeometricSculpture(),
            createEspressoPortafilter()
        )
    }

    // 1. Ancient Ceramic Amphora Vase (Rotational Lathe Profile)
    private fun createAmphoraVase(): Object3DModel {
        val vertices = mutableListOf<Vertex3D>()
        val faces = mutableListOf<Face3D>()
        val pointCloud = mutableListOf<Vertex3D>()

        // Profile curve for vase: height Y from -1.0 to 1.0, radius R(y)
        val numSegmentsY = 24
        val numSegmentsTheta = 24

        fun radiusAtY(y: Float): Float {
            // Amphora shape: narrow base, wide belly, slender neck, flared lip
            return when {
                y < -0.8f -> 0.25f + (y + 1f) * 0.4f // base
                y < -0.1f -> 0.33f + (0.55f * sin((y + 0.8f) / 0.7f * PI.toFloat())) // belly
                y < 0.6f -> 0.88f - ((y + 0.1f) / 0.7f) * 0.62f // taper to neck
                y < 0.85f -> 0.26f // neck
                else -> 0.26f + (y - 0.85f) * 1.2f // flared lip
            }
        }

        for (i in 0..numSegmentsY) {
            val tY = i.toFloat() / numSegmentsY
            val y = -1.0f + tY * 2.0f
            val r = radiusAtY(y)

            for (j in 0 until numSegmentsTheta) {
                val theta = (j.toFloat() / numSegmentsTheta) * 2f * PI.toFloat()
                val x = r * cos(theta)
                val z = r * sin(theta)
                vertices.add(Vertex3D(x, y, z))
                pointCloud.add(Vertex3D(x, y, z))
            }
        }

        // Generate Quad/Triangle faces
        for (i in 0 until numSegmentsY) {
            for (j in 0 until numSegmentsTheta) {
                val nextJ = (j + 1) % numSegmentsTheta
                val row1 = i * numSegmentsTheta
                val row2 = (i + 1) * numSegmentsTheta

                val v0 = row1 + j
                val v1 = row1 + nextJ
                val v2 = row2 + nextJ
                val v3 = row2 + j

                // Two triangles per quad
                faces.add(Face3D(v0, v1, v2))
                faces.add(Face3D(v0, v2, v3))
            }
        }

        // Add 2 curved Amphora handles on sides
        val handleSegments = 12
        for (side in listOf(-1f, 1f)) {
            val handleStartIdx = vertices.size
            for (h in 0..handleSegments) {
                val tH = h.toFloat() / handleSegments
                val angle = tH * PI.toFloat()
                val hX = side * (0.35f + sin(angle) * 0.45f)
                val hY = 0.65f - cos(angle) * 0.55f
                val hZ = 0f
                vertices.add(Vertex3D(hX, hY, hZ, label = "Handle"))
                pointCloud.add(Vertex3D(hX, hY, hZ))
            }
            for (h in 0 until handleSegments) {
                val idx = handleStartIdx + h
                if (idx + 1 < vertices.size) {
                    faces.add(Face3D(idx, idx + 1, (idx + 2).coerceAtMost(vertices.size - 1)))
                }
            }
        }

        val rawMesh = Mesh3D(
            vertices = vertices,
            faces = faces,
            pointCloud = pointCloud,
            measurements = listOf(
                Measurement3D("Vase Height", 0, vertices.size - 1, 38.5f),
                Measurement3D("Max Belly Diameter", numSegmentsTheta * 7, numSegmentsTheta * 7 + numSegmentsTheta / 2, 24.2f),
                Measurement3D("Lip Diameter", numSegmentsTheta * numSegmentsY, numSegmentsTheta * numSegmentsY + numSegmentsTheta / 2, 14.0f)
            )
        )

        return Object3DModel(
            id = 1,
            name = "Grecian Amphora Pottery",
            category = "Ceramic & Antiquities",
            timestamp = System.currentTimeMillis() - 86400000 * 2,
            summary = "Classical twin-handled amphora vessel with high-fire terracotta clay construction, radial geometry, and subtle wheel-thrown grooving.",
            dimensions = SpatialDimensions(
                widthCm = 24.2f,
                heightCm = 38.5f,
                depthCm = 24.2f,
                volumeCm3 = 5420f,
                surfaceAreaCm2 = 1850f,
                estimatedWeightGrams = 2450f
            ),
            geometry = GeometryInfo(
                primaryShape = "Rotational Lathe (Double Conoid)",
                symmetryType = "Radial with Bilateral Handles",
                centerOfMass = "(0.0, -4.2, 0.0) cm",
                vertexCount = vertices.size,
                faceCount = faces.size,
                curvatureProfile = "Smooth Gaussian curvature with continuous tangent transition at neck",
                structuralIntegrityScore = 92
            ),
            material = MaterialAnalysis(
                primaryMaterial = "High-Fire Terracotta Ceramic",
                finishType = "Earthy Matte Glaze",
                estimatedReflectivity = 15,
                estimatedRoughness = 65,
                metallicPercentage = 0,
                manufacturingMethod = "Potter's Wheel & Kiln Fired",
                durabilityNotes = "High compression strength; brittle under point impact. Wall thickness est. 8-11mm."
            ),
            mesh = Engine3D.normalizeAndCenter(rawMesh),
            photos = listOf(
                ScanAnglePhoto("Front (0°)", uriString = "sample_vase_front"),
                ScanAnglePhoto("Right (90°)", uriString = "sample_vase_side"),
                ScanAnglePhoto("Top (45°)", uriString = "sample_vase_top")
            ),
            crossSectionNotes = "Hollow interior cavity with uniform 9mm wall thickness. Lower gravity center provides high anti-tip stability.",
            placementAdvice = "Stable on flat pedestal. Base contact surface area is ~85 cm². Safe tilt angle up to 28 degrees."
        )
    }

    // 2. High-Tech Exploration Drone (Quadcopter)
    private fun createExplorationDrone(): Object3DModel {
        val vertices = mutableListOf<Vertex3D>()
        val faces = mutableListOf<Face3D>()
        val pointCloud = mutableListOf<Vertex3D>()

        // Central Fuselage / Canopy (low profile hexagonal prism)
        val bodyRadius = 0.45f
        val bodyHeight = 0.18f
        val bodySegments = 8
        for (i in 0 until bodySegments) {
            val th = (i.toFloat() / bodySegments) * 2f * PI.toFloat()
            val bx = bodyRadius * cos(th)
            val bz = bodyRadius * 0.7f * sin(th)
            vertices.add(Vertex3D(bx, bodyHeight / 2f, bz))
            vertices.add(Vertex3D(bx, -bodyHeight / 2f, bz))
            pointCloud.add(Vertex3D(bx, 0f, bz))
        }

        // 4 Rotor Arms extending outward at 45, 135, 225, 315 degrees
        val armAngles = listOf(PI / 4, 3 * PI / 4, 5 * PI / 4, 7 * PI / 4)
        armAngles.forEachIndexed { armIdx, angle ->
            val armLength = 0.95f
            val endX = (armLength * cos(angle)).toFloat()
            val endZ = (armLength * sin(angle)).toFloat()

            val armStartIdx = vertices.size
            vertices.add(Vertex3D(endX, 0.05f, endZ, label = "Rotor Hub ${armIdx + 1}"))
            vertices.add(Vertex3D(endX, -0.05f, endZ))

            // Rotor Disc (Propeller Circle)
            val discRadius = 0.38f
            val discSegments = 12
            val discStartIdx = vertices.size
            for (p in 0 until discSegments) {
                val pTh = (p.toFloat() / discSegments) * 2f * PI.toFloat()
                val px = endX + discRadius * cos(pTh)
                val pz = endZ + discRadius * sin(pTh)
                val py = 0.08f + sin(pTh * 2f) * 0.02f
                vertices.add(Vertex3D(px, py, pz))
                pointCloud.add(Vertex3D(px, py, pz))
            }

            // Rotor Faces
            for (p in 0 until discSegments) {
                val nextP = (p + 1) % discSegments
                faces.add(Face3D(armStartIdx, discStartIdx + p, discStartIdx + nextP))
            }
        }

        // Body Faces
        for (i in 0 until bodySegments) {
            val nextI = (i + 1) % bodySegments
            val top1 = i * 2
            val bot1 = i * 2 + 1
            val top2 = nextI * 2
            val bot2 = nextI * 2 + 1
            faces.add(Face3D(top1, top2, bot2))
            faces.add(Face3D(top1, bot2, bot1))
        }

        val rawMesh = Mesh3D(
            vertices = vertices,
            faces = faces,
            pointCloud = pointCloud,
            measurements = listOf(
                Measurement3D("Motor-to-Motor Diagonal", vertices.size - 24, vertices.size - 12, 36.0f),
                Measurement3D("Fuselage Length", 0, bodySegments * 2 / 2, 18.5f),
                Measurement3D("Propeller Clearance Height", 0, 1, 7.8f)
            )
        )

        return Object3DModel(
            id = 2,
            name = "AeroScan X-4 Drone",
            category = "Robotics & Aerospace",
            timestamp = System.currentTimeMillis() - 86400000 * 5,
            summary = "Precision quad-rotor aerial inspection drone featuring carbon fiber monocoque frame, aerodynamic rotor nacelles, and sensor payload bay.",
            dimensions = SpatialDimensions(
                widthCm = 32.4f,
                heightCm = 8.2f,
                depthCm = 32.4f,
                volumeCm3 = 2150f,
                surfaceAreaCm2 = 980f,
                estimatedWeightGrams = 480f
            ),
            geometry = GeometryInfo(
                primaryShape = "Cruciform Quad-Rotor Symmetric Frame",
                symmetryType = "4-Fold Radial / Bilateral X-Y",
                centerOfMass = "(0.0, -0.4, 0.0) cm (Directly below FC board)",
                vertexCount = vertices.size,
                faceCount = faces.size,
                curvatureProfile = "High aspect ratio aerodynamic arm sweeps with chamfered fuselage",
                structuralIntegrityScore = 95
            ),
            material = MaterialAnalysis(
                primaryMaterial = "3K Weave Carbon Fiber & Polycarbonate",
                finishType = "Satin Matte Carbon & Gloss Canopy",
                estimatedReflectivity = 35,
                estimatedRoughness = 25,
                metallicPercentage = 15,
                manufacturingMethod = "CNC Milling & Autoclave Carbon Layup",
                durabilityNotes = "High torsional rigidity with vibration-damped motor standoffs."
            ),
            mesh = Engine3D.normalizeAndCenter(rawMesh),
            photos = listOf(
                ScanAnglePhoto("Isometric (45°)", uriString = "sample_drone_iso"),
                ScanAnglePhoto("Top View (90°)", uriString = "sample_drone_top"),
                ScanAnglePhoto("Front View (0°)", uriString = "sample_drone_front")
            ),
            crossSectionNotes = "Internal modular battery bay aligned with center of mass. Airflow cooling channels run through motor arm stems.",
            placementAdvice = "Four rubber landing pads provide vibration isolation on level surface. Minimum launch clearance 50x50 cm."
        )
    }

    // 3. Ergonomic Lounge Chair
    private fun createLoungeChair(): Object3DModel {
        val vertices = mutableListOf<Vertex3D>()
        val faces = mutableListOf<Face3D>()
        val pointCloud = mutableListOf<Vertex3D>()

        // Seat Shell (curved parabolic grid)
        val gridX = 8
        val gridZ = 8
        for (ix in 0..gridX) {
            val tx = -0.6f + (ix.toFloat() / gridX) * 1.2f
            for (iz in 0..gridZ) {
                val tz = -0.5f + (iz.toFloat() / gridZ) * 1.0f
                // Parabolic sag in middle for ergonomic seat
                val y = -0.1f - 0.12f * (1f - (tx / 0.6f) * (tx / 0.6f)) + 0.05f * tz
                vertices.add(Vertex3D(tx, y, tz))
                pointCloud.add(Vertex3D(tx, y, tz))
            }
        }

        // Seat Faces
        for (ix in 0 until gridX) {
            for (iz in 0 until gridZ) {
                val v0 = ix * (gridZ + 1) + iz
                val v1 = (ix + 1) * (gridZ + 1) + iz
                val v2 = (ix + 1) * (gridZ + 1) + (iz + 1)
                val v3 = ix * (gridZ + 1) + (iz + 1)
                faces.add(Face3D(v0, v1, v2))
                faces.add(Face3D(v0, v2, v3))
            }
        }

        // Backrest Shell (inclined curved grid)
        val backStartIdx = vertices.size
        val backGridX = 8
        val backGridY = 8
        for (ix in 0..backGridX) {
            val tx = -0.55f + (ix.toFloat() / backGridX) * 1.1f
            for (iy in 0..backGridY) {
                val ty = 0.0f + (iy.toFloat() / backGridY) * 0.95f
                val tz = -0.45f - ty * 0.35f - 0.08f * (1f - (tx / 0.55f) * (tx / 0.55f))
                vertices.add(Vertex3D(tx, ty, tz))
                pointCloud.add(Vertex3D(tx, ty, tz))
            }
        }

        for (ix in 0 until backGridX) {
            for (iy in 0 until backGridY) {
                val v0 = backStartIdx + ix * (backGridY + 1) + iy
                val v1 = backStartIdx + (ix + 1) * (backGridY + 1) + iy
                val v2 = backStartIdx + (ix + 1) * (backGridY + 1) + (iy + 1)
                val v3 = backStartIdx + ix * (backGridY + 1) + (iy + 1)
                faces.add(Face3D(v0, v1, v2))
                faces.add(Face3D(v0, v2, v3))
            }
        }

        // 4 Legs / 5-Star Swivel Base
        val legStartIdx = vertices.size
        val baseArms = 5
        val baseRadius = 0.65f
        for (i in 0 until baseArms) {
            val th = (i.toFloat() / baseArms) * 2f * PI.toFloat()
            val lx = baseRadius * cos(th)
            val lz = baseRadius * sin(th)
            vertices.add(Vertex3D(lx, -0.75f, lz, label = "Base Foot ${i + 1}"))
            vertices.add(Vertex3D(0f, -0.25f, 0f)) // central stem
            faces.add(Face3D(legStartIdx + i * 2, legStartIdx + i * 2 + 1, legStartIdx + ((i + 1) % baseArms) * 2))
        }

        val rawMesh = Mesh3D(
            vertices = vertices,
            faces = faces,
            pointCloud = pointCloud,
            measurements = listOf(
                Measurement3D("Seat Width", 0, gridX * (gridZ + 1), 64.0f),
                Measurement3D("Backrest Height", backStartIdx, backStartIdx + (backGridX + 1) * (backGridY + 1) - 1, 82.5f),
                Measurement3D("Base Footprint Diameter", legStartIdx, legStartIdx + (baseArms - 1) * 2, 70.0f)
            )
        )

        return Object3DModel(
            id = 3,
            name = "Ergonomic Sculpted Lounge Chair",
            category = "Furniture & Ergonomics",
            timestamp = System.currentTimeMillis() - 86400000 * 8,
            summary = "Plywood veneer & top-grain leather lounge chair with 15-degree reclined ergonomic lumbar contour and polished aluminum swivel base.",
            dimensions = SpatialDimensions(
                widthCm = 84.0f,
                heightCm = 85.0f,
                depthCm = 85.0f,
                volumeCm3 = 185000f,
                surfaceAreaCm2 = 14200f,
                estimatedWeightGrams = 18500f
            ),
            geometry = GeometryInfo(
                primaryShape = "Compound Ergonomic Shells (Dual Paraboloid)",
                symmetryType = "Bilateral Y-Z Plane",
                centerOfMass = "(0.0, -14.5, -4.2) cm",
                vertexCount = vertices.size,
                faceCount = faces.size,
                curvatureProfile = "Multi-radius compound curvature optimized for lumbar support",
                structuralIntegrityScore = 96
            ),
            material = MaterialAnalysis(
                primaryMaterial = "Molded Walnut Plywood & Aniline Leather",
                finishType = "Semi-Gloss Lacquer & Natural Grain",
                estimatedReflectivity = 25,
                estimatedRoughness = 40,
                metallicPercentage = 20,
                manufacturingMethod = "Bent Plywood Press & Hand Upholstery",
                durabilityNotes = "Heavy gauge die-cast aluminum base supports load capacity up to 150 kg."
            ),
            mesh = Engine3D.normalizeAndCenter(rawMesh),
            photos = listOf(
                ScanAnglePhoto("Front Angle (0°)", uriString = "sample_chair_front"),
                ScanAnglePhoto("Side Profile (90°)", uriString = "sample_chair_side"),
                ScanAnglePhoto("Back Angle (180°)", uriString = "sample_chair_back")
            ),
            crossSectionNotes = "7-ply molded veneer shell bonded with polyurethane foam core (density 45 kg/m³).",
            placementAdvice = "Requires 1.2m x 1.2m floor clearance to accommodate 360-degree swivel arc."
        )
    }

    // 4. Vintage Mechanical Rangefinder Camera
    private fun createRangefinderCamera(): Object3DModel {
        val vertices = mutableListOf<Vertex3D>()
        val faces = mutableListOf<Face3D>()
        val pointCloud = mutableListOf<Vertex3D>()

        // Main Rectangular Body Box
        val bw = 0.85f
        val bh = 0.48f
        val bd = 0.32f
        val boxVerts = listOf(
            Vertex3D(-bw, -bh, -bd), Vertex3D(bw, -bh, -bd), Vertex3D(bw, bh, -bd), Vertex3D(-bw, bh, -bd), // Back
            Vertex3D(-bw, -bh, bd), Vertex3D(bw, -bh, bd), Vertex3D(bw, bh, bd), Vertex3D(-bw, bh, bd)   // Front
        )
        vertices.addAll(boxVerts)
        pointCloud.addAll(boxVerts)

        // Box faces (6 quads -> 12 triangles)
        val boxQuads = listOf(
            listOf(0, 1, 2, 3), // Back
            listOf(4, 5, 6, 7), // Front
            listOf(0, 1, 5, 4), // Bottom
            listOf(2, 3, 7, 6), // Top
            listOf(0, 3, 7, 4), // Left
            listOf(1, 2, 6, 5)  // Right
        )
        boxQuads.forEach { q ->
            faces.add(Face3D(q[0], q[1], q[2]))
            faces.add(Face3D(q[0], q[2], q[3]))
        }

        // Lens Barrel Cylinder on Front (+Z)
        val lensCenter = Vertex3D(0.15f, -0.05f, bd)
        val lensRadius = 0.32f
        val lensDepth = 0.35f
        val lensSegments = 16
        val lensStartIdx = vertices.size

        for (i in 0 until lensSegments) {
            val th = (i.toFloat() / lensSegments) * 2f * PI.toFloat()
            val lx = lensCenter.x + lensRadius * cos(th)
            val ly = lensCenter.y + lensRadius * sin(th)
            vertices.add(Vertex3D(lx, ly, lensCenter.z)) // Base on camera body
            vertices.add(Vertex3D(lx, ly, lensCenter.z + lensDepth)) // Outer rim
            pointCloud.add(Vertex3D(lx, ly, lensCenter.z + lensDepth))
        }

        for (i in 0 until lensSegments) {
            val nextI = (i + 1) % lensSegments
            val b1 = lensStartIdx + i * 2
            val t1 = lensStartIdx + i * 2 + 1
            val b2 = lensStartIdx + nextI * 2
            val t2 = lensStartIdx + nextI * 2 + 1
            faces.add(Face3D(b1, t1, t2))
            faces.add(Face3D(b1, t2, b2))
        }

        // Shutter Button & Viewfinder dials on top plate
        val shutterIdx = vertices.size
        vertices.add(Vertex3D(-0.55f, bh + 0.12f, 0f, label = "Shutter Release"))
        vertices.add(Vertex3D(0.45f, bh + 0.08f, -0.05f, label = "ISO Dial"))
        vertices.add(Vertex3D(-0.25f, bh + 0.06f, 0.05f, label = "Hot Shoe"))

        val rawMesh = Mesh3D(
            vertices = vertices,
            faces = faces,
            pointCloud = pointCloud,
            measurements = listOf(
                Measurement3D("Body Width", 0, 1, 13.8f),
                Measurement3D("Height with Dial", 0, shutterIdx, 8.4f),
                Measurement3D("Lens Barrel Depth", 4, lensStartIdx + 1, 6.2f)
            )
        )

        return Object3DModel(
            id = 4,
            name = "Retro Rangefinder Camera",
            category = "Industrial & Optics",
            timestamp = System.currentTimeMillis() - 86400000 * 12,
            summary = "Precision mechanical 35mm rangefinder camera featuring machined magnesium alloy chassis, knurled brass dials, and multi-coated glass optics.",
            dimensions = SpatialDimensions(
                widthCm = 13.8f,
                heightCm = 8.4f,
                depthCm = 7.5f,
                volumeCm3 = 520f,
                surfaceAreaCm2 = 410f,
                estimatedWeightGrams = 680f
            ),
            geometry = GeometryInfo(
                primaryShape = "Prismatic Body with Coaxial Cylindrical Barrel",
                symmetryType = "Asymmetric Functional Layout",
                centerOfMass = "(+1.1, -0.8, +1.4) cm (Front-biased toward lens)",
                vertexCount = vertices.size,
                faceCount = faces.size,
                curvatureProfile = "Crisp 0.5mm edge fillets on top plate with cylindrical aperture rings",
                structuralIntegrityScore = 98
            ),
            material = MaterialAnalysis(
                primaryMaterial = "Machined Magnesium Alloy & Optical Glass",
                finishType = "Brushed Chrome & Vulcanite Grip",
                estimatedReflectivity = 55,
                estimatedRoughness = 20,
                metallicPercentage = 85,
                manufacturingMethod = "CNC Milling & Diamond Turning",
                durabilityNotes = "High environmental sealing with brass helical gears."
            ),
            mesh = Engine3D.normalizeAndCenter(rawMesh),
            photos = listOf(
                ScanAnglePhoto("Front View (0°)", uriString = "sample_camera_front"),
                ScanAnglePhoto("Top Plate (90°)", uriString = "sample_camera_top"),
                ScanAnglePhoto("Side Lens (45°)", uriString = "sample_camera_side")
            ),
            crossSectionNotes = "Dense internal arrangement: optical prism viewfinder beam splitter, focal-plane mechanical shutter curtain, and film transport sprocket.",
            placementAdvice = "Flat base plate equipped with standard 1/4-20 UNC tripod mount at geometric balance point."
        )
    }

    // 5. Contemporary Voronoi Sculpture
    private fun createGeometricSculpture(): Object3DModel {
        val vertices = mutableListOf<Vertex3D>()
        val faces = mutableListOf<Face3D>()
        val pointCloud = mutableListOf<Vertex3D>()

        // Mobius-like twisted parametric ribbon
        val steps = 36
        val ribbonWidth = 0.35f
        for (i in 0..steps) {
            val u = (i.toFloat() / steps) * 2f * PI.toFloat()
            val r = 0.75f + 0.25f * cos(2f * u)
            val cx = r * cos(u)
            val cy = sin(3f * u) * 0.45f
            val cz = r * sin(u)

            val normalAngle = u * 1.5f
            val nx = cos(normalAngle) * ribbonWidth
            val ny = sin(normalAngle) * ribbonWidth

            val v1 = Vertex3D(cx + nx, cy + ny, cz)
            val v2 = Vertex3D(cx - nx, cy - ny, cz)
            vertices.add(v1)
            vertices.add(v2)
            pointCloud.add(v1)
            pointCloud.add(v2)
        }

        for (i in 0 until steps) {
            val i0 = i * 2
            val i1 = i * 2 + 1
            val i2 = (i + 1) * 2
            val i3 = (i + 1) * 2 + 1
            faces.add(Face3D(i0, i1, i3))
            faces.add(Face3D(i0, i3, i2))
        }

        val rawMesh = Mesh3D(
            vertices = vertices,
            faces = faces,
            pointCloud = pointCloud,
            measurements = listOf(
                Measurement3D("Sculpture Major Span", 0, steps, 42.0f),
                Measurement3D("Twist Height Amplitude", 0, steps * 2 / 3, 28.5f),
                Measurement3D("Ribbon Cross Width", 0, 1, 8.0f)
            )
        )

        return Object3DModel(
            id = 5,
            name = "Mobius Infinity Wave",
            category = "Art & Computational Design",
            timestamp = System.currentTimeMillis() - 86400000 * 15,
            summary = "Generative 3D parametric sculpture featuring continuous non-orientable topological curvature with iridescent titanium vapor deposition.",
            dimensions = SpatialDimensions(
                widthCm = 42.0f,
                heightCm = 28.5f,
                depthCm = 42.0f,
                volumeCm3 = 3400f,
                surfaceAreaCm2 = 2800f,
                estimatedWeightGrams = 3200f
            ),
            geometry = GeometryInfo(
                primaryShape = "Topological Parametric Toroid (Mobius Twist)",
                symmetryType = "3-Fold Rotational Chirality",
                centerOfMass = "(0.0, 0.0, 0.0) cm (Void Center)",
                vertexCount = vertices.size,
                faceCount = faces.size,
                curvatureProfile = "Negative Gaussian saddle curvature with continuous C2 spline tangents",
                structuralIntegrityScore = 90
            ),
            material = MaterialAnalysis(
                primaryMaterial = "Grade 5 Titanium & Anodized Coating",
                finishType = "Iridescent Spectral Polish",
                estimatedReflectivity = 80,
                estimatedRoughness = 10,
                metallicPercentage = 100,
                manufacturingMethod = "Direct Metal Laser Sintering (DMLS)",
                durabilityNotes = "High strength-to-weight ratio; corrosion resistant in all environments."
            ),
            mesh = Engine3D.normalizeAndCenter(rawMesh),
            photos = listOf(
                ScanAnglePhoto("Isometric (45°)", uriString = "sample_sculpture_iso"),
                ScanAnglePhoto("Top View (90°)", uriString = "sample_sculpture_top")
            ),
            crossSectionNotes = "Self-supporting lattice with 3.2mm structural shell thickness and internal gyroid infill.",
            placementAdvice = "Requires 3-point magnetic or acrylic museum mount to display floating aesthetic."
        )
    }

    // 6. Precision Espresso Portafilter Group
    private fun createEspressoPortafilter(): Object3DModel {
        val vertices = mutableListOf<Vertex3D>()
        val faces = mutableListOf<Face3D>()
        val pointCloud = mutableListOf<Vertex3D>()

        // Cylindrical Filter Basket Head
        val headRadius = 0.42f
        val headHeight = 0.45f
        val segments = 16
        val headStart = vertices.size

        for (i in 0 until segments) {
            val th = (i.toFloat() / segments) * 2f * PI.toFloat()
            val hx = headRadius * cos(th)
            val hz = headRadius * sin(th)
            vertices.add(Vertex3D(hx, headHeight / 2f, hz))
            vertices.add(Vertex3D(hx, -headHeight / 2f, hz))
            pointCloud.add(Vertex3D(hx, 0f, hz))
        }

        for (i in 0 until segments) {
            val nextI = (i + 1) % segments
            val t1 = headStart + i * 2
            val b1 = headStart + i * 2 + 1
            val t2 = headStart + nextI * 2
            val b2 = headStart + nextI * 2 + 1
            faces.add(Face3D(t1, b1, b2))
            faces.add(Face3D(t1, b2, t2))
        }

        // Long Ergonomic Handle extending along -Z axis
        val handleLength = 1.1f
        val handleRadius = 0.14f
        val handleSegments = 8
        val handleStart = vertices.size

        for (i in 0 until handleSegments) {
            val th = (i.toFloat() / handleSegments) * 2f * PI.toFloat()
            val hx = handleRadius * cos(th)
            val hy = handleRadius * sin(th)
            vertices.add(Vertex3D(hx, hy, -headRadius)) // Root at basket
            vertices.add(Vertex3D(hx * 1.2f, hy * 1.2f, -headRadius - handleLength)) // Tip
        }

        for (i in 0 until handleSegments) {
            val nextI = (i + 1) % handleSegments
            val r1 = handleStart + i * 2
            val t1 = handleStart + i * 2 + 1
            val r2 = handleStart + nextI * 2
            val t2 = handleStart + nextI * 2 + 1
            faces.add(Face3D(r1, t1, t2))
            faces.add(Face3D(r1, t2, r2))
        }

        // Twin Spouts on bottom (+Y or -Y)
        val spoutIdx = vertices.size
        vertices.add(Vertex3D(-0.15f, -headHeight / 2f - 0.2f, 0.05f, label = "Left Extraction Spout"))
        vertices.add(Vertex3D(0.15f, -headHeight / 2f - 0.2f, 0.05f, label = "Right Extraction Spout"))

        val rawMesh = Mesh3D(
            vertices = vertices,
            faces = faces,
            pointCloud = pointCloud,
            measurements = listOf(
                Measurement3D("Total Length", 0, handleStart + 1, 22.5f),
                Measurement3D("Basket Outer Diameter", 0, segments, 5.8f),
                Measurement3D("Spout Clearance", 0, spoutIdx, 7.2f)
            )
        )

        return Object3DModel(
            id = 6,
            name = "E61 Brass Portafilter",
            category = "Culinary & Mechanics",
            timestamp = System.currentTimeMillis() - 86400000 * 20,
            summary = "Commercial 58mm double-spout espresso portafilter forged from heavy chrome-plated marine brass with sculpted Italian walnut wood handle.",
            dimensions = SpatialDimensions(
                widthCm = 7.8f,
                heightCm = 7.2f,
                depthCm = 22.5f,
                volumeCm3 = 380f,
                surfaceAreaCm2 = 320f,
                estimatedWeightGrams = 560f
            ),
            geometry = GeometryInfo(
                primaryShape = "Cylindrical Chamber with Cantilevered Handle",
                symmetryType = "Bilateral Extraction Plane",
                centerOfMass = "(0.0, -0.6, -4.8) cm (Weighted toward basket)",
                vertexCount = vertices.size,
                faceCount = faces.size,
                curvatureProfile = "Precision 58mm diameter tolerance with 2-ear locking bayonet flanges",
                structuralIntegrityScore = 99
            ),
            material = MaterialAnalysis(
                primaryMaterial = "Forged Brass & Chrome Plating",
                finishType = "Mirror Polish Chrome & Oiled Hardwood",
                estimatedReflectivity = 85,
                estimatedRoughness = 8,
                metallicPercentage = 75,
                manufacturingMethod = "Hot Forging & Precision Lathe Turning",
                durabilityNotes = "High thermal mass retention; withstands 9+ bar extraction pressures."
            ),
            mesh = Engine3D.normalizeAndCenter(rawMesh),
            photos = listOf(
                ScanAnglePhoto("Profile View (0°)", uriString = "sample_portafilter_side"),
                ScanAnglePhoto("Top Basket (90°)", uriString = "sample_portafilter_top")
            ),
            crossSectionNotes = "Precision perforated dispersion screen filter with dual divergent fluid channels.",
            placementAdvice = "Rests horizontally on tamping station mat or mounts directly into 58mm group head."
        )
    }
}
