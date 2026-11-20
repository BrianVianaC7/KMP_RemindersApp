package org.bavc.kpm.feature.coindetail.presentation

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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.coin_detail_follow_error
import kmp.composeapp.generated.resources.coin_detail_follow_limit
import org.bavc.kpm.feature.coindetail.domain.usecase.CoinDetailUseCases
import org.bavc.kpm.feature.coindetail.presentation.mapper.toUi
import org.bavc.kpm.feature.coindetail.presentation.mapper.toDomain
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.util.toUiText
import org.bavc.kpm.core.domain.error.DataError

class CoinDetailViewModel(
    private val coinId: String,
    private val useCases: CoinDetailUseCases,
) : ViewModel() {
    private val _state = MutableStateFlow(CoinDetailUiState())
    val state: StateFlow<CoinDetailUiState> = _state.asStateFlow()

    private val _effect = Channel<CoinDetailEffect>(Channel.BUFFERED)
    val effect: Flow<CoinDetailEffect> = _effect.receiveAsFlow()

    init {
        loadCoin()
        observeFollowing()
        observeLatestSummary()
    }

    fun onEvent(event: CoinDetailEvent) {
        viewModelScope.launch {
            when (event) {
                CoinDetailEvent.OnBackClick -> _effect.send(CoinDetailEffect.NavigateBack)
                CoinDetailEvent.OnRetryClick -> {
                    if (!state.value.isLoading) loadCoin()
                }
                CoinDetailEvent.OnFollowClick -> {
                    if (state.value.hasFollowingError) observeFollowing() else changeFollowing()
                }
                CoinDetailEvent.OnSummaryClick -> {
                    state.value.latestSummary?.let {
                        _effect.send(CoinDetailEffect.NavigateToSummary(it.summaryId))
                    }
                }
            }
        }
    }

    private fun loadCoin() {
        reduce { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                when (val result = useCases.getCoinDetailsUseCase(coinId)) {
                    is Result.Success -> reduce { it.copy(isLoading = false, coin = result.data.toUi()) }
                    is Result.Error -> reduce { it.copy(isLoading = false, error = result.error.toUiText()) }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                reduce { it.copy(isLoading = false, error = DataError.Remote.UNKNOWN.toUiText()) }
            }
        }
    }

    private fun observeFollowing() {
        reduce { it.copy(hasFollowingError = false, isFollowingReady = false) }
        useCases.isFollowingCoinUseCase(coinId)
            .onEach { following -> reduce { it.copy(isFollowing = following, isFollowingReady = true, hasFollowingError = false) } }
            .catch {
                reduce { it.copy(isFollowingReady = false, hasFollowingError = true) }
                _effect.send(CoinDetailEffect.ShowMessage(Res.string.coin_detail_follow_error))
            }
            .launchIn(viewModelScope)
    }

    private fun observeLatestSummary() {
        useCases.getLatestCoinSummaryUseCase(coinId)
            .onEach { summary -> reduce { it.copy(isSummaryLoading = false, latestSummary = summary?.toUi()) } }
            .catch { reduce { it.copy(isSummaryLoading = false, hasSummaryError = true) } }
            .launchIn(viewModelScope)
    }

    private suspend fun changeFollowing() {
        if (!state.value.isFollowingReady || state.value.isChangingFollow) return
        val coin = state.value.coin ?: return
        reduce { it.copy(isChangingFollow = true) }
        try {
            if (state.value.isFollowing) {
                useCases.unfollowCoinUseCase(coinId)
            } else if (!useCases.followCoinUseCase(coin.toDomain())) {
                _effect.send(CoinDetailEffect.ShowMessage(Res.string.coin_detail_follow_limit))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            _effect.send(CoinDetailEffect.ShowMessage(Res.string.coin_detail_follow_error))
        } finally {
            reduce { it.copy(isChangingFollow = false) }
        }
    }

    private inline fun reduce(update: (CoinDetailUiState) -> CoinDetailUiState) {
        _state.update(update)
    }
}
