package com.shuratt.riffendell.di

import com.shuratt.riffendell.data.local.llm.LocalLlmSheetGateway
import com.shuratt.riffendell.domain.repository.SheetGeneratorGateway
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LlmModule {

    @Binds
    @Singleton
    abstract fun bindSheetGeneratorGateway(impl: LocalLlmSheetGateway): SheetGeneratorGateway
}
