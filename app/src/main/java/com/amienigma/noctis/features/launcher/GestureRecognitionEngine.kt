package com.amienigma.noctis.features.launcher

/**
 * GestureRecognitionEngine for NOCTIS OS
 * Recognizes custom launcher gestures for quick actions, app launching, and navigation.
 */
class GestureRecognitionEngine {
    private val gestureMap = mutableMapOf<String, () -> Unit>()
    private var lastGesture: String? = null
    private var gestureCount = 0

    fun registerGesture(name: String, action: () -> Unit) {
        gestureMap[name] = action
    }

    fun recognize(gestureType: String): Boolean {
        val action = gestureMap[gestureType]
        if (action != null) {
            action()
            lastGesture = gestureType
            gestureCount++
            return true
        }
        return false
    }

    fun getLastGesture(): String? = lastGesture

    fun getGestureCount(): Int = gestureCount

    fun clearGestures() {
        gestureMap.clear()
        lastGesture = null
    }

    // Built-in gestures
    fun setupDefaults() {
        registerGesture("swipe_up") { println("Open app drawer") }
        registerGesture("swipe_down") { println("Open notifications") }
        registerGesture("double_tap") { println("Lock screen") }
        registerGesture("pinch") { println("Toggle multiwindow") }
    }

    fun getAvailableGestures(): List<String> = gestureMap.keys.toList()
}

fun createGestureEngine(): GestureRecognitionEngine {
    val engine = GestureRecognitionEngine()
    engine.setupDefaults()
    return engine
}
