package com.scrabblepro.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.scrabblepro.app.data.InMemoryMatchStorage
import com.scrabblepro.app.data.MatchStorage
import com.scrabblepro.app.domain.SpanishScrabbleEngine
import com.scrabblepro.app.model.MatchRecords
import com.scrabblepro.app.model.MatchSnapshot
import com.scrabblepro.app.model.Play
import com.scrabblepro.app.model.Player
import com.scrabblepro.app.model.ScrabbleTile
import com.scrabblepro.app.model.WordMultiplier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

sealed interface ActiveModal {
    data object None : ActiveModal
    data class TurnCalculator(
        val playerId: String,
        val editingPlayId: String? = null,
        val returnToHistory: Boolean = false
    ) : ActiveModal

    data class PlayerHistory(val playerId: String) : ActiveModal
}

sealed interface PendingConfirmation {
    data object ResetMatch : PendingConfirmation
    data class DeletePlay(val playerId: String, val play: Play) : PendingConfirmation
}

sealed interface AddPlayerResult {
    data object Added : AddPlayerResult
    data object EmptyName : AddPlayerResult
    data object DuplicateName : AddPlayerResult
    data object MaxPlayersReached : AddPlayerResult
}

data class ScrabbleUiState(
    val players: List<Player> = emptyList(),
    val currentTurnIndex: Int = 0,
    val isGameStarted: Boolean = false,
    val records: MatchRecords = MatchRecords(),
    val activeModal: ActiveModal = ActiveModal.None,
    val pendingConfirmation: PendingConfirmation? = null
) {
    val canStartGame: Boolean
        get() = players.size >= 2

    val activePlayer: Player?
        get() = players.getOrNull(currentTurnIndex)

    fun playerById(playerId: String): Player? = players.firstOrNull { it.id == playerId }
}

