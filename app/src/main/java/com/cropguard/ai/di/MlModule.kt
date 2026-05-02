package com.cropguard.ai.di

import android.content.Context
import com.cropguard.ai.data.ml.TfliteModelReloadSignal
import com.cropguard.ai.data.ml.TfliteModelSource
import com.cropguard.ai.data.ml.TfliteModelSourceImpl
import com.cropguard.ai.ml.CropDiseaseClassifier
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MlModule {

    @Provides
    @Singleton
    fun provideTfliteModelSource(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: kotlinx.coroutines.CoroutineDispatcher
    ): TfliteModelSource = TfliteModelSourceImpl(context, ioDispatcher)

    @Provides
    @Singleton
    fun provideCropDiseaseClassifier(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: kotlinx.coroutines.CoroutineDispatcher,
        tfliteModelSource: TfliteModelSource,
        reloadSignal: TfliteModelReloadSignal
    ): CropDiseaseClassifier = CropDiseaseClassifier(
        context,
        ioDispatcher,
        tfliteModelSource,
        reloadSignal
    )
}
