package com.example.data.local.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.ActivityItemDao
import com.example.data.local.AppDatabase
import com.example.data.local.LocalActivityItemRepositoryImpl
import com.example.domain.repo.LocalActivityRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalRoomModule {
    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "app.db").build()

    @Provides fun provideItemDao(db: AppDatabase): ActivityItemDao = db.activityItemDao()

    @Provides @Singleton
    fun provideLocalRepo(impl: LocalActivityItemRepositoryImpl): LocalActivityRepository = impl
}
