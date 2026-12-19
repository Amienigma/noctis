package com.amienigma.noctis.features.launcher

/**
 * HomeScreenLayoutEngine - Advanced home screen layout and widget management for NOCTIS
 * Handles grid layouts, widget positioning, snapping, animations, and state persistence.
 */
class HomeScreenLayoutEngine(
    private var columns: Int = 4,
    private var rows: Int = 6,
    private var cellSize: Int = 100
) {
    private val widgets = mutableMapOf<String, WidgetPosition>()
    private val layoutHistory = mutableListOf<LayoutState>()
    private var currentScale = 1.0f
    private var snapEnabled = true
    private var animationDuration = 300L

    data class WidgetPosition(
        val id: String,
        var x: Int,
        var y: Int,
        var width: Int,
        var height: Int,
        var pinned: Boolean = false
    )

    data class LayoutState(
        val widgets: Map<String, WidgetPosition>,
        val timestamp: Long = System.currentTimeMillis()
    )

    fun initialize() {
        addWidget("clock", 0, 0, 2, 1)
        addWidget("weather", 2, 0, 2, 1)
        addWidget("search", 0, 1, 4, 1)
        saveState()
    }

    fun addWidget(id: String, x: Int, y: Int, width: Int, height: Int) {
        val pos = WidgetPosition(id, x, y, width, height)
        widgets[id] = pos
        if (snapEnabled) snapToGrid(pos)
        saveState()
    }

    fun moveWidget(id: String, newX: Int, newY: Int) {
        widgets[id]?.let { widget ->
            widget.x = newX
            widget.y = newY
            if (snapEnabled) snapToGrid(widget)
            saveState()
        }
    }

    fun resizeWidget(id: String, newWidth: Int, newHeight: Int) {
        widgets[id]?.let { widget ->
            widget.width = newWidth.coerceIn(1, columns)
            widget.height = newHeight.coerceIn(1, rows)
            saveState()
        }
    }

    fun removeWidget(id: String) {
        widgets.remove(id)
        saveState()
    }

    fun snapToGrid(widget: WidgetPosition) {
        widget.x = (widget.x / cellSize) * cellSize
        widget.y = (widget.y / cellSize) * cellSize
    }

    fun setColumns(cols: Int) {
        columns = cols.coerceIn(2, 8)
        reflowLayout()
    }

    fun setRows(r: Int) {
        rows = r.coerceIn(3, 10)
        reflowLayout()
    }

    fun reflowLayout() {
        var currentX = 0
        var currentY = 0
        widgets.values.forEach { widget ->
            if (currentX + widget.width > columns) {
                currentX = 0
                currentY += widget.height
            }
            widget.x = currentX
            widget.y = currentY
            currentX += widget.width
        }
        saveState()
    }

    fun getWidgetAt(x: Int, y: Int): String? {
        return widgets.entries.find { (_, pos) ->
            x >= pos.x && x < pos.x + pos.width &&
            y >= pos.y && y < pos.y + pos.height
        }?.key
    }

    fun saveState() {
        layoutHistory.add(LayoutState(widgets.mapValues { it.value.copy() }))
        if (layoutHistory.size > 20) layoutHistory.removeAt(0)
    }

    fun undo() {
        if (layoutHistory.size > 1) {
            layoutHistory.removeAt(layoutHistory.lastIndex)
            val prev = layoutHistory.last()
            widgets.clear()
            widgets.putAll(prev.widgets)
        }
    }

    fun getLayoutSummary(): String {
        return widgets.entries.joinToString("\n") { (id, pos) ->
            "\$id at (\${pos.x}, \${pos.y}) size \${pos.width}x\${pos.height}"
        }
    }

    fun exportLayout(): String {
        return widgets.map { (id, pos) ->
            "\$id:\${pos.x}:\${pos.y}:\${pos.width}:\${pos.height}"
        }.joinToString("|")
    }

    fun importLayout(data: String) {
        widgets.clear()
        data.split("|").forEach { part ->
            val bits = part.split(":")
            if (bits.size == 5) {
                addWidget(bits[0], bits[1].toInt(), bits[2].toInt(), bits[3].toInt(), bits[4].toInt())
            }
        }
    }

    fun setSnapEnabled(enabled: Boolean) {
        snapEnabled = enabled
    }

    fun getStatistics(): Map<String, Any> {
        return mapOf(
            "widgetCount" to widgets.size,
            "columns" to columns,
            "rows" to rows,
            "historySize" to layoutHistory.size,
            "snapEnabled" to snapEnabled
        )
    }

    fun animateMove(id: String, targetX: Int, targetY: Int) {
        moveWidget(id, targetX, targetY)
    }

    fun pinWidget(id: String) {
        widgets[id]?.pinned = true
    }

    fun unpinWidget(id: String) {
        widgets[id]?.pinned = false
    }

    fun getPinnedWidgets(): List<String> {
        return widgets.filter { it.value.pinned }.keys.toList()
    }

    fun clearLayout() {
        widgets.clear()
        saveState()
    }

    fun optimizeLayout() {
        reflowLayout()
    }

    companion object {
        fun createDefault(): HomeScreenLayoutEngine {
            val engine = HomeScreenLayoutEngine()
            engine.initialize()
            return engine
        }
    }
}
