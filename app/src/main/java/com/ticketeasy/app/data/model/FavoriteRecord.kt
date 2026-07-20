package com.ticketeasy.app.data.model

data class FavoriteRecord(
    val id: Long,
    val userId: Long,
    val movieKey: String,
    val movieTitle: String,
    val savedAt: String
)
