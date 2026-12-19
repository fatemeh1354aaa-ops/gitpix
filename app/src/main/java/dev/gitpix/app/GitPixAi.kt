package dev.gitpix.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitPixAiMessage(val role: String, val content: String)

class GitPixAi {
    private val endpoint = "https://gitpix-ai.fatemehbehoftadeh344.workers.dev"

    fun reply(history: List<GitPixAiMessage>, accessToken: String): String {
        require(accessToken.isNotBlank()) { "ابتدا وارد حساب GitPix شو." }
        val messages = JSONArray()
        history.takeLast(12).forEach { item ->
            messages.put(JSONObject().put("role", item.role).put("content", item.content))
        }
        val body = JSONObject().put("messages", messages)
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 90000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        }
        try {
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = try { JSONObject(response) } catch (_: Exception) { JSONObject() }
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException(json.optString("error").ifBlank { "خطای دستیار هوشمند: ${connection.responseCode}" })
            }
            return json.optString("answer").ifBlank { "پاسخی دریافت نشد." }
        } finally {
            connection.disconnect()
        }
    }
}
