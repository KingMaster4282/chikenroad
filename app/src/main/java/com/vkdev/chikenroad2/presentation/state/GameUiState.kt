package com.vkdev.chikenroad2.presentation.state

import com.vkdev.chikenroad2.domain.model.GameCard

data class GameUiState(
    val cards: List<GameCard> = emptyList(),
    val remainingMillis: Long = 20_000L,
    val isRunning: Boolean = false,
    val isInputLocked: Boolean = false,
    val isPaused: Boolean = false,
    val gameWon: Boolean = false,
    val gameOver: Boolean = false,
    val timeSpentMillis: Long? = null
)