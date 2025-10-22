package com.vkdev.chikenroad2.core.di

import android.content.Context
import androidx.room.Room
import com.vkdev.chikenroad2.data.AppDatabase
import com.vkdev.chikenroad2.data.dao.BestTimeDao
import com.vkdev.chikenroad2.data.repository.AudioSettingsRepositoryImpl
import com.vkdev.chikenroad2.data.repository.BaseTimeRepositoryImpl
import com.vkdev.chikenroad2.data.repository.ImagesRepository
import com.vkdev.chikenroad2.domain.repository.AudioSettingsRepository
import com.vkdev.chikenroad2.domain.repository.BestTimeRepository
import com.vkdev.chikenroad2.domain.useCase.GenerateBoardUseCase
import com.vkdev.chikenroad2.domain.useCase.GetBestTimeUseCase
import com.vkdev.chikenroad2.domain.useCase.HandleCardTapUseCase
import com.vkdev.chikenroad2.domain.useCase.ObserveAudioSettingsUseCase
import com.vkdev.chikenroad2.domain.useCase.SaveBestTimeUseCase
import com.vkdev.chikenroad2.domain.useCase.SetMusicEnabledUseCase
import com.vkdev.chikenroad2.domain.useCase.SetSfxEnabledUseCase
import com.vkdev.chikenroad2.core.audio.AppAudioEngine
import com.vkdev.chikenroad2.core.audio.AudioEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    fun provideImageRepository() = ImagesRepository()
    @Provides
    fun provideGenerateBoardUseCase(imagesRepository: ImagesRepository) =
        GenerateBoardUseCase(imagesRepository)

    @Provides fun provideHandleCardTapUseCase(imagesRepository: ImagesRepository) =
        HandleCardTapUseCase(imagesRepository)

    @Provides fun provideAudioSettingsRepository(@ApplicationContext context: Context): AudioSettingsRepository =
        AudioSettingsRepositoryImpl(context)

    @Provides
    @Singleton
    fun provideAudioEngine(@ApplicationContext ctx: Context): AudioEngine =
        AppAudioEngine(ctx)


    @Provides
    @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "chicken.db").build()

    @Provides
    fun provideGameResultDao(db: AppDatabase): BestTimeDao = db.bestTimeDao()

    @Provides fun provideBestTimeRepository(dao: BestTimeDao): BestTimeRepository{
        return BaseTimeRepositoryImpl(dao)
    }

    @Provides fun provideSaveBestTimeUseCase(bestTimeRepository: BestTimeRepository) =
        SaveBestTimeUseCase(bestTimeRepository)

    @Provides fun provideGetBestTimeUseCase(bestTimeRepository: BestTimeRepository) =
        GetBestTimeUseCase(bestTimeRepository)

    @Provides fun provideObserveAudioSettingsUseCase(audioSettingsRepository: AudioSettingsRepository) =
        ObserveAudioSettingsUseCase(audioSettingsRepository)

    @Provides fun provideSetMusicEnabledUseCase(audioSettingsRepository: AudioSettingsRepository) =
        SetMusicEnabledUseCase(audioSettingsRepository)

    @Provides fun provideSetSfxEnabledUseCase(audioSettingsRepository: AudioSettingsRepository) =
        SetSfxEnabledUseCase(audioSettingsRepository)

}