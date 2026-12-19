package dev.gitpix.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    var status by remember { mutableStateOf("برای همگام‌سازی پروژه‌ها وارد حساب GitPix شو.") }
    var busy by remember { mutableStateOf(false) }
    var signedIn by remember { mutableStateOf(false) }
    val projects = remember { mutableStateListOf<GitPixCloudProject>() }

    fun runNetwork(task: () -> Unit) {
        busy = true
        gitPixNetwork.execute {
            try {
                task()
            } catch (e: Exception) {
                val message = e.message ?: "ارتباط با سرور ناموفق بود."
                androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                    status = message
                }
            } finally {
                androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                    busy = false
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("فضای ابری GitPix", style = MaterialTheme.typography.headlineSmall)
        Text("حساب‌ها و پروژه‌ها روی Supabase ذخیره می‌شوند.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        if (!signedIn) {
            OutlinedTextField(
                value = email, onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("ایمیل") }
            )
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                label = { Text("رمز عبور") }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy && email.contains("@") && password.length >= 6, onClick = {
                    runNetwork {
                        api.signIn(email.trim(), password)
                        val loaded = api.listProjects()
                        androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                            projects.clear()
                            projects.addAll(loaded)
                            signedIn = true
                            status = "با موفقیت وارد شدی."
                        }
                    }
                }) { Text("ورود") }
                TextButton(enabled = !busy && email.contains("@") && password.length >= 6, onClick = {
                    runNetwork {
                        api.signUp(email.trim(), password)
                        if (api.accessToken != null) {
                            val loaded = api.listProjects()
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                projects.clear()
                                projects.addAll(loaded)
                                signedIn = true
                                status = "حساب ساخته شد و وارد شدی."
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
            OutlinedTextField(
                value = projectName, onValueChange = { projectName = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("نام پروژه جدید") }
            )
            OutlinedTextField(
                value = description, onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("توضیحات (اختیاری)") }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy && projectName.trim().length >= 2, onClick = {
                    runNetwork {
                        api.createProject(projectName.trim(), description.trim())
                        val loaded = api.listProjects()
                        androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                            projects.clear()
                            projects.addAll(loaded)
                            projectName = ""
                            description = ""
                            status = "پروژه در فضای ابری ساخته شد."
                        }
                    }
                }) { Text("ساخت پروژه") }
                TextButton(enabled = !busy, onClick = {
                    runNetwork {
                        val loaded = api.listProjects()
                        androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                            projects.clear()
                            projects.addAll(loaded)
                            status = "فهرست پروژه‌ها به‌روز شد."
                        }
                    }
                }) { Text("تازه‌سازی") }
                TextButton(enabled = !busy, onClick = {
                    api.accessToken = null
                    signedIn = false
                    projects.clear()
                    status = "از حساب خارج شدی."
                }) { Text("خروج") }
            }
            Text("پروژه‌های من", style = MaterialTheme.typography.titleMedium)
            if (projects.isEmpty()) Text("هنوز پروژه‌ای نساختی.")
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(projects, key = { it.id }) { project ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(project.name, style = MaterialTheme.typography.titleMedium)
                            Text(project.slug, color = MaterialTheme.colorScheme.primary)
                            if (project.description.isNotBlank()) Text(project.description)
                        }
                    }
                }
            }
        }
        if (busy) {
            Spacer(Modifier.height(4.dp))
            CircularProgressIndicator()
        }
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
