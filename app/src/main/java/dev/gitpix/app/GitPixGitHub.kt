package dev.gitpix.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class GitPixGitHubRepo(
    val name: String,
    val fullName: String,
    val description: String,
    val isPrivate: Boolean,
    val htmlUrl: String
)

data class GitPixWorkflowRun(
    val id: Long,
    val runNumber: Int,
    val status: String,
    val conclusion: String,
    val htmlUrl: String
)

class GitPixGitHub {
    private val apiBase = "https://api.github.com"

    private fun request(token: String, path: String, method: String = "GET", body: JSONObject? = null): String {
        require(token.startsWith("github_pat_") || token.startsWith("ghp_") || token.startsWith("gho_")) {
            "توکن GitHub معتبر به نظر نمی‌رسد."
        }
        val connection = (URL(apiBase + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
        }
        try {
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (connection.responseCode !in 200..299) {
                val message = try { JSONObject(response).optString("message") } catch (_: Exception) { response }
                throw IllegalStateException(message.ifBlank { "خطای GitHub: ${connection.responseCode}" })
            }
            return response
        } finally { connection.disconnect() }
    }

    fun listRepositories(token: String): List<GitPixGitHubRepo> {
        val array = JSONArray(request(token, "/user/repos?per_page=100&sort=updated"))
        return (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            GitPixGitHubRepo(
                item.getString("name"),
                item.getString("full_name"),
                item.optString("description"),
                item.optBoolean("private"),
                item.getString("html_url")
            )
        }
    }

    fun createRepository(token: String, name: String, description: String, isPrivate: Boolean): GitPixGitHubRepo {
        require(name.matches(Regex("[A-Za-z0-9_.-]{1,100}"))) { "نام مخزن معتبر نیست." }
        val body = JSONObject()
            .put("name", name)
            .put("description", description)
            .put("private", isPrivate)
            .put("auto_init", true)
        val item = JSONObject(request(token, "/user/repos", "POST", body))
        return GitPixGitHubRepo(
            item.getString("name"), item.getString("full_name"), item.optString("description"),
            item.optBoolean("private"), item.getString("html_url")
        )
    }

    fun dispatchWorkflow(token: String, owner: String, repo: String, workflowFile: String, branch: String = "main") {
        val safeFile = URLEncoder.encode(workflowFile, "UTF-8")
        val body = JSONObject().put("ref", branch)
        request(token, "/repos/$owner/$repo/actions/workflows/$safeFile/dispatches", "POST", body)
    }

    fun listWorkflowRuns(token: String, owner: String, repo: String, workflowFile: String): List<GitPixWorkflowRun> {
        val safeFile = URLEncoder.encode(workflowFile, "UTF-8")
        val response = JSONObject(request(token, "/repos/$owner/$repo/actions/workflows/$safeFile/runs?per_page=5"))
        val array = response.optJSONArray("workflow_runs") ?: JSONArray()
        return (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            GitPixWorkflowRun(
                item.getLong("id"),
                item.optInt("run_number"),
                item.optString("status"),
                item.optString("conclusion"),
                item.optString("html_url")
            )
        }
    }

    fun getFile(token: String, owner: String, repo: String, path: String): Pair<String, String> {
        val safePath = path.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8") }
        val item = JSONObject(request(token, "/repos/$owner/$repo/contents/$safePath"))
        val encoded = item.getString("content").replace("\n", "")
        val bytes = android.util.Base64.decode(encoded, android.util.Base64.DEFAULT)
        return Pair(String(bytes, Charsets.UTF_8), item.getString("sha"))
    }

    fun putFile(token: String, owner: String, repo: String, path: String, content: String, message: String, sha: String? = null) {
        val safePath = path.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8") }
        val encoded = android.util.Base64.encodeToString(content.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
        val body = JSONObject()
            .put("message", message)
            .put("content", encoded)
        if (!sha.isNullOrBlank()) body.put("sha", sha)
        request(token, "/repos/$owner/$repo/contents/$safePath", "PUT", body)
    }
}
