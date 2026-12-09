package com.example.desktop

import java.awt.Frame

/**
 * The island is a second window, so it needs a way to bring the main window forward
 * when one of its actions navigates. Kept deliberately small instead of threading
 * window callbacks through every screen.
 */
object MainWindowRegistry {
    var window: java.awt.Window? = null

    fun reveal() {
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
