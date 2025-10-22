package com.vkdev.chikenroad2.domain.useCase

import com.vkdev.chikenroad2.data.repository.ImagesRepository
import com.vkdev.chikenroad2.domain.model.GameCard
import javax.inject.Inject
import kotlin.random.Random

class GenerateBoardUseCase @Inject constructor(
    private val repo: ImagesRepository
) {
    fun invoke(): List<GameCard> {
        val all = repo.allImages()
        require(all.size >= 6)

        val target = repo.targetImage

        val others = all.filter { it != target }.shuffled().take(5)

        val pairs = listOf(target, target) + others.flatMap { listOf(it, it) }

        return pairs.shuffled(Random(System.currentTimeMillis()))
            .mapIndexed { index, img ->
                GameCard(
                    id = index,
                    imageRes = img,
                    isRevealed = false,
                    isMatched = false
                )
            }
    }
}