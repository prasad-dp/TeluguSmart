package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ads.AdManager
import com.example.billing.BillingManager
import com.example.data.AppLanguage
import com.example.data.KeyboardPreferences
import com.example.ui.components.AdFreeUpgradeDialog
import com.example.ui.components.TeluguSmartLogo
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupWizardScreen
import com.example.ui.screens.ThemePickerScreen
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryDark
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.LightBorder
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.appStringsFor
import kotlinx.coroutines.launch

enum class MainTab(
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    LAYOUTS("Layouts", Icons.Default.GridView, "nav_tab_layouts"),
    THEMES("Themes", Icons.Default.Palette, "nav_tab_themes"),
    SETTINGS("Settings", Icons.Default.Settings, "nav_tab_settings")
}

class MainActivity : ComponentActivity() {

    private lateinit var billingManager: BillingManager

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = TeluguSmartApplication.instance.repository
        billingManager = BillingManager(this, repository)
        billingManager.startConnection()
        AdManager.initialize(this, repository.isAdFree.value)

        setContent {
            val context = LocalContext.current
            val activity = context as? Activity
            val sharedPrefs = remember { context.getSharedPreferences("telugu_smart_prefs", Context.MODE_PRIVATE) }
            var isDarkMode by remember { mutableStateOf(sharedPrefs.getBoolean("dark_mode", false)) }
            var isSetupDone by remember { mutableStateOf(sharedPrefs.getBoolean("setup_completed", false)) }
            var showSetupWizard by remember { mutableStateOf(!isSetupDone) }
            var currentTab by remember { mutableStateOf(MainTab.LAYOUTS) }
            var showMenu by remember { mutableStateOf(false) }
            var showAdFreeDialog by remember { mutableStateOf(false) }

            val toggleDarkMode = {
                val updated = !isDarkMode
                isDarkMode = updated
                sharedPrefs.edit().putBoolean("dark_mode", updated).apply()
            }

            val preferences: KeyboardPreferences by repository.preferences.collectAsState(initial = KeyboardPreferences())
            val isAdFree by repository.isAdFree.collectAsState()
            val proPassExpiryMs by repository.proPassExpiryMs.collectAsState()
            val priceText by billingManager.formattedPrice.collectAsState()
            val billingMessage by billingManager.billingMessage.collectAsState()
            val hasProAccess = isAdFree || System.currentTimeMillis() < proPassExpiryMs

            val scope = rememberCoroutineScope()

            LaunchedEffect(isAdFree) {
                AdManager.updateAdFreeState(context, isAdFree)
            }

            LaunchedEffect(billingMessage) {
                billingMessage?.let { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    billingManager.clearMessage()
                }
            }

            // Check if IME is enabled/selected
            val checkImeActive = {
                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                val enabledList = imm?.enabledInputMethodList ?: emptyList()
                val isEnabled = enabledList.any { it.packageName == context.packageName }
                val currentIme = Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.DEFAULT_INPUT_METHOD
                ) ?: ""
                val isSelected = currentIme.contains(context.packageName)
                if (isEnabled && isSelected) {
                    isSetupDone = true
                    sharedPrefs.edit().putBoolean("setup_completed", true).apply()
                    showSetupWizard = false
                }
            }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        checkImeActive()
                        billingManager.queryExistingPurchases()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            LaunchedEffect(Unit) {
                checkImeActive()
            }

