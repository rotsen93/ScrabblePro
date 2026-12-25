package com.scrabblepro.app.ui.screens

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrabblepro.app.model.Play
import com.scrabblepro.app.model.Player
import com.scrabblepro.app.model.WordMultiplier
import com.scrabblepro.app.ui.components.PlayerAvatar
import com.scrabblepro.app.ui.components.ScrabbleModalSheet
import com.scrabblepro.app.ui.theme.ScrabbleColors

@Composable
fun PlayerHistoryModal(
    visible: Boolean,
    player: Player?,
    onDismiss: () -> Unit,
    onAddPlay: () -> Unit,
    onEditPlay: (Play) -> Unit,
    onRequestDeletePlay: (Play) -> Unit
) {
    ScrabbleModalSheet(
        visible = visible && player != null,
        onDismiss = onDismiss
    ) {
        if (player == null) return@ScrabbleModalSheet

        val animatedTotal by animateIntAsState(
            targetValue = player.totalScore,
            animationSpec = tween(260),
            label = "historyTotal"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerAvatar(
                    initial = player.initial,
                    colorIndex = player.avatarColorIndex,
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Historial de ${player.name}",
                        style = MaterialTheme.typography.titleLarge,
                        color = ScrabbleColors.StoneDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${player.playCount} ${if (player.playCount == 1) "jugada" else "jugadas"} · Total: $animatedTotal pts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScrabbleColors.AmberWoodDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ScrabbleColors.CardWhite)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar historial",
                        tint = ScrabbleColors.StoneSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (player.plays.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = ScrabbleColors.CardWhite,
                    border = BorderStroke(1.dp, ScrabbleColors.WarmBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(ScrabbleColors.WarmSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = ScrabbleColors.StoneMuted,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Sin jugadas registradas",
                            style = MaterialTheme.typography.titleMedium,
                            color = ScrabbleColors.StoneDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Añade la primera jugada de ${player.name} para verla aquí.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScrabbleColors.StoneMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onAddPlay,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScrabbleColors.AmberWood,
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
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // Show most recent plays first while preserving original turn numbers
                val indexedPlays = player.plays.mapIndexed { idx, play -> (idx + 1) to play }.reversed()

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(
                        items = indexedPlays,
                        key = { (_, play) -> play.id }
                    ) { (turnNumber, play) ->
                        HistoryPlayItem(
                            turnNumber = turnNumber,
                            play = play,
                            onEdit = { onEditPlay(play) },
                            onDelete = { onRequestDeletePlay(play) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HistoryPlayItem(
    turnNumber: Int,
    play: Play,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = ScrabbleColors.CardWhite,
        border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ScrabbleColors.WarmSurface
                ) {
                    Text(
                        text = "#$turnNumber",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ScrabbleColors.StoneSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = play.displayWord,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ScrabbleColors.StoneDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val badges = buildList {
                        if (play.wordMultiplier != WordMultiplier.SINGLE) {
                            add("Palabra ${play.wordMultiplier.shortLabel}")
                        }
                        if (play.isBingo) add("¡Bingo! +50")
                        if (play.isManualOverride) add("Ajuste manual")
                    }
                    if (badges.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = badges.joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = ScrabbleColors.AmberWoodDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                val scorePrefix = if (play.finalScore >= 0) "+" else ""
                Text(
                    text = "$scorePrefix${play.finalScore} pts",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (play.finalScore < 0) ScrabbleColors.Danger else ScrabbleColors.StoneDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ScrabbleColors.CreamBackground.copy(alpha = 0.65f),
                        contentColor = ScrabbleColors.StoneDark
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = ScrabbleColors.AmberWoodDark
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Editar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    border = BorderStroke(1.dp, ScrabbleColors.DangerBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ScrabbleColors.DangerSoft,
                        contentColor = ScrabbleColors.Danger
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Eliminar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
