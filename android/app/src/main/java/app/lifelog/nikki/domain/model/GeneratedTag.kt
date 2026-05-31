package app.lifelog.nikki.domain.model

data class GeneratedTag(
    val name: String,
    val normalizedName: String,
    val messageIds: List<String>,
    val confidence: Double
)
