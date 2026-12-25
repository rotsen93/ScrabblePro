package com.scrabblepro.app

import com.scrabblepro.app.data.InMemoryMatchStorage
import com.scrabblepro.app.domain.SpanishScrabbleEngine
import com.scrabblepro.app.model.WordMultiplier
import com.scrabblepro.app.viewmodel.AddPlayerResult
import com.scrabblepro.app.viewmodel.PendingConfirmation
import com.scrabblepro.app.viewmodel.ScrabbleViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrabbleViewModelTest {

    @Test
    fun setupFlow_requiresAtLeastTwoUniquePlayersToStart() {
        val vm = ScrabbleViewModel(InMemoryMatchStorage())

        assertFalse(vm.uiState.value.canStartGame)
        assertEquals(AddPlayerResult.EmptyName, vm.addPlayer("   "))
        assertEquals(AddPlayerResult.Added, vm.addPlayer("Ana"))
        assertEquals(AddPlayerResult.DuplicateName, vm.addPlayer("ana"))
        assertFalse(vm.uiState.value.canStartGame)

        vm.startGame()
        assertFalse(vm.uiState.value.isGameStarted)

        assertEquals(AddPlayerResult.Added, vm.addPlayer("Carlos"))
        assertTrue(vm.uiState.value.canStartGame)

        vm.startGame()
        assertTrue(vm.uiState.value.isGameStarted)
        assertEquals("Ana", vm.uiState.value.activePlayer?.name)
    }

    @Test
    fun savingPlay_advancesTurnAutomaticallyAndUpdatesRecords() {
        val vm = ScrabbleViewModel(InMemoryMatchStorage())
        vm.addPlayer("Ana")
        vm.addPlayer("Carlos")
        vm.startGame()

        val ana = vm.uiState.value.players[0]
        val carlos = vm.uiState.value.players[1]

        // Ana plays ZORRO: Z(10) + O(1) + RR(8) + O(1) = 20
        val zorroTiles = SpanishScrabbleEngine.tokenizeWord("ZORRO")
        val zorroCalc = SpanishScrabbleEngine.calculateScore(zorroTiles, WordMultiplier.SINGLE, false)
        vm.savePlay(
            playerId = ana.id,
            editingPlayId = null,
            word = "ZORRO",
            tiles = zorroTiles,
            wordMultiplier = WordMultiplier.SINGLE,
            isBingo = false,
            calculatedScore = zorroCalc.total,
            finalScore = zorroCalc.total,
            isManualOverride = false
        )

        // Turn automatically advances to Carlos
        assertEquals(1, vm.uiState.value.currentTurnIndex)
        assertEquals("Carlos", vm.uiState.value.activePlayer?.name)
        assertEquals(20, vm.uiState.value.players[0].totalScore)
        assertEquals("ZORRO", vm.uiState.value.records.bestWord?.word)
        assertEquals(20, vm.uiState.value.records.bestScore?.score)

        // Manual pass turn cycles back to Ana
        vm.nextTurn()
        assertEquals(0, vm.uiState.value.currentTurnIndex)

        // Carlos plays LLAVE x2: LL(8)+A(1)+V(4)+E(1)=14 * 2 = 28
        val llaveTiles = SpanishScrabbleEngine.tokenizeWord("LLAVE")
        val llaveCalc = SpanishScrabbleEngine.calculateScore(llaveTiles, WordMultiplier.DOUBLE, false)
        vm.savePlay(
            playerId = carlos.id,
            editingPlayId = null,
            word = "LLAVE",
            tiles = llaveTiles,
            wordMultiplier = WordMultiplier.DOUBLE,
            isBingo = false,
            calculatedScore = llaveCalc.total,
            finalScore = llaveCalc.total,
            isManualOverride = false
        )

        assertEquals(28, vm.uiState.value.players[1].totalScore)
        assertEquals("LLAVE", vm.uiState.value.records.bestWord?.word)
        assertEquals("Carlos", vm.uiState.value.records.bestScore?.playerName)
        assertEquals(28, vm.uiState.value.records.bestScore?.score)
    }

    @Test
    fun editAndDeletePlay_recalculatesPlayerTotalsAndMatchRecordsInstantly() {
        val vm = ScrabbleViewModel(InMemoryMatchStorage())
        vm.addPlayer("Sofía")
        vm.addPlayer("Mateo")
        vm.startGame()

        val sofiaId = vm.uiState.value.players[0].id
        val mateoId = vm.uiState.value.players[1].id

        val tiles1 = SpanishScrabbleEngine.tokenizeWord("CASA") // 6 pts
        vm.savePlay(sofiaId, null, "CASA", tiles1, WordMultiplier.SINGLE, false, 6, 6, false)

        val tiles2 = SpanishScrabbleEngine.tokenizeWord("ZAPATO") // 18 pts
        vm.savePlay(mateoId, null, "ZAPATO", tiles2, WordMultiplier.DOUBLE, false, 36, 36, false)

        assertEquals("ZAPATO", vm.uiState.value.records.bestWord?.word)
        assertEquals(36, vm.uiState.value.records.bestScore?.score)

        // Edit Mateo's play down to manual 4 pts
        val mateoPlay = vm.uiState.value.players[1].plays.first()
        vm.savePlay(mateoId, mateoPlay.id, "ZAPATO", tiles2, WordMultiplier.SINGLE, false, 18, 4, true)

        assertEquals(4, vm.uiState.value.players[1].totalScore)
        assertEquals("CASA", vm.uiState.value.records.bestWord?.word)
        assertEquals(6, vm.uiState.value.records.bestScore?.score)
        assertEquals("Sofía", vm.uiState.value.records.bestScore?.playerName)

        // Delete Sofía's play through confirmation flow
        val sofiaPlay = vm.uiState.value.players[0].plays.first()
        vm.requestDeletePlay(sofiaId, sofiaPlay)
        assertTrue(vm.uiState.value.pendingConfirmation is PendingConfirmation.DeletePlay)
        vm.confirmPendingAction()

        assertEquals(0, vm.uiState.value.players[0].totalScore)
        assertEquals("ZAPATO", vm.uiState.value.records.bestWord?.word)
        assertEquals(4, vm.uiState.value.records.bestScore?.score)
        assertEquals("Mateo", vm.uiState.value.records.bestScore?.playerName)
        assertNull(vm.uiState.value.pendingConfirmation)
    }

    @Test
    fun resetMatchConfirmation_clearsPlaysAndReturnsToSetup() {
        val vm = ScrabbleViewModel(InMemoryMatchStorage())
        vm.addPlayer("Elena")
        vm.addPlayer("Lucas")
        vm.startGame()

        val elenaId = vm.uiState.value.players[0].id
        val tiles = SpanishScrabbleEngine.tokenizeWord("ÑANDU")
        vm.savePlay(elenaId, null, "ÑANDU", tiles, WordMultiplier.SINGLE, false, 13, 13, false)

        vm.requestResetMatch()
        assertEquals(PendingConfirmation.ResetMatch, vm.uiState.value.pendingConfirmation)
        vm.confirmPendingAction()

        assertFalse(vm.uiState.value.isGameStarted)
        assertEquals(2, vm.uiState.value.players.size)
        assertEquals(0, vm.uiState.value.players[0].totalScore)
        assertNull(vm.uiState.value.records.bestWord)
        assertNull(vm.uiState.value.records.bestScore)
    }
}
