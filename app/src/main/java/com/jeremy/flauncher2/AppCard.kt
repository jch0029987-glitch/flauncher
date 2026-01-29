package com.jeremy.flauncher2.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.tv.material3.*
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.jeremy.flauncher2.data.AppItem

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AppCard(app: AppItem) {
    val context = LocalContext.current
    
    Surface(
        onClick = { 
            app.intent?.let { context.startActivity(it) }
        },
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.12f),
        glow = ClickableSurfaceDefaults.glow(
            focusedGlow = Glow(
                elevationColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                elevation = 12.dp
            )
        ),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
        modifier = Modifier.aspectRatio(16f / 9f) // Professional TV aspect ratio
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = rememberDrawablePainter(app.icon),
                    contentDescription = app.label,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1
                )
            }
        }
    }
}
