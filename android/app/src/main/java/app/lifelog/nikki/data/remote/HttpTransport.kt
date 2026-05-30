package app.lifelog.nikki.data.remote

data class HttpResponse(
    val statusCode: Int,
    val body: String
)

interface HttpTransport {
    suspend fun postJson(
        url: String,
        body: String
    ): HttpResponse
}
