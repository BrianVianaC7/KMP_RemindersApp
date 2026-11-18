package org.bavc.kpm.feature.summaries.presentation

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
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.summaries_load_error
import kmp.composeapp.generated.resources.summaries_refreshed
import org.bavc.kpm.feature.summaries.domain.usecase.GetSummariesUseCase
import org.bavc.kpm.feature.summaries.domain.usecase.RefreshSummariesUseCase
import org.bavc.kpm.feature.summaries.presentation.mapper.toUi

class SummariesViewModel(
    private val getSummariesUseCase: GetSummariesUseCase,
    private val refreshSummariesUseCase: RefreshSummariesUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SummariesUiState())
    val state: StateFlow<SummariesUiState> = _state.asStateFlow()

    private val _effect = Channel<SummariesEffect>(Channel.BUFFERED)
    val effect: Flow<SummariesEffect> = _effect.receiveAsFlow()

    init {
        observeSummaries()
    }

    fun onEvent(event: SummariesEvent) {
        viewModelScope.launch {
            when (event) {
                is SummariesEvent.OnSummaryClick -> _effect.send(SummariesEffect.NavigateToSummary(event.summaryId))
                SummariesEvent.OnRefreshClick -> {
                    if (state.value.isRefreshing) return@launch
                    reduce { it.copy(isRefreshing = true) }
                    try {
                        refreshSummariesUseCase()
                        _effect.send(SummariesEffect.ShowMessage(Res.string.summaries_refreshed))
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (_: Exception) {
                        _effect.send(SummariesEffect.ShowMessage(Res.string.summaries_load_error))
                    } finally {
                        reduce { it.copy(isRefreshing = false) }
                    }
                }
            }
        }
    }

    private fun observeSummaries() {
        getSummariesUseCase()
            .onStart {
                try {
                    refreshSummariesUseCase()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    _effect.send(SummariesEffect.ShowMessage(Res.string.summaries_load_error))
                }
            }
            .onEach { summaries ->
                reduce { it.copy(summaries = summaries.map { summary -> summary.toUi() }, isLoading = false) }
            }
            .catch {
                reduce { it.copy(isLoading = false) }
                _effect.send(SummariesEffect.ShowMessage(Res.string.summaries_load_error))
            }
            .launchIn(viewModelScope)
    }

    private inline fun reduce(update: (SummariesUiState) -> SummariesUiState) {
        _state.update(update)
    }
}
