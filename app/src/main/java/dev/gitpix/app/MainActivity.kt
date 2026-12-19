package dev.gitpix.app

import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.json.JSONObject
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
    var screen by remember { mutableStateOf("home") }
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(when (screen) { "browser" -> "مرورگر دامنه‌های GitPix"; "editor" -> "ویرایشگر کد"; "cloud" -> "فضای ابری GitPix"; "github" -> "مدیریت GitHub"; "ai" -> "دستیار کدنویسی"; else -> "GitPix" }, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.padding(start = 16.dp))
                    },
                    actions = {
                        if (screen != "home") {
                            IconButton(onClick = { screen = "home" }) {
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
            when (screen) {
                "browser" -> BrowserScreen(Modifier.fillMaxSize().padding(padding))
                "editor" -> EditorScreen(Modifier.fillMaxSize().padding(padding))
                "cloud" -> SupabaseScreen(Modifier.fillMaxSize().padding(padding))
                "github" -> GitHubScreen(Modifier.fillMaxSize().padding(padding))
                "ai" -> AiScreen(Modifier.fillMaxSize().padding(padding), onOpenCloud = { screen = "cloud" })
                else -> {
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
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(Modifier.height(10.dp))
                                Text("مخزن‌های من", style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text("مخزن‌های GitHub را مدیریت کن.",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { screen = "github" }) { Text("اتصال GitHub") }
                            }
                        }
                    }
                    item { Text("ابزارها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
                    item { ToolCard(Icons.Default.Code, "ویرایشگر کد", "ساخت، بازکردن و ذخیره فایل‌های کد", "باز کردن", onClick = { screen = "editor" }) }
                    item { ToolCard(Icons.Default.Language, "مرورگر دامنه‌های GitPix", "فقط دامنه‌های مجازی GitPix", "باز کردن", onClick = { screen = "browser" }) }
                    item { ToolCard(Icons.Default.Cloud, "پروژه‌های ابری", "ورود، ساخت و همگام‌سازی پروژه‌ها با Supabase", "باز کردن", onClick = { screen = "cloud" }) }
                    item { ToolCard(Icons.Default.SmartToy, "دستیار کدنویسی", "مدل متن‌باز Kimi برای کمک به کدنویسی", "باز کردن", onClick = { screen = "ai" }) }
                    item { ToolCard(Icons.Default.Android, "ساخت APK", "اجرای workflow ساخت در مخزن GitHub", "باز کردن", onClick = { screen = "github" }) }
                    item { ToolCard(Icons.Default.Extension, "ساخت XPI", "بسته‌بندی افزونه از فایل‌های ویرایشگر", "باز کردن", onClick = { screen = "editor" }) }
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
}


private val gitPixEditorExecutor = java.util.concurrent.Executors.newSingleThreadExecutor()

@Composable
private fun EditorScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val folder = remember { File(context.filesDir, "gitpix-files").apply { mkdirs() } }
    var name by remember { mutableStateOf("main.py") }
    var code by remember { mutableStateOf("# Write your code here\n") }
    var status by remember { mutableStateOf("فایل‌ها در حافظه داخلی برنامه ذخیره می‌شوند.") }
    var files by remember { mutableStateOf(folder.listFiles()?.filter { it.isFile }?.sortedBy { it.name } ?: emptyList()) }
    var language by remember { mutableStateOf("Python") }
    var pendingXpi by remember { mutableStateOf<File?>(null) }
    val saveXpiLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/x-xpinstall")) { uri ->
        val source = pendingXpi
        if (uri != null && source != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { output -> source.inputStream().use { it.copyTo(output) } }
                status = "افزونه XPI ذخیره شد."
            } catch (_: Exception) { status = "ذخیره فایل XPI ناموفق بود." }
        }
        pendingXpi?.delete()
        pendingXpi = null
    }
    var menu by remember { mutableStateOf(false) }
    val cloudApi = remember { GitPixSupabase() }
    val cloudProjects = remember { androidx.compose.runtime.mutableStateListOf<GitPixCloudProject>() }
    val cloudFiles = remember { androidx.compose.runtime.mutableStateListOf<GitPixCloudFile>() }
    var selectedCloudProject by remember { mutableStateOf<GitPixCloudProject?>(null) }
    var cloudMenu by remember { mutableStateOf(false) }
    var cloudBusy by remember { mutableStateOf(false) }
    var cloudStatus by remember { mutableStateOf("برای همگام‌سازی، وارد فضای ابری شو.") }
    val languages = listOf("Python" to "py", "Kotlin" to "kt", "Java" to "java", "HTML" to "html", "JavaScript" to "js", "CSS" to "css", "XML" to "xml", "C#" to "cs", "C++" to "cpp", "Gradle" to "gradle", "JSON" to "json")

    fun refresh() { files = folder.listFiles()?.filter { it.isFile }?.sortedBy { it.name } ?: emptyList() }
    fun runCloudTask(task: () -> Unit) {
        cloudBusy = true
        gitPixEditorExecutor.execute {
            try { task() }
            catch (e: Exception) {
                val message = e.message ?: "همگام‌سازی ابری ناموفق بود."
                androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot { cloudStatus = message }
            } finally {
                androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot { cloudBusy = false }
            }
        }
    }
    fun save() {
        val safe = name.trim().substringAfterLast('/').substringAfterLast(92.toChar())
        if (safe.isBlank() || safe == "." || safe == "..") { status = "نام فایل معتبر نیست."; return }
        try {
            File(folder, safe).writeText(code, Charsets.UTF_8)
            name = safe
            refresh()
            status = "فایل " + safe + " ذخیره شد."
        } catch (e: Exception) { status = "ذخیره فایل ناموفق بود." }
    }

    Column(modifier.padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, modifier = Modifier.weight(1f), singleLine = true, label = { Text("نام فایل") })
            Box {
                OutlinedButton(onClick = { menu = true }) { Text(language) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    languages.forEach { pair ->
                        DropdownMenuItem(text = { Text(pair.first) }, onClick = {
                            language = pair.first
                            if (!name.contains(".")) name += "." + pair.second
                            menu = false
                        })
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(enabled = !cloudBusy, onClick = {
                if (GitPixSession.accessToken.isNullOrBlank()) {
                    cloudStatus = "اول از بخش پروژه‌های ابری وارد حساب شو."
                } else runCloudTask {
                    val loaded = cloudApi.listProjects()
                    androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                        cloudProjects.clear()
                        cloudProjects.addAll(loaded)
                        if (selectedCloudProject == null) selectedCloudProject = loaded.firstOrNull()
                        cloudStatus = if (loaded.isEmpty()) "هنوز پروژه ابری نداری." else "پروژه‌های ابری بارگذاری شدند."
                    }
                }
            }) { Text("بارگذاری پروژه‌ها") }
            Box {
                OutlinedButton(enabled = cloudProjects.isNotEmpty(), onClick = { cloudMenu = true }) {
                    Text(selectedCloudProject?.name ?: "انتخاب پروژه")
                }
                DropdownMenu(expanded = cloudMenu, onDismissRequest = { cloudMenu = false }) {
                    cloudProjects.forEach { project ->
                        DropdownMenuItem(text = { Text(project.name) }, onClick = {
                            selectedCloudProject = project
                            cloudFiles.clear()
                            cloudMenu = false
                        })
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = !cloudBusy && !GitPixSession.accessToken.isNullOrBlank() && selectedCloudProject != null,
                onClick = {
                    val project = selectedCloudProject
                    if (project != null) runCloudTask {
                        val cloudPath = name.trim().substringAfterLast('/').substringAfterLast(92.toChar())
                        val ext = cloudPath.substringAfterLast('.', "txt")
                        cloudApi.saveFile(project.id, cloudPath, ext, code)
                        androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                            cloudStatus = "فایل در پروژه ابری ذخیره شد."
                        }
                    }
                }) { Text("ذخیره در ابر") }
            OutlinedButton(enabled = !cloudBusy && selectedCloudProject != null, onClick = {
                val project = selectedCloudProject
                if (project != null) runCloudTask {
                    val loaded = cloudApi.listFiles(project.id)
                    androidx.compose.runtime.snapshots.Snapshot.withMutableSnapshot {
                        cloudFiles.clear()
                        cloudFiles.addAll(loaded)
                        cloudStatus = "فایل‌های ابری بارگذاری شدند."
                    }
                }
            }) { Text("دریافت فایل‌ها") }
            if (cloudBusy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        }
        if (cloudFiles.isNotEmpty()) {
            Column(Modifier.heightIn(max = 90.dp).verticalScroll(rememberScrollState())) {
                cloudFiles.forEach { cloudFile ->
                    Row(Modifier.fillMaxWidth().clickable {
                        name = cloudFile.path
                        code = cloudFile.content
                        cloudStatus = "فایل ابری باز شد."
                    }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudDownload, null)
                        Spacer(Modifier.width(6.dp))
                        Text(cloudFile.path, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Text(cloudStatus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            Button(onClick = { save() }) { Icon(Icons.Default.Save, null); Spacer(Modifier.width(5.dp)); Text("ذخیره") }
            OutlinedButton(onClick = { name = "new." + languages.first { it.first == language }.second; code = ""; status = "فایل جدید آماده است." }) {
                Icon(Icons.Default.Add, null); Text("فایل جدید")
            }
            OutlinedButton(onClick = {
                val template = """{
  "manifest_version": 3,
  "name": "GitPix Extension",
  "version": "1.0.0",
  "description": "A Firefox extension built with GitPix"
}"""
                try {
                    File(folder, "manifest.json").writeText(template, Charsets.UTF_8)
                    refresh()
                    name = "manifest.json"
                    code = template
                    status = "قالب manifest.json ساخته شد."
                } catch (_: Exception) { status = "ساخت قالب ناموفق بود." }
            }) { Text("قالب افزونه") }
            OutlinedButton(onClick = {
                try {
                    save()
                    val manifest = File(folder, "manifest.json")
                    require(manifest.isFile) { "برای ساخت XPI ابتدا فایل manifest.json بساز." }
                    val json = JSONObject(manifest.readText(Charsets.UTF_8))
                    require(json.optInt("manifest_version") in 2..3) { "manifest_version باید 2 یا 3 باشد." }
                    require(json.optString("name").isNotBlank() && json.optString("version").isNotBlank()) { "نام و نسخه افزونه در manifest لازم است." }
                    val output = File(context.cacheDir, "gitpix-addon-" + System.currentTimeMillis() + ".xpi")
                    ZipOutputStream(FileOutputStream(output)).use { zip ->
                        folder.walkTopDown().filter { it.isFile && it.extension.lowercase() != "xpi" }.forEach { file ->
                            val relative = file.relativeTo(folder).invariantSeparatorsPath
                            zip.putNextEntry(ZipEntry(relative))
                            file.inputStream().use { it.copyTo(zip) }
                            zip.closeEntry()
                        }
                    }
                    pendingXpi = output
                    saveXpiLauncher.launch("GitPix-addon.xpi")
                    status = "بسته افزونه آماده است؛ محل ذخیره را انتخاب کن."
                } catch (e: Exception) { status = e.message ?: "ساخت XPI ناموفق بود." }
            }) { Text("ساخت XPI") }
        }
        OutlinedTextField(
            value = code, onValueChange = { code = it },
            modifier = Modifier.fillMaxWidth().weight(1f),
            label = { Text("کد") }, placeholder = { Text("کدت رو اینجا بنویس…") },
            textStyle = MaterialTheme.typography.bodyMedium
        )
        Text(status, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 6.dp))
        Text("فایل‌های ذخیره‌شده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (files.isEmpty()) Text("هنوز فایلی ذخیره نکردی.")
        else Column(Modifier.heightIn(max = 125.dp).verticalScroll(rememberScrollState())) {
            files.forEach { file ->
                Row(Modifier.fillMaxWidth().clickable {
                    try { name = file.name; code = file.readText(Charsets.UTF_8); status = "فایل باز شد." }
                    catch (e: Exception) { status = "باز کردن فایل ناموفق بود." }
                }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.InsertDriveFile, null)
                    Spacer(Modifier.width(8.dp))
                    Text(file.name)
                }
            }
        }
    }
}

private fun normalizeGitPixDomain(input: String): String? {
    var value = input.trim().lowercase()
    value = value.removePrefix("https://").removePrefix("http://")
    value = value.substringBefore('/').substringBefore('?').substringBefore('#').trimEnd('.')
    if (value.length > 253 || value.isBlank()) return null
    val labels = value.split('.')
    if (labels.size < 2) return null
    if (labels.any { it.isBlank() || it.length > 63 || !it.matches(Regex("[a-z0-9](?:[a-z0-9-]*[a-z0-9])?")) }) return null
    if (labels.last() !in setOf("git", "com", "fi", "log")) return null
    return value
}

private fun virtualPage(domain: String): String {
    val safeDomain = domain.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    return """
        <!doctype html>
        <html lang="fa" dir="rtl">
        <head>
          <meta charset="utf-8">
          <meta name="viewport" content="width=device-width, initial-scale=1">
          <title>$safeDomain • GitPix</title>
          <style>
            *{box-sizing:border-box}body{margin:0;padding:24px;background:#f5f1ff;color:#24183d;font-family:Tahoma,Arial,sans-serif}
            main{max-width:680px;margin:8vh auto;background:white;border-radius:22px;padding:28px;box-shadow:0 12px 40px #24183d18}
            .logo{color:#7c3aed;font-weight:bold;font-size:14px}h1{font-size:25px;overflow-wrap:anywhere}
            p{line-height:2;color:#625875}.tag{display:inline-block;background:#eee6ff;color:#6d28d9;padding:8px 12px;border-radius:30px;font-size:13px}
          </style>
        </head>
        <body><main>
          <div class="logo">GitPix ◈</div>
          <h1>$safeDomain</h1>
          <span class="tag">دامنه مجازی GitPix</span>
          <p>این نشانی در فضای داخلی GitPix ساخته شده است. دامنه‌های GitPix مجازی هستند و برای باز شدن به ثبت دامنه یا اتصال به اینترنت نیاز ندارند.</p>
        </main></body></html>
    """.trimIndent()
}

@Composable
private fun BrowserScreen(modifier: Modifier = Modifier) {
    val address = remember { mutableStateOf("welcome.git") }
    val message = remember { mutableStateOf("فقط دامنه‌های ‎.git، ‎.com، ‎.fi و ‎.log باز می‌شوند.") }
    val webView = remember { mutableStateOf<WebView?>(null) }

    fun openDomain(raw: String) {
        val domain = normalizeGitPixDomain(raw)
        if (domain == null) {
            message.value = "دامنه معتبر نیست؛ نمونه: project.git"
            return
        }
        address.value = domain
        message.value = "دامنه مجازی GitPix"
        webView.value?.loadDataWithBaseURL(
            "https://$domain/",
            virtualPage(domain),
            "text/html",
            "UTF-8",
            null
        )
    }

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
                label = { Text("دامنه GitPix") },
                placeholder = { Text("project.git") }
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { openDomain(address.value) }) { Text("برو") }
        }
        Text(message.value, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { if (webView.value?.canGoBack() == true) webView.value?.goBack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "قبلی")
            }
            OutlinedButton(onClick = { if (webView.value?.canGoForward() == true) webView.value?.goForward() }) {
                Icon(Icons.Default.ArrowForward, contentDescription = "بعدی")
            }
            OutlinedButton(onClick = { openDomain(address.value) }) {
                Icon(Icons.Default.Refresh, contentDescription = "بارگذاری مجدد")
            }
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = false
                    settings.domStorageEnabled = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.blockNetworkLoads = true
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = true

                        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                            return WebResourceResponse("text/plain", "UTF-8", 403, "Network disabled in GitPix virtual browser", emptyMap(), null)
                        }
                    }
                    webView.value = this
                    loadDataWithBaseURL("https://welcome.git/", virtualPage("welcome.git"), "text/html", "UTF-8", null)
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
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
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
