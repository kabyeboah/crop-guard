package com.cropguard.ai.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "treatment_completions",
    primaryKeys = ["userId", "scanId"],
)
data class TreatmentCompletionEntity(
    val userId: String,
    val scanId: Long,
    val completed: Boolean,
)
