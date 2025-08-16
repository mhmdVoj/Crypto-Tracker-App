package com.mhmdvoj.cryptotrackerapp.data.remote

import android.util.Log
import com.google.gson.Gson
import com.mhmdvoj.cryptotrackerapp.data.model.CryptoCurrency
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BinanceWebSocketService @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val gson: Gson
) {

    private val _cryptoFlow = MutableSharedFlow<CryptoCurrency>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val cryptoFlow = _cryptoFlow.asSharedFlow()

    private var webSocket: WebSocket? = null

    private data class Trade(
        val s: String, // symbol
        val p: String, // price
        val q: String // quantity
    )

    fun startWebSocket(symbol: String) {
        val request = Request.Builder()
            .url("wss://stream.binance.com:9443/ws/${symbol.lowercase()}@trade")
            .build()
        webSocket?.close(1000, "Restarting")
        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val trade = gson.fromJson(text, Trade::class.java)
                    _cryptoFlow.tryEmit(
                        CryptoCurrency(
                            id = trade.s.replace("usdt", "").lowercase(),
                            symbol = trade.s,
                            name = trade.s.replace("usdt", "").uppercase(),
                            image = "",
                            currentPrice = trade.p.toDouble(),
                            priceChangePercentage24h = 0.0
                        )
                    )
                } catch (e: Exception) {
                    Log.e("TAG", "onMessage: ${e.message}")
                }
                super.onMessage(webSocket, text)
            }

            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.i("TAG", "onOpen: Open Connection")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e("TAG", "onFailure: Error :$response")
                super.onFailure(webSocket, t, response)

            }
        })
    }


    fun closeWebSocket() {
        webSocket?.close(1000, "Manual Close")
    }
}