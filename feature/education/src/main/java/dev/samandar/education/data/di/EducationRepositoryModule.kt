package dev.samandar.education.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.samandar.education.data.repository.EducationRepositoryImpl
import dev.samandar.education.domain.repository.EducationRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class EducationRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindEducationRepository(
        impl: EducationRepositoryImpl
    ): EducationRepository
}