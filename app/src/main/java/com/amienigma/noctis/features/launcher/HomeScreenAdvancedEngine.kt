package com.amienigma.noctis.features.launcher

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * HomeScreenAdvancedEngine
 * Advanced home screen management for NOCTIS launcher:
 * dynamic page creation, widget prioritization based on usage,
 * and intelligent icon arrangement.
 */
class HomeScreenAdvancedEngine {
    var pages by mutableStateOf(listOf(HomePage(0, mutableListOf())))
        private set

    private val usageStats = mutableMapOf<String, Int>()

    data class HomePage(
        val id: Int,
        val items: MutableList<HomeItem>
    )

    data class HomeItem(
        val id: String,
        val type: String, // "app", "widget", "folder"
        val packageName: String? = null,
        val priority: Float = 1f
    )

    fun addPage(): Int {
        val newId = pages.size
        pages = pages + HomePage(newId, mutableListOf())
        return newId
    }

    fun addItemToPage(pageId: Int, item: HomeItem) {
        pages = pages.map { page ->
            if (page.id == pageId) {
                page.copy(items = (page.items + item).toMutableList())
            } else page
        }
        usageStats[item.id] = (usageStats[item.id] ?: 0) + 1
    }

    fun prioritizeByUsage() {
        pages = pages.map { page ->
            val sorted = page.items.sortedByDescending { usageStats[it.id] ?: 0 }
            page.copy(items = sorted.toMutableList())
        }
    }

    fun getMostUsed(limit: Int = 5): List<HomeItem> {
        return usageStats.entries
            .sortedByDescending { it.value }
            .take(limit)
            .mapNotNull { entry ->
                pages.flatMap { it.items }.find { it.id == entry.key }
            }
    }

    fun removeEmptyPages() {
        pages = pages.filter { it.items.isNotEmpty() || it.id == 0 }
    }

    fun exportLayout(): List<Map<String, Any>> {
        return pages.map { page ->
            mapOf(
                "id" to page.id,
                "items" to page.items.map { item ->
                    mapOf(
                        "id" to item.id,
                        "type" to item.type,
                        "packageName" to (item.packageName ?: ""),
                        "priority" to item.priority
                    )
                }
            )
        }
    }

    fun loadLayout(data: List<Map<String, Any>>) {
        // Simplified load
        pages = data.mapIndexed { index, map ->
            HomePage(index, mutableListOf())
        }
    }
}
