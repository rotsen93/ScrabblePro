package com.scrabblepro.app.domain

import com.scrabblepro.app.model.BestScoreRecord
import com.scrabblepro.app.model.BestWordRecord
import com.scrabblepro.app.model.MatchRecords
import com.scrabblepro.app.model.Player
import com.scrabblepro.app.model.ScoreCalculation
import com.scrabblepro.app.model.ScrabbleTile
import com.scrabblepro.app.model.TileMultiplier
import com.scrabblepro.app.model.WordMultiplier
import java.util.Locale

data class OfficialPointGroup(
    val points: Int,
    val label: String,
    val tiles: List<String>
)

object SpanishScrabbleEngine {

    const val BINGO_BONUS = 50

    private val spanishLocale = Locale("es", "ES")

    private val digraphs = setOf("CH", "LL", "RR")

    private val tileValues: Map<String, Int> = mapOf(
        // 1 pt
        "A" to 1, "E" to 1, "O" to 1, "I" to 1, "S" to 1,
        "N" to 1, "L" to 1, "R" to 1, "U" to 1, "T" to 1,
        // 2 pts
        "D" to 2, "G" to 2,
        // 3 pts
        "C" to 3, "B" to 3, "M" to 3, "P" to 3,
        // 4 pts
        "H" to 4, "F" to 4, "V" to 4, "Y" to 4,
        // 5 pts
        "CH" to 5, "Q" to 5,
        // 8 pts
        "J" to 8, "LL" to 8, "Ñ" to 8, "RR" to 8, "X" to 8,
        // 10 pts
        "Z" to 10,
        // 0 pts
        "*" to 0
    )

    val officialPointGroups: List<OfficialPointGroup> = listOf(
        OfficialPointGroup(1, "1 pt", listOf("A", "E", "O", "I", "S", "N", "L", "R", "U", "T")),
        OfficialPointGroup(2, "2 pts", listOf("D", "G")),
        OfficialPointGroup(3, "3 pts", listOf("C", "B", "M", "P")),
        OfficialPointGroup(4, "4 pts", listOf("H", "F", "V", "Y")),
        OfficialPointGroup(5, "5 pts", listOf("CH", "Q")),
        OfficialPointGroup(8, "8 pts", listOf("J", "LL", "Ñ", "RR", "X")),
        OfficialPointGroup(10, "10 pts", listOf("Z")),
        OfficialPointGroup(0, "0 pts", listOf("*"))
    )

    /**
     * Filters raw text input so only official Spanish Scrabble letters (A-Z, Ñ) and wildcard (*)
     * are accepted. Accented vowels (Á, É, Í, Ó, Ú, Ü) are normalized to their base vowel
     * for smooth mobile Spanish keyboard typing.
     */
    fun sanitizeWordInput(raw: String): String {
        val builder = StringBuilder(raw.length)
        for (char in raw.uppercase(spanishLocale)) {
            val normalized = when (char) {
                'Á' -> 'A'
                'É' -> 'E'
                'Í' -> 'I'
                'Ó' -> 'O'
                'Ú', 'Ü' -> 'U'
                else -> char
            }
            if ((normalized in 'A'..'Z') || normalized == 'Ñ' || normalized == '*') {
                builder.append(normalized)
            }
        }
        return builder.toString()
    }

    fun basePointsFor(symbol: String): Int = tileValues[symbol] ?: 0

    /**
     * Tokenizes a sanitized Spanish word into official Scrabble tiles, automatically grouping
     * digraphs CH, LL, and RR into single tiles.
     *
     * Preserves existing tile multipliers when symbols align with [previousTiles].
     */
    fun tokenizeWord(
        rawWord: String,
        previousTiles: List<ScrabbleTile> = emptyList()
    ): List<ScrabbleTile> {
        val word = sanitizeWordInput(rawWord)
        if (word.isEmpty()) return emptyList()

        val rawSymbols = mutableListOf<String>()
        var index = 0
        while (index < word.length) {
            if (index + 1 < word.length) {
                val pair = word.substring(index, index + 2)
                if (pair in digraphs) {
                    rawSymbols.add(pair)
                    index += 2
                    continue
                }
            }
            rawSymbols.add(word[index].toString())
            index += 1
        }

        return rawSymbols.mapIndexed { idx, symbol ->
            val isWildcardChar = symbol == "*"
            val basePts = basePointsFor(symbol)
            val preservedMultiplier = previousTiles.getOrNull(idx)
                ?.takeIf { it.symbol == symbol }
                ?.multiplier

            ScrabbleTile(
                symbol = symbol,
                basePoints = basePts,
                multiplier = when {
                    isWildcardChar -> TileMultiplier.WILDCARD
                    preservedMultiplier != null -> preservedMultiplier
                    else -> TileMultiplier.NORMAL
                },
                isLiteralWildcard = isWildcardChar
            )
        }
    }

    /**
     * Official Scrabble formula:
     * (Sum of tiles with individual letter multipliers) × Word Multiplier + 50 (if Bingo)
     */
    fun calculateScore(
        tiles: List<ScrabbleTile>,
        wordMultiplier: WordMultiplier,
        isBingo: Boolean
    ): ScoreCalculation {
        val lettersSum = tiles.sumOf { it.effectivePoints }
        val bingoBonus = if (isBingo) BINGO_BONUS else 0
        val total = (lettersSum * wordMultiplier.factor) + bingoBonus

        val breakdown = when {
            tiles.isEmpty() && !isBingo -> "Escribe una palabra o edita el puntaje"
            isBingo -> "$lettersSum × ${wordMultiplier.factor} + $BINGO_BONUS (Bingo) = $total pts"
            else -> "$lettersSum × ${wordMultiplier.factor} = $total pts"
        }

        return ScoreCalculation(
            lettersSum = lettersSum,
            wordMultiplier = wordMultiplier,
            bingoBonus = bingoBonus,
            total = total,
            breakdownText = breakdown
        )
    }

    /**
     * Recomputes dynamic match records from the current players and plays list:
     * - bestWord: highest-scoring play with a word
     * - bestScore: highest total player score recorded in the match (with single-play fallback)
     */
    fun computeMatchRecords(players: List<Player>): MatchRecords {
        var bestWord: BestWordRecord? = null
        var bestTotal: BestScoreRecord? = null
        var totalPlays = 0

        for (player in players) {
            totalPlays += player.plays.size

            if (player.plays.isNotEmpty()) {
                val candidateTotal = player.totalScore
                if (bestTotal == null || candidateTotal > bestTotal.score) {
                    bestTotal = BestScoreRecord(
                        score = candidateTotal,
                        playerName = player.name,
                        isSinglePlay = false
                    )
                }
            }

            for (play in player.plays) {
                if (play.word.isNotBlank()) {
                    if (bestWord == null || play.finalScore > bestWord.score) {
                        bestWord = BestWordRecord(
                            word = play.word,
                            score = play.finalScore,
                            playerName = player.name
                        )
                    }
                }
            }
        }

        return MatchRecords(
            bestWord = bestWord,
            bestScore = bestTotal,
            totalPlaysCount = totalPlays
        )
    }
}