class ScrabbleViewModel(
    private val storage: MatchStorage = InMemoryMatchStorage()
) : ViewModel() {

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<ScrabbleUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): ScrabbleUiState {
        val saved = storage.load() ?: return ScrabbleUiState()
        val safeTurnIndex = if (saved.players.isEmpty()) {
            0
        } else {
            saved.currentTurnIndex.coerceIn(0, saved.players.lastIndex)
        }
        val canBeStarted = saved.isGameStarted && saved.players.size >= 2
        return ScrabbleUiState(
            players = saved.players,
            currentTurnIndex = safeTurnIndex,
            isGameStarted = canBeStarted,
            records = SpanishScrabbleEngine.computeMatchRecords(saved.players)
        )
    }

    private fun persist(state: ScrabbleUiState) {
        storage.save(
            MatchSnapshot(
                players = state.players,
                currentTurnIndex = state.currentTurnIndex,
                isGameStarted = state.isGameStarted
            )
        )
    }

    fun addPlayer(rawName: String): AddPlayerResult {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return AddPlayerResult.EmptyName

        val current = _uiState.value
        if (current.players.size >= MAX_PLAYERS) return AddPlayerResult.MaxPlayersReached

        val duplicate = current.players.any { it.name.equals(trimmed, ignoreCase = true) }
        if (duplicate) return AddPlayerResult.DuplicateName

        val nextColorIndex = current.players.size % AVATAR_PALETTE_SIZE
        val newPlayer = Player(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            avatarColorIndex = nextColorIndex
        )

        _uiState.update { state ->
            val updatedPlayers = state.players + newPlayer
            state.copy(
                players = updatedPlayers,
                records = SpanishScrabbleEngine.computeMatchRecords(updatedPlayers)
            ).also(::persist)
        }
        return AddPlayerResult.Added
    }

    fun removePlayer(playerId: String) {
        _uiState.update { state ->
            val updatedPlayers = state.players.filterNot { it.id == playerId }
            val safeIndex = if (updatedPlayers.isEmpty()) {
                0
            } else {
                state.currentTurnIndex.coerceIn(0, updatedPlayers.lastIndex)
            }
            state.copy(
                players = updatedPlayers,
                currentTurnIndex = safeIndex,
                isGameStarted = state.isGameStarted && updatedPlayers.size >= 2,
                records = SpanishScrabbleEngine.computeMatchRecords(updatedPlayers)
            ).also(::persist)
        }
    }

    fun startGame() {
        _uiState.update { state ->
            if (state.players.size < 2) return@update state
            state.copy(
                isGameStarted = true,
                currentTurnIndex = 0,
                activeModal = ActiveModal.None,
                pendingConfirmation = null,
                records = SpanishScrabbleEngine.computeMatchRecords(state.players)
            ).also(::persist)
        }
    }

    fun nextTurn() {
        _uiState.update { state ->
            if (state.players.isEmpty()) return@update state
            val nextIdx = (state.currentTurnIndex + 1) % state.players.size
            state.copy(currentTurnIndex = nextIdx).also(::persist)
        }
    }

    fun openCalculatorForNewPlay(playerId: String) {
        _uiState.update { state ->
            state.copy(
                activeModal = ActiveModal.TurnCalculator(
                    playerId = playerId,
                    editingPlayId = null,
                    returnToHistory = false
                )
            )
        }
    }

    fun openCalculatorForEdit(playerId: String, playId: String) {
        _uiState.update { state ->
            state.copy(
                activeModal = ActiveModal.TurnCalculator(
                    playerId = playerId,
                    editingPlayId = playId,
                    returnToHistory = true
                )
            )
        }
    }

    fun openHistory(playerId: String) {
        _uiState.update { state ->
            state.copy(activeModal = ActiveModal.PlayerHistory(playerId = playerId))
        }
    }

    fun closeModal() {
        _uiState.update { state ->
            val currentModal = state.activeModal
            val nextModal = if (currentModal is ActiveModal.TurnCalculator && currentModal.returnToHistory) {
                ActiveModal.PlayerHistory(currentModal.playerId)
            } else {
                ActiveModal.None
            }
            state.copy(activeModal = nextModal)
        }
    }

    fun savePlay(
        playerId: String,
        editingPlayId: String?,
        word: String,
        tiles: List<ScrabbleTile>,
        wordMultiplier: WordMultiplier,
        isBingo: Boolean,
        calculatedScore: Int,
        finalScore: Int,
        isManualOverride: Boolean
    ) {
        _uiState.update { state ->
            val playerIndex = state.players.indexOfFirst { it.id == playerId }
            if (playerIndex == -1) return@update state

            val sanitizedWord = SpanishScrabbleEngine.sanitizeWordInput(word)
            val isEditing = editingPlayId != null

            val updatedPlayers = state.players.mapIndexed { idx, player ->
                if (idx != playerIndex) {
                    player
                } else if (isEditing) {
                    val updatedPlays = player.plays.map { existing ->
                        if (existing.id == editingPlayId) {
                            existing.copy(
                                word = sanitizedWord,
                                tiles = tiles,
                                wordMultiplier = wordMultiplier,
                                isBingo = isBingo,
                                calculatedScore = calculatedScore,
                                finalScore = finalScore,
                                isManualOverride = isManualOverride
                            )
                        } else {
                            existing
                        }
                    }
                    player.copy(plays = updatedPlays)
                } else {
                    val newPlay = Play(
                        id = UUID.randomUUID().toString(),
                        word = sanitizedWord,
                        tiles = tiles,
                        wordMultiplier = wordMultiplier,
                        isBingo = isBingo,
                        calculatedScore = calculatedScore,
                        finalScore = finalScore,
                        isManualOverride = isManualOverride,
                        timestamp = System.currentTimeMillis()
                    )
                    player.copy(plays = player.plays + newPlay)
                }
            }

            // Advance turn automatically when saving a new play
            val nextTurnIndex = if (!isEditing && updatedPlayers.isNotEmpty()) {
                (playerIndex + 1) % updatedPlayers.size
            } else {
                state.currentTurnIndex
            }

            val currentModal = state.activeModal
            val nextModal = if (currentModal is ActiveModal.TurnCalculator && currentModal.returnToHistory) {
                ActiveModal.PlayerHistory(playerId)
            } else {
                ActiveModal.None
            }

            state.copy(
                players = updatedPlayers,
                currentTurnIndex = nextTurnIndex,
                records = SpanishScrabbleEngine.computeMatchRecords(updatedPlayers),
                activeModal = nextModal
            ).also(::persist)
        }
    }

    fun requestDeletePlay(playerId: String, play: Play) {
        _uiState.update { state ->
            state.copy(pendingConfirmation = PendingConfirmation.DeletePlay(playerId, play))
        }
    }

    fun requestResetMatch() {
        _uiState.update { state ->
            state.copy(pendingConfirmation = PendingConfirmation.ResetMatch)
        }
    }

    fun dismissConfirmation() {
        _uiState.update { state ->
            state.copy(pendingConfirmation = null)
        }
    }

    fun confirmPendingAction() {
        val action = _uiState.value.pendingConfirmation ?: return
        when (action) {
            is PendingConfirmation.DeletePlay -> deletePlay(action.playerId, action.play.id)
            PendingConfirmation.ResetMatch -> resetMatch()
        }
    }

    private fun deletePlay(playerId: String, playId: String) {
        _uiState.update { state ->
            val updatedPlayers = state.players.map { player ->
                if (player.id == playerId) {
                    player.copy(plays = player.plays.filterNot { it.id == playId })
                } else {
                    player
                }
            }
            state.copy(
                players = updatedPlayers,
                records = SpanishScrabbleEngine.computeMatchRecords(updatedPlayers),
                pendingConfirmation = null
            ).also(::persist)
        }
    }

    private fun resetMatch() {
        _uiState.update { state ->
            val clearedPlayers = state.players.map { it.copy(plays = emptyList()) }
            state.copy(
                players = clearedPlayers,
                currentTurnIndex = 0,
                isGameStarted = false,
                records = MatchRecords(),
                activeModal = ActiveModal.None,
                pendingConfirmation = null
            ).also(::persist)
        }
    }

    companion object {
        const val MAX_PLAYERS = 8
        const val AVATAR_PALETTE_SIZE = 6

        fun factory(storage: MatchStorage): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScrabbleViewModel(storage) as T
                }
            }
    }
}
