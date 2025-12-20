package com.abnuj.newsapp.counterService

/**
 * Immutable UI state representing the complete state of our screen.
 *
 * WHY THIS EXISTS:
 * - Single source of truth for UI
 * - Immutable data prevents accidental mutations
 * - Easy to test and reason about
 * - Survives configuration changes when held by ViewModel
 */
data class CounterUiState(
    val count: Int = 0,
    val timeInSeconds: Int = 0,
    val isServiceRunning: Boolean = false,
    val showTimeUpDialog: Boolean = false
) {
    // Computed property for display formatting
    val formattedTime: String get() = "${timeInSeconds}s"
}