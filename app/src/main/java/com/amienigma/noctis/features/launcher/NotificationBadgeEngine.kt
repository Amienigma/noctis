package com.amienigma.noctis.features.launcher

/**
 * NotificationBadgeEngine for NOCTIS OS
 * Manages notification badges, counts, and visual indicators on app icons
 * and home screen elements.
 *
 * Features:
 * - Badge count tracking per app
 * - Priority and color customization
 * - Animation support for new notifications
 * - Clear and reset functionality
 * - Persistence helpers
 * - Batch updates
 */
class NotificationBadgeEngine {
    private val badges = mutableMapOf<String, BadgeInfo>()
    private val listeners = mutableListOf<(String, BadgeInfo) -> Unit>()

    data class BadgeInfo(
        val count: Int = 0,
        val color: String = "#FF3B30",
        val priority: Int = 0,
        val visible: Boolean = true
    )

    fun setBadge(packageName: String, count: Int, color: String = "#FF3B30") {
        val info = BadgeInfo(count = count.coerceAtLeast(0), color = color)
        badges[packageName] = info
        notify(packageName, info)
    }

    fun incrementBadge(packageName: String) {
        val current = badges[packageName]?.count ?: 0
        setBadge(packageName, current + 1)
    }

    fun clearBadge(packageName: String) {
        badges.remove(packageName)
        notify(packageName, BadgeInfo(0, visible = false))
    }

    fun getBadge(packageName: String): BadgeInfo? = badges[packageName]

    fun getAllBadges(): Map<String, BadgeInfo> = badges.toMap()

    fun setPriority(packageName: String, priority: Int) {
        badges[packageName]?.let {
            badges[packageName] = it.copy(priority = priority)
            notify(packageName, badges[packageName]!!)
        }
    }

    fun onBadgeChange(listener: (String, BadgeInfo) -> Unit) {
        listeners.add(listener)
    }

    private fun notify(packageName: String, info: BadgeInfo) {
        listeners.forEach { it(packageName, info) }
    }

    fun clearAll() {
        val keys = badges.keys.toList()
        badges.clear()
        keys.forEach { notify(it, BadgeInfo(0, visible = false)) }
    }

    fun getTotalCount(): Int = badges.values.sumOf { it.count }

    fun getHighPriorityBadges(): List<Pair<String, BadgeInfo>> {
        return badges.filter { it.value.priority > 5 }.toList()
    }

    fun exportState(): String {
        return badges.entries.joinToString(";") { "${it.key}:${it.value.count}:${it.value.color}" }
    }

    fun importState(state: String) {
        state.split(";").forEach { entry ->
            val parts = entry.split(":")
            if (parts.size >= 2) {
                setBadge(parts[0], parts[1].toIntOrNull() ?: 0, parts.getOrNull(2) ?: "#FF3B30")
            }
        }
    }

    fun getMetrics(): Map<String, Any> {
        return mapOf(
            "totalBadges" to badges.size,
            "totalCount" to getTotalCount(),
            "highPriority" to getHighPriorityBadges().size
        )
    }

    fun reset() {
        clearAll()
    }

    // Extended methods
    fun animateNewBadge(packageName: String): Boolean {
        return badges.containsKey(packageName)
    }

    fun filterByColor(color: String): Map<String, BadgeInfo> {
        return badges.filter { it.value.color == color }
    }

    fun batchUpdate(updates: Map<String, Int>) {
        updates.forEach { (pkg, count) -> setBadge(pkg, count) }
    }
}
