package com.vkdev.chikenroad2.presentation.ViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vkdev.chikenroad2.R
import com.vkdev.chikenroad2.data.repository.ImagesRepository
import com.vkdev.chikenroad2.domain.useCase.GenerateBoardUseCase
import com.vkdev.chikenroad2.domain.useCase.HandleCardTapUseCase
import com.vkdev.chikenroad2.domain.useCase.SaveBestTimeUseCase
import com.vkdev.chikenroad2.presentation.state.GameUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val generateBoardUseCase: GenerateBoardUseCase,
    private val handleCardTapUseCase: HandleCardTapUseCase,
    private val saveBestTimeUseCase: SaveBestTimeUseCase,
) : ViewModel() {

    private val _ui = MutableStateFlow(GameUiState())
    val ui: StateFlow<GameUiState> = _ui
    private var timerJob: Job? = null
    private val TOTAL = 20_000L
    private val TICK = 100L

    fun startGame() {
        timerJob?.cancel()
        val board = generateBoardUseCase.invoke()
        _ui.value = GameUiState(
            cards = board,
            remainingMillis = 20_000L,
            isRunning = true,
            isPaused = false,
            isInputLocked = false,
            gameWon = false,
            gameOver = false
        )
        startTimer()
    }

    fun previewBoard(){
        val board = generateBoardUseCase.invoke()
        board.forEach {
            it.isRevealed=true
        }
        _ui.value = GameUiState(
            cards = board
        )
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            var t = TOTAL

            _ui.value.let { t = it.remainingMillis }

            while (t > 0 && !_ui.value.gameWon) {
                delay(TICK)

                if (_ui.value.isPaused) continue

                t -= TICK
                if (t < 0) t = 0

                _ui.value = _ui.value.copy(remainingMillis = t)
            }

            if (!_ui.value.gameWon && t == 0L) {
                _ui.value = _ui.value.copy(
                    isRunning = false,
                    isPaused = false,
                    isInputLocked = true,
                    gameOver = true
                )
            }
        }
    }
    fun togglePause() {
        val s = _ui.value
        if (!s.isRunning || s.gameOver || s.gameWon) return
        _ui.value = s.copy(isPaused = !s.isPaused, isInputLocked = !s.isPaused)
    }

    fun pauseGame() {
        val s = _ui.value
        if (!s.isRunning || s.isPaused) return
        _ui.value = s.copy(isPaused = true, isInputLocked = true)
    }

    fun resume() {
        val s = _ui.value
        if (!s.isRunning || s.gameOver || s.gameWon || !s.isPaused) return
        _ui.value = s.copy(isPaused = false, isInputLocked = false)
    }

    fun dialogShowed(){
        val state = _ui.value
        _ui.value = state.copy(
            gameWon = false,
            gameOver = false
        )
    }

    fun onCardClicked(cardId: Int) {
        val state = _ui.value
        if (!state.isRunning || state.isPaused || state.isInputLocked || state.gameOver) return

        val result = handleCardTapUseCase.invoke(state.cards, cardId)
        _ui.value = state.copy(
            cards = result.cards,
            gameWon = result.gameWon
        )

        if (result.gameWon) {
            timerJob?.cancel()
            val spent = TOTAL - ui.value.remainingMillis
            viewModelScope.launch {
                saveBestTimeUseCase.invoke(spent)
            }
            _ui.value = _ui.value.copy(isRunning = false, timeSpentMillis = spent)
            return
        }

        if (result.needAutoHide) {
            _ui.value = _ui.value.copy(isInputLocked = true)
            viewModelScope.launch {
                delay(600)
                val hidden = handleCardTapUseCase.hideOpenedIfNotMatched(_ui.value.cards)
                _ui.value = _ui.value.copy(cards = hidden, isInputLocked = false)
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}