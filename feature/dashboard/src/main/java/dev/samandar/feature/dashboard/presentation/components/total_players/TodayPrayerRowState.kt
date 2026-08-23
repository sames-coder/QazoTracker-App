package dev.samandar.feature.dashboard.presentation.components.total_players

import dev.samandar.core.model.NamozType

data class TodayPrayerRowState(
    val namozType: NamozType,
    val displayName: String,
    val emoji: String,
    val isCompletedToday: Boolean,
    val isCurrentPrayer: Boolean = false,
)