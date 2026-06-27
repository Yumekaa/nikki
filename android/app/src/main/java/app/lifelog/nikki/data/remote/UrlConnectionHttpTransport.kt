package app.lifelog.nikki.data.remote

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UrlConnectionHttpTransport : HttpTransport {
    override suspend fun postJson(
        url: String,
        body: String
    ): HttpResponse = withContext(Dispatchers.IO) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECTION_TIMEOUT_MILLIS
            readTimeout = READ_TIMEOUT_MILLIS
            doOutput = true
            setRequestProperty("content-type", "application/json")
            setRequestProperty("accept", "application/json")
        }

        try {
            connection.outputStream.use { outputStream ->
                outputStream.write(body.toByteArray(Charsets.UTF_8))
            }

            val responseBody = if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    .orEmpty()
            }

            HttpResponse(
                statusCode = connection.responseCode,
                body = responseBody
            )
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val CONNECTION_TIMEOUT_MILLIS = 10_000
        const val READ_TIMEOUT_MILLIS = 100_000
    }
}
