package dev.gitpix.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import java.util.concurrent.Executors

private val gitPixNetwork = Executors.newSingleThreadExecutor()

@Composable
fun SupabaseScreen(modifier: Modifier = Modifier) {
    val api = remember { GitPixSupabase() }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var projectName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var filePath by remember { mutableStateOf("main.py") }
    var fileContent by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("برای همگام‌سازی پروژه‌ها وارد حساب GitPix شو.") }
    var busy by remember { mutableStateOf(false) }
    var signedIn by remember { mutableStateOf(false) }
    var selectedProject by remember { mutableStateOf<GitPixCloudProject?>(null) }
    val projects = remember { mutableStateListOf<GitPixCloudProject>() }
    val cloudFiles = remember { mutableStateListOf<GitPixCloudFile>() }

    fun runNetwork(task: () -> Unit) {
        busy = true
        gitPixNetwork.execute {
            try { task() }
            catch (e: Exception) {
                val message = e.message ?: "ارتباط با سرور ناموفق بود."
                androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot { status = message }
            } finally {
                androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot { busy = false }
            }
        }
    }

    fun refreshFiles(project: GitPixCloudProject) {
        runNetwork {
            val loaded = api.listFiles(project.id)
            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                cloudFiles.clear()
                cloudFiles.addAll(loaded)
                selectedProject = project
                filePath = loaded.firstOrNull()?.path ?: "main.py"
                fileContent = loaded.firstOrNull()?.content ?: ""
                status = "فایل‌های ابری بارگذاری شدند."
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("فضای ابری GitPix", style = MaterialTheme.typography.headlineSmall)
        Text("پروژه‌ها و فایل‌های کد با حساب تو همگام می‌شوند.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (!signedIn) {
            OutlinedTextField(email, { email = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("ایمیل") })
            OutlinedTextField(password, { password = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                visualTransformation = PasswordVisualTransformation(), label = { Text("رمز عبور") })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy && email.contains("@") && password.length >= 6, onClick = {
                    runNetwork {
                        api.signIn(email.trim(), password)
                        val loaded = api.listProjects()
                        androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                            projects.clear(); projects.addAll(loaded); signedIn = true; status = "با موفقیت وارد شدی."
                        }
                    }
                }) { Text("ورود") }
                TextButton(enabled = !busy && email.contains("@") && password.length >= 6, onClick = {
                    runNetwork {
                        api.signUp(email.trim(), password)
                        if (api.accessToken != null) {
                            val loaded = api.listProjects()
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                projects.clear(); projects.addAll(loaded); signedIn = true; status = "حساب ساخته شد و وارد شدی."
                            }
                        } else {
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                status = "حساب ساخته شد. اگر تأیید ایمیل فعال باشد، ایمیلت را تأیید کن و بعد وارد شو."
                            }
                        }
                    }
                }) { Text("ساخت حساب") }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("پروژه‌های ابری", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(enabled = !busy, onClick = {
                    api.signOut(); signedIn = false; selectedProject = null
                    projects.clear(); cloudFiles.clear(); status = "از حساب خارج شدی."
                }) { Text("خروج") }
            }
            OutlinedTextField(projectName, { projectName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("نام پروژه جدید") })
            OutlinedTextField(description, { description = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("توضیحات (اختیاری)") })
            Button(enabled = !busy && projectName.trim().length >= 2, onClick = {
                runNetwork {
                    api.createProject(projectName.trim(), description.trim())
                    val loaded = api.listProjects()
                    androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                        projects.clear(); projects.addAll(loaded); projectName = ""; description = ""; status = "پروژه در فضای ابری ساخته شد."
                    }
                }
            }) { Text("ساخت پروژه") }

            if (projects.isEmpty()) Text("هنوز پروژه‌ای نساختی.")
            else {
                Text("برای دیدن فایل‌ها روی پروژه بزن:")
                LazyColumn(Modifier.height(150.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(projects, key = { it.id }) { project ->
                        Card(Modifier.fillMaxWidth().clickable { refreshFiles(project) }) {
                            Column(Modifier.padding(10.dp)) {
                                Text(project.name, style = MaterialTheme.typography.titleSmall)
                                Text(project.slug, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                                if (project.description.isNotBlank()) Text(project.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            selectedProject?.let { project ->
                Text("فایل‌های " + project.name, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(filePath, { filePath = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("مسیر فایل؛ مثل src/main.py") })
                OutlinedTextField(fileContent, { fileContent = it }, modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    minLines = 5, label = { Text("محتوای فایل") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(enabled = !busy && filePath.isNotBlank(), onClick = {
                        runNetwork {
                            val ext = filePath.substringAfterLast('.', "txt")
                            api.saveFile(project.id, filePath.trim(), ext, fileContent)
                            val loaded = api.listFiles(project.id)
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                cloudFiles.clear(); cloudFiles.addAll(loaded); status = "فایل در فضای ابری ذخیره شد."
                            }
                        }
                    }) { Text("ذخیره فایل ابری") }
                    OutlinedButton(enabled = !busy, onClick = { refreshFiles(project) }) { Text("تازه‌سازی") }
                }
                if (cloudFiles.isNotEmpty()) {
                    Text("فایل‌های ذخیره‌شده", style = MaterialTheme.typography.titleSmall)
                    LazyColumn(Modifier.height(120.dp)) {
                        items(cloudFiles, key = { it.id }) { file ->
                            Row(Modifier.fillMaxWidth().clickable {
                                filePath = file.path; fileContent = file.content; status = "فایل " + file.path + " باز شد."
                            }.padding(vertical = 7.dp)) {
                                Text(file.path, modifier = Modifier.weight(1f))
                                TextButton(enabled = !busy, onClick = {
                                    runNetwork {
                                        api.deleteFile(file.id)
                                        val loaded = api.listFiles(project.id)
                                        androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                            cloudFiles.clear(); cloudFiles.addAll(loaded)
                                            if (filePath == file.path) { filePath = "main.py"; fileContent = "" }
                                            status = "فایل حذف شد."
                                        }
                                    }
                                }) { Text("حذف") }
                            }
                        }
                    }
                }
            }
        }
        if (busy) { Spacer(Modifier.height(4.dp)); CircularProgressIndicator() }
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
