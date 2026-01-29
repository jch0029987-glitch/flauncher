package com.jeremy.flauncher2.viewmodel

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jeremy.flauncher2.data.AppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val pm = application.packageManager
    private val prefs = application.getSharedPreferences("flauncher_prefs", Context.MODE_PRIVATE)

    private val _allApps = MutableStateFlow<List<AppItem>>(emptyList())
    val allApps = _allApps.asStateFlow()

    private val _hiddenPackages = MutableStateFlow(
        prefs.getStringSet("hidden", emptySet()) ?: emptySet()
    )
    val hiddenPackages = _hiddenPackages.asStateFlow()

    init { loadApps() }

    fun loadApps() {
        viewModelScope.launch {
            val appsList = withContext(Dispatchers.IO) {
                pm.getInstalledApplications(PackageManager.GET_META_DATA).mapNotNull { info ->
                    val launchIntent = pm.getLeanbackLaunchIntentForPackage(info.packageName)
                        ?: pm.getLaunchIntentForPackage(info.packageName)

                    if (launchIntent == null) return@mapNotNull null

                    val isGame = (info.flags and ApplicationInfo.FLAG_IS_GAME != 0) ||
                                 (info.category == ApplicationInfo.CATEGORY_GAME)

                    AppItem(
                        label = info.loadLabel(pm).toString(),
                        packageName = info.packageName,
                        icon = info.loadIcon(pm),
                        intent = launchIntent,
                        isGame = isGame // Fix: Resolved missing isGame parameter
                    )
                }.sortedBy { it.label.lowercase() }
            }
            _allApps.value = appsList
        }
    }

    fun toggleHide(pkg: String) {
        val next = _hiddenPackages.value.toMutableSet().apply {
            if (contains(pkg)) remove(pkg) else add(pkg)
        }
        _hiddenPackages.value = next
        prefs.edit().putStringSet("hidden", next).apply()
    }
}