            MyApplicationTheme(darkTheme = isDarkMode) {
                CompositionLocalProvider(LocalAppStrings provides appStringsFor(preferences.appLanguage)) {
                    val strings = LocalAppStrings.current
                    if (showSetupWizard) {
                    SetupWizardScreen(
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = toggleDarkMode,
                        onComplete = {
                            isSetupDone = true
                            sharedPrefs.edit().putBoolean("setup_completed", true).apply()
                            showSetupWizard = false
                        }
                    )
                } else {
                    BackHandler(enabled = currentTab != MainTab.LAYOUTS) {
                        currentTab = MainTab.LAYOUTS
                    }

                    val activeBrand = if (isDarkMode) BrandPrimaryDark else BrandPrimary

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        TeluguSmartLogo(
                                            size = 38.dp,
                                            showText = false,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isDarkMode) DarkBorder else LightBorder
                                            ),
                                            elevation = 2.dp,
                                            modifier = Modifier.testTag("app_bar_icon")
                                        )
                                        Column {
                                            Text(
                                                text = strings.appTitle,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                letterSpacing = 0.2.sp
                                            )
                                            Text(
                                                text = strings.appSubtitle,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = activeBrand
                                            )
                                        }
                                    }
                                },
                                actions = {
                                    // Ad-Free / PRO Status Pill
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (isAdFree) activeBrand.copy(alpha = 0.16f) else Color(0xFFF59E0B).copy(alpha = 0.15f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isAdFree) activeBrand.copy(alpha = 0.45f) else Color(0xFFF59E0B).copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .padding(end = 4.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { showAdFreeDialog = true }
                                            .testTag("top_bar_ad_free_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.WorkspacePremium,
                                                contentDescription = "Ad-Free Status",
                                                tint = if (isAdFree) activeBrand else Color(0xFFF59E0B),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isAdFree) strings.proPill else strings.adFreePill,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isAdFree) activeBrand else Color(0xFFD97706)
                                            )
                                        }
                                    }

                                    // Dark Mode Toggle with 48dp minimum touch target
                                    IconButton(
                                        onClick = toggleDarkMode,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("top_bar_dark_mode_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                            contentDescription = "Toggle Light/Dark Theme",
                                            tint = if (isDarkMode) Color(0xFFFBBF24) else Color(0xFF475569)
                                        )
                                    }

                                    Box {
                                        IconButton(
                                            onClick = { showMenu = true },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MoreVert,
                                                contentDescription = "More Options",
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = showMenu,
                                            onDismissRequest = { showMenu = false }
                                        ) {
                                            DropdownMenuItem(
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Translate,
                                                        contentDescription = null,
                                                        tint = activeBrand
                                                    )
                                                },
                                                text = { Text(strings.switchLanguageMenu) },
                                                onClick = {
                                                    showMenu = false
                                                    val nextLang = if (preferences.appLanguage == AppLanguage.ENGLISH) {
                                                        AppLanguage.TELUGU
                                                    } else {
                                                        AppLanguage.ENGLISH
                                                    }
                                                    scope.launch {
                                                        repository.updatePreferences(preferences.copy(appLanguage = nextLang))
                                                    }
                                                }
                                            )
                                            DropdownMenuItem(
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.WorkspacePremium,
                                                        contentDescription = null,
                                                        tint = Color(0xFFF59E0B)
                                                    )
                                                },
                                                text = { Text(if (isAdFree) strings.adFreeActiveTitle else "${strings.goAdFreeTitle} ($priceText)") },
                                                onClick = {
                                                    showMenu = false
                                                    showAdFreeDialog = true
                                                }
                                            )
                                            DropdownMenuItem(
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.RestartAlt,
                                                        contentDescription = null,
                                                        tint = activeBrand
                                                    )
                                                },
                                                text = { Text(strings.rerunSetupWizard) },
                                                onClick = {
                                                    showMenu = false
                                                    showSetupWizard = true
                                                }
                                            )
                                            DropdownMenuItem(
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Share,
                                                        contentDescription = null,
                                                        tint = activeBrand
                                                    )
                                                },
                                                text = { Text(strings.shareKeyboard) },
                                                onClick = {
                                                    showMenu = false
                                                    try {
                                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                            type = "text/plain"
                                                            putExtra(
                                                                Intent.EXTRA_TEXT,
                                                                "Experience fast, beautiful, and secure Telugu typing with TeluguSmart Keyboard! \uD83D\uDE80 Download: https://play.google.com/store/apps/details?id=${context.packageName}"
                                                            )
                                                            putExtra(Intent.EXTRA_SUBJECT, "TeluguSmart Keyboard")
                                                        }
                                                        val shareIntent = Intent.createChooser(sendIntent, "Share TeluguSmart Keyboard via")
                                                        startActivity(shareIntent)
                                                    } catch (e: Exception) {
                                                        e.printStackTrace()
                                                    }
                                                }
                                            )
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    titleContentColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp,
                                modifier = Modifier.defaultMinSize(minHeight = 68.dp)
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val isSelected = currentTab == tab
                                    val tabTitle = when (tab) {
                                        MainTab.LAYOUTS -> strings.tabLayouts
                                        MainTab.THEMES -> strings.tabThemes
                                        MainTab.SETTINGS -> strings.tabSettings
                                    }
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tabTitle,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tabTitle,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = if (isDarkMode) Color(0xFF10B981) else Color(0xFF047857),
                                            selectedTextColor = if (isDarkMode) Color(0xFF10B981) else Color(0xFF047857),
                                            indicatorColor = if (isDarkMode) Color(0xFF064E3B) else Color(0xFFD1FAE5),
                                            unselectedIconColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B),
                                            unselectedTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .background(MaterialTheme.colorScheme.background)
                        ) {
                            Crossfade(
                                targetState = currentTab,
                                animationSpec = tween(durationMillis = 200),
                                label = "main_tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    MainTab.LAYOUTS -> {
                                        HomeScreen(
                                            preferences = preferences,
                                            onUpdatePreferences = { updated ->
                                                scope.launch { repository.updatePreferences(updated) }
                                            },
                                            isDarkMode = isDarkMode
                                        )
                                    }
                                    MainTab.THEMES -> {
                                        ThemePickerScreen(
                                            preferences = preferences,
                                            onUpdatePreferences = { updated ->
                                                scope.launch { repository.updatePreferences(updated) }
                                            },
                                            isDarkMode = isDarkMode,
                                            isAdFree = isAdFree,
                                            hasProAccess = hasProAccess,
                                            priceText = priceText,
                                            onGrantTemporaryPro = {
                                                repository.grantTemporaryProPass()
                                            },
                                            onOpenAdFreeDialog = {
                                                showAdFreeDialog = true
                                            }
                                        )
                                    }
                                    MainTab.SETTINGS -> {
                                        SettingsScreen(
                                            preferences = preferences,
                                            onUpdatePreferences = { updated ->
                                                scope.launch { repository.updatePreferences(updated) }
                                            },
                                            isDarkMode = isDarkMode,
                                            isAdFree = isAdFree,
                                            priceText = priceText,
                                            onOpenAdFreeDialog = {
                                                showAdFreeDialog = true
                                            },
                                            onClearLearnedWords = {
                                                scope.launch { repository.clearAllUserWords() }
                                            },
                                            onNavigateToThemes = {
                                                currentTab = MainTab.THEMES
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showAdFreeDialog) {
                        AdFreeUpgradeDialog(
                            isAdFree = isAdFree,
                            priceText = priceText,
                            isDarkMode = isDarkMode,
                            onPurchaseClick = {
                                activity?.let { act ->
                                    billingManager.launchAdFreePurchase(act)
                                }
                                showAdFreeDialog = false
                            },
                            onRestoreClick = {
                                billingManager.queryExistingPurchases { owned ->
                                    Toast.makeText(
                                        context,
                                        if (owned) "Ad-Free Pass restored!" else "No previous purchase found.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onDismiss = { showAdFreeDialog = false }
                        )
                    }
                }
                }
            }
        }
    }

    override fun onDestroy() {
        if (::billingManager.isInitialized) {
            billingManager.endConnection()
        }
        super.onDestroy()
    }
}
