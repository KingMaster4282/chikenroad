package com.vkdev.chikenroad2.domain.useCase

import com.vkdev.chikenroad2.data.repository.ImagesRepository
import com.vkdev.chikenroad2.domain.model.GameCard
import javax.inject.Inject

class HandleCardTapUseCase @Inject constructor(
    private val repo: ImagesRepository
) {
    data class Result(
        val cards: List<GameCard>,
        val needAutoHide: Boolean,
        val gameWon: Boolean
    )

    fun invoke(current: List<GameCard>, tappedId: Int): Result {
        val cards = current.toMutableList()
        val tappedIdx = cards.indexOfFirst { it.id == tappedId }
        if (tappedIdx == -1) return Result(current, false, false)

        val tapped = cards[tappedIdx]
        if (tapped.isMatched || tapped.isRevealed) {
            return Result(current, false, isGameWon(current))
        }

        cards[tappedIdx] = tapped.copy(isRevealed = true)

        val opened = cards.filter { it.isRevealed && !it.isMatched }

        return when (opened.size) {
            1 -> Result(cards, needAutoHide = false, gameWon = false)
            2 -> {
                val first = opened[0]
                val second = opened[1]
                val bothChicken = (first.imageRes == repo.targetImage &&
                        second.imageRes == repo.targetImage)

                if (bothChicken) {
                    val updated = cards.map {
                        if (it.id == first.id || it.id == second.id) it.copy(isMatched = true)
                        else it
                    }
                    Result(updated, needAutoHide = false, gameWon = isGameWon(updated))
                } else {
                    Result(cards, needAutoHide = true, gameWon = false)
                }
            }
            else -> Result(cards, needAutoHide = false, gameWon = isGameWon(cards))
        }
    }

    fun hideOpenedIfNotMatched(cards: List<GameCard>): List<GameCard> =
        cards.map { c ->
            if (c.isMatched) c else c.copy(isRevealed = false)
        }

    private fun isGameWon(cards: List<GameCard>): Boolean {
        val matchedChickens = cards.count { it.isMatched && it.imageRes == repo.targetImage }
        return matchedChickens == 2
    }
}