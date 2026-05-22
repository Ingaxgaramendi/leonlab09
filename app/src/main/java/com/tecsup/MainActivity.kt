package com.tecsup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tecsup.data.local.AppDatabase
import com.tecsup.data.remote.ApiClient
import com.tecsup.data.repository.PostRepository
import com.tecsup.screens.FavoritesScreen
import com.tecsup.screens.HomeScreen
import com.tecsup.screens.PostDetailScreen
import com.tecsup.viewmodel.PostViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getDatabase(this)
        val repository = PostRepository(
            ApiClient.apiService,
            database.postDao()
        )
        setContent {
            // Aplicamos el tema Material 3 para colores y estilos modernos
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel = PostViewModel(repository)
                    TecsupApp(viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecsupApp(viewModel: PostViewModel) {
    val navController = rememberNavController()
    
    // Rastreamos la ruta actual para actualizar el estado de los botones de navegación
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Tecsup Posts - Rivera",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                // Color de fondo sutil para la barra superior
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                tonalElevation = 8.dp
            ) {
                // Configuración Item Inicio
                val homeSelected = currentDestination?.hierarchy?.any { it.route == "home" } == true
                NavigationBarItem(
                    selected = homeSelected,
                    label = { Text("Inicio") },
                    onClick = {
                        navController.navigate("home") {
                            // Evita acumular pantallas en el historial
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (homeSelected) Icons.Default.Home else Icons.Outlined.Home,
                            contentDescription = "Inicio"
                        )
                    }
                )

                // Configuración Item Favoritos
                val favSelected = currentDestination?.hierarchy?.any { it.route == "favorites" } == true
                NavigationBarItem(
                    selected = favSelected,
                    label = { Text("Favoritos") },
                    onClick = {
                        navController.navigate("favorites") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (favSelected) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favoritos"
                        )
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") {
                HomeScreen(navController, viewModel)
            }
            composable(
                route = "detail/{id}",
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                    }
                )
            ) {
                val id = it.arguments?.getInt("id") ?: 0
                PostDetailScreen(id, viewModel)
            }
            composable("favorites") {
                FavoritesScreen(viewModel)
            }
        }
    }
}
