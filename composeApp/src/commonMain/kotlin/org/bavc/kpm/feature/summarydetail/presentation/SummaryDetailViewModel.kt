package org.bavc.kpm.feature.summarydetail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bavc.kpm.feature.summarydetail.domain.usecase.GetSummaryDetailUseCase
import org.bavc.kpm.feature.summarydetail.domain.usecase.RefreshSummaryDetailUseCase
import org.bavc.kpm.feature.summarydetail.presentation.mapper.toUi

class SummaryDetailViewModel(
    private val summaryId: String,
    private val getSummaryDetailUseCase: GetSummaryDetailUseCase,
    private val refreshSummaryDetailUseCase: RefreshSummaryDetailUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SummaryDetailUiState())
    val state: StateFlow<SummaryDetailUiState> = _state.asStateFlow()

    private val _effect = Channel<SummaryDetailEffect>(Channel.BUFFERED)
    val effect: Flow<SummaryDetailEffect> = _effect.receiveAsFlow()

    init {
        observeSummaryDetail()
    }

    fun onEvent(event: SummaryDetailEvent) {
        viewModelScope.launch {
            when (event) {
                SummaryDetailEvent.OnBackClick -> _effect.send(SummaryDetailEffect.NavigateBack)
            }
        }
    }

    private fun observeSummaryDetail() {
        getSummaryDetailUseCase(summaryId)
            .onStart {
                reduce { it.copy(isLoading = true, hasError = false) }
                try {
                    refreshSummaryDetailUseCase(summaryId)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    reduce { it.copy(hasError = true) }
                }
            }
            .onEach { detail ->
                reduce { it.copy(isLoading = false, detail = detail?.toUi(), hasError = detail == null && it.hasError) }
            }
            .catch {
                reduce { it.copy(isLoading = false, hasError = true) }
            }
            .launchIn(viewModelScope)
    }

    private inline fun reduce(update: (SummaryDetailUiState) -> SummaryDetailUiState) {
        _state.update(update)
    }
}
