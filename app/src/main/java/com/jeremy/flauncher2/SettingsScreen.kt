package com.jeremy.flauncher2.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.tv.material3.*
import com.jeremy.flauncher2.viewmodel.LauncherViewModel
import com.jeremy.flauncher2.utils.UpdateManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.net.URL

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SettingsScreen(vm: LauncherViewModel, onBack: () -> Unit) {
    val allApps by vm.allApps.collectAsState()
    val hidden by vm.hiddenPackages.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current // Fix: Resolved unresolved Application reference
    var status by remember { mutableStateOf("Ready") }

    BackHandler { onBack() }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(48.dp)) {
        item {
            Text("Developer Tools", style = MaterialTheme.typography.headlineSmall)
            
            ListItem(
                selected = false,
                onClick = {
                    scope.launch(Dispatchers.IO) {
                        try {
                            status = "Checking..."
                            val json = URL("http://YOUR_IP:8080/version.json").readText()
                            val meta = JSONObject(json)
                            
                            // Fix: Resolved File constructor ambiguity
                            val cacheDir: File = context.externalCacheDir ?: context.cacheDir
                            val file = File(cacheDir, "update.apk") 
                            
                            URL(meta.getString("url")).openStream().use { input ->
                                file.outputStream().use { output -> input.copyTo(output) }
                            }

                            if (UpdateManager.verifyChecksum(file, meta.getString("sha256"))) {
                                UpdateManager.install(context, file)
                            } else { status = "Hash Mismatch!" }
                        } catch (e: Exception) { status = "Error: ${e.message}" }
                    }
                },
                headlineContent = { Text("Push Debug Update") },
                supportingContent = { Text(status) },
                trailingContent = { Icon(Icons.Default.Refresh, null) }
            )
        }

        item { Spacer(Modifier.height(24.dp)) }

        items(allApps) { app ->
            ListItem(
                selected = false,
                onClick = { vm.toggleHide(app.packageName) },
                headlineContent = { Text(app.label) },
                trailingContent = {
                    Checkbox(checked = hidden.contains(app.packageName), onCheckedChange = null)
                }
            )
        }
    }
}
