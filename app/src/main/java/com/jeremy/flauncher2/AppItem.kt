package com.jeremy.flauncher2.data

import android.content.Intent
import android.graphics.drawable.Drawable

data class AppItem(
    val label: String,
    val packageName: String,
    val icon: Drawable,
    val intent: Intent?,
    val isGame: Boolean
)
