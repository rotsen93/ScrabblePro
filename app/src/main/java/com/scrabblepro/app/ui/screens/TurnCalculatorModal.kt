package com.scrabblepro.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RestartAlt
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrabblepro.app.domain.SpanishScrabbleEngine
import com.scrabblepro.app.model.Play
import com.scrabblepro.app.model.Player
import com.scrabblepro.app.model.ScrabbleTile
import com.scrabblepro.app.model.WordMultiplier
import com.scrabblepro.app.ui.components.InteractiveScrabbleTile
import com.scrabblepro.app.ui.components.PlayerAvatar
import com.scrabblepro.app.ui.components.ScrabbleModalSheet
import com.scrabblepro.app.ui.theme.ScrabbleColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TurnCalculatorModal(
    visible: Boolean,
    player: Player?,
    editingPlay: Play?,
    onDismiss: () -> Unit,
    onSavePlay: (
        word: String,
        tiles: List<ScrabbleTile>,
        wordMultiplier: WordMultiplier,
        isBingo: Boolean,
        calculatedScore: Int,
        finalScore: Int,
        isManualOverride: Boolean
    ) -> Unit
) {
    val haptics = LocalHapticFeedback.current

    var wordText by remember { mutableStateOf("") }
    var tiles by remember { mutableStateOf<List<ScrabbleTile>>(emptyList()) }
    var wordMultiplier by remember { mutableStateOf(WordMultiplier.SINGLE) }
    var isBingo by remember { mutableStateOf(false) }
    var manualScoreText by remember { mutableStateOf("0") }
    var isManualOverride by remember { mutableStateOf(false) }

    // Synchronize editor state whenever the modal opens or target play changes
    LaunchedEffect(visible, player?.id, editingPlay?.id) {
        if (visible) {
            if (editingPlay != null) {
                wordText = editingPlay.word
                tiles = if (editingPlay.tiles.isNotEmpty()) {
                    editingPlay.tiles
                } else {
                    SpanishScrabbleEngine.tokenizeWord(editingPlay.word)
                }
                wordMultiplier = editingPlay.wordMultiplier
                isBingo = editingPlay.isBingo
                isManualOverride = editingPlay.isManualOverride
                manualScoreText = editingPlay.finalScore.toString()
            } else {
                wordText = ""
                tiles = emptyList()
                wordMultiplier = WordMultiplier.SINGLE
                isBingo = false
                isManualOverride = false
                manualScoreText = "0"
            }
        }
    }

    val calculation = remember(tiles, wordMultiplier, isBingo) {
        SpanishScrabbleEngine.calculateScore(
            tiles = tiles,
            wordMultiplier = wordMultiplier,
            isBingo = isBingo
        )
    }

    // Keep total text field synced when not manually overridden
    LaunchedEffect(calculation.total, isManualOverride) {
        if (!isManualOverride) {
            manualScoreText = calculation.total.toString()
        }
    }

    val parsedManualScore = manualScoreText.toIntOrNull()
    val effectiveFinalScore = if (isManualOverride) parsedManualScore ?: 0 else calculation.total
    val canSave = tiles.isNotEmpty() || isBingo || (isManualOverride && parsedManualScore != null)

    fun updateWord(raw: String) {
        val sanitized = SpanishScrabbleEngine.sanitizeWordInput(raw)
        if (sanitized.length <= 20) {
            wordText = sanitized
            tiles = SpanishScrabbleEngine.tokenizeWord(sanitized, previousTiles = tiles)
            isManualOverride = false
        }
    }

    ScrabbleModalSheet(
        visible = visible && player != null,
        onDismiss = onDismiss
    ) {
        if (player == null) return@ScrabbleModalSheet

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 690.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // Modal header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerAvatar(
                    initial = player.initial,
                    colorIndex = player.avatarColorIndex,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (editingPlay != null) "Editar Jugada" else "Calculadora de Turno",
                        style = MaterialTheme.typography.titleLarge,
                        color = ScrabbleColors.StoneDark
                    )
                    Text(
                        text = "Jugador: ${player.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScrabbleColors.StoneMuted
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
                        contentDescription = "Cerrar calculadora",
                        tint = ScrabbleColors.StoneSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Word input field (Letters + Ñ + *)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = wordText,
                    onValueChange = { updateWord(it) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Palabra (A–Z, Ñ, *)") },
                    placeholder = {
                        Text(
                            text = "Ej: CHOCOLATE, PERRO, *SOL",
                            color = ScrabbleColors.StoneDisabled
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    textStyle = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = ScrabbleColors.StoneDark
                    ),
                    trailingIcon = {
                        if (wordText.isNotEmpty()) {
                            IconButton(onClick = { updateWord("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Borrar palabra",
                                    tint = ScrabbleColors.StoneMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ScrabbleColors.AmberWood,
                        unfocusedBorderColor = ScrabbleColors.WarmBorder,
                        focusedContainerColor = ScrabbleColors.CardWhite,
                        unfocusedContainerColor = ScrabbleColors.CardWhite,
                        focusedLabelColor = ScrabbleColors.AmberWoodDark,
                        cursorColor = ScrabbleColors.AmberWoodDark
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    )
                )

                // Quick wildcard (*) button for effortless mobile entry
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        updateWord("$wordText*")
                    },
                    modifier = Modifier.size(width = 52.dp, height = 56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = ScrabbleColors.CardWhite,
                    border = BorderStroke(1.dp, ScrabbleColors.WarmBorder)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "*",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ScrabbleColors.StoneDark,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = "0 pt",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ScrabbleColors.StoneMuted
                        )
                    }
                }
            }

            // Interactive Tiles Tray
            AnimatedVisibility(
                visible = tiles.isNotEmpty(),
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = ScrabbleColors.CardWhite,
                        border = BorderStroke(1.dp, ScrabbleColors.WarmBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Toca una ficha para cambiar su multiplicador",
                                style = MaterialTheme.typography.labelSmall,
                                color = ScrabbleColors.StoneMuted
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                tiles.forEachIndexed { idx, tile ->
                                    InteractiveScrabbleTile(
                                        tile = tile,
                                        onClick = {
                                            tiles = tiles.mapIndexed { i, t ->
                                                if (i == idx) t.cycleMultiplier() else t
                                            }
                                            isManualOverride = false
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Compact visual legend
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegendDot(color = ScrabbleColors.TileNormalBorder, label = "Normal")
                                LegendDot(color = ScrabbleColors.DoubleLetterBorder, label = "DL ×2")
                                LegendDot(color = ScrabbleColors.TripleLetterBorder, label = "TL ×3")
                                LegendDot(color = ScrabbleColors.WildcardDash, label = "Comodín 0")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Word Multipliers
            Text(
                text = "Multiplicador de Palabra",
                style = MaterialTheme.typography.labelLarge,
                color = ScrabbleColors.StoneDark
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WordMultiplier.entries.forEach { mult ->
                    val selected = wordMultiplier == mult
                    val bgColor by animateColorAsState(
                        targetValue = when {
                            selected && mult == WordMultiplier.SINGLE -> ScrabbleColors.StoneDark
                            selected && mult == WordMultiplier.DOUBLE -> ScrabbleColors.AmberWood
                            selected && mult == WordMultiplier.TRIPLE -> ScrabbleColors.TripleLetterBorder
                            else -> ScrabbleColors.CardWhite
                        },
                        animationSpec = tween(180),
                        label = "wordMultBg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) Color.White else ScrabbleColors.StoneDark,
                        animationSpec = tween(180),
                        label = "wordMultText"
                    )

                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            wordMultiplier = mult
                            isManualOverride = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = if (selected) null else BorderStroke(1.dp, ScrabbleColors.WarmBorder),
                        shadowElevation = if (selected) 3.dp else 0.dp
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = mult.shortLabel,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = contentColor
                            )
                            Text(
                                text = mult.fullLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = contentColor.copy(alpha = if (selected) 0.9f else 0.7f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bingo (+50 pts) Toggle
            val bingoBg by animateColorAsState(
                targetValue = if (isBingo) ScrabbleColors.AmberSoftBg else ScrabbleColors.CardWhite,
                animationSpec = tween(180),
                label = "bingoBg"
            )
            val bingoBorder by animateColorAsState(
                targetValue = if (isBingo) ScrabbleColors.AmberWood else ScrabbleColors.WarmBorder,
                animationSpec = tween(180),
                label = "bingoBorder"
            )

            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    isBingo = !isBingo
                    isManualOverride = false
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = bingoBg,
                border = BorderStroke(if (isBingo) 2.dp else 1.dp, bingoBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isBingo) ScrabbleColors.AmberWood else ScrabbleColors.WarmSurface
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isBingo) Color.White else ScrabbleColors.StoneMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¡Bingo! (+50 pts)",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isBingo) ScrabbleColors.AmberWoodDeep else ScrabbleColors.StoneDark
                        )
                        Text(
                            text = "Usaste las 7 fichas del atril en este turno",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScrabbleColors.StoneMuted
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                if (isBingo) ScrabbleColors.AmberWood else Color.Transparent
                            )
                            .border(
                                width = 2.dp,
                                color = if (isBingo) ScrabbleColors.AmberWood else ScrabbleColors.WarmBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBingo) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Bingo activo",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Real-time Score Summary + Official Formula Breakdown + Manual Override Field
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = ScrabbleColors.CardWhite,
                border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Puntaje Total",
                                style = MaterialTheme.typography.titleMedium,
                                color = ScrabbleColors.StoneDark
                            )
                            if (isManualOverride) {
                                Surface(
                                    shape = CircleShape,
                                    color = ScrabbleColors.AmberSoftBg
                                ) {
                                    Text(
                                        text = "Manual",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ScrabbleColors.AmberWoodDeep,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (isManualOverride) {
                                "Ajuste manual (fórmula: ${calculation.total} pts)"
                            } else {
                                calculation.breakdownText
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = ScrabbleColors.StoneMuted
                        )

                        if (isManualOverride) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        isManualOverride = false
                                        manualScoreText = calculation.total.toString()
                                    }
                                    .padding(vertical = 2.dp, horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = ScrabbleColors.AmberWoodDark,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Usar cálculo automático",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ScrabbleColors.AmberWoodDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Editable numeric total for manual adjustments
                    OutlinedTextField(
                        value = manualScoreText,
                        onValueChange = { raw ->
                            val filtered = filterSignedIntInput(raw)
                            if (filtered.length <= 5) {
                                manualScoreText = filtered
                                isManualOverride = true
                            }
                        },
                        modifier = Modifier.width(106.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        textStyle = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = ScrabbleColors.AmberWoodDark
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ScrabbleColors.AmberWood,
                            unfocusedBorderColor = ScrabbleColors.AmberSoftBorder,
                            focusedContainerColor = ScrabbleColors.AmberSoftBg.copy(alpha = 0.45f),
                            unfocusedContainerColor = ScrabbleColors.AmberSoftBg.copy(alpha = 0.3f),
                            cursorColor = ScrabbleColors.AmberWoodDark
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Save Button
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSavePlay(
                        wordText,
                        tiles,
                        wordMultiplier,
                        isBingo,
                        calculation.total,
                        effectiveFinalScore,
                        isManualOverride
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScrabbleColors.StoneDark,
                    contentColor = Color.White,
                    disabledContainerColor = ScrabbleColors.WarmBorder,
                    disabledContentColor = ScrabbleColors.StoneMuted
                )
            ) {
                Text(
                    text = if (editingPlay != null) {
                        "Actualizar Jugada ($effectiveFinalScore pts)"
                    } else {
                        "Guardar Jugada ($effectiveFinalScore pts)"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = ScrabbleColors.StoneMuted
        )
    }
}

private fun filterSignedIntInput(raw: String): String {
    if (raw.isEmpty()) return ""
    val sb = StringBuilder()
    raw.forEachIndexed { idx, ch ->
        if (ch.isDigit() || (ch == '-' && idx == 0)) {
            sb.append(ch)
        }
    }
    return sb.toString()
}
