package dev.gitpix.app

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GitPixApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GitPixApp() {
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) darkColorScheme() else lightColorScheme()
    val browserOpen = remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(if (browserOpen.value) "مرورگر GitPix" else "GitPix", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        Icon(Icons.Default.Code, contentDescription = null,
                            modifier = Modifier.padding(start = 16.dp))
                    },
                    actions = {
                        if (browserOpen.value) {
                            IconButton(onClick = { browserOpen.value = false }) {
                                Icon(Icons.Default.Home, contentDescription = "خانه")
                            }
                        } else {
                            IconButton(onClick = {}) {
                                Icon(Icons.Default.Settings, contentDescription = "تنظیمات")
                            }
                        }
                    }
                )
            }
        ) { padding ->
            if (browserOpen.value) {
                BrowserScreen(Modifier.fillMaxSize().padding(padding))
            } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("سلام! به GitPix خوش اومدی 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("کدها و پروژه‌هات رو یک‌جا مدیریت کن.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.height(10.dp))
                            Text("مخزن‌های من", style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("هنوز مخزنی به برنامه وصل نشده.",
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = {}, enabled = false) {
                                Text("اتصال GitHub (به‌زودی)")
                            }
                        }
                    }
                }
                item { Text("ابزارها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                item { ToolCard(Icons.Default.Code, "ویرایشگر کد", "نوشتن و ویرایش فایل‌های پروژه", "به‌زودی") }
                item { ToolCard(Icons.Default.Language, "مرورگر داخلی", "باز کردن صفحه‌ها داخل GitPix", "باز کردن", onClick = { browserOpen.value = true }) }
                item { ToolCard(Icons.Default.Cloud, "فضای ابری", "مدیریت فایل‌ها و فضای ذخیره‌سازی", "۲ گیگابایت؛ در حال برنامه‌ریزی") }
                item { ToolCard(Icons.Default.SmartToy, "دستیار کدنویسی", "کمک برای فهم و نوشتن کد", "به‌زودی") }
                item { ToolCard(Icons.Default.Android, "ساخت APK", "ساخت نسخه اندرویدی از پروژه", "به‌زودی") }
                item { ToolCard(Icons.Default.Extension, "ساخت XPI", "خروجی افزونه فایرفاکس", "به‌زودی") }
                item {
                    Text("نسخه ۰٫۱٫۰ • پوسته هماهنگ با تنظیم دستگاه",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
                }
            }
            }
        }
    }
}

@Composable
private fun BrowserScreen(modifier: Modifier = Modifier) {
    val address = remember { mutableStateOf("https://www.google.com") }
    val webView = remember { mutableStateOf<WebView?>(null) }
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = address.value,
                onValueChange = { address.value = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("آدرس یا جستجو") }
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                val raw = address.value.trim()
                val target = if (raw.startsWith("http://") || raw.startsWith("https://")) raw
                    else if (raw.contains(".") && !raw.contains(" ")) "https://$raw"
                    else "https://www.google.com/search?q=" + java.net.URLEncoder.encode(raw, "UTF-8")
                webView.value?.loadUrl(target)
            }) { Text("برو") }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { if (webView.value?.canGoBack() == true) webView.value?.goBack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "قبلی")
            }
            OutlinedButton(onClick = { if (webView.value?.canGoForward() == true) webView.value?.goForward() }) {
                Icon(Icons.Default.ArrowForward, contentDescription = "بعدی")
            }
            OutlinedButton(onClick = { webView.value?.reload() }) {
                Icon(Icons.Default.Refresh, contentDescription = "بارگذاری مجدد")
            }
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    loadUrl(address.value)
                    webView.value = this
                }
            },
            update = { webView.value = it }
        )
    }
}

@Composable
private fun ToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    status: String,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth().then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(status, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary)
        }
    }
}
