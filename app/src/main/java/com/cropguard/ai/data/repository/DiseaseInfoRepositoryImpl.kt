package com.cropguard.ai.data.repository

import com.cropguard.ai.domain.model.DiseaseInfo
import com.cropguard.ai.domain.repository.DiseaseInfoRepository
import javax.inject.Inject

/**
 * Local repository providing treatment and prevention content for known disease labels.
 * Uses a static map with fallback to generated content from the label.
 */
class DiseaseInfoRepositoryImpl @Inject constructor() : DiseaseInfoRepository {

    override fun getDiseaseInfo(diseaseLabel: String): DiseaseInfo? {
        val normalized = diseaseLabel.replace("___", " ").replace("_", " ")
        val known = KNOWN_DISEASES[diseaseLabel]
        if (known != null) return known
        return run {
            if (diseaseLabel.contains("healthy", ignoreCase = true)) {
                DiseaseInfo(
                    name = normalized,
                    description = "No significant disease detected. Plant appears healthy.",
                    treatment = "Continue regular monitoring and good cultural practices.",
                    prevention = "Maintain field hygiene, avoid overcrowding, and rotate crops.",
                    scientificName = null,
                    pathogenKind = null
                )
            } else {
                val desc =
                    "Disease identified: $normalized. Early detection helps limit spread."
                DiseaseInfo(
                    name = normalized,
                    description = desc,
                    treatment = "Remove and destroy severely affected plants. Apply appropriate fungicide or pesticide per local recommendations. Improve air circulation and reduce leaf wetness.",
                    prevention = "Use resistant varieties when available. Rotate crops. Avoid overhead irrigation. Remove crop debris. Monitor regularly for early signs.",
                    scientificName = extractScientificName(desc),
                    pathogenKind = inferPathogenKind(diseaseLabel, desc)
                )
            }
        }
    }

    private fun extractScientificName(description: String): String? =
        Regex("Caused by ([^.]+)").find(description)?.groupValues?.get(1)?.trim()?.takeIf { it.isNotBlank() }

    private fun inferPathogenKind(diseaseLabel: String, description: String): String? {
        if (diseaseLabel.contains("healthy", ignoreCase = true)) return null
        return when {
            description.contains("virus", ignoreCase = true) ||
                diseaseLabel.contains("virus", ignoreCase = true) -> "Viral infection"
            description.contains("bacter", ignoreCase = true) ||
                diseaseLabel.contains("Bacterial", ignoreCase = true) -> "Bacterial infection"
            else -> "Fungal infection"
        }
    }

