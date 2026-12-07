package com.apporganiser

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apporganiser.data.AppEntry
import com.apporganiser.data.MyAppsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OrganiserViewModel(application: Application) : AndroidViewModel(application) {

    private val store = MyAppsStore(application)
    private var refreshJob: Job? = null
    private var installedJob: Job? = null

    /** Your list. Loaded from saved data, so it shows immediately. */
    var mine by mutableStateOf(store.load().sortedBy { it.label.lowercase() })
        private set

    /** Every launchable app. Only loaded when the picker is opened. */
    var installed by mutableStateOf<List<AppEntry>>(emptyList())
        private set

    var installedLoading by mutableStateOf(false)
        private set

    /** Quick background check: drops uninstalled apps and refreshes names. Only touches your few apps. */
    fun refreshMine() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val current = mine
            val updated = withContext(Dispatchers.IO) {
                val pm = getApplication<Application>().packageManager
                current.mapNotNull { app ->
                    try {
                        if (pm.getLaunchIntentForPackage(app.packageName) == null) return@mapNotNull null
                        val info = pm.getApplicationInfo(app.packageName, 0)
                        AppEntry(app.packageName, pm.getApplicationLabel(info).toString())
                    } catch (e: Exception) {
                        null
                    }
                }.sortedBy { it.label.lowercase() }
            }
            if (updated != current) {
                mine = updated
                store.save(updated)
            }
        }
    }

    /** Builds the full app list for the picker. */
    fun loadInstalled() {
        installedJob?.cancel()
        installedJob = viewModelScope.launch {
            installedLoading = true
            installed = withContext(Dispatchers.IO) {
                val context = getApplication<Application>()
                val pm = context.packageManager
                val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
                    .distinctBy { it.activityInfo.packageName }
                    .filter { it.activityInfo.packageName != context.packageName }
                    .map { AppEntry(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
                    .sortedBy { it.label.lowercase() }
            }
            installedLoading = false
        }
    }

    fun saveMine(packages: Set<String>) {
        val chosen = installed.filter { it.packageName in packages }
        // Keep any already-listed app the picker didn't return (shouldn't happen, but never lose one).
        val kept = mine.filter { it.packageName in packages && chosen.none { c -> c.packageName == it.packageName } }
        mine = (chosen + kept).sortedBy { it.label.lowercase() }
        store.save(mine)
    }

    fun remove(pkg: String) {
        mine = mine.filterNot { it.packageName == pkg }
        store.save(mine)
    }
}
