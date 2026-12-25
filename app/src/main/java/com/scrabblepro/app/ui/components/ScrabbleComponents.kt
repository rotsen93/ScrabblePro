package com.scrabblepro.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scrabblepro.app.domain.SpanishScrabbleEngine
import com.scrabblepro.app.model.ScrabbleTile
import com.scrabblepro.app.model.TileMultiplier
import com.scrabblepro.app.ui.theme.ScrabbleColors

@Composable
fun ScrabbleLogoTile(
    modifier: Modifier = Modifier,
    letter: String = "S",
    points: Int = 1,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(ScrabbleColors.AmberWoodDark)
            .padding(bottom = 3.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(ScrabbleColors.AmberWood),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = (size.value * 0.48f).sp
        )
        Text(
            text = points.toString(),
            color = Color.White.copy(alpha = 0.92f),
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.22f).sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 5.dp, bottom = 2.dp)
        )
    }
}

@Composable
fun PlayerAvatar(
    initial: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isActive: Boolean = false
) {
    val bgColor = ScrabbleColors.AvatarColors[colorIndex.mod(ScrabbleColors.AvatarColors.size)]
    val ringModifier = if (isActive) {
        Modifier
            .border(2.5.dp, ScrabbleColors.AmberWood, CircleShape)
            .padding(3.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .then(ringModifier)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.42f).sp
        )
    }
}

/**
 * Tactile interactive Scrabble tile that cycles through:
 * 1. Normal (Gray / Warm Stone)
 * 2. Doble Letra / DL (Blue, x2)
 * 3. Triple Letra / TL (Red, x3)
 * 4. Comodín (Dashed border, 0 pts)
 */
@Composable
fun InteractiveScrabbleTile(
    tile: ScrabbleTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tileScale"
    )

    val isWildcard = tile.isLiteralWildcard || tile.multiplier == TileMultiplier.WILDCARD

    val targetBg = when {
        isWildcard -> ScrabbleColors.WildcardBg
        tile.multiplier == TileMultiplier.DOUBLE_LETTER -> ScrabbleColors.DoubleLetterBg
        tile.multiplier == TileMultiplier.TRIPLE_LETTER -> ScrabbleColors.TripleLetterBg
        else -> ScrabbleColors.TileNormalBg
    }

    val targetBevel = when {
        isWildcard -> Color.Transparent
        tile.multiplier == TileMultiplier.DOUBLE_LETTER -> ScrabbleColors.DoubleLetterBevel
        tile.multiplier == TileMultiplier.TRIPLE_LETTER -> ScrabbleColors.TripleLetterBevel
        else -> ScrabbleColors.TileNormalBevel
    }

    val targetBorder = when {
        isWildcard -> ScrabbleColors.WildcardDash
        tile.multiplier == TileMultiplier.DOUBLE_LETTER -> ScrabbleColors.DoubleLetterBorder
        tile.multiplier == TileMultiplier.TRIPLE_LETTER -> ScrabbleColors.TripleLetterBorder
        else -> ScrabbleColors.TileNormalBorder
    }

    val targetText = when {
        isWildcard -> ScrabbleColors.WildcardText
        tile.multiplier == TileMultiplier.DOUBLE_LETTER -> ScrabbleColors.DoubleLetterText
        tile.multiplier == TileMultiplier.TRIPLE_LETTER -> ScrabbleColors.TripleLetterText
        else -> ScrabbleColors.StoneDark
    }

    val bgColor by animateColorAsState(targetBg, tween(180), label = "tileBg")
    val bevelColor by animateColorAsState(targetBevel, tween(180), label = "tileBevel")
    val borderColor by animateColorAsState(targetBorder, tween(180), label = "tileBorder")
    val textColor by animateColorAsState(targetText, tween(180), label = "tileText")

    val tileWidth = if (tile.symbol.length > 1) 62.dp else 56.dp
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .scale(scale)
            .size(width = tileWidth, height = 64.dp)
            .clip(shape)
            .background(if (isWildcard) bgColor else bevelColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .then(
                if (isWildcard) {
                    Modifier.drawBehind {
                        val strokeWidth = 2.dp.toPx()
                        drawRoundRect(
                            color = borderColor,
                            style = Stroke(
                                width = strokeWidth,
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(12f, 9f),
                                    0f
                                )
                            ),
                            cornerRadius = CornerRadius(14.dp.toPx())
                        )
                    }
                } else {
                    Modifier
                        .padding(bottom = 3.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(bgColor)
                        .border(1.5.dp, borderColor, RoundedCornerShape(13.dp))
                }
            )
    ) {
        // Multiplier badge at top-left
        val badgeText = when {
            isWildcard -> "0"
            tile.multiplier == TileMultiplier.DOUBLE_LETTER -> "DL"
            tile.multiplier == TileMultiplier.TRIPLE_LETTER -> "TL"
            else -> ""
        }
        if (badgeText.isNotEmpty()) {
            val badgeColor = when {
                isWildcard -> ScrabbleColors.StoneMuted
                tile.multiplier == TileMultiplier.DOUBLE_LETTER -> ScrabbleColors.DoubleLetterBorder
                tile.multiplier == TileMultiplier.TRIPLE_LETTER -> ScrabbleColors.TripleLetterBorder
                else -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 4.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(badgeColor.copy(alpha = if (isWildcard) 0.14f else 0.18f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = if (isWildcard) "★" else badgeText,
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeColor
                )
            }
        }

        // Main letter or digraph (CH, LL, RR)
        Text(
            text = tile.symbol,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (tile.symbol.length > 1) 18.sp else 21.sp,
            modifier = Modifier.align(Alignment.Center)
        )

        // Subscript effective points at bottom-right
        Text(
            text = tile.effectivePoints.toString(),
            color = textColor.copy(alpha = 0.85f),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 6.dp, bottom = 4.dp)
        )
    }
}

