package dev.gitpix.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.util.concurrent.Executors

private val gitPixGitHubExecutor = Executors.newSingleThreadExecutor()

@Composable
fun GitHubScreen(modifier: Modifier = Modifier) {
    val api = remember { GitPixGitHub() }
    val context = LocalContext.current
    var token by remember { mutableStateOf("") }
    var connected by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("برای اتصال، توکن GitHub را وارد کن.") }
    var newName by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var privateRepo by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<GitPixGitHubRepo?>(null) }
    var path by remember { mutableStateOf("README.md") }
    var fileText by remember { mutableStateOf("") }
    var fileSha by remember { mutableStateOf<String?>(null) }
    val repositories = remember { mutableStateListOf<GitPixGitHubRepo>() }
    val workflowRuns = remember { mutableStateListOf<GitPixWorkflowRun>() }

    fun runTask(task: () -> Unit) {
        busy = true
        gitPixGitHubExecutor.execute {
            try { task() }
            catch (e: Exception) {
                val message = e.message ?: "ارتباط با GitHub ناموفق بود."
                androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot { status = message }
            } finally {
                androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot { busy = false }
            }
        }
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("اتصال GitHub", style = MaterialTheme.typography.headlineSmall)
        Text("توکن فقط تا زمان بسته‌شدن برنامه در حافظه می‌ماند و در فایل‌ها ذخیره نمی‌شود. برای ساخت APK و XPI، دسترسی Actions: write هم لازم است.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!connected) {
            OutlinedTextField(
                value = token, onValueChange = { token = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                label = { Text("GitHub Personal Access Token") }
            )
            Button(enabled = !busy && token.isNotBlank(), onClick = {
                runTask {
                    val repos = api.listRepositories(token.trim())
                    androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                        repositories.clear(); repositories.addAll(repos); connected = true
                        status = "اتصال برقرار شد؛ " + repos.size + " مخزن دریافت شد."
                    }
                }
            }) { Text("اتصال و دریافت مخزن‌ها") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("مخزن‌های GitHub", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(enabled = !busy, onClick = {
                    token = ""; connected = false; repositories.clear(); selected = null; status = "توکن از حافظه برنامه پاک شد."
                }) { Text("قطع اتصال") }
            }
            OutlinedTextField(newName, { newName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("نام مخزن جدید") })
            OutlinedTextField(newDescription, { newDescription = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("توضیحات") })
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = privateRepo, onCheckedChange = { privateRepo = it })
                Text("مخزن خصوصی")
                Spacer(Modifier.weight(1f))
                Button(enabled = !busy && newName.isNotBlank(), onClick = {
                    runTask {
                        api.createRepository(token.trim(), newName.trim(), newDescription.trim(), privateRepo)
                        val repos = api.listRepositories(token.trim())
                        androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                            repositories.clear(); repositories.addAll(repos)
                            newName = ""; newDescription = ""; status = "مخزن ساخته شد."
                        }
                    }
                }) { Text("ساخت مخزن") }
            }
            if (repositories.isEmpty()) Text("مخزنی پیدا نشد.")
            else LazyColumn(Modifier.height(190.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                items(repositories, key = { it.fullName }) { repo ->
                    Card(Modifier.fillMaxWidth().clickable {
                        selected = repo; path = "README.md"; fileText = ""; fileSha = null
                    }) {
                        Column(Modifier.padding(10.dp)) {
                            Text(repo.fullName, style = MaterialTheme.typography.titleSmall)
                            Text(if (repo.isPrivate) "خصوصی" else "عمومی", color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall)
                            if (repo.description.isNotBlank()) Text(repo.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            selected?.let { repo ->
                Text("فایل مخزن: " + repo.fullName, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(path, { path = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("مسیر فایل") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(enabled = !busy && path.isNotBlank(), onClick = {
                        runTask {
                            val result = api.getFile(token.trim(), repo.fullName.substringBefore("/"), repo.name, path.trim())
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                fileText = result.first; fileSha = result.second; status = "فایل دریافت شد."
                            }
                        }
                    }) { Text("دریافت فایل") }
                    Button(enabled = !busy && path.isNotBlank(), onClick = {
                        runTask {
                            api.putFile(token.trim(), repo.fullName.substringBefore("/"), repo.name, path.trim(),
                                fileText, "Update " + path.substringAfterLast("/"), fileSha)
                            val result = api.getFile(token.trim(), repo.fullName.substringBefore("/"), repo.name, path.trim())
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                fileSha = result.second; status = "فایل در GitHub ذخیره شد."
                            }
                        }
                    }) { Text("ذخیره در GitHub") }
                }
                OutlinedTextField(fileText, { fileText = it }, modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    minLines = 5, label = { Text("محتوای فایل") })
                Text("ساخت خروجی از مخزن", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(enabled = !busy, onClick = {
                        runTask {
                            val owner = repo.fullName.substringBefore("/")
                            api.dispatchWorkflow(token.trim(), owner, repo.name, "android.yml")
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                status = "درخواست ساخت APK ارسال شد. چند لحظه بعد وضعیت را تازه‌سازی کن."
                            }
                        }
                    }) { Text("ساخت APK") }
                    OutlinedButton(enabled = !busy, onClick = {
                        runTask {
                            val owner = repo.fullName.substringBefore("/")
                            api.dispatchWorkflow(token.trim(), owner, repo.name, "package-xpi.yml")
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                status = "درخواست ساخت XPI ارسال شد. چند لحظه بعد وضعیت را تازه‌سازی کن."
                            }
                        }
                    }) { Text("ساخت XPI") }
                    TextButton(enabled = !busy, onClick = {
                        runTask {
                            val owner = repo.fullName.substringBefore("/")
                            val apkRuns = api.listWorkflowRuns(token.trim(), owner, repo.name, "android.yml")
                            val xpiRuns = api.listWorkflowRuns(token.trim(), owner, repo.name, "package-xpi.yml")
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                workflowRuns.clear()
                                workflowRuns.addAll((apkRuns + xpiRuns).sortedByDescending { it.id }.take(5))
                                status = "وضعیت اجراها به‌روز شد."
                            }
                        }
                    }) { Text("وضعیت") }
                }
                workflowRuns.forEach { run ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(
                            "#${run.runNumber} • " + (run.conclusion.ifBlank { run.status }),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(run.htmlUrl)))
                        }) { Text("مشاهده") }
                    }
                }
            }
        }
        if (busy) CircularProgressIndicator()
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
