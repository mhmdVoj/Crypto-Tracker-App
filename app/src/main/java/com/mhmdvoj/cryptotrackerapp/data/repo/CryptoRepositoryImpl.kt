package com.mhmdvoj.cryptotrackerapp.data.repo

import com.mhmdvoj.cryptotrackerapp.data.model.CryptoCurrency
import com.mhmdvoj.cryptotrackerapp.data.model.MarketChart
import com.mhmdvoj.cryptotrackerapp.data.remote.BinanceWebSocketService
import com.mhmdvoj.cryptotrackerapp.data.remote.CoinGeckoApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CryptoRepositoryImpl @Inject constructor(
    private val api: CoinGeckoApi,
    private val webSocketService: BinanceWebSocketService
) : CryptoRepository {
    override suspend fun getCryptoMarkets(): List<CryptoCurrency> {
        return api.getCryptoMarkets()
    }

    override fun getLivePriceUpdates(symbol: String): Flow<CryptoCurrency> {
        webSocketService.startWebSocket(symbol)
        return webSocketService.cryptoFlow
    }

    override suspend fun getMarketChart(id: String): MarketChart {
        return api.getMarketChart(id)
    }
}