/**
 * Collapsible official Spanish Scrabble point reference card.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficialValuesAccordion(
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "chevronRotation"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ScrabbleColors.CardWhite,
        border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ScrabbleColors.AmberSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = ScrabbleColors.AmberWoodDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tabla de Valores Oficial",
                        style = MaterialTheme.typography.titleMedium,
                        color = ScrabbleColors.StoneDark
                    )
                    Text(
                        text = "Referencia en español (incluye CH, LL, Ñ, RR)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScrabbleColors.StoneMuted
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Contraer tabla" else "Expandir tabla",
                    tint = ScrabbleColors.StoneSecondary,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(ScrabbleColors.SubtleDivider)
                    )
                    Spacer(modifier = Modifier.height(2.dp))

                    SpanishScrabbleEngine.officialPointGroups.forEach { group ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(62.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (group.points >= 8) ScrabbleColors.AmberSoftBg
                                        else ScrabbleColors.WarmSurface
                                    )
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = group.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontSize = 12.sp,
                                    color = if (group.points >= 8) ScrabbleColors.AmberWoodDeep
                                    else ScrabbleColors.StoneDark
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            FlowRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                group.tiles.forEach { symbol ->
                                    MiniReferenceTile(
                                        symbol = if (symbol == "*") "* Comodín" else symbol,
                                        isSpecial = symbol in setOf("CH", "LL", "Ñ", "RR", "Z")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniReferenceTile(
    symbol: String,
    isSpecial: Boolean
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(
                if (isSpecial) ScrabbleColors.AmberSoftBg.copy(alpha = 0.7f)
                else ScrabbleColors.CreamBackground
            )
            .border(
                width = 1.dp,
                color = if (isSpecial) ScrabbleColors.AmberSoftBorder else ScrabbleColors.WarmBorder,
                shape = RoundedCornerShape(7.dp)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSpecial) ScrabbleColors.AmberWoodDeep else ScrabbleColors.StoneDark
        )
    }
}

/**
 * Custom full-screen modal sheet overlay with scrim and smooth slide-up animation.
 * Completely replaces native Android / Material AlertDialogs.
 */
@Composable
fun ScrabbleModalSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(180))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ScrabbleColors.StoneDark.copy(alpha = 0.48f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(180)),
                exit = slideOutVertically(
                    targetOffsetY = { it / 2 },
                    animationSpec = tween(180)
                ) + fadeOut(tween(150))
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = ScrabbleColors.CreamBackground,
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(top = 12.dp, bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Tactile drag handle bar
                        Box(
                            modifier = Modifier
                                .size(width = 40.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(ScrabbleColors.WarmBorder)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        content()
                    }
                }
            }
        }
    }
}

/**
 * Custom animated confirmation dialog overlay (zero native AlertDialogs).
 */
@Composable
fun ScrabbleConfirmModal(
    visible: Boolean,
    icon: ImageVector,
    title: String,
    message: String,
    highlightBadge: String? = null,
    confirmLabel: String,
    cancelLabel: String = "Cancelar",
    isDestructive: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(150))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ScrabbleColors.StoneDark.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.9f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn(tween(160)),
                exit = scaleOut(targetScale = 0.92f, animationSpec = tween(140)) + fadeOut(tween(140))
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    shape = RoundedCornerShape(26.dp),
                    color = ScrabbleColors.CardWhite,
                    border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
                    shadowElevation = 20.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDestructive) ScrabbleColors.DangerSoft
                                    else ScrabbleColors.AmberSoftBg
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isDestructive) ScrabbleColors.Danger
                                else ScrabbleColors.AmberWoodDark,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            color = ScrabbleColors.StoneDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = ScrabbleColors.StoneSecondary
                        )

                        if (!highlightBadge.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ScrabbleColors.CreamBackground,
                                border = BorderStroke(1.dp, ScrabbleColors.WarmBorder)
                            ) {
                                Text(
                                    text = highlightBadge,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ScrabbleColors.StoneDark,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ScrabbleColors.WarmBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = ScrabbleColors.StoneDark
                                )
                            ) {
                                Text(
                                    text = cancelLabel,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                onClick = onConfirm,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDestructive) ScrabbleColors.Danger
                                    else ScrabbleColors.AmberWood,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    text = confirmLabel,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
