package com.vkdev.chikenroad2.presentation.ViewModel

import androidx.lifecycle.ViewModel
import com.vkdev.chikenroad2.domain.useCase.GetBestTimeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.viewModelScope
import com.vkdev.chikenroad2.domain.model.BestTimeModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class RatingViewModel @Inject constructor(
    getBestTimeUseCase: GetBestTimeUseCase,
): ViewModel() {

    val results: StateFlow<List<BestTimeModel>> =
        getBestTimeUseCase().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}