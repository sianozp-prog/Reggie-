package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.example.ui.theme.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import com.example.ui.theme.Login
import com.example.ui.theme.Logout
import com.example.ui.theme.AdminPanelSettings
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.Bookmark
import com.example.ui.theme.CleaningServices
import com.example.ui.theme.DarkMode
import com.example.ui.theme.DeleteForever
import com.example.ui.theme.Forum
import com.example.ui.theme.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import com.example.ui.theme.PrivacyTip
import com.example.ui.theme.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.local.UserAppPreferences
import com.example.data.model.UserProfile
import com.example.ui.components.BroadcastBadge
import com.example.ui.components.CommunityGuidelinesDialog
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldTint
import com.example.ui.theme.ScoreCondensedStyle
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoreScreen(
    userProfileState: UiState<UserProfile?>,
    appPreferences: UserAppPreferences,
    communityPoints: Int,
    isAdmin: Boolean,
    bookmarkCount: Int,
    notificationCount: Int,
    onToggleTheme: () -> Unit,
    onSaveProfile: (String, String?, Boolean) -> Unit,
    onUpdateTopics: (Set<String>) -> Unit,
    onUpdateAlertPrefs: (Boolean, Boolean) -> Unit,
    onReopenOnboarding: () -> Unit,
    onClearCache: () -> Unit,
    onOpenCommunity: () -> Unit,
    onOpenTacticianAi: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit,
    isSignedIn: Boolean = true,
    onOpenSignIn: () -> Unit = {},
    onDeleteAccount: () -> Unit = {}
) {
    val profile = (userProfileState as? UiState.Success)?.data
    var editingProfile by remember { mutableStateOf(false) }
    var nameDraft by remember(profile) { mutableStateOf(profile?.displayName ?: "Chelsea Supporter") }
    var favPlayerDraft by remember(profile) { mutableStateOf(profile?.favoritePlayer.orEmpty()) }
    var pushOptIn by remember(profile) { mutableStateOf(profile?.notificationsEnabled ?: true) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showGuidelinesDialog by remember { mutableStateOf(false) }

    val allTopics = listOf(
        "NEWS" to "Club News",
        "MATCH_REPORT" to "Match Reports",
        "FEATURE" to "Tactical Features"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .testTag("more_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("MORE & SUPPORTER HUB", style = MaterialTheme.typography.headlineMedium)
            }

            // 1. My Profile / Guest Supporter Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ChelseaRoyalBlue, MaterialTheme.shapes.large)
                ) {
                    if (!isSignedIn) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(ChelseaRoyalBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Guest Supporter", style = MaterialTheme.typography.titleMedium)
                                        BroadcastBadge("OPEN BROWSING", ChelseaRoyalBlue, Color.White)
                                    }
                                    Text(
                                        "Sign in with Google to unlock The Shed End posts, Predict & Win, polls, and synced bookmarks.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoolSlate
                                    )
                                }
                            }
                            Button(
                                onClick = onOpenSignIn,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("more_sign_in_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                                Spacer(modifier = Modifier.padding(start = 8.dp))
                                Text("Sign in with Google")
                            }
                        }
                    } else {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (!profile?.photoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = profile?.photoUrl,
                                        contentDescription = "Supporter avatar",
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(ChelseaRoyalBlue),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(profile?.displayName ?: "Chelsea Supporter", style = MaterialTheme.typography.titleMedium)
                                        BroadcastBadge(
                                            text = if (isAdmin) "ADMIN" else "SUPPORTER",
                                            containerColor = if (isAdmin) PitchEmeraldTint else ChelseaRoyalBlue,
                                            contentColor = if (isAdmin) PitchEmerald else Color.White
                                        )
                                    }
                                    profile?.email?.let {
                                        Text(it, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "$communityPoints PTS",
                                            style = MaterialTheme.typography.labelLarge.merge(ScoreCondensedStyle),
                                            color = PitchEmerald
                                        )
                                        profile?.favoritePlayer?.takeIf { it.isNotBlank() }?.let {
                                            Text("• Favourite: $it", style = MaterialTheme.typography.labelSmall, color = ElectricCobalt)
                                        }
                                    }
                                }
                                OutlinedButton(onClick = { editingProfile = !editingProfile }) {
                                    Text(if (editingProfile) "Done" else "Edit")
                                }
                            }

                            if (editingProfile) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                OutlinedTextField(
                                    value = nameDraft,
                                    onValueChange = { nameDraft = it },
                                    label = { Text("Display Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = favPlayerDraft,
                                    onValueChange = { favPlayerDraft = it },
                                    label = { Text("Favourite Chelsea Player") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Push-Ready Matchday Alerts", style = MaterialTheme.typography.bodyMedium)
                                    Switch(checked = pushOptIn, onCheckedChange = { pushOptIn = it })
                                }
                                Button(
                                    onClick = {
                                        onSaveProfile(nameDraft, favPlayerDraft, pushOptIn)
                                        editingProfile = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Profile Preferences")
                                }
                            }
                        }
                    }
                }
            }

            // 2. My Chelsea Personalization
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = ElectricCobalt)
                                Text("My Chelsea Personalization", style = MaterialTheme.typography.titleMedium)
                            }
                            TextButton(onClick = onReopenOnboarding) {
                                Text("Setup Wizard")
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            allTopics.forEach { (key, label) ->
                                val active = key in appPreferences.myChelseaTopics
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        val next = if (active && appPreferences.myChelseaTopics.size > 1) {
                                            appPreferences.myChelseaTopics - key
                                        } else {
                                            appPreferences.myChelseaTopics + key
                                        }
                                        onUpdateTopics(next)
                                    },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ChelseaRoyalBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 3. Hub Navigation Links
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MoreMenuRow(
                        icon = Icons.Filled.Forum,
                        title = "The Shed End Community & Polls",
                        subtitle = "Trending threads, threaded replies, likes & Predict & Win",
                        onClick = onOpenCommunity,
                        testTag = "more_community_row"
                    )
                    MoreMenuRow(
                        icon = Icons.Filled.AutoAwesome,
                        title = "ONLYCFC Tactical Analyst (Gemini AI)",
                        subtitle = "Ask tactical questions grounded in live Chelsea match & table data",
                        onClick = onOpenTacticianAi,
                        testTag = "more_tactician_ai_row"
                    )
                    MoreMenuRow(
                        icon = Icons.Filled.Bookmark,
                        title = "Saved Articles ($bookmarkCount)",
                        subtitle = "Read your bookmarked Chelsea news & tactical pieces",
                        onClick = onOpenBookmarks,
                        testTag = "more_bookmarks_row"
                    )
                    if (isAdmin) {
                        MoreMenuRow(
                            icon = Icons.Filled.AdminPanelSettings,
                            title = "Admin Control Room",
                            subtitle = "Publish news, manage transfers, moderate comments & reports",
                            highlight = true,
                            onClick = onOpenAdmin,
                            testTag = "more_admin_row"
                        )
                    }
                }
            }

            // 4. Chelsea Alerts Preferences
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Notifications, contentDescription = null, tint = ElectricCobalt)
                                Text("Chelsea Alerts ($notificationCount)", style = MaterialTheme.typography.titleMedium)
                            }
                            TextButton(onClick = onOpenNotifications, modifier = Modifier.testTag("more_notifications_row")) {
                                Text("View Alerts")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Matchday Alerts", style = MaterialTheme.typography.bodyMedium)
                                Text("Team news, kickoff & final score alerts", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                            }
                            Switch(
                                checked = appPreferences.matchdayAlerts,
                                onCheckedChange = { onUpdateAlertPrefs(it, appPreferences.transferAlerts) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Transfer Desk Alerts", style = MaterialTheme.typography.bodyMedium)
                                Text("Confirmed signings & official loan deals", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                            }
                            Switch(
                                checked = appPreferences.transferAlerts,
                                onCheckedChange = { onUpdateAlertPrefs(appPreferences.matchdayAlerts, it) }
                            )
                        }
                    }
                }
            }

            // 5. Settings (Theme & Cache)
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Filled.DarkMode, contentDescription = null, tint = ElectricCobalt)
                                Column {
                                    Text("Broadcast Dark Mode", style = MaterialTheme.typography.titleSmall)
                                    Text("Default dark theme for matchday viewing", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                                }
                            }
                            Switch(checked = appPreferences.darkTheme, onCheckedChange = { onToggleTheme() })
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Filled.CleaningServices, contentDescription = null, tint = CoolSlate)
                                Column {
                                    Text("Local Feed Cache", style = MaterialTheme.typography.titleSmall)
                                    val syncLabel = if (appPreferences.lastFeedSyncMillis > 0L) {
                                        "Last synced ${SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(appPreferences.lastFeedSyncMillis))}"
                                    } else "No cached feed yet"
                                    Text(syncLabel, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                                }
                            }
                            OutlinedButton(onClick = onClearCache) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }

            // 6. Compliance, Help & About
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MoreMenuRow(
                        icon = Icons.Filled.PrivacyTip,
                        title = "Privacy Policy & Data Safety",
                        subtitle = "How supporter accounts, football feeds, and AI requests are handled",
                        onClick = { showPrivacyDialog = true },
                        testTag = "more_privacy_row"
                    )
                    MoreMenuRow(
                        icon = Icons.Filled.Gavel,
                        title = "The Shed End Community Guidelines",
                        subtitle = "Supporter conduct, rumour etiquette & content moderation rules",
                        onClick = { showGuidelinesDialog = true },
                        testTag = "more_guidelines_row"
                    )
                    MoreMenuRow(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        title = "Help & Support",
                        subtitle = "Live football data policy, Predict & Win rules & reporting",
                        onClick = { showHelpDialog = true },
                        testTag = "more_help_row"
                    )
                    MoreMenuRow(
                        icon = Icons.Filled.Info,
                        title = "About ONLYCFC",
                        subtitle = "Version ${BuildConfig.VERSION_NAME} • Unofficial Independent Fan Platform",
                        onClick = { showAboutDialog = true },
                        testTag = "more_about_row"
                    )
                }
            }

            // 7. Sign Out & Account Deletion (when signed in)
            if (isSignedIn) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onSignOut,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoolSlate),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                            Spacer(modifier = Modifier.padding(start = 8.dp))
                            Text("Sign Out")
                        }
                        OutlinedButton(
                            onClick = onDeleteAccount,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("more_delete_account_row")
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null)
                            Spacer(modifier = Modifier.padding(start = 8.dp))
                            Text("Delete Account & Data")
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.independent_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
            }
        }
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }

    if (showGuidelinesDialog) {
        CommunityGuidelinesDialog(
            requireAcceptance = false,
            onAcceptAndContinue = { showGuidelinesDialog = false },
            onDismiss = { showGuidelinesDialog = false }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("ONLYCFC Help & Support") },
            text = {
                Text(
                    "• Live Data: Fixtures, standings, and squad lists come from Football-Data.org v4 with local caching. ONLYCFC never fabricates live scores or lineups.\n\n" +
                        "• Predict & Win: Earn +30 Community Points for exact scores, +10 for correct outcomes, and +5 for submitting predictions. Points are purely for supporter bragging rights.\n\n" +
                        "• Moderation & Support: Tap the flag icon on any thread or reply to notify moderators, or contact support@onlycfc.app."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Got it") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About ONLYCFC (v${BuildConfig.VERSION_NAME})") },
            text = {
                Text(
                    "${stringResource(R.string.brand_tagline)}\n\n" +
                        "Powered by Football-Data.org v4, TheSportsDB, Wikipedia REST summaries, Firebase Firestore, and Firebase AI Logic (Gemini).\n\n" +
                        stringResource(R.string.independent_disclaimer)
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun MoreMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlight: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (highlight) ElectricCobalt else MaterialTheme.colorScheme.outline,
                MaterialTheme.shapes.large
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(icon, contentDescription = null, tint = if (highlight) ElectricCobalt else ChelseaRoyalBlue)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CoolSlate)
        }
    }
}
