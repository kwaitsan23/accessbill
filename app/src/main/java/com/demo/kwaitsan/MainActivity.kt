package com.demo.kwaitsan

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SwitchLeft
import androidx.compose.material.icons.filled.SwitchRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.kwaitsan.ui.theme.AccessBillTheme
import androidx.core.net.toUri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SegmentedPosition {
    Top, Middle, Bottom, Single
}

internal fun SegmentedPosition.shape(): RoundedCornerShape = when (this) {
    SegmentedPosition.Top -> RoundedCornerShape(
        topStart = 16.dp, topEnd = 16.dp,
        bottomEnd = 4.dp, bottomStart = 4.dp
    )
    SegmentedPosition.Middle -> RoundedCornerShape(4.dp)
    SegmentedPosition.Bottom -> RoundedCornerShape(
        topStart = 4.dp, topEnd = 4.dp,
        bottomEnd = 16.dp, bottomStart = 16.dp
    )
    SegmentedPosition.Single -> RoundedCornerShape(16.dp)
}

@Composable
fun SegmentedListItem(
    headline: String,
    supporting: String,
    leadingIcon: ImageVector,
    trailingIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowForward,
    leadingTint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
    position: SegmentedPosition = SegmentedPosition.Single,
    onClick: (() -> Unit)? = null,
    customContent: @Composable (() -> Unit)? = null
) {
    val context = LocalContext.current
    val modifier = Modifier
        .fillMaxWidth()
        .then(
            if (onClick != null)
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        com.demo.kwaitsan.util.HapticFeedback.perform(context)
                        onClick()
                    }
                )
            else Modifier
        )

    Surface(
        modifier = modifier,
        shape = position.shape(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        ListItem(
            headlineContent = {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            supportingContent = {
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingContent = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = leadingTint
                )
            },
            trailingContent = customContent ?: {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            colors = ListItemDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surface,
                headlineColor = MaterialTheme.colorScheme.onSurface,
                supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
                leadingIconColor = leadingTint,
                trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }
    private var hasShownReminderThisSession = false

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.createNotificationChannel(this)
        requestNotificationPermission()
        checkAccessibilityAndNotify()
        com.demo.kwaitsan.store.RuleStore.loadDefaultRules()
        com.demo.kwaitsan.store.SettingsStore.init(this)
        com.demo.kwaitsan.util.Logger.init(this)
        com.demo.kwaitsan.data.RecordStore.init(this)

        setContent {
            val darkMode = com.demo.kwaitsan.store.SettingsStore.darkMode
            val useDarkTheme = when (darkMode) {
                com.demo.kwaitsan.store.SettingsStore.DarkMode.DARK -> true
                com.demo.kwaitsan.store.SettingsStore.DarkMode.LIGHT -> false
                com.demo.kwaitsan.store.SettingsStore.DarkMode.SYSTEM -> {
                    val uiMode = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
                    uiMode == android.content.res.Configuration.UI_MODE_NIGHT_YES
                }
            }
            AccessBillTheme(darkTheme = useDarkTheme) {
                AccessBillApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!hasShownReminderThisSession) {
            checkAccessibilityAndNotify()
        }
    }

    private fun requestNotificationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun checkAccessibilityAndNotify() {
        val enabledServices = android.provider.Settings.Secure.getString(
            contentResolver,
            android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""
        val isAccessibilityEnabled = enabledServices.contains(packageName)

        if (isAccessibilityEnabled) {
            NotificationHelper.cancelAccessibilityReminder(this)
        } else if (!hasShownReminderThisSession) {
            NotificationHelper.showAccessibilityReminder(this)
            hasShownReminderThisSession = true
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    HOME("首頁", Icons.Default.Home),
    CONFIG("配置", Icons.Default.Tune),
    RECORDS("記錄", Icons.Default.History),
    SETTINGS("設定", Icons.Default.Settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessBillApp() {
    var currentDestination by rememberSaveable { mutableIntStateOf(0) }
    var subScreen by rememberSaveable { mutableStateOf(SubScreen.None) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            if (currentDestination != AppDestinations.HOME.ordinal && subScreen == SubScreen.None) {
                val collapsedFraction = scrollBehavior.state.collapsedFraction
                LargeTopAppBar(
                    title = {
                        Text(
                            text = AppDestinations.entries.getOrNull(currentDestination)?.label ?: "",
                            style = if (collapsedFraction > 0.5f) {
                                MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Normal
                                )
                            } else {
                                MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    scrollBehavior = scrollBehavior
                )
            }
        },
        bottomBar = {
            if (subScreen == SubScreen.None) {
                val navContext = LocalContext.current
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    AppDestinations.entries.forEachIndexed { index, destination ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) },
                            selected = currentDestination == index,
                            onClick = {
                                com.demo.kwaitsan.util.HapticFeedback.perform(navContext)
                                currentDestination = index
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            when (currentDestination) {
                AppDestinations.HOME.ordinal -> HomeScreen(scrollBehavior)
                AppDestinations.CONFIG.ordinal -> ConfigScreen(scrollBehavior)
                AppDestinations.RECORDS.ordinal -> RecordsScreen(scrollBehavior)
                AppDestinations.SETTINGS.ordinal -> SettingsScreen(
                    scrollBehavior = scrollBehavior,
                    subScreen = subScreen,
                    onSubScreenChange = { subScreen = it },
                    onBack = { subScreen = SubScreen.None }
                )
                else -> {}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(scrollBehavior: TopAppBarScrollBehavior? = null) {
    val context = LocalContext.current

    var isRunning by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    fun checkStatus() {
        val enabledServices = android.provider.Settings.Secure.getString(
            context.contentResolver,
            android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""
        isRunning = enabledServices.contains(context.packageName)
    }

    LaunchedEffect(Unit) {
        checkStatus()
    }

    val statusContainerColor = if (isRunning) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
    val statusOnColor = if (isRunning) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            checkStatus()
            isRefreshing = false
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
        ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "歡迎使用 AccessBill",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 4.dp, bottom = 20.dp)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        com.demo.kwaitsan.util.HapticFeedback.perform(context)
                        val componentName = "com.demo.kwaitsan/com.demo.kwaitsan.a11y.AccessBillA11yService"
                        val intent = Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                            putExtra(":settings:fragment_args_key", componentName)
                            putExtra(":settings:show_fragment", "com.android.settings.accessibility.ToggleAccessibilityServicePreferenceFragment")
                            putExtra(":settings:show_fragment_args", true)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            context.startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        }
                    }
                ),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = statusContainerColor
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.CheckCircle else Icons.Default.Close,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = statusOnColor
                )
                Text(
                    text = if (isRunning) "正在運作" else "未運作",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = statusOnColor,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    text = if (isRunning) "無障礙服務已啟用" else "點擊啟用",
                    style = MaterialTheme.typography.bodyMedium,
                    color = statusOnColor.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SegmentedListItem(
                headline = "數據統計",
                supporting = "查看今日及歷史記錄報表",
                leadingIcon = Icons.Default.Assessment,
                leadingTint = MaterialTheme.colorScheme.secondary,
                position = SegmentedPosition.Top
            )
            SegmentedListItem(
                headline = "學習文檔",
                supporting = "訪問在線文檔與教程",
                leadingIcon = Icons.AutoMirrored.Filled.MenuBook,
                leadingTint = MaterialTheme.colorScheme.primary,
                position = SegmentedPosition.Bottom,
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, "https://gkd.li/guide/".toUri())
                    context.startActivity(intent)
                }
            )
        }
        Spacer(modifier = Modifier.height(200.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutSubScreen() {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "AccessBill",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "版本 1.0.0",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SegmentedListItem(
                headline = "GKD 項目",
                supporting = "查看開源項目 gkd-kit/gkd",
                leadingIcon = Icons.Default.Code,
                position = SegmentedPosition.Top,
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, "https://github.com/gkd-kit/gkd".toUri())
                    context.startActivity(intent)
                }
            )
            SegmentedListItem(
                headline = "選擇器文檔",
                supporting = "GKD 選擇器語法參考",
                leadingIcon = Icons.Default.Gavel,
                position = SegmentedPosition.Middle,
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, "https://gkd.li/guide/selector".toUri())
                    context.startActivity(intent)
                }
            )
            SegmentedListItem(
                headline = "開源許可",
                supporting = "GPL-3.0 License",
                leadingIcon = Icons.Default.Star,
                position = SegmentedPosition.Bottom,
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, "https://github.com/gkd-kit/gkd/blob/main/LICENSE".toUri())
                    context.startActivity(intent)
                }
            )
        }
        Spacer(modifier = Modifier.height(200.dp))
    }
}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(scrollBehavior: TopAppBarScrollBehavior? = null) {
    val context = LocalContext.current
    var showImportDialog by remember { mutableStateOf(false) }
    var importUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var groups by remember { mutableStateOf(com.demo.kwaitsan.store.RuleStore.groups) }
    val scrollState = rememberScrollState()

    fun refreshGroups() {
        groups = com.demo.kwaitsan.store.RuleStore.groups.toList()
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = GetContent()
    ) { uri: Uri? ->
        uri?.let {
            isLoading = true
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val content = context.contentResolver.openInputStream(it)?.bufferedReader()?.use { reader ->
                        reader.readText()
                    }
                    if (content != null) {
                        val result = com.demo.kwaitsan.store.RuleStore.importFromJson(content)
                        withContext(Dispatchers.Main) {
                            isLoading = false
                            result.onSuccess { group ->
                                refreshGroups()
                                Toast.makeText(context, "已導入：${group.name}（${group.ruleCount} 條規則）", Toast.LENGTH_LONG).show()
                            }.onFailure { e ->
                                Toast.makeText(context, "導入失敗：${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            isLoading = false
                            Toast.makeText(context, "無法讀取文件內容", Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        isLoading = false
                        Toast.makeText(context, "讀取文件失敗：${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (scrollBehavior != null) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else Modifier
            )
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Button(
                onClick = { showImportDialog = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 4.dp, bottomEnd = 4.dp, bottomStart = 24.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("URL 導入")
            }
            Button(
                onClick = { filePickerLauncher.launch("application/json") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("文件導入")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (isLoading) {
            Text(
                text = "正在導入規則...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }
        if (groups.isEmpty()) {
            Text(
                text = "暫無規則，請導入 GKD 訂閱規則",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            groups.forEachIndexed { index, group ->
                var showMenu by remember { mutableStateOf(false) }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = when {
                        groups.size == 1 -> RoundedCornerShape(16.dp)
                        index == 0 -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 4.dp)
                        index == groups.size - 1 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
                        else -> RoundedCornerShape(4.dp)
                    },
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    ListItem(
                        headlineContent = {
                            Text(
                                text = group.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "${group.author ?: "未知"} · v${group.version} · ${group.ruleCount} 條規則",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = if (group.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Switch(
                                    checked = group.enabled,
                                    onCheckedChange = {
                                        com.demo.kwaitsan.store.RuleStore.toggleGroup(group.id)
                                    }
                                )
                                Box {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(bounded = true),
                                                onClick = {
                                                    com.demo.kwaitsan.util.HapticFeedback.perform(context)
                                                    showMenu = true
                                                }
                                            ),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    DropdownMenu(
                                        expanded = showMenu,
                                        onDismissRequest = { showMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("刪除") },
                                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                            onClick = {
                                                showMenu = false
                                                if (group.id != "default") {
                                                    CoroutineScope(Dispatchers.Main).launch {
                                                        com.demo.kwaitsan.store.RuleStore.removeGroup(group.id)
                                                        Toast.makeText(context, "已刪除：${group.name}", Toast.LENGTH_SHORT).show()
                                                    }
                                                } else {
                                                    Toast.makeText(context, "內置規則無法刪除", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            headlineColor = MaterialTheme.colorScheme.onSurface,
                            supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            leadingIconColor = if (group.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(200.dp))
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("導入訂閱規則") },
            text = {
                Column {
                    Text(
                        text = "輸入 GKD 訂閱規則 URL（JSON 格式）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importUrl,
                        onValueChange = { importUrl = it },
                        placeholder = { Text("https://...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (importUrl.isNotBlank()) {
                            showImportDialog = false
                            isLoading = true
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    var url = importUrl.trim()
                                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                                        url = "https://$url"
                                    }
                                    val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                                    connection.instanceFollowRedirects = true
                                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                                    connection.setRequestProperty("Accept", "application/json, text/plain, */*")
                                    connection.connectTimeout = 30000
                                    connection.readTimeout = 30000
                                    val responseCode = connection.responseCode
                                    if (responseCode != java.net.HttpURLConnection.HTTP_OK) {
                                        withContext(Dispatchers.Main) {
                                            isLoading = false
                                            Toast.makeText(context, "服務器返回錯誤：$responseCode", Toast.LENGTH_LONG).show()
                                        }
                                        connection.disconnect()
                                        return@launch
                                    }
                                    val content = connection.inputStream.bufferedReader().use { it.readText() }
                                    connection.disconnect()
                                    if (content.isBlank() || content.length < 10) {
                                        withContext(Dispatchers.Main) {
                                            isLoading = false
                                            Toast.makeText(context, "下載內容為空", Toast.LENGTH_LONG).show()
                                        }
                                        return@launch
                                    }
                                    com.demo.kwaitsan.util.Logger.info("URL导入", "Downloaded ${content.length} bytes from $url")
                                    val result = com.demo.kwaitsan.store.RuleStore.importFromJson(content)
                                    withContext(Dispatchers.Main) {
                                        isLoading = false
                                        result.onSuccess { group ->
                                            refreshGroups()
                                            Toast.makeText(context, "已導入：${group.name}（${group.ruleCount} 條規則）", Toast.LENGTH_LONG).show()
                                        }.onFailure { e ->
                                            Toast.makeText(context, "導入失敗：${e.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) {
                                        isLoading = false
                                        Toast.makeText(context, "網絡請求失敗：${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        }
                    },
                    enabled = importUrl.isNotBlank()
                ) {
                    Text("導入")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImportDialog = false
                    importUrl = ""
                }) {
                    Text("取消")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(scrollBehavior: TopAppBarScrollBehavior? = null) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var records by remember { mutableStateOf(com.demo.kwaitsan.data.RecordStore.records.toList()) }
    var todayCount by remember { mutableIntStateOf(com.demo.kwaitsan.data.RecordStore.getTodayCount()) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            records = com.demo.kwaitsan.data.RecordStore.records.toList()
            todayCount = com.demo.kwaitsan.data.RecordStore.getTodayCount()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (scrollBehavior != null) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else Modifier
            )
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "今日已跳過 $todayCount 次",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.primary
            )
            if (records.isNotEmpty()) {
                TextButton(
                    onClick = {
                        com.demo.kwaitsan.util.HapticFeedback.perform(context)
                        com.demo.kwaitsan.data.RecordStore.clearRecords()
                    }
                ) {
                    Text("清除記錄")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (records.isEmpty()) {
            Text(
                text = "暫無跳過記錄",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            records.forEachIndexed { index, record ->
                val position = when {
                    records.size == 1 -> SegmentedPosition.Single
                    index == 0 -> SegmentedPosition.Top
                    index == records.size - 1 -> SegmentedPosition.Bottom
                    else -> SegmentedPosition.Middle
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = position.shape(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    ListItem(
                        headlineContent = {
                            Text(
                                text = record.appName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        supportingContent = {
                            Text(
                                text = record.ruleName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingContent = {
                            Text(
                                text = record.formattedTime(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            headlineColor = MaterialTheme.colorScheme.onSurface,
                            supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(200.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    scrollBehavior: TopAppBarScrollBehavior? = null,
    subScreen: SubScreen = SubScreen.None,
    onSubScreenChange: (SubScreen) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    var darkModeExpanded by remember { mutableStateOf(false) }
    var darkModeOption by remember { mutableStateOf(com.demo.kwaitsan.store.SettingsStore.darkMode.value) }

    BackHandler(enabled = subScreen != SubScreen.None) {
        onBack()
    }

    AnimatedContent(
        targetState = subScreen,
        transitionSpec = {
            fadeIn(
                animationSpec = tween(210, delayMillis = 90)
            ) togetherWith fadeOut(animationSpec = tween(90))
        },
        label = "SubScreenTransition"
    ) { target ->
        when (target) {
            SubScreen.Notification -> NotificationSettingsScreen(onBack = onBack)
            SubScreen.Log -> LogViewerSubScreen(onBack = onBack)
            SubScreen.About -> AboutSubScreen(onBack = onBack)
            SubScreen.None -> SettingsContent(
                context = context,
                activity = activity,
                darkModeExpanded = darkModeExpanded,
                darkModeOption = darkModeOption,
                onDarkModeExpandedChange = { darkModeExpanded = it },
                onDarkModeOptionChange = { darkModeOption = it },
                onNavigateToNotificationSettings = { onSubScreenChange(SubScreen.Notification) },
                onNavigateToLog = { onSubScreenChange(SubScreen.Log) },
                onNavigateToAbout = { onSubScreenChange(SubScreen.About) },
                scrollBehavior = scrollBehavior
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { Text("關於") },
                navigationIcon = {
                    IconButton(onClick = {
                        com.demo.kwaitsan.util.HapticFeedback.perform(context)
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "AccessBill",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "版本 1.0.0",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SegmentedListItem(
                    headline = "GKD 項目",
                    supporting = "查看開源項目 gkd-kit/gkd",
                    leadingIcon = Icons.Default.Code,
                    position = SegmentedPosition.Top,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, "https://github.com/gkd-kit/gkd".toUri())
                        context.startActivity(intent)
                    }
                )
                SegmentedListItem(
                    headline = "選擇器文檔",
                    supporting = "GKD 選擇器語法參考",
                    leadingIcon = Icons.Default.Gavel,
                    position = SegmentedPosition.Middle,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, "https://gkd.li/guide/selector".toUri())
                        context.startActivity(intent)
                    }
                )
                SegmentedListItem(
                    headline = "開源許可",
                    supporting = "GPL-3.0 License",
                    leadingIcon = Icons.Default.Star,
                    position = SegmentedPosition.Bottom,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, "https://github.com/gkd-kit/gkd/blob/main/LICENSE".toUri())
                        context.startActivity(intent)
                    }
                )
            }
            Spacer(modifier = Modifier.height(200.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogViewerSubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var logContent by remember { mutableStateOf(com.demo.kwaitsan.util.Logger.getLogContent()) }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { Text("日誌") },
                navigationIcon = {
                    IconButton(onClick = {
                        com.demo.kwaitsan.util.HapticFeedback.perform(context)
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        com.demo.kwaitsan.util.HapticFeedback.perform(context)
                        com.demo.kwaitsan.util.Logger.clearLogs()
                        logContent = com.demo.kwaitsan.util.Logger.getLogContent()
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "清除日誌")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                Text(
                    text = logContent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Button(
                    onClick = {
                        logContent = com.demo.kwaitsan.util.Logger.getLogContent()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 4.dp, bottomEnd = 4.dp, bottomStart = 24.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("刷新")
                }
                Button(
                    onClick = {
                        com.demo.kwaitsan.util.Logger.clearLogs()
                        logContent = com.demo.kwaitsan.util.Logger.getLogContent()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 24.dp, bottomEnd = 24.dp, bottomStart = 4.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("清除日誌")
                }
            }
            Spacer(modifier = Modifier.height(200.dp))
        }
    }
}

enum class SubScreen {
    None, Notification, Log, About
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(
    context: android.content.Context,
    activity: ComponentActivity?,
    darkModeExpanded: Boolean,
    darkModeOption: String,
    onDarkModeExpandedChange: (Boolean) -> Unit,
    onDarkModeOptionChange: (String) -> Unit,
    onNavigateToNotificationSettings: () -> Unit,
    onNavigateToLog: () -> Unit,
    onNavigateToAbout: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (scrollBehavior != null) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else Modifier
            )
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "一般",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SegmentedListItem(
                headline = "通知設定",
                supporting = "常駐通知與系統通知管理",
                leadingIcon = Icons.Default.Notifications,
                position = SegmentedPosition.Top,
                onClick = onNavigateToNotificationSettings
            )
            SegmentedListItem(
                headline = "無障礙服務",
                supporting = "管理無障礙權限與規則",
                leadingIcon = Icons.Default.Accessibility,
                position = SegmentedPosition.Middle,
                onClick = {
                    val componentName = "${context.packageName}/com.demo.kwaitsan.a11y.AccessBillA11yService"
                    val intent = Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                        putExtra(":settings:fragment_args_key", componentName)
                        putExtra(":settings:show_fragment", "com.android.settings.accessibility.ToggleAccessibilityServicePreferenceFragment")
                        putExtra(":settings:show_fragment_args", true)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        context.startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                }
            )
            SegmentedListItem(
                headline = "電池優化",
                supporting = "允許後臺運行",
                leadingIcon = Icons.Default.BatterySaver,
                position = SegmentedPosition.Bottom,
                onClick = {
                    val packageName = context.packageName
                    val intent = Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    if (intent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(intent)
                    } else {
                        val fallbackIntent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = android.net.Uri.parse("package:$packageName")
                        }
                        context.startActivity(fallbackIntent)
                    }
                }
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "個人化",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = { onDarkModeExpandedChange(true) }
                    ),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 4.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                ListItem(
                    headlineContent = {
                        Text(
                            text = "深色模式",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    supportingContent = {
                        Text(
                            text = darkModeOption,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Brightness4,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        headlineColor = MaterialTheme.colorScheme.onSurface,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        leadingIconColor = MaterialTheme.colorScheme.secondary
                    )
                )
                DropdownMenu(
                    expanded = darkModeExpanded,
                    onDismissRequest = { onDarkModeExpandedChange(false) }
                ) {
                    com.demo.kwaitsan.store.SettingsStore.DarkMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode.value) },
                            onClick = {
                                onDarkModeOptionChange(mode.value)
                                onDarkModeExpandedChange(false)
                                com.demo.kwaitsan.store.SettingsStore.darkMode = mode
                                activity?.recreate()
                            }
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                ListItem(
                    headlineContent = {
                        Text(
                            text = "觸覺反饋",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    supportingContent = {
                        Text(
                            text = "點擊時提供震動反饋",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    trailingContent = {
                        var hapticEnabled by remember { mutableStateOf(com.demo.kwaitsan.store.SettingsStore.hapticEnabled) }
                        Switch(
                            checked = hapticEnabled,
                            onCheckedChange = {
                                hapticEnabled = it
                                com.demo.kwaitsan.store.SettingsStore.hapticEnabled = it
                            }
                        )
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        headlineColor = MaterialTheme.colorScheme.onSurface,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        leadingIconColor = MaterialTheme.colorScheme.secondary,
                        trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "其他",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SegmentedListItem(
                headline = "日誌",
                supporting = "查看應用運行記錄",
                leadingIcon = Icons.Default.Description,
                position = SegmentedPosition.Top,
                onClick = onNavigateToLog
            )
            SegmentedListItem(
                headline = "關於",
                supporting = "版本資訊與開源許可",
                leadingIcon = Icons.Default.Info,
                position = SegmentedPosition.Bottom,
                onClick = onNavigateToAbout
            )
        }
        Spacer(modifier = Modifier.height(200.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var keepAlive by remember { mutableStateOf(com.demo.kwaitsan.store.SettingsStore.keepAliveEnabled) }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { Text("通知設定") },
                navigationIcon = {
                    IconButton(onClick = {
                        com.demo.kwaitsan.util.HapticFeedback.perform(context)
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 4.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    ListItem(
                        headlineContent = {
                            Text(
                                text = "常駐通知保活",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "保持後臺運行防止被系統清理",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Default.BatterySaver,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingContent = {
                            Switch(
                                checked = keepAlive,
                                onCheckedChange = {
                                    keepAlive = it
                                    com.demo.kwaitsan.store.SettingsStore.keepAliveEnabled = it
                                    com.demo.kwaitsan.a11y.AccessBillA11yService.notifyKeepAliveChanged()
                                }
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            headlineColor = MaterialTheme.colorScheme.onSurface,
                            supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            leadingIconColor = MaterialTheme.colorScheme.primary,
                            trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = {
                                com.demo.kwaitsan.util.HapticFeedback.perform(context)
                                val intent = Intent().apply {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        action = android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                        putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    val intent2 = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = android.net.Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent2)
                                }
                            }
                        ),
                    shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    ListItem(
                        headlineContent = {
                            Text(
                                text = "系統通知設定",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        supportingContent = {
                            Text(
                                text = "管理系統通知頻道與權限",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            headlineColor = MaterialTheme.colorScheme.onSurface,
                            supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            leadingIconColor = MaterialTheme.colorScheme.secondary,
                            trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(200.dp))
        }
    }
}