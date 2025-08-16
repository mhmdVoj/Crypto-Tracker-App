package com.mhmdvoj.cryptotrackerapp.presentation.cryptolist

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.toUpperCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mhmdvoj.cryptotrackerapp.data.model.CryptoCurrency
import com.mhmdvoj.cryptotrackerapp.data.repo.CryptoRepository
import com.mhmdvoj.cryptotrackerapp.domain.usecase.GetCryptoMarketsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class CryptoViewModel @Inject constructor(
    private val getCryptoMarketsUseCase: GetCryptoMarketsUseCase,
    private val repository: CryptoRepository
) :
    ViewModel() {

    private val _state = MutableStateFlow(CryptoListState())
    val state: StateFlow<CryptoListState> = _state.asStateFlow()

    private val _cryptoList = MutableStateFlow<List<CryptoCurrency>>(emptyList())

    private val _sparklineData = MutableStateFlow<Map<String, List<Double>>>(emptyMap())
    val sparklineData: StateFlow<Map<String, List<Double>>> = _sparklineData.asStateFlow()


    init {
        getCryptoMarkets()
    }

    private fun getCryptoMarkets() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                getCryptoMarketsUseCase().collect { initialList ->
                    _cryptoList.value = initialList
                    _state.value =
                        _state.value.copy(cryptoList = initialList, isLoading = false, error = "")

                    initialList.forEach { crypto ->
                        launch {
                            try {
                                val marketChart = repository.getMarketChart(crypto.id)
                                val prices = marketChart.prices.map { it[1] }
                                _sparklineData.value += Pair(crypto.symbol, prices)
                            } catch (e: Exception) {
                                Log.e("TAG", "getCryptoMarkets: ${e.message}")
                            }
                        }
                    }

                    initialList.forEach { crypto ->
                        viewModelScope.launch {
                            repository.getLivePriceUpdates(crypto.symbol + "usdt")
                                .collect { updatedCrypto ->
                                    Log.i("TAG", "getCryptoMarkets: $updatedCrypto")
                                    val currentList = _cryptoList.value.toMutableList()

                                    val updatedSymbol =
                                        updatedCrypto.symbol.replace("usdt", "", ignoreCase = true)

                                    val index = currentList.indexOfFirst {
                                        it.symbol.equals(updatedSymbol, ignoreCase = true)
                                    }

                                    if (index != -1) {
                                        val oldCrypto = currentList[index]
                                        val newCrypto =
                                            oldCrypto.copy(currentPrice = updatedCrypto.currentPrice)
                                        currentList[index] = newCrypto
                                        _cryptoList.value = currentList.toList()
                                    } else {
                                        Log.e(
                                            "TAG",
                                            "Item with symbol $updatedSymbol not found in the list."
                                        )
                                    }
                                }
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "An unexpected error occurred: ${e.message}"
                )
            }

        }
    }
}

data class CryptoListState(
    val isLoading: Boolean = false,
    val cryptoList: List<CryptoCurrency> = emptyList(),
    val error: String = ""
)