package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.Object3DDetailScreen
import com.example.ui.screens.ScannerCaptureScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.Object3DViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: Object3DViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}

const val ROUTE_GALLERY = "gallery"
const val ROUTE_SCANNER = "scanner"
const val ROUTE_DETAIL = "detail/{objectId}"

@Composable
fun AppNavigation(viewModel: Object3DViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ROUTE_GALLERY
    ) {
        composable(ROUTE_GALLERY) {
            GalleryScreen(
                viewModel = viewModel,
                onNavigateToScan = {
                    navController.navigate(ROUTE_SCANNER)
                },
                onNavigateToDetail = { objectId ->
                    navController.navigate("detail/$objectId")
                }
            )
        }

        composable(ROUTE_SCANNER) {
            ScannerCaptureScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onAnalysisComplete = { newId ->
                    navController.navigate("detail/$newId") {
                        popUpTo(ROUTE_GALLERY)
                    }
                }
            )
        }

        composable(
            route = ROUTE_DETAIL,
            arguments = listOf(navArgument("objectId") { type = NavType.LongType })
        ) { backStackEntry ->
            val objectId = backStackEntry.arguments?.getLong("objectId") ?: 0L
            Object3DDetailScreen(
                objectId = objectId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
