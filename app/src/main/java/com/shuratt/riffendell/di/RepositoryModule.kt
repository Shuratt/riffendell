package com.shuratt.riffendell.di

import com.shuratt.riffendell.data.repository.ChordDictionaryRepositoryImpl
import com.shuratt.riffendell.data.repository.SheetRepositoryImpl
import com.shuratt.riffendell.domain.repository.ChordDictionaryRepository
import com.shuratt.riffendell.domain.repository.SheetRepository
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
    abstract fun bindSheetRepository(impl: SheetRepositoryImpl): SheetRepository

    @Binds
    @Singleton
    abstract fun bindChordDictionaryRepository(
        impl: ChordDictionaryRepositoryImpl,
    ): ChordDictionaryRepository
}
