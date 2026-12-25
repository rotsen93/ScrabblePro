package com.scrabblepro.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrabblepro.app.model.Player
import com.scrabblepro.app.ui.components.PlayerAvatar
import com.scrabblepro.app.ui.components.ScrabbleLogoTile
import com.scrabblepro.app.ui.theme.ScrabbleColors
import com.scrabblepro.app.viewmodel.AddPlayerResult
import com.scrabblepro.app.viewmodel.ScrabbleUiState
import com.scrabblepro.app.viewmodel.ScrabbleViewModel

@Composable
fun SetupScreen(
    state: ScrabbleUiState,
    onAddPlayer: (String) -> AddPlayerResult,
    onRemovePlayer: (String) -> Unit,
    onStartGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var nameInput by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    fun submitPlayer() {
        when (onAddPlayer(nameInput)) {
            AddPlayerResult.Added -> {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                nameInput = ""
                errorMessage = null
            }

            AddPlayerResult.EmptyName -> {
                errorMessage = "Escribe un nombre para agregar al jugador."
            }

            AddPlayerResult.DuplicateName -> {
                errorMessage = "Ya existe un jugador con ese nombre."
            }

            AddPlayerResult.MaxPlayersReached -> {
                errorMessage = "Máximo ${ScrabbleViewModel.MAX_PLAYERS} jugadores por partida."
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScrabbleColors.CreamBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero brand header
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ScrabbleLogoTile(letter = "S", points = 1, size = 60.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Scrabble Pro",
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 28.sp,
                        color = ScrabbleColors.StoneDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Anotador Inteligente de Scrabble en español",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScrabbleColors.StoneMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Add player card
            item(key = "add_player_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = ScrabbleColors.CardWhite,
                    border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Configurar Jugadores",
                            style = MaterialTheme.typography.titleMedium,
                            color = ScrabbleColors.StoneDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Agrega entre 2 y ${ScrabbleViewModel.MAX_PLAYERS} jugadores en orden de turno.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScrabbleColors.StoneMuted
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = {
                                    if (it.length <= 24) {
                                        nameInput = it
                                        errorMessage = null
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                placeholder = {
                                    Text(
                                        text = "Nombre del jugador",
                                        color = ScrabbleColors.StoneDisabled
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ScrabbleColors.AmberWood,
                                    unfocusedBorderColor = ScrabbleColors.WarmBorder,
                                    focusedContainerColor = ScrabbleColors.CreamBackground.copy(alpha = 0.55f),
                                    unfocusedContainerColor = ScrabbleColors.CreamBackground.copy(alpha = 0.55f),
                                    cursorColor = ScrabbleColors.AmberWoodDark,
                                    focusedTextColor = ScrabbleColors.StoneDark,
                                    unfocusedTextColor = ScrabbleColors.StoneDark
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { submitPlayer() }
                                )
                            )

                            Button(
                                onClick = { submitPlayer() },
                                modifier = Modifier.height(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScrabbleColors.AmberWood,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Agregar jugador",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Añadir",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = errorMessage != null,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScrabbleColors.Danger,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                            )
                        }
                    }
                }
            }

            // Players list section header
            item(key = "players_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Jugadores (${state.players.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = ScrabbleColors.StoneDark
                    )
                    val statusLabel = when {
                        state.players.isEmpty() -> "Mínimo 2 requeridos"
                        state.players.size == 1 -> "Falta 1 jugador más"
                        else -> "Listos para jugar"
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (state.canStartGame) ScrabbleColors.SuccessSoft
                        else ScrabbleColors.AmberSoftBg
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.canStartGame) ScrabbleColors.Success
                            else ScrabbleColors.AmberWoodDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (state.players.isEmpty()) {
                item(key = "empty_players") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = ScrabbleColors.CardWhite.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, ScrabbleColors.WarmBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 34.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(ScrabbleColors.WarmSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = ScrabbleColors.StoneMuted,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Aún no hay jugadores",
                                style = MaterialTheme.typography.titleMedium,
                                color = ScrabbleColors.StoneDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Añade al menos 2 jugadores para comenzar la partida.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScrabbleColors.StoneMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = state.players,
                    key = { _, player -> player.id }
                ) { index, player ->
                    SetupPlayerRow(
                        player = player,
                        orderNumber = index + 1,
                        onRemove = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRemovePlayer(player.id)
                        }
                    )
                }
            }
        }

        // Bottom CTA footer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ScrabbleColors.CreamBackground,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStartGame()
                    },
                    enabled = state.canStartGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScrabbleColors.StoneDark,
                        contentColor = Color.White,
                        disabledContainerColor = ScrabbleColors.WarmBorder,
                        disabledContentColor = ScrabbleColors.StoneMuted
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Iniciar Partida",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupPlayerRow(
    player: Player,
    orderNumber: Int,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = ScrabbleColors.CardWhite,
        border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                    text = player.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = ScrabbleColors.StoneDark
                )
                Text(
                    text = "Turno #$orderNumber",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ScrabbleColors.StoneMuted
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ScrabbleColors.WarmSurface)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Eliminar a ${player.name}",
                    tint = ScrabbleColors.StoneSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
