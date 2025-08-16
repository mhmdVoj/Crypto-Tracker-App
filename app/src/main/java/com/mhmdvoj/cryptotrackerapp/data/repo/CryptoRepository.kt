package com.mhmdvoj.cryptotrackerapp.data.repo

import com.mhmdvoj.cryptotrackerapp.data.model.CryptoCurrency
import com.mhmdvoj.cryptotrackerapp.data.model.MarketChart
import kotlinx.coroutines.flow.Flow

interface CryptoRepository {
    suspend fun getCryptoMarkets(): List<CryptoCurrency>
    fun getLivePriceUpdates(symbol : String) : Flow<CryptoCurrency>
    suspend fun getMarketChart(id: String): MarketChart

}