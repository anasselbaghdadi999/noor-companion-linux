package com.example.core

/**
 * Minimal stderr logger for operations that must not crash the UI but whose
 * failures would otherwise disappear inside `runCatching`.
 *
 * Keep messages short and free of user data: this is diagnostic output, not an
 * error-reporting service.
 */
object NourLog {
    fun warn(scope: String, error: Throwable) {
        val detail = error.message?.takeIf { it.isNotBlank() }
            ?: error.javaClass.simpleName
        System.err.println("[nour] $scope failed: $detail")
    }

    fun warn(scope: String, message: String) {
        System.err.println("[nour] $scope: $message")
    }
}
