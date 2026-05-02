package com.cropguard.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a cached user profile and statistics.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val phone: String?,
    val totalScans: Int,
    val healthyScans: Int,
    val diseasedScans: Int,
    val warningScans: Int,
    val farmName: String? = null,
    val farmLocation: String? = null,
    val cropTypesGrown: String? = null,
    val avatarUri: String? = null
)

