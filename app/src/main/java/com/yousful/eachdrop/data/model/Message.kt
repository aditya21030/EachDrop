package com.yousful.eachdrop.data.model

data class Message(
    val messageId: String = "",
    val text: String = "",
    val senderId: String = "",
    val timestamp: Long = 0L
)
