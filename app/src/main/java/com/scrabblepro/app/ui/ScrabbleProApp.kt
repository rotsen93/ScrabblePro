package com.scrabblepro.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scrabblepro.app.ui.components.ScrabbleConfirmModal
import com.scrabblepro.app.ui.screens.PlayerHistoryModal
import com.scrabblepro.app.ui.screens.ScoreboardScreen
import com.scrabblepro.app.ui.screens.SetupScreen
import com.scrabblepro.app.ui.screens.TurnCalculatorModal
import com.scrabblepro.app.viewmodel.ActiveModal
import com.scrabblepro.app.viewmodel.PendingConfirmation
import com.scrabblepro.app.viewmodel.ScrabbleViewModel

@Composable
fun ScrabbleProApp(
    viewModel: ScrabbleViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        // Main navigation transition between Setup and Active Scoreboard
        AnimatedContent(
            targetState = state.isGameStarted,
            transitionSpec = {
                fadeIn(tween(260)) togetherWith fadeOut(tween(200))
            },
            label = "screenTransition"
        ) { gameStarted ->
            if (!gameStarted) {
                SetupScreen(
                    state = state,
                    onAddPlayer = viewModel::addPlayer,
                    onRemovePlayer = viewModel::removePlayer,
                    onStartGame = viewModel::startGame
                )
            } else {
                ScoreboardScreen(
                    state = state,
                    onNextTurn = viewModel::nextTurn,
                    onAddPlay = viewModel::openCalculatorForNewPlay,
                    onOpenHistory = viewModel::openHistory,
                    onRequestReset = viewModel::requestResetMatch
                )
            }
        }

        // Player History Modal
        val historyModal = state.activeModal as? ActiveModal.PlayerHistory
        val historyPlayer = historyModal?.let { state.playerById(it.playerId) }
        PlayerHistoryModal(
            visible = historyModal != null && historyPlayer != null,
            player = historyPlayer,
            onDismiss = viewModel::closeModal,
            onAddPlay = {
                historyPlayer?.let { viewModel.openCalculatorForNewPlay(it.id) }
            },
            onEditPlay = { play ->
                historyPlayer?.let { viewModel.openCalculatorForEdit(it.id, play.id) }
            },
            onRequestDeletePlay = { play ->
                historyPlayer?.let { viewModel.requestDeletePlay(it.id, play) }
            }
        )

        // Turn Calculator Modal (for new play or editing existing play)
        val calcModal = state.activeModal as? ActiveModal.TurnCalculator
        val calcPlayer = calcModal?.let { state.playerById(it.playerId) }
        val editingPlay = calcModal?.editingPlayId?.let { playId ->
            calcPlayer?.plays?.firstOrNull { it.id == playId }
        }
        TurnCalculatorModal(
            visible = calcModal != null && calcPlayer != null,
            player = calcPlayer,
            editingPlay = editingPlay,
            onDismiss = viewModel::closeModal,
            onSavePlay = { word, tiles, wordMult, bingo, calcScore, finalScore, isManual ->
                calcPlayer?.let { player ->
                    viewModel.savePlay(
                        playerId = player.id,
                        editingPlayId = calcModal?.editingPlayId,
                        word = word,
                        tiles = tiles,
                        wordMultiplier = wordMult,
                        isBingo = bingo,
                        calculatedScore = calcScore,
                        finalScore = finalScore,
                        isManualOverride = isManual
                    )
                }
            }
        )

        // Custom Confirmation Modals (Zero generic native AlertDialogs)
        val pending = state.pendingConfirmation
        ScrabbleConfirmModal(
            visible = pending is PendingConfirmation.ResetMatch,
            icon = Icons.Rounded.Refresh,
            title = "¿Reiniciar partida?",
            message = "Se borrarán todas las jugadas y puntajes actuales y volverás a la configuración de jugadores.",
            confirmLabel = "Reiniciar",
            cancelLabel = "Cancelar",
            isDestructive = true,
            onDismiss = viewModel::dismissConfirmation,
            onConfirm = viewModel::confirmPendingAction
        )

        val deleteAction = pending as? PendingConfirmation.DeletePlay
        ScrabbleConfirmModal(
            visible = deleteAction != null,
            icon = Icons.Rounded.DeleteOutline,
            title = "¿Eliminar jugada?",
            message = "Esta acción recalculará de inmediato el puntaje total del jugador y los récords de la partida.",
            highlightBadge = deleteAction?.let {
                "${it.play.displayWord} · ${it.play.finalScore} pts"
            },
            confirmLabel = "Eliminar",
            cancelLabel = "Conservar",
            isDestructive = true,
            onDismiss = viewModel::dismissConfirmation,
            onConfirm = viewModel::confirmPendingAction
        )
    }
}
