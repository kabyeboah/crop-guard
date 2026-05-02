package com.cropguard.ai.data.repository

import com.cropguard.ai.data.local.dao.ScanDao
import com.cropguard.ai.data.local.entity.ScanEntity
import com.cropguard.ai.data.util.ScanMetadataCodec
import com.cropguard.ai.domain.model.ClassificationResult
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.domain.repository.ScanRepository
import com.cropguard.ai.ml.CropDiseaseClassifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementation of [ScanRepository] using Room and TFLite classifier.
 * Strictly offline-only, no Firebase dependencies.
 */
class ScanRepositoryImpl @Inject constructor(
    private val scanDao: ScanDao,
    private val classifier: CropDiseaseClassifier
) : ScanRepository {

    override suspend fun classify(imageBytes: ByteArray): ClassificationResult {
        return classifier.classify(imageBytes)
    }

    override suspend fun saveScanResult(result: ScanResult): Long {
        val entity = ScanEntity(
            id = result.id,
            cropType = result.cropType,
            diseaseName = result.diseaseName,
            severity = result.severity,
            confidence = result.confidence,
            timestampMillis = result.timestampMillis,
            imagePath = result.imagePath,
            isHealthy = result.isHealthy,
            modelVersion = result.modelVersion
        )
        return if (result.id == 0L) {
            scanDao.insertScan(entity)
        } else {
            scanDao.updateScan(entity)
            result.id
        }
    }

    override fun observeScanHistory(): Flow<List<ScanResult>> {
        return scanDao.getAllScans().map { list -> 
            list.map { it.toDomain() } 
        }
    }

    override fun observeScanById(id: Long): Flow<ScanResult?> {
        return scanDao.getScanById(id).map { it?.toDomain() }
    }

    override suspend fun deleteScan(result: ScanResult) {
        scanDao.deleteScan(
            ScanEntity(
                id = result.id,
                cropType = result.cropType,
                diseaseName = result.diseaseName,
                severity = result.severity,
                confidence = result.confidence,
                timestampMillis = result.timestampMillis,
                imagePath = result.imagePath,
                isHealthy = result.isHealthy,
                modelVersion = result.modelVersion
            )
        )
    }

    private fun ScanEntity.toDomain(): ScanResult = ScanResult(
        id = id,
        cropType = cropType,
        diseaseName = diseaseName,
        severity = severity,
        confidence = confidence,
        timestampMillis = timestampMillis,
        imagePath = imagePath,
        isHealthy = isHealthy,
        topPredictions = emptyList(), // In simple version we don't need top-k predictions
        modelVersion = modelVersion
    )
}
