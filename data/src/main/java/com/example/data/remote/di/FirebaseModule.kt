package com.example.data.remote.di

import com.example.data.remote.FirebaseActivityItemRepositoryImpl
import com.example.domain.repo.RemoteActivityRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides @Singleton
    fun provideDbRef(): DatabaseReference {
        val url = "https://sporttrackermv-default-rtdb.europe-west1.firebasedatabase.app"
        return FirebaseDatabase.getInstance(url).getReference("users")
    }

    @Provides @Singleton
    fun provideRemoteRepo(impl: FirebaseActivityItemRepositoryImpl): RemoteActivityRepository = impl

    @Provides @Singleton
    fun provideAuth(): FirebaseAuth = FirebaseAuth.getInstance()
}
