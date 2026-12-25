package com.scrabblepro.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class TileMultiplier(
    val shortBadge: String,
    val description: String
) {
    NORMAL("", "Normal"),
    DOUBLE_LETTER("DL", "Doble Letra (x2)"),
    TRIPLE_LETTER("TL", "Triple Letra (x3)"),
    WILDCARD("★", "Comodín (0 pts)");

    fun next(): TileMultiplier = when (this) {
        NORMAL -> DOUBLE_LETTER
        DOUBLE_LETTER -> TRIPLE_LETTER
        TRIPLE_LETTER -> WILDCARD
        WILDCARD -> NORMAL
    }
}

@Serializable
data class ScrabbleTile(
    val symbol: String,
    val basePoints: Int,
    val multiplier: TileMultiplier = TileMultiplier.NORMAL,
    val isLiteralWildcard: Boolean = false
) {
    val effectivePoints: Int
        get() {
            if (isLiteralWildcard || multiplier == TileMultiplier.WILDCARD) return 0
            return when (multiplier) {
                TileMultiplier.NORMAL -> basePoints
                TileMultiplier.DOUBLE_LETTER -> basePoints * 2
                TileMultiplier.TRIPLE_LETTER -> basePoints * 3
                TileMultiplier.WILDCARD -> 0
            }
        }

    fun cycleMultiplier(): ScrabbleTile {
        if (isLiteralWildcard) {
            return copy(multiplier = TileMultiplier.WILDCARD)
        }
        return copy(multiplier = multiplier.next())
    }
}

@Serializable
enum class WordMultiplier(
    val factor: Int,
    val shortLabel: String,
    val fullLabel: String
) {
    SINGLE(1, "x1", "Normal"),
    DOUBLE(2, "x2", "Doble"),
    TRIPLE(3, "x3", "Triple")
}

@Serializable
data class Play(
    val id: String,
    val word: String,
    val tiles: List<ScrabbleTile>,
    val wordMultiplier: WordMultiplier,
    val isBingo: Boolean,
    val calculatedScore: Int,
    val finalScore: Int,
    val isManualOverride: Boolean,
    val timestamp: Long
) {
    val displayWord: String
        get() = word.ifBlank { "Ajuste manual" }
}

@Serializable
data class Player(
    val id: String,
    val name: String,
    val avatarColorIndex: Int,
    val plays: List<Play> = emptyList()
) {
    val initial: String
        get() = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    val totalScore: Int
        get() = plays.sumOf { it.finalScore }

    val playCount: Int
        get() = plays.size
}

data class BestWordRecord(
    val word: String,
    val score: Int,
    val playerName: String
)

data class BestScoreRecord(
    val score: Int,
    val playerName: String,
    val isSinglePlay: Boolean = false
)

data class MatchRecords(
    val bestWord: BestWordRecord? = null,
    val bestScore: BestScoreRecord? = null,
    val totalPlaysCount: Int = 0
)

data class ScoreCalculation(
    val lettersSum: Int,
    val wordMultiplier: WordMultiplier,
    val bingoBonus: Int,
    val total: Int,
    val breakdownText: String
)

@Serializable
data class MatchSnapshot(
    val players: List<Player> = emptyList(),
    val currentTurnIndex: Int = 0,
    val isGameStarted: Boolean = false
)
