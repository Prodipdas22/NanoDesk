package com.nanodesk.browser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.view.ViewGroup
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NanoDeskApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NanoDeskApp() {
    val context = LocalContext.current
    val repository = remember { BrowserRepository(context) }
    val tabs = remember { mutableStateListOf<BrowserTab>() }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var address by remember { mutableStateOf("") }
    var showTabs by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var darkMode by remember { mutableStateOf(repository.darkMode) }
    var desktopMode by remember { mutableStateOf(repository.desktopMode) }
    var showMenu by remember { mutableStateOf(false) }

    val selectedTab = tabs.firstOrNull { it.id == selectedId }

    fun makeTab(url: String = "https://www.google.com") {
        val tab = BrowserTab(id = UUID.randomUUID().toString(), url = url)
        tabs.add(tab)
        selectedId = tab.id
        address = url
    }

    fun navigate(raw: String) {
        val target = BrowserController.resolveAddress(raw)
        val tab = tabs.firstOrNull { it.id == selectedId } ?: return
        tab.url = target
        address = target
        tab.webView?.loadUrl(target)
    }

    LaunchedEffect(Unit) {
        if (tabs.isEmpty()) makeTab()
    }
    LaunchedEffect(selectedId) {
        address = selectedTab?.url.orEmpty()
    }

    BackHandler(enabled = selectedTab?.webView?.canGoBack() == true) {
        selectedTab?.webView?.goBack()
    }

    MaterialTheme(
        colorScheme = if (darkMode) darkColorScheme(
            primary = Color(0xFF8AB4F8),
            secondary = Color(0xFF80CBC4),
            background = Color(0xFF101318),
            surface = Color(0xFF191E24)
        ) else lightColorScheme()
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("N", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(6.dp))
                        Text("NanoDesk", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { showTabs = true }) {
                            BadgedBox(badge = { Badge { Text(tabs.size.toString()) } }) {
                                Icon(Icons.Default.Tab, contentDescription = "Tabs")
                            }
                        }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                            }
                            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                DropdownMenuItem(text = { Text("Bookmarks") }, onClick = { showMenu = false; showBookmarks = true }, leadingIcon = { Icon(Icons.Default.Bookmark, null) })
                                DropdownMenuItem(text = { Text("History") }, onClick = { showMenu = false; showHistory = true }, leadingIcon = { Icon(Icons.Default.History, null) })
                                DropdownMenuItem(text = { Text("Settings") }, onClick = { showMenu = false; showSettings = true }, leadingIcon = { Icon(Icons.Default.Settings, null) })
                                DropdownMenuItem(text = { Text("New tab") }, onClick = { showMenu = false; makeTab() }, leadingIcon = { Icon(Icons.Default.Add, null) })
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                            placeholder = { Text("Search or enter address") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            trailingIcon = {
                                IconButton(onClick = { navigate(address) }) {
                                    Icon(Icons.Default.ArrowForward, contentDescription = "Go")
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = { navigate(address) })
                        )
                        IconButton(onClick = { selectedTab?.webView?.reload() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reload")
                        }
                    }
                    if (selectedTab != null && selectedTab.progress in 1..99) {
                        LinearProgressIndicator(progress = { selectedTab.progress / 100f }, modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(selected = false, onClick = { selectedTab?.webView?.let { if (it.canGoBack()) it.goBack() } }, icon = { Icon(Icons.Default.ArrowBack, null) }, label = { Text("Back") })
                    NavigationBarItem(selected = false, onClick = { selectedTab?.webView?.let { if (it.canGoForward()) it.goForward() } }, icon = { Icon(Icons.Default.ArrowForward, null) }, label = { Text("Forward") })
                    NavigationBarItem(selected = false, onClick = { makeTab() }, icon = { Icon(Icons.Default.Add, null) }, label = { Text("New") })
                    NavigationBarItem(selected = false, onClick = { selectedTab?.let { repository.addBookmark(it.title, it.url) } }, icon = { Icon(Icons.Default.BookmarkAdd, null) }, label = { Text("Save") })
                    NavigationBarItem(selected = false, onClick = { showTabs = true }, icon = { Icon(Icons.Default.Tab, null) }, label = { Text("Tabs") })
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (selectedTab == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Button(onClick = { makeTab() }) { Text("Open a new tab") }
                    }
                } else {
                    key(selectedTab.id) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                val webView = selectedTab.webView ?: WebView(ctx).also { selectedTab.webView = it }
                                BrowserController.configure(
                                    webView = webView,
                                    desktopMode = desktopMode,
                                    initialUrl = selectedTab.url,
                                    onPageStarted = { url ->
                                        selectedTab.url = url
                                        address = url
                                    },
                                    onPageFinished = { url, title ->
                                        selectedTab.url = url
                                        selectedTab.title = title.ifBlank { url }
                                        address = url
                                        selectedTab.progress = 100
                                        repository.addHistory(title, url)
                                    },
                                    onProgress = { selectedTab.progress = it }
                                )
                                (webView.parent as? ViewGroup)?.removeView(webView)
                                webView
                            },
                            update = { }
                        )
                    }
                }
            }
        }
    }

    if (showTabs) {
        AlertDialog(
            onDismissRequest = { showTabs = false },
            title = { Text("Open tabs (${tabs.size})") },
            text = {
                Column {
                    LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                        items(tabs, key = { it.id }) { tab ->
                            Row(
                                Modifier.fillMaxWidth().clickable { selectedId = tab.id; showTabs = false }.padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(tab.title.ifBlank { "New tab" }, maxLines = 1)
                                    Text(tab.url, style = MaterialTheme.typography.bodySmall, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    tab.webView?.stopLoading()
                                    tab.webView?.destroy()
                                    tabs.remove(tab)
                                    if (selectedId == tab.id) selectedId = tabs.lastOrNull()?.id
                                    if (tabs.isEmpty()) makeTab()
                                }) { Icon(Icons.Default.Close, "Close tab") }
                            }
                        }
                    }
                    TextButton(onClick = { makeTab(); showTabs = false }) { Text("+ New tab") }
                }
            },
            confirmButton = { TextButton(onClick = { showTabs = false }) { Text("Done") } }
        )
    }

    if (showBookmarks) {
        SavedItemsDialog(title = "Bookmarks", entries = repository.bookmarks, onDismiss = { showBookmarks = false }, onOpen = { url -> makeTab(url); showBookmarks = false })
    }
    if (showHistory) {
        SavedItemsDialog(title = "History", entries = repository.history, onDismiss = { showHistory = false }, onOpen = { url -> makeTab(url); showHistory = false })
    }
    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Settings") },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Dark theme", Modifier.weight(1f))
                        Switch(checked = darkMode, onCheckedChange = { darkMode = it; repository.darkMode = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Desktop user agent", Modifier.weight(1f))
                        Switch(checked = desktopMode, onCheckedChange = {
                            desktopMode = it
                            repository.desktopMode = it
                            selectedTab?.webView?.settings?.userAgentString = BrowserController.userAgent(it)
                            selectedTab?.webView?.reload()
                        })
                    }
                    Text("Search engine: Google", style = MaterialTheme.typography.bodySmall)
                    Text("JavaScript: enabled for website compatibility", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } }
        )
    }
}

@Composable
private fun SavedItemsDialog(title: String, entries: List<SavedPage>, onDismiss: () -> Unit, onOpen: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            if (entries.isEmpty()) Text("Nothing saved yet.")
            else LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                items(entries) { item ->
                    Column(Modifier.fillMaxWidth().clickable { onOpen(item.url) }.padding(vertical = 10.dp)) {
                        Text(item.title.ifBlank { item.url }, maxLines = 1)
                        Text(item.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    HorizontalDivider()
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
