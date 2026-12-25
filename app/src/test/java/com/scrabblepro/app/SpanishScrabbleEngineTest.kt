package com.scrabblepro.app

import com.scrabblepro.app.domain.SpanishScrabbleEngine
import com.scrabblepro.app.model.TileMultiplier
import com.scrabblepro.app.model.WordMultiplier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpanishScrabbleEngineTest {

    @Test
    fun sanitizeWordInput_acceptsSpanishLettersAndWildcardOnly() {
        assertEquals("CHOCOLATE", SpanishScrabbleEngine.sanitizeWordInput("chocolaté! 123"))
        assertEquals("PIÑATA*", SpanishScrabbleEngine.sanitizeWordInput("piñáta*?"))
        assertEquals("PINGUINO", SpanishScrabbleEngine.sanitizeWordInput("pingüino"))
        assertEquals("", SpanishScrabbleEngine.sanitizeWordInput("12345 !@#"))
    }

    @Test
    fun tokenizeWord_groupsSpanishDigraphsWithOfficialPoints() {
        val chTiles = SpanishScrabbleEngine.tokenizeWord("CHOCOLATE")
        assertEquals(listOf("CH", "O", "C", "O", "L", "A", "T", "E"), chTiles.map { it.symbol })
        assertEquals(5, chTiles[0].basePoints)

        val llTiles = SpanishScrabbleEngine.tokenizeWord("LLUVIA")
        assertEquals(listOf("LL", "U", "V", "I", "A"), llTiles.map { it.symbol })
        assertEquals(8, llTiles[0].basePoints)

        val rrTiles = SpanishScrabbleEngine.tokenizeWord("PERRO")
        assertEquals(listOf("P", "E", "RR", "O"), rrTiles.map { it.symbol })
        assertEquals(8, rrTiles[2].basePoints)

        val tripleL = SpanishScrabbleEngine.tokenizeWord("LLL")
        assertEquals(listOf("LL", "L"), tripleL.map { it.symbol })
        assertEquals(listOf(8, 1), tripleL.map { it.basePoints })
    }

    @Test
    fun officialSpanishValues_matchAllPointTiers() {
        val expected = mapOf(
            "A" to 1, "E" to 1, "O" to 1, "I" to 1, "S" to 1,
            "N" to 1, "L" to 1, "R" to 1, "U" to 1, "T" to 1,
            "D" to 2, "G" to 2,
            "C" to 3, "B" to 3, "M" to 3, "P" to 3,
            "H" to 4, "F" to 4, "V" to 4, "Y" to 4,
            "CH" to 5, "Q" to 5,
            "J" to 8, "LL" to 8, "Ñ" to 8, "RR" to 8, "X" to 8,
            "Z" to 10,
            "*" to 0
        )

        expected.forEach { (symbol, points) ->
            assertEquals("Mismatch for $symbol", points, SpanishScrabbleEngine.basePointsFor(symbol))
        }
    }

    @Test
    fun tileMultiplierCycle_followsNormalDlTlWildcardNormal() {
        val zTile = SpanishScrabbleEngine.tokenizeWord("Z").first()
        assertEquals(TileMultiplier.NORMAL, zTile.multiplier)
        assertEquals(10, zTile.effectivePoints)

        val dl = zTile.cycleMultiplier()
        assertEquals(TileMultiplier.DOUBLE_LETTER, dl.multiplier)
        assertEquals(20, dl.effectivePoints)

        val tl = dl.cycleMultiplier()
        assertEquals(TileMultiplier.TRIPLE_LETTER, tl.multiplier)
        assertEquals(30, tl.effectivePoints)

        val wild = tl.cycleMultiplier()
        assertEquals(TileMultiplier.WILDCARD, wild.multiplier)
        assertEquals(0, wild.effectivePoints)

        val backToNormal = wild.cycleMultiplier()
        assertEquals(TileMultiplier.NORMAL, backToNormal.multiplier)
        assertEquals(10, backToNormal.effectivePoints)
    }

    @Test
    fun literalWildcardTile_alwaysScoresZero() {
        val tiles = SpanishScrabbleEngine.tokenizeWord("*Z")
        assertTrue(tiles[0].isLiteralWildcard)
        assertEquals(TileMultiplier.WILDCARD, tiles[0].multiplier)
        assertEquals(0, tiles[0].effectivePoints)

        val cycled = tiles[0].cycleMultiplier()
        assertEquals(TileMultiplier.WILDCARD, cycled.multiplier)
        assertEquals(0, cycled.effectivePoints)
        assertFalse(tiles[1].isLiteralWildcard)
    }

    @Test
    fun calculateScore_appliesOfficialFormulaWithMultipliersAndBingo() {
        // QUIJOTE: Q(5) + U(1) + I(1) + J(8) + O(1) + T(1) + E(1) = 18
        // Make J Double Letter (+8 -> 26), Word x2 (52), Bingo (+50) => 102
        val rawTiles = SpanishScrabbleEngine.tokenizeWord("QUIJOTE")
        val modifiedTiles = rawTiles.mapIndexed { idx, tile ->
            if (idx == 3) tile.copy(multiplier = TileMultiplier.DOUBLE_LETTER) else tile
        }

        val calc = SpanishScrabbleEngine.calculateScore(
            tiles = modifiedTiles,
            wordMultiplier = WordMultiplier.DOUBLE,
            isBingo = true
        )

        assertEquals(26, calc.lettersSum)
        assertEquals(50, calc.bingoBonus)
        assertEquals(102, calc.total)
        assertEquals("26 × 2 + 50 (Bingo) = 102 pts", calc.breakdownText)
    }

    @Test
    fun tokenizeWord_preservesExistingMultipliersWhileTyping() {
        val initial = SpanishScrabbleEngine.tokenizeWord("CA")
            .mapIndexed { idx, t -> if (idx == 0) t.copy(multiplier = TileMultiplier.TRIPLE_LETTER) else t }

        val extended = SpanishScrabbleEngine.tokenizeWord("CASA", previousTiles = initial)
        assertEquals(TileMultiplier.TRIPLE_LETTER, extended[0].multiplier)
        assertEquals(TileMultiplier.NORMAL, extended[1].multiplier)
        assertEquals(TileMultiplier.NORMAL, extended[2].multiplier)
    }
}
