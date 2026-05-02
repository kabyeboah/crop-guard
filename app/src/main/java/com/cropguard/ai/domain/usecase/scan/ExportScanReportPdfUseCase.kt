package com.cropguard.ai.domain.usecase.scan

import android.net.Uri
import com.cropguard.ai.domain.model.ScanResult
import com.cropguard.ai.util.pdf.ScanReportPdfExporter
import javax.inject.Inject

/**
 * Exports a scan result as a PDF report and returns a shareable content URI.
 */
class ExportScanReportPdfUseCase @Inject constructor(
    private val pdfExporter: ScanReportPdfExporter
) {
    /**
     * Generates a PDF for [scan] and returns the content URI for sharing.
     */
    operator fun invoke(scan: ScanResult): Uri {
        return pdfExporter.exportToUri(scan)
    }
}
