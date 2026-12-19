package dev.gitpix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("GitPix", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        Icon(Icons.Default.Code, contentDescription = null,
                            modifier = Modifier.padding(start = 16.dp))
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Settings, contentDescription = "تنظیمات")
                        }
                    }
                )
            }
        ) { padding ->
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
                item { ToolCard(Icons.Default.Language, "مرورگر داخلی", "باز کردن صفحه‌ها داخل GitPix", "به‌زودی") }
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

@Composable
private fun ToolCard(icon: ImageVector, title: String, subtitle: String, status: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
