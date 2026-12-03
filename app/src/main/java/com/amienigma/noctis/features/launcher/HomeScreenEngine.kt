package com.amienigma.noctis.features.launcher

/**
 * HomeScreenEngine for Noctis Launcher
 * Manages home screen layouts, widgets, and page navigation.
 * 2026-12-02 daily code addition.
 */
class HomeScreenEngine {
    private var pages = mutableListOf<List<Any>>()
    private var currentPage = 0

    fun addPage(items: List<Any>) {
        pages.add(items)
    }

    fun setCurrentPage(index: Int) {
        if (index in pages.indices) {
            currentPage = index
        }
    }

    fun getCurrentPage(): List<Any> {
        return if (pages.isEmpty()) emptyList() else pages[currentPage]
    }

    fun getPageCount(): Int = pages.size

    fun clear() {
        pages.clear()
        currentPage = 0
    }

    fun exportLayout(): List<List<Any>> = pages
}
