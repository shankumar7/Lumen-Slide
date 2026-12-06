package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressRepository(private val dao: LevelProgressDao) {
    val progressByLevel: Flow<Map<Int, LevelProgressEntity>> =
        dao.observeAllProgress().map { list -> list.associateBy { it.levelNumber } }

    suspend fun recordLevelCompletion(levelNumber: Int, moves: Int, stars: Int): Boolean {
        val existing = dao.getProgress(levelNumber)
        val isNewBest = existing == null || moves < existing.bestMoves
        val bestMoves = if (existing == null) moves else minOf(existing.bestMoves, moves)
        val bestStars = if (existing == null) stars else maxOf(existing.stars, stars)
        dao.upsertProgress(
            LevelProgressEntity(
                levelNumber = levelNumber,
                bestMoves = bestMoves,
                stars = bestStars,
                completedAt = System.currentTimeMillis()
            )
        )
        return isNewBest
    }

    suspend fun resetAllProgress() {
        dao.clearAllProgress()
    }
}
