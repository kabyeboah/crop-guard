package com.cropguard.ai.domain.model

/**
 * Domain model representing fine-grained notification settings.
 */
data class NotificationSettings(
    val alertsEnabled: Boolean,
    val marketingEnabled: Boolean
)

