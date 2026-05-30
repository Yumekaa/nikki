package app.lifelog.nikki.presentation.chat

data class TodayChatMessageUi(
    val id: String,
    val role: TodayChatMessageRole,
    val text: String
)

enum class TodayChatMessageRole {
    User,
    Assistant
}
