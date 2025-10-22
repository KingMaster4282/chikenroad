package com.vkdev.chikenroad2.domain.model

data class GameCard(
    val id: Int,
    val imageRes: Int,
    var isRevealed: Boolean,
    val isMatched: Boolean
)