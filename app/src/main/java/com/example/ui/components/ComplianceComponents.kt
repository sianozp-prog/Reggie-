package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.example.ui.theme.DeleteForever
import com.example.ui.theme.Gavel
import com.example.ui.theme.PrivacyTip
import com.example.ui.theme.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedTint
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldTint

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInPromptSheet(
    reasonMessage: String,
    onSignInSuccess: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.onlycfc_monogram_icon_1796571622959),
                    contentDescription = "ONLYCFC Monogram",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BroadcastBadge(
                        text = "UNOFFICIAL FAN APP",
                        containerColor = ChelseaRoyalBlue,
                        contentColor = Color.White
                    )
                    Text("Sign In to Join The Shed End", style = MaterialTheme.typography.headlineSmall)
                }
            }

            Text(
                text = reasonMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Included with Google Sign-In:", style = MaterialTheme.typography.labelLarge, color = ElectricCobalt)
                    Text("• Publish threads, threaded replies, likes & poll votes", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    Text("• Submit Predict & Win scores and Fan Player Ratings", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    Text("• Sync saved articles and favourite player preferences", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = CrimsonRedTint,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onSignInSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("prompt_google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Signing in...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Text("Sign in with Google", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenPrivacyPolicy,
                    modifier = Modifier.testTag("prompt_privacy_policy_button")
                ) {
                    Text("Privacy Policy", color = ElectricCobalt)
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("prompt_continue_guest_button")
                ) {
                    Text("Continue as Guest", color = CoolSlate)
                }
            }

            Text(
                text = stringResource(R.string.independent_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = ElectricCobalt)
        },
        title = {
            Text(
                "Privacy Policy & Data Safety",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.testTag("privacy_policy_dialog_title")
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BroadcastBadge("INDEPENDENT FAN APP", PitchEmeraldTint, PitchEmerald)
                Text(
                    stringResource(R.string.independent_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                PolicySection(
                    title = "1. Guest Browsing vs. Account Data",
                    body = "You can browse matches, tables, squad stats, transfers, and public news without an account. Signing in with Google stores your Firebase UID, display name, email address, Google avatar URL, saved bookmarks, community posts, poll votes, player ratings, and score predictions."
                )
                PolicySection(
                    title = "2. Football Data, Photos & AI Features",
                    body = "Fixtures, standings, and squad lists are fetched from Football-Data.org v4. Player portraits and matchday photos are fetched from TheSportsDB and Wikipedia REST summaries. Tactical briefs and Q&A use Google Firebase AI Logic protected by App Check."
                )
                PolicySection(
                    title = "3. Non-Monetary Community Points",
                    body = "Predict & Win points are strictly virtual supporter bragging rights. ONLYCFC does not support gambling, cash prizes, or paid wagers, and includes zero third-party advertising SDKs."
                )
                PolicySection(
                    title = "4. Account & Data Deletion",
                    body = "You may delete your profile, saved bookmarks, post likes, predictions, player ratings, and Firebase Auth account at any time from More -> Delete Account & Data. For support inquiries contact support@onlycfc.app."
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ChelseaRoyalBlue)
            ) {
                Text("Close")
            }
        }
    )
}

@Composable
fun CommunityGuidelinesDialog(
    requireAcceptance: Boolean,
    onAcceptAndContinue: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(Icons.Filled.Gavel, contentDescription = null, tint = ElectricCobalt)
        },
        title = {
            Text("The Shed End Community Rules", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "To keep ONLYCFC welcoming for Chelsea supporters worldwide, all posts, replies, and ratings must follow these standards:",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
                PolicySection(
                    title = "Respectful Matchday Banter",
                    body = "Zero tolerance for hate speech, slurs, harassment, threats, or personal attacks against supporters, players, or officials."
                )
                PolicySection(
                    title = "No Impersonation or Misinformation",
                    body = "Do not impersonate Chelsea FC staff, journalists, or moderators, and never present unverified transfer rumours as official club confirmations."
                )
                PolicySection(
                    title = "Clean, Safe Discussions (13+)",
                    body = "Keep discussions PG-13 and football-focused. No spam, betting links, malicious URLs, or pirated stream links."
                )
                PolicySection(
                    title = "Reporting & Moderation",
                    body = "Tap the Flag icon on any thread or comment to alert moderators. Moderators may hide or remove policy-breaking content."
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAcceptAndContinue,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                modifier = Modifier.testTag("accept_guidelines_button")
            ) {
                Text(if (requireAcceptance) "I Agree & Continue" else "Got It")
            }
        },
        dismissButton = if (requireAcceptance) {
            {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        } else null
    )
}

@Composable
fun DeleteAccountConfirmDialog(
    isDeleting: Boolean,
    errorMessage: String?,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = CrimsonRed)
        },
        title = {
            Text("Delete Account & Personal Data?", style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "This permanently deletes your ONLYCFC profile, saved article bookmarks, post likes, match predictions, player ratings, and Firebase login account. You may be asked to re-confirm with Google.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = CrimsonRedTint,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = !isDeleting,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_delete_account_button")
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Deleting...")
                } else {
                    Text("Delete Permanently")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun PolicySection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(body, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
    }
}
