package com.mhmdvoj.cryptotrackerapp.di

import com.mhmdvoj.cryptotrackerapp.data.repo.CryptoRepository
import com.mhmdvoj.cryptotrackerapp.data.repo.CryptoRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCryptoRepository(
        cryptoRepositoryImpl: CryptoRepositoryImpl
    ): CryptoRepository
}