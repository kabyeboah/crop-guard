package com.cropguard.ai.presentation.theme

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Project-wide accessibility constants and modifiers.
 * Use on clickable areas that would otherwise be smaller than [MinTouchTargetDp] (e.g. icon-only rows).
 * Does not replace string resources for labels — always set [contentDescription] for screen readers.
 */
object CropGuardAccessibility {
    const val MinTouchTargetDp = 48
}

/**
 * Ensures interactive targets meet minimum touch size without breaking full-width buttons
 * (uses [Modifier.defaultMinSize], not a fixed [Modifier.size]).
 */
fun Modifier.minimumTouchTarget(): Modifier = defaultMinSize(
    minWidth = CropGuardAccessibility.MinTouchTargetDp.dp,
    minHeight = CropGuardAccessibility.MinTouchTargetDp.dp
)

/**
 * Marks a composable as a button for TalkBack / accessibility services when it is not a Material [Button].
 */
fun Modifier.accessibleButton(description: String): Modifier = semantics(mergeDescendants = true) {
    this.contentDescription = description
    this.role = Role.Button
}
