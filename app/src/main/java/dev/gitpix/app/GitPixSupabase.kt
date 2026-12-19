package dev.gitpix.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class GitPixCloudProject(
    val id: String,
    val name: String,
    val slug: String,
    val description: String
)

data class GitPixCloudFile(
    val id: String,
    val projectId: String,
    val path: String,
    val language: String,
    val content: String
)

object GitPixSession {
    var accessToken: String?
        get() = GitPixSession.accessToken
        private set(value) { GitPixSession.update(value, GitPixSession.userId) }
    var userId: String?
        get() = GitPixSession.userId
        private set(value) { GitPixSession.update(GitPixSession.accessToken, value) }

    fun update(token: String?, id: String?) { accessToken = token; userId = id }
    fun clear() { accessToken = null; userId = null }
}

class GitPixSupabase {
    private val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val apiKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY

    var accessToken: String? = null
        private set
    var userId: String? = null
        private set

    private fun request(
        path: String,
        method: String = "GET",
        body: JSONObject? = null,
        token: String? = accessToken,
        prefer: String? = null
    ): String {
        val connection = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 15000
            setRequestProperty("apikey", apiKey)
            setRequestProperty("Authorization", "Bearer ${token ?: apiKey}")
            setRequestProperty("Content-Type", "application/json")
            if (prefer != null) setRequestProperty("Prefer", prefer)
            if (body != null) {
                doOutput = true
                outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
        }
        try {
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (connection.responseCode !in 200..299) {
                val message = try {
                    val error = JSONObject(response)
                    error.optString("message").ifBlank { error.optString("msg") }.ifBlank { error.optString("details") }
                } catch (_: Exception) { response }
                throw IllegalStateException(message.ifBlank { "خطای ارتباط با سرور (${connection.responseCode})" })
            }
            return response
        } finally {
            connection.disconnect()
        }
    }

    fun signOut() {
        GitPixSession.clear()
    }

    fun signIn(email: String, password: String) {
        val data = JSONObject().put("email", email).put("password", password)
        val result = JSONObject(request("/auth/v1/token?grant_type=password", "POST", data, token = null))
        accessToken = result.getString("access_token")
        userId = result.getJSONObject("user").getString("id")
    }

    fun signUp(email: String, password: String) {
        val data = JSONObject().put("email", email).put("password", password)
        val result = JSONObject(request("/auth/v1/signup", "POST", data, token = null))
        val token = result.optString("access_token")
        if (token.isNotBlank()) {
            accessToken = token
            userId = result.optJSONObject("user")?.optString("id")
        }
    }

    fun listProjects(): List<GitPixCloudProject> {
        val response = request("/rest/v1/gitpix_projects?select=id,name,slug,description&order=created_at.desc")
        val array = JSONArray(response)
        return (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            GitPixCloudProject(item.getString("id"), item.getString("name"), item.getString("slug"), item.optString("description"))
        }
    }

    fun createProject(name: String, description: String): GitPixCloudProject {
        val owner = userId ?: error("ابتدا وارد حساب شو.")
        val slug = name.lowercase()
            .replace(Regex("[^a-z0-9_-]+"), "-")
            .trim('-')
            .take(63)
            .let { if (it.length < 2) "project-${System.currentTimeMillis()}" else it }
        val body = JSONObject()
            .put("owner_id", owner)
            .put("name", name)
            .put("slug", slug)
            .put("description", description)
            .put("visibility", "private")
        val response = JSONArray(request(
            "/rest/v1/gitpix_projects?select=id,name,slug,description",
            "POST",
            body,
            prefer = "return=representation"
        ))
        val item = response.getJSONObject(0)
        return GitPixCloudProject(item.getString("id"), item.getString("name"), item.getString("slug"), item.optString("description"))
    }

    fun listFiles(projectId: String): List<GitPixCloudFile> {
        val encodedId = URLEncoder.encode(projectId, "UTF-8")
        val response = request("/rest/v1/gitpix_files?select=id,project_id,path,language,content&project_id=eq.$encodedId&order=path.asc")
        val array = JSONArray(response)
        return (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            GitPixCloudFile(
                item.getString("id"),
                item.getString("project_id"),
                item.getString("path"),
                item.optString("language", "text"),
                item.optString("content")
            )
        }
    }

    fun saveFile(projectId: String, path: String, language: String, content: String) {
        require(path.isNotBlank() && !path.startsWith("/") && !path.split("/").any { it == ".." }) {
            "مسیر فایل معتبر نیست."
        }
        val body = JSONObject()
            .put("project_id", projectId)
            .put("path", path)
            .put("language", language)
            .put("content", content)
        request(
            "/rest/v1/gitpix_files?on_conflict=project_id,path",
            "POST",
            body,
            prefer = "resolution=merge-duplicates,return=minimal"
        )
    }

    fun deleteFile(fileId: String) {
        val encodedId = URLEncoder.encode(fileId, "UTF-8")
        request("/rest/v1/gitpix_files?id=eq.$encodedId", "DELETE")
    }
}
