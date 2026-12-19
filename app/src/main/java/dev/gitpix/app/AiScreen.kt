package dev.gitpix.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.concurrent.Executors

private val gitPixAiExecutor = Executors.newSingleThreadExecutor()

@Composable
fun AiScreen(modifier: Modifier = Modifier, onOpenCloud: () -> Unit = {}) {
    val api = remember { GitPixAi() }
    val messages = remember { mutableStateListOf<GitPixAiMessage>() }
    var prompt by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("دستیار کدنویسی GitPix با مدل متن‌باز Kimi آماده است.") }
    var busy by remember { mutableStateOf(false) }
    val token = GitPixSession.accessToken

    Column(modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("دستیار کدنویسی GitPix", style = MaterialTheme.typography.headlineSmall)
        Text("مدل: Kimi K2.7 Code • اجرای ابری با احراز هویت حساب GitPix",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (token.isNullOrBlank()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("برای استفاده از دستیار، اول وارد حساب GitPix شو.")
                    Button(onClick = onOpenCloud) { Text("ورود به فضای ابری") }
                }
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(messages) { _, message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (message.role == "user") MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(if (message.role == "user") "شما" else "GitPix AI",
                            style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(message.content)
                    }
                }
            }
        }
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 5,
            enabled = !busy && !token.isNullOrBlank(),
            label = { Text("سؤالت درباره کدنویسی…") }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Button(
                enabled = !busy && !token.isNullOrBlank() && prompt.isNotBlank(),
                onClick = {
                    val text = prompt.trim()
                    prompt = ""
                    messages.add(GitPixAiMessage("user", text))
                    val history = messages.toList()
                    val currentToken = token.orEmpty()
                    busy = true
                    gitPixAiExecutor.execute {
                        try {
                            val answer = api.reply(history, currentToken)
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                messages.add(GitPixAiMessage("assistant", answer))
                                status = "پاسخ دریافت شد."
                                busy = false
                            }
                        } catch (e: Exception) {
                            val error = e.message ?: "ارتباط با دستیار ناموفق بود."
                            androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                                status = error
                                busy = false
                            }
                        }
                    }
                }
            ) { Text("ارسال") }
            if (busy) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            TextButton(enabled = !busy, onClick = { messages.clear(); status = "گفت‌وگو پاک شد." }) { Text("گفت‌وگوی جدید") }
        }
        Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
