package app.lifelog.nikki.domain.model

data class PromptProfile(
    val id: String,
    val name: String,
    val description: String
)

object PromptProfiles {
    val ChatFriendlyDefault = PromptProfile(
        id = PromptProfileId.CHAT_FRIENDLY_DEFAULT,
        name = "フレンドリー",
        description = "短く自然に受け止めて、軽く会話を返します。"
    )

    val ChatCalmListener = PromptProfile(
        id = PromptProfileId.CHAT_CALM_LISTENER,
        name = "静かに聞く",
        description = "助言を急がず、落ち着いて気持ちや出来事を受け止めます。"
    )

    val ChatPlayfulSpark = PromptProfile(
        id = PromptProfileId.CHAT_PLAYFUL_SPARK,
        name = "軽く楽しく",
        description = "日常の小ネタを少し明るく拾って、続けやすい返答をします。"
    )

    val ChatProfiles = listOf(
        ChatFriendlyDefault,
        ChatCalmListener,
        ChatPlayfulSpark
    )

    fun findChatProfile(id: String): PromptProfile =
        ChatProfiles.firstOrNull { it.id == id } ?: ChatFriendlyDefault
}
