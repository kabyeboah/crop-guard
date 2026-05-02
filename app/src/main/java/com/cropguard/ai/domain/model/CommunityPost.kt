package com.cropguard.ai.domain.model

/**
 * Local-first community feed item (Room + optional future sync).
 */
data class CommunityPost(
    val id: String,
    val author: String,
    val title: String,
    val body: String,
    val tag: String,
)
