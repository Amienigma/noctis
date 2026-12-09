package com.amienigma.noctis.features.launcher

/**
 * AdvancedAppDrawerEngine for NOCTIS OS
 * Enhanced app drawer with predictive search, smart folders, and usage analytics.
 */
class AdvancedAppDrawerEngine {
    private val apps = mutableListOf<AppInfo>()
    private var sortMode = SortMode.ALPHABETICAL
    private var searchQuery = ""
    private val usage = mutableMapOf<String, Int>()

    data class AppInfo(val packageName: String, val label: String, val icon: Any? = null, val category: String = "other")

    enum class SortMode { ALPHABETICAL, RECENT, FREQUENCY, CATEGORY }

    fun addApp(app: AppInfo) {
        if (!apps.any { it.packageName == app.packageName }) {
            apps.add(app)
            usage[app.packageName] = 0
        }
    }

    fun recordUsage(packageName: String) {
        usage[packageName] = (usage[packageName] ?: 0) + 1
    }

    fun setSortMode(mode: SortMode) {
        sortMode = mode
    }

    fun setSearchQuery(query: String) {
        searchQuery = query.lowercase()
    }

    fun getFilteredApps(): List<AppInfo> {
        var filtered = apps.filter { it.label.lowercase().contains(searchQuery) }
        filtered = when (sortMode) {
            SortMode.ALPHABETICAL -> filtered.sortedBy { it.label }
            SortMode.RECENT -> filtered.reversed()
            SortMode.FREQUENCY -> filtered.sortedByDescending { usage[it.packageName] ?: 0 }
            SortMode.CATEGORY -> filtered.sortedBy { it.category }
        }
        return filtered
    }

    fun getSmartSuggestions(): List<AppInfo> {
        return apps.sortedByDescending { usage[it.packageName] ?: 0 }.take(5)
    }

    fun getCategories(): List<String> {
        return apps.map { it.category }.distinct().sorted()
    }

    fun searchApps(query: String): List<AppInfo> {
        setSearchQuery(query)
        return getFilteredApps()
    }

    fun getAppCount(): Int = apps.size

    fun clearSearch() {
        searchQuery = ""
    }

    fun exportAppList(): String {
        return apps.joinToString("\n") { "${it.label} (${it.packageName}) - uses: ${usage[it.packageName]}" }
    }

    fun reset() {
        apps.clear()
        usage.clear()
        sortMode = SortMode.ALPHABETICAL
        searchQuery = ""
    }
}
