package com.jeremy.flauncher2.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.tv.material3.*
import com.jeremy.flauncher2.viewmodel.LauncherViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: LauncherViewModel,
    onOpenSettings: () -> Unit
) {
    val allApps by vm.allApps.collectAsState()
    val hiddenByPkg by vm.hiddenPackages.collectAsState()

    val categories = listOf("All Apps", "Games", "Settings")
    var selectedCategory by remember { mutableStateOf("All Apps") }

    var time by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            delay(1000L)
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // SIDEBAR
        Column(
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "FLauncher",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(20.dp))

            categories.forEach { category ->
                val isSelected = selectedCategory == category

                Surface(
                    selected = isSelected,
                    onClick = {
                        if (category == "Settings") {
                            onOpenSettings()
                        } else {
                            selectedCategory = category
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = SelectableSurfaceDefaults.shape(
                        shape = RoundedCornerShape(12.dp)
                    ),
                    colors = SelectableSurfaceDefaults.colors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        pressedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    scale = SelectableSurfaceDefaults.scale(
                        focusedScale = 1.08f,
                        pressedScale = 0.98f
                    )
                ) {
                    Text(
                        text = category,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .fillMaxWidth(),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }

        // MAIN CONTENT AREA
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedCategory,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = time,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.Gray
                )
            }

            Spacer(Modifier.height(30.dp))

            val filteredApps = remember(allApps, hiddenByPkg, selectedCategory) {
                allApps.filter { app ->
                    app.packageName !in hiddenByPkg &&
                            when (selectedCategory) {
                                "Games" -> app.isGame
                                else -> true
                            }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = filteredApps,
                    key = { it.packageName }
                ) { app ->
                    AppCard(app)  // ← assuming you have this composable defined elsewhere
                }
            }
        }
    }
}