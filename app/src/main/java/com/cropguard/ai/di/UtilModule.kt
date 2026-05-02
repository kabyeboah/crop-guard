package com.cropguard.ai.di

import android.content.Context
import com.cropguard.ai.util.pdf.ScanReportPdfExporter
import com.cropguard.ai.util.validation.InputSanitizer
import com.cropguard.ai.util.validation.PasswordHasher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UtilModule {

    @Provides
    @Singleton
    fun provideInputSanitizer(): InputSanitizer = InputSanitizer()

    @Provides
    @Singleton
    fun providePasswordHasher(): PasswordHasher = PasswordHasher()

    @Provides
    @Singleton
    fun provideScanReportPdfExporter(@ApplicationContext context: Context): ScanReportPdfExporter =
        ScanReportPdfExporter(context)
}
