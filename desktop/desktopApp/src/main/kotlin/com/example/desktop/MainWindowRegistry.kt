package com.example.desktop

import java.awt.Frame

/**
 * The island is a second window, so it needs a way to bring the main window forward
 * when one of its actions navigates. Kept deliberately small instead of threading
 * window callbacks through every screen.
 */
object MainWindowRegistry {
    var window: java.awt.Window? = null

    /** Asks the main window to become visible again (it may be hidden to run in the background). */
    var onRequestShow: (() -> Unit)? = null

    fun reveal() {
        onRequestShow?.invoke()
        val target = window ?: return
        runCatching {
            if (target is Frame) {
                target.extendedState = Frame.NORMAL
            }
            target.isVisible = true
            target.toFront()
            target.requestFocus()
        }
    }
}