    companion object {
        private val KNOWN_DISEASES = mapOf(
            "Tomato___Early_blight" to DiseaseInfo(
                name = "Tomato Early blight",
                description = "Caused by Alternaria solani. Brown concentric rings on leaves, stems, and fruit.",
                treatment = "Apply chlorothalonil or copper-based fungicide. Remove infected leaves. Ensure good air flow.",
                prevention = "Rotate with non-solanaceous crops. Use mulch. Water at base, avoid wet foliage."
            ),
            "Tomato___Late_blight" to DiseaseInfo(
                name = "Tomato Late blight",
                description = "Caused by Phytophthora infestans. Dark water-soaked lesions, white mold in humidity.",
                treatment = "Apply fungicides containing chlorothalonil or mancozeb. Destroy severely infected plants.",
                prevention = "Use certified seed. Space plants. Avoid overhead irrigation. Remove volunteer plants."
            ),
            "Tomato___Bacterial_spot" to DiseaseInfo(
                name = "Tomato Bacterial spot",
                description = "Bacterial disease causing small, dark, water-soaked spots on leaves and fruit.",
                treatment = "Copper-based bactericides. Remove infected tissue. Avoid working plants when wet.",
                prevention = "Use disease-free seed. Rotate crops. Resistant varieties. Sanitize tools."
            ),
            "Potato___Early_blight" to DiseaseInfo(
                name = "Potato Early blight",
                description = "Alternaria solani. Target-like lesions on leaves, defoliation.",
                treatment = "Fungicide sprays (chlorothalonil). Remove affected foliage.",
                prevention = "Crop rotation. Adequate nitrogen. Irrigate without wetting foliage."
            ),
            "Potato___Late_blight" to DiseaseInfo(
                name = "Potato Late blight",
                description = "Phytophthora infestans. Rapid spread in cool, wet conditions.",
                treatment = "Apply fungicides early. Destroy infected tubers and vines.",
                prevention = "Plant certified seed potatoes. Hill plants. Monitor weather for infection risk."
            ),
            "Corn___Northern_Leaf_Blight" to DiseaseInfo(
                name = "Northern leaf blight",
                description = "Caused by Exserohilum turcicum. Fungal disease with long, elliptical gray-green lesions.",
                treatment = "Remove and destroy all infected leaves immediately to prevent spreading to nearby plants. Apply Mancozeb fungicide (2g/L water) every 7–10 days for 3 cycles. Improve air circulation by thinning plant density in the affected rows. Rescan in 14 days to monitor recovery and confirm treatment effectiveness.",
                prevention = "Resistant hybrids. Crop rotation. Manage residue.",
                scientificName = "Exserohilum turcicum",
                pathogenKind = "Fungal infection"
            ),
            "Apple___Apple_scab" to DiseaseInfo(
                name = "Apple scab",
                description = "Venturia inaequalis. Olive-green spots on leaves and fruit.",
                treatment = "Fungicide program from green tip through cover. Remove fallen leaves.",
                prevention = "Resistant varieties. Prune for airflow. Apply fungicides preventively."
            ),
            "Apple___Black_rot" to DiseaseInfo(
                name = "Apple Black rot",
                description = "Fungal disease causing leaf spots, fruit rot, and branch cankers.",
                treatment = "Prune and destroy infected twigs and mummified fruit. Apply labeled fungicides.",
                prevention = "Sanitize orchard debris, prune for airflow, and monitor fruit regularly."
            ),
            "Apple___Cedar_apple_rust" to DiseaseInfo(
                name = "Apple Cedar-apple rust",
                description = "Rust disease with orange lesions on leaves and fruit in wet conditions.",
                treatment = "Use rust-effective fungicides at early growth stages.",
                prevention = "Remove nearby alternate hosts (juniper) where feasible and plant resistant cultivars."
            ),
            "Apple___healthy" to DiseaseInfo(
                name = "Apple healthy",
                description = "No significant disease detected on apple foliage.",
                treatment = "Continue standard orchard care and observation.",
                prevention = "Maintain pruning, sanitation, and balanced nutrition."
            ),
            "Corn___Cercospora_leaf_spot" to DiseaseInfo(
                name = "Corn Cercospora leaf spot",
                description = "Leaf spotting disease reducing photosynthetic area and vigor.",
                treatment = "Apply fungicide when disease pressure is high and timing is appropriate.",
                prevention = "Rotate crops, manage residue, and use tolerant hybrids."
            ),
            "Corn___Common_rust" to DiseaseInfo(
                name = "Corn Common rust",
                description = "Rust pustules on leaves that can reduce yield under severe infection.",
                treatment = "Use fungicides in high-risk fields when threshold is met.",
                prevention = "Plant resistant hybrids and monitor fields early."
            ),
            "Corn___healthy" to DiseaseInfo(
                name = "Corn healthy",
                description = "No significant corn disease detected.",
                treatment = "No immediate treatment required.",
                prevention = "Maintain regular scouting and balanced nutrition."
            ),
            "Grape___Black_rot" to DiseaseInfo(
                name = "Grape Black rot",
                description = "Fungal disease causing brown lesions and black mummified fruit.",
                treatment = "Fungicides (e.g. captan, myclobutanil) from pre-bloom. Remove mummies.",
                prevention = "Canopy management. Remove infected fruit. Fungicide timing."
            ),
            "Grape___Esca" to DiseaseInfo(
                name = "Grape Esca",
                description = "Complex trunk disease causing tiger-stripe leaves and vine decline.",
                treatment = "Remove severely affected wood and retrain healthy shoots.",
                prevention = "Protect pruning wounds and sanitize tools between vines."
            ),
            "Grape___Leaf_blight" to DiseaseInfo(
                name = "Grape Leaf blight",
                description = "Leaf necrosis and blighting that weakens vine growth.",
                treatment = "Apply appropriate fungicide and remove infected canopy tissue.",
                prevention = "Improve airflow and avoid prolonged leaf wetness."
            ),
            "Grape___healthy" to DiseaseInfo(
                name = "Grape healthy",
                description = "No significant grape disease detected.",
                treatment = "Keep current vineyard care schedule.",
                prevention = "Continue canopy management and routine scouting."
            ),
            "Potato___healthy" to DiseaseInfo(
                name = "Potato healthy",
                description = "No significant disease symptoms detected on potato foliage.",
                treatment = "No corrective treatment needed.",
                prevention = "Maintain regular scouting and field hygiene."
            ),
            "Tomato___Leaf_Mold" to DiseaseInfo(
                name = "Tomato Leaf Mold",
                description = "Fungal disease with yellow patches and olive mold on leaf undersides.",
                treatment = "Use registered fungicides and reduce humidity around plants.",
                prevention = "Increase spacing, ventilate protected cultivation, and avoid leaf wetness."
            ),
            "Tomato___Septoria_leaf_spot" to DiseaseInfo(
                name = "Tomato Septoria leaf spot",
                description = "Small circular spots with dark margins on lower leaves.",
                treatment = "Remove infected leaves and apply protectant fungicides.",
                prevention = "Rotate crops, mulch soil splash, and water at the base."
            ),
            "Tomato___Spider_mites" to DiseaseInfo(
                name = "Tomato Spider mites",
                description = "Mite infestation causing stippling, bronzing, and webbing on leaves.",
                treatment = "Apply miticides or insecticidal soaps as recommended locally.",
                prevention = "Reduce plant stress, conserve beneficials, and scout frequently."
            ),
            "Tomato___Target_Spot" to DiseaseInfo(
                name = "Tomato Target Spot",
                description = "Fungal disease producing concentric lesions on leaves and fruit.",
                treatment = "Use fungicide program and remove heavily infected tissue.",
                prevention = "Improve airflow and avoid overhead irrigation."
            ),
            "Tomato___Yellow_Leaf_Curl_Virus" to DiseaseInfo(
                name = "Tomato Yellow Leaf Curl Virus",
                description = "Viral disease causing leaf curling, yellowing, and stunted growth.",
                treatment = "No curative treatment; remove heavily infected plants.",
                prevention = "Control whiteflies, use resistant varieties, and deploy physical barriers."
            ),
            "Tomato___Mosaic_virus" to DiseaseInfo(
                name = "Tomato Mosaic Virus",
                description = "Viral mosaic patterning and distorted growth in tomato plants.",
                treatment = "Remove infected plants and disinfect tools/hands.",
                prevention = "Use clean seed, resistant varieties, and strict sanitation."
            ),
            "Tomato___healthy" to DiseaseInfo(
                name = "Tomato healthy",
                description = "No significant tomato disease detected.",
                treatment = "No treatment needed; continue routine care.",
                prevention = "Keep scouting and maintain good cultural practices."
            ),
            "Pepper___Bacterial_spot" to DiseaseInfo(
                name = "Pepper Bacterial spot",
                description = "Bacterial disease causing dark lesions on leaves and fruit.",
                treatment = "Use copper-based bactericides and remove infected tissue.",
                prevention = "Use clean seed/transplants, rotate crops, and avoid overhead irrigation."
            ),
            "Pepper___healthy" to DiseaseInfo(
                name = "Pepper healthy",
                description = "No significant pepper disease detected.",
                treatment = "No immediate treatment required.",
                prevention = "Maintain crop hygiene and regular monitoring."
            ),
            "Soybean___healthy" to DiseaseInfo(
                name = "Soybean healthy",
                description = "No significant soybean disease detected.",
                treatment = "No treatment required.",
                prevention = "Continue integrated crop management and scouting."
            ),
            "Strawberry___Leaf_scorch" to DiseaseInfo(
                name = "Strawberry Leaf scorch",
                description = "Fungal leaf disease causing purplish spots and scorched margins.",
                treatment = "Remove infected leaves and apply labeled fungicides when needed.",
                prevention = "Improve airflow, avoid overcrowding, and reduce leaf wetness."
            ),
            "Strawberry___healthy" to DiseaseInfo(
                name = "Strawberry healthy",
                description = "No significant strawberry disease detected.",
                treatment = "Continue normal management.",
                prevention = "Maintain sanitation and balanced irrigation."
            ),
            "Wheat___Brown_rust" to DiseaseInfo(
                name = "Wheat Brown rust",
                description = "Rust pustules on wheat leaves that reduce photosynthesis and yield.",
                treatment = "Apply fungicide at recommended growth stages under high pressure.",
                prevention = "Use resistant varieties and monitor seasonal rust forecasts."
            ),
            "Wheat___Yellow_rust" to DiseaseInfo(
                name = "Wheat Yellow rust",
                description = "Yellow stripe-like rust pustules in cooler, humid weather.",
                treatment = "Fungicide application when infection threshold is reached.",
                prevention = "Grow resistant cultivars and avoid late control actions."
            ),
            "Wheat___Leaf_blight" to DiseaseInfo(
                name = "Wheat Leaf blight",
                description = "Leaf blight causing necrotic lesions and premature leaf death.",
                treatment = "Use fungicides where appropriate and remove infected residue.",
                prevention = "Crop rotation, clean seed, and balanced fertilization."
            ),
            "Rice___Brown_spot" to DiseaseInfo(
                name = "Rice Brown spot",
                description = "Brown lesions on rice leaves and grains, often worsened by nutrient stress.",
                treatment = "Apply suitable fungicides and correct nutrient deficiencies.",
                prevention = "Use healthy seed, balanced nutrition, and proper water management."
            ),
            "Rice___Leaf_blast" to DiseaseInfo(
                name = "Rice Leaf blast",
                description = "Diamond-shaped lesions on leaves caused by blast fungus.",
                treatment = "Apply blast-effective fungicides and manage nitrogen inputs.",
                prevention = "Use resistant varieties and avoid excessive nitrogen fertilization."
            ),
            "Rice___Neck_blast" to DiseaseInfo(
                name = "Rice Neck blast",
                description = "Blast infection at panicle neck leading to grain sterility and poor filling.",
                treatment = "Target fungicide applications at booting/heading stages.",
                prevention = "Use resistant varieties and monitor disease pressure near heading."
            ),
            "Rice___Sheath_blight" to DiseaseInfo(
                name = "Rice Sheath blight",
                description = "Lesions on leaf sheaths that spread upward under dense canopies.",
                treatment = "Apply appropriate fungicides and reduce excessive canopy humidity.",
                prevention = "Optimize planting density and nitrogen rates."
            ),
            "Rice___healthy" to DiseaseInfo(
                name = "Rice healthy",
                description = "No significant rice disease detected.",
                treatment = "No immediate treatment required.",
                prevention = "Continue routine monitoring and best agronomic practices."
            )
        )
    }
}
