package com.scrabblepro.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrabblepro.app.model.MatchRecords
import com.scrabblepro.app.model.Player
import com.scrabblepro.app.ui.components.OfficialValuesAccordion
import com.scrabblepro.app.ui.components.PlayerAvatar
import com.scrabblepro.app.ui.components.ScrabbleLogoTile
import com.scrabblepro.app.ui.theme.ScrabbleColors
import com.scrabblepro.app.viewmodel.ScrabbleUiState

@Composable
fun ScoreboardScreen(
    state: ScrabbleUiState,
    onNextTurn: () -> Unit,
    onAddPlay: (String) -> Unit,
    onOpenHistory: (String) -> Unit,
    onRequestReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScrabbleColors.CreamBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Minimalist header with Reset Match button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScrabbleLogoTile(letter = "S", points = 1, size = 38.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Scrabble Pro",
                        style = MaterialTheme.typography.titleLarge,
                        color = ScrabbleColors.StoneDark
                    )
                    Text(
                        text = "Partida en curso",
                        style = MaterialTheme.typography.labelSmall,
                        color = ScrabbleColors.StoneMuted
                    )
                }
            }

            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRequestReset()
                },
                shape = RoundedCornerShape(12.dp),
                color = ScrabbleColors.CardWhite,
                border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reiniciar partida",
                        tint = ScrabbleColors.StoneSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Reiniciar",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 13.sp,
                        color = ScrabbleColors.StoneDark
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Active Turn Banner
            state.activePlayer?.let { activePlayer ->
                item(key = "active_turn_banner") {
                    ActiveTurnBanner(
                        activePlayer = activePlayer,
                        onNextTurn = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNextTurn()
                        }
                    )
                }
            }

            // Player Cards
            itemsIndexed(
                items = state.players,
                key = { _, player -> player.id }
            ) { index, player ->
                val isCurrentTurn = index == state.currentTurnIndex
                PlayerScoreCard(
                    player = player,
                    isCurrentTurn = isCurrentTurn,
                    onAddPlay = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddPlay(player.id)
                    },
                    onOpenHistory = {
                        onOpenHistory(player.id)
                    }
                )
            }

            // Dynamic Match Records Card
            item(key = "match_records") {
                MatchRecordsCard(records = state.records)
            }

            // Collapsible Official Spanish Point Values Table
            item(key = "official_values") {
                OfficialValuesAccordion()
            }
        }
    }
}

@Composable
private fun ActiveTurnBanner(
    activePlayer: Player,
    onNextTurn: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "turnPulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ScrabbleColors.StoneDark,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayerAvatar(
                initial = activePlayer.initial,
                colorIndex = activePlayer.avatarColorIndex,
                size = 44.dp,
                isActive = true
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(ScrabbleColors.AmberWood)
                    )
                    Text(
                        text = "TURNO ACTUAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = ScrabbleColors.AmberWood,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                AnimatedContent(
                    targetState = activePlayer.name,
                    transitionSpec = {
                        (slideInVertically { it / 3 } + fadeIn(tween(180)))
                            .togetherWith(slideOutVertically { -it / 3 } + fadeOut(tween(140)))
                    },
                    label = "activePlayerName"
                ) { playerName ->
                    Text(
                        text = playerName,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onNextTurn,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScrabbleColors.AmberWood,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Pasar",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Siguiente turno",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PlayerScoreCard(
    player: Player,
    isCurrentTurn: Boolean,
    onAddPlay: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val animatedScore by animateIntAsState(
        targetValue = player.totalScore,
        animationSpec = tween(durationMillis = 320),
        label = "playerScore"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isCurrentTurn) ScrabbleColors.AmberWood else ScrabbleColors.WarmBorder,
        animationSpec = tween(220),
        label = "cardBorder"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ScrabbleColors.CardWhite,
        border = BorderStroke(if (isCurrentTurn) 2.dp else 1.dp, borderColor),
        shadowElevation = if (isCurrentTurn) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerAvatar(
                    initial = player.initial,
                    colorIndex = player.avatarColorIndex,
                    size = 48.dp,
                    isActive = isCurrentTurn
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = ScrabbleColors.StoneDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isCurrentTurn) {
                            Surface(
                                shape = CircleShape,
                                color = ScrabbleColors.AmberSoftBg
                            ) {
                                Text(
                                    text = "En turno",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ScrabbleColors.AmberWoodDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    val playsLabel = when (player.playCount) {
                        0 -> "Sin jugadas"
                        1 -> "1 jugada"
                        else -> "${player.playCount} jugadas"
                    }
                    Text(
                        text = playsLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScrabbleColors.StoneMuted
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Large score readout
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = animatedScore.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 38.sp,
                        lineHeight = 40.sp,
                        color = if (isCurrentTurn) ScrabbleColors.AmberWoodDark else ScrabbleColors.StoneDark
                    )
                    Text(
                        text = "puntos",
                        style = MaterialTheme.typography.labelSmall,
                        color = ScrabbleColors.StoneMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAddPlay,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCurrentTurn) ScrabbleColors.AmberWood else ScrabbleColors.StoneDark,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Añadir Jugada",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ScrabbleColors.CreamBackground.copy(alpha = 0.6f),
                        contentColor = ScrabbleColors.StoneDark
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                        tint = ScrabbleColors.StoneSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ver Historial",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchRecordsCard(
    records: MatchRecords
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ScrabbleColors.CardWhite,
        border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ScrabbleColors.AmberSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = ScrabbleColors.AmberWoodDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Récords de la Partida",
                        style = MaterialTheme.typography.titleMedium,
                        color = ScrabbleColors.StoneDark
                    )
                    Text(
                        text = if (records.totalPlaysCount == 0) {
                            "Aún no hay jugadas registradas"
                        } else {
                            "${records.totalPlaysCount} ${if (records.totalPlaysCount == 1) "jugada registrada" else "jugadas registradas"}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScrabbleColors.StoneMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Best Word tile
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = ScrabbleColors.CreamBackground,
                    border = BorderStroke(1.dp, ScrabbleColors.SubtleDivider)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = ScrabbleColors.AmberWood,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "MEJOR PALABRA",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ScrabbleColors.StoneMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (records.bestWord != null) {
                            Text(
                                text = records.bestWord.word,
                                style = MaterialTheme.typography.titleLarge,
                                fontSize = 18.sp,
                                color = ScrabbleColors.StoneDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${records.bestWord.score} pts · ${records.bestWord.playerName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScrabbleColors.AmberWoodDark,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = "—",
                                style = MaterialTheme.typography.titleLarge,
                                color = ScrabbleColors.StoneDisabled
                            )
                            Text(
                                text = "Sin palabras aún",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScrabbleColors.StoneMuted
                            )
                        }
                    }
                }

                // Highest Score tile
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = ScrabbleColors.CreamBackground,
                    border = BorderStroke(1.dp, ScrabbleColors.SubtleDivider)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = ScrabbleColors.AmberWood,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "MEJOR PUNTAJE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ScrabbleColors.StoneMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (records.bestScore != null) {
                            Text(
                                text = "${records.bestScore.score} pts",
                                style = MaterialTheme.typography.titleLarge,
                                fontSize = 18.sp,
                                color = ScrabbleColors.StoneDark,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = records.bestScore.playerName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScrabbleColors.AmberWoodDark,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = "—",
                                style = MaterialTheme.typography.titleLarge,
                                color = ScrabbleColors.StoneDisabled
                            )
                            Text(
                                text = "Sin puntajes aún",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScrabbleColors.StoneMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
