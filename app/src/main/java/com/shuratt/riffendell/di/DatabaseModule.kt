package com.shuratt.riffendell.di

import android.content.Context
import androidx.room.Room
import com.shuratt.riffendell.data.local.db.AppDatabase
import com.shuratt.riffendell.data.local.db.SongDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "riffendell.db",
        ).build()

    @Provides
    fun provideSongDao(database: AppDatabase): SongDao = database.songDao()
}
