package app.lifelog.nikki.domain.model

import java.time.Instant

data class AiChatReply(
    val id: String,
    val text: String,
    val createdAt: Instant
)
