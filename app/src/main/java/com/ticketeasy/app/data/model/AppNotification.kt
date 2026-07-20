package com.ticketeasy.app.data.model

data class AppNotification(
    val id: Long,
    val userId: Long,
    val title: String,
    val message: String,
    val ticketId: String?,
    val isRead: Boolean,
    val createdAt: String
)
