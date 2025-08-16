package com.mhmdvoj.cryptotrackerapp.domain.usecase

import android.util.Log
import com.mhmdvoj.cryptotrackerapp.data.model.CryptoCurrency
import com.mhmdvoj.cryptotrackerapp.data.repo.CryptoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetCryptoMarketsUseCase @Inject constructor(private  val repository: CryptoRepository) {
    operator fun invoke(): Flow<List<CryptoCurrency>> = flow {
        try {
            val cryptoMarkets = repository.getCryptoMarkets()
            emit(cryptoMarkets)
        } catch (e: Exception) {
            Log.e("TAG", "invoke: ${e.message}")
        }
    }
}