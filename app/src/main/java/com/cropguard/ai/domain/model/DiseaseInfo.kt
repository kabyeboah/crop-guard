package com.cropguard.ai.domain.model

/**
 * Domain model containing detailed information for a crop disease.
 */
data class DiseaseInfo(
    val name: String,
    val description: String,
    val treatment: String,
    val prevention: String,
    /** Pathogen name when known, e.g. Exserohilum turcicum */
    val scientificName: String? = null,
    /** Short classification line, e.g. Fungal infection */
    val pathogenKind: String? = null
)

