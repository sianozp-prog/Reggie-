package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.example.ui.theme.AutoAwesome
import androidx.compose.material.icons.filled.Close
import com.example.ui.theme.DeleteSweep
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.repository.AiChatTurn
import com.example.data.repository.AiStreamState
import com.example.ui.theme.ChelseaRoyalBlue
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedTint
import com.example.ui.theme.ElectricCobalt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TacticianAiSheet(
    history: List<AiChatTurn>,
    streamState: AiStreamState,
    onSendQuestion: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val prompts = listOf(
        "Preview our next Chelsea fixture",
        "Key midfield battles in our 4-2-3-1",
        "How does our league form look?"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricCobalt)
                    Column {
                        Text("ONLYCFC Tactical Analyst", style = MaterialTheme.typography.headlineSmall)
                        Text("Powered by Gemini via Firebase AI Logic", style = MaterialTheme.typography.labelSmall, color = CoolSlate)
                    }
                }
                Row {
                    if (history.isNotEmpty()) {
                        IconButton(onClick = onClearChat) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear conversation", tint = CoolSlate)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close tactical analyst")
                    }
                }
            }

            if (history.isEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    prompts.forEach { p ->
                        FilterChip(
                            selected = false,
                            onClick = { onSendQuestion(p) },
                            label = { Text(p, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (history.isEmpty() && streamState is AiStreamState.Idle) {
                    Text(
                        "Ask about Chelsea tactical setups, upcoming match keys, or squad roles. Analysis stays strictly grounded in live ONLYCFC match and table context.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoolSlate
                    )
                }

                history.forEach { turn ->
                    val bg = if (turn.isUser) ChelseaRoyalBlue.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
                    Surface(
                        color = bg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (turn.isUser) ElectricCobalt.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (turn.isUser) "YOU" else "TACTICAL ANALYST",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (turn.isUser) ElectricCobalt else CoolSlate
                            )
                            Text(turn.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                when (streamState) {
                    is AiStreamState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ElectricCobalt)
                            Text("Analyzing Chelsea tactical context...", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        }
                    }
                    is AiStreamState.Streaming -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("TACTICAL ANALYST", style = MaterialTheme.typography.labelSmall, color = ElectricCobalt)
                                Text(streamState.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    is AiStreamState.Error -> {
                        Surface(
                            color = CrimsonRedTint,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = streamState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    else -> Unit
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask ONLYCFC Tactical Analyst...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_tactician_input"),
                    singleLine = true
                )
                IconButton(
                    onClick = {
                        val q = input
                        input = ""
                        onSendQuestion(q)
                    },
                    enabled = input.isNotBlank() && streamState !is AiStreamState.Loading && streamState !is AiStreamState.Streaming,
                    modifier = Modifier.testTag("ai_tactician_send")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Ask tactical analyst", tint = ElectricCobalt)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
