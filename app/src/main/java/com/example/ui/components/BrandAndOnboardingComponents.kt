package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserAppPreferences
import com.example.data.model.NewsCategory
import com.example.data.model.SquadPlayer
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.ObsidianBlack
import kotlinx.coroutines.delay

/**
 * Original geometric ONLYCFC monogram (O|C broadcast shield mark).
 * Distinct geometric brand mark — does not imitate the official Chelsea FC lion crest.
 */
@Composable
fun OnlyCfcMonogramBadge(
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(ChelseaRoyalBlue.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val stroke = Stroke(width = this.size.minDimension * 0.13f, cap = StrokeCap.Round)
            val radius = this.size.minDimension * 0.34f
            // Outer geometric 'O' ring
            drawCircle(
                color = ElectricCobalt,
                radius = radius,
                center = Offset(center.x - this.size.width * 0.08f, center.y),
                style = stroke
            )
            // Vertical broadcast divider '|'
            drawLine(
                color = Color(0xFFF5F7FA),
                start = Offset(center.x + this.size.width * 0.06f, center.y - radius),
                end = Offset(center.x + this.size.width * 0.06f, center.y + radius),
                strokeWidth = this.size.minDimension * 0.11f,
                cap = StrokeCap.Round
            )
            // Inner 'C' arc accent
            drawArc(
                color = Color(0xFFF5F7FA),
                startAngle = 45f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(center.x + this.size.width * 0.10f, center.y - radius * 0.72f),
                size = androidx.compose.ui.geometry.Size(radius * 1.44f, radius * 1.44f),
                style = Stroke(width = this.size.minDimension * 0.11f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun OnlyCfcWordmark(modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)) {
                append("ONLY")
            }
            withStyle(SpanStyle(color = ElectricCobalt, fontWeight = FontWeight.ExtraBold)) {
                append("CFC")
            }
        },
        fontFamily = ManropeFontFamily,
        fontSize = 20.sp,
        letterSpacing = (-0.5).sp,
        modifier = modifier
    )
}

@Composable
fun OnlyCfcSplashOverlay(
    onFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(260L)
        visible = false
        delay(180L)
        onFinished()
    }
    AnimatedVisibility(
        visible = visible,
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = R.drawable.onlycfc_monogram_icon_1796571622959,
                    contentDescription = "ONLYCFC Monogram",
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OnlyCfcMonogramBadge(size = 28.dp)
                    OnlyCfcWordmark()
                }
                Text(
                    text = "EVERYTHING CHELSEA. ALL IN ONE PLACE.",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolSlate
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyChelseaOnboardingDialog(
    initialFavoritePlayer: String,
    initialPrefs: UserAppPreferences,
    squadPlayers: List<SquadPlayer>,
    onComplete: (favoritePlayer: String, topics: Set<String>, matchdayAlerts: Boolean, transferAlerts: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val allTopics = NewsCategory.entries.map { it.code to it.displayLabel }
    var favoritePlayer by remember { mutableStateOf(initialFavoritePlayer) }
    var selectedTopics by remember {
        mutableStateOf(
            initialPrefs.myChelseaTopics.ifEmpty {
                setOf("NEWS", "TRANSFERS", "MATCH_REPORT", "INJURY_UPDATE")
            }
        )
    }
    var matchdayAlerts by remember { mutableStateOf(initialPrefs.matchdayAlerts) }
    var transferAlerts by remember { mutableStateOf(initialPrefs.transferAlerts) }

    val quickPlayerSuggestions = remember(squadPlayers) {
        squadPlayers.take(6).map { it.name }.ifEmpty {
            listOf("Cole Palmer", "Enzo Fernandez", "Moises Caicedo", "Reece James", "Nicolas Jackson")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OnlyCfcMonogramBadge(size = 28.dp)
                Column {
                    Text("Personalize My Chelsea", style = MaterialTheme.typography.headlineSmall)
                    Text("Tailor your editorial feed & alerts", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("FAVOURITE CHELSEA PLAYER", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                OutlinedTextField(
                    value = favoritePlayer,
                    onValueChange = { favoritePlayer = it },
                    placeholder = { Text("e.g., Cole Palmer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickPlayerSuggestions.forEach { name ->
                        FilterChip(
                            selected = favoritePlayer.equals(name, ignoreCase = true),
                            onClick = { favoritePlayer = name },
                            label = { Text(name, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChelseaRoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text("MY CHELSEA TOPICS", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    allTopics.forEach { (key, label) ->
                        val active = key in selectedTopics
                        FilterChip(
                            selected = active,
                            onClick = {
                                val next = if (active && selectedTopics.size > 1) selectedTopics - key else selectedTopics + key
                                selectedTopics = next
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChelseaRoyalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Matchday Alerts", style = MaterialTheme.typography.titleSmall)
                                Text("Kickoff, lineups & full-time alerts", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                            }
                            Switch(checked = matchdayAlerts, onCheckedChange = { matchdayAlerts = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Transfer Desk Alerts", style = MaterialTheme.typography.titleSmall)
                                Text("Confirmed deals & major reports", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                            }
                            Switch(checked = transferAlerts, onCheckedChange = { transferAlerts = it })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onComplete(favoritePlayer, selectedTopics, matchdayAlerts, transferAlerts) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCobalt),
                modifier = Modifier.testTag("onboarding_save_button")
            ) {
                Text("Save My Chelsea")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Skip")
            }
        }
    )
}
