package cat.fukuchan.yesno.feature.approve

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalFlexBoxApi
import androidx.compose.foundation.layout.FlexAlignItems
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTooltipState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

import cat.fukuchan.yesno.core.domain.Joke
import cat.fukuchan.yesno.core.ui.pets.PetsPlayground
import cat.fukuchan.yesno.core.domain.PendingApproval
import cat.fukuchan.yesno.core.domain.ServerState
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeScreenState,
    modifier: Modifier = Modifier,
) {
    val running = state.serverState as? ServerState.Running
    val isRunning = running != null
    val tooltipState = rememberTooltipState()
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = { HomeTopBar(state) },
        floatingActionButton = {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
                tooltip = {
                    PlainTooltip {
                        Text(
                            if (isRunning) "Tap to stop server" else "Tap to start server",
                        )
                    }
                },
                state = tooltipState,
            ) {
                FloatingActionButton(
                    onClick = {
                        state.onToggleServer()
                        scope.launch { tooltipState.dismiss() }
                    },
                    containerColor = if (isRunning) Color(0xFF4CAF50) else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Stop server" else "Start server",
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            PetsPlayground(modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding))
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
            ) {
                if (state.pendingApproval != null) {
                    ApprovalContent(
                        pending = state.pendingApproval!!,
                        onApprove = state::onApprove,
                        onReject = state::onReject,
                    )
                } else {
                    IdlePlaceholder(
                        isRunning = isRunning,
                        deviceIp = state.deviceIp,
                        port = running?.port,
                        fingerprint = state.fingerprint,
                        joke = state.joke,
                        onNextJoke = state::onNextJoke,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(state: HomeScreenState) {
    var menuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text("Yes-No Anywhere")
        },
        actions = {
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("QR Code") },
                        onClick = {
                            menuExpanded = false
                            state.onNavigateToQrCode()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Logs") },
                        onClick = {
                            menuExpanded = false
                            state.onNavigateToLogs()
                        },
                    )
                }
            }
        },
    )
}

@Composable
private fun IdlePlaceholder(
    isRunning: Boolean,
    deviceIp: String?,
    port: Int?,
    fingerprint: String,
    joke: Joke?,
    onNextJoke: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 120.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isRunning) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    BouncingText(
                        text = "Waiting for requests...",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = "Server is stopped",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (isRunning && deviceIp != null && port != null) {
                Spacer(modifier = Modifier.height(8.dp))
                SelectionContainer {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "https://$deviceIp:$port",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "sha256:$fingerprint",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            }

            if (joke != null) {
                Spacer(modifier = Modifier.height(64.dp))
                OutlinedCard(
                    onClick = onNextJoke,
                    modifier = Modifier.padding(horizontal = 24.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = joke.setup,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\uD83D\uDE0E ${joke.punchline}",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFlexBoxApi::class)
@Composable
private fun ApprovalContent(
    pending: PendingApproval,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    Column(modifier = Modifier
        .verticalScroll(rememberScrollState())
        .padding(bottom = 120.dp)) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val iconSize = with(LocalDensity.current) {
                MaterialTheme.typography.headlineSmall.fontSize.toDp()
            }
            Icon(
                imageVector = Icons.Default.SmartToy,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                tint = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Approve: ${pending.request.toolName}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        FlexBox(
            config = {
                wrap(FlexWrap.Wrap)
                alignItems(FlexAlignItems.Stretch)
                gap(8.dp)
            },
        ) {
            for ((key, value) in pending.request.toolInput) {
                val displayValue = when (value) {
                    is JsonPrimitive -> value.content
                    else -> value.toString()
                }
                OutlinedCard(
                    modifier = Modifier.flex { basis(240.dp); grow(1f) },
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = key,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = displayValue,
                            fontSize = MaterialTheme.typography.bodySmall.fontSize,
                            fontFamily = FontFamily.Monospace,
                            style = TextStyle(lineBreak = LineBreak.Paragraph),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Button(
                onClick = onReject,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text("No", style = MaterialTheme.typography.titleMedium)
            }
            Button(
                onClick = onApprove,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                ),
            ) {
                Text("Yes", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun BouncingText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "bounce")
    val phase by
    transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f * PI.toFloat(),
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 4000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "phase",
    )

    Row(modifier = modifier) {
        text.forEachIndexed { index, char ->
            val charPhase = phase - index * 0.25f
            val fourPi = 4f * PI.toFloat()
            val twoPi = 2f * PI.toFloat()
            val norm = ((charPhase % fourPi) + fourPi) % fourPi
            val bounce = if (norm < twoPi) {
                (-sin(norm).coerceAtLeast(0f) * 8f)
            } else {
                0f
            }
            Text(
                text = char.toString(),
                style = style,
                color = color,
                modifier = Modifier.graphicsLayer { translationY = bounce.dp.toPx() },
            )
        }
    }
}
