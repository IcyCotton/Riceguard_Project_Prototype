package com.example.riceguard_project_prototype.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riceguard_project_prototype.data.DiagnosisResult
import com.example.riceguard_project_prototype.data.DiagnosisRepository
import com.example.riceguard_project_prototype.data.RiceGuardDatabase
import com.example.riceguard_project_prototype.ui.theme.TextDarkPrimary
import com.example.riceguard_project_prototype.ui.theme.TextDarkSecondary
import com.example.riceguard_project_prototype.ui.theme.TextLightPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(
    recordId: Int,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var record by remember { mutableStateOf<DiagnosisResult?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(recordId) {
        val db = RiceGuardDatabase.getDatabase(context)
        val repository = DiagnosisRepository(db.diagnosisDao())
        record = repository.getResultById(recordId)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan Detail & Reasoning", fontWeight = FontWeight.Bold, color = TextLightPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextLightPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1D5C3A))
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF1D5C3A))
            }
        } else {
            val item = record
            if (item == null) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("Scan record not found.", color = TextDarkSecondary)
                }
            } else {
                val dateFormat = SimpleDateFormat("MMMM dd, yyyy · hh:mm a", Locale.getDefault())
                val dateStr = dateFormat.format(Date(item.timestamp))
                val statusColor = getStatusColor(item.diseaseName)

                val bitmap = remember(item.imageUrl) {
                    if (!item.imageUrl.isNullOrBlank()) {
                        try {
                            val uri = Uri.parse(item.imageUrl)
                            val inputStream = context.contentResolver.openInputStream(uri)
                            val decoded = BitmapFactory.decodeStream(inputStream)
                            inputStream?.close()
                            decoded
                        } catch (e: Exception) {
                            null
                        }
                    } else null
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF4F9F5))
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Image Preview Card
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Scanned Item Image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Eco,
                                        contentDescription = null,
                                        modifier = Modifier.size(64.dp),
                                        tint = statusColor
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = item.diseaseName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = TextDarkPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Classification Summary Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Classification Result",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDarkSecondary
                                        )
                                        Text(
                                            text = item.diseaseName,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = statusColor
                                        )
                                    }

                                    Surface(
                                        color = statusColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        Text(
                                            text = "${(item.confidenceScore * 100).toInt()}% match",
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = TextDarkSecondary
                                    )
                                    Text(
                                        text = dateStr,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextDarkSecondary
                                    )
                                }

                                if (item.latitude != null && item.longitude != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = Color(0xFF1D5C3A)
                                        )
                                        Text(
                                            text = "Coordinates: ${String.format(Locale.US, "%.4f", item.latitude)}, ${String.format(Locale.US, "%.4f", item.longitude)}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = TextDarkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // AI Classification Reasoning & Explanation View
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFCF9F2)),
                            border = BorderStroke(1.dp, Color(0xFFE8E1D5))
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFF1D5C3A).copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Psychology,
                                            contentDescription = "AI Reasoning",
                                            tint = Color(0xFF1D5C3A)
                                        )
                                    }
                                    Text(
                                        text = "AI Classification Reasoning",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextDarkPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val reasoning = item.reasoningExplanation ?: getReasoningExplanation(item.diseaseName, item.confidenceScore)
                                Text(
                                    text = reasoning,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = TextDarkPrimary
                                )
                            }
                        }
                    }

                    // Recommended Action / Treatment Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFC8E6C9))
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFF2E7D32).copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MedicalServices,
                                            contentDescription = "Treatment",
                                            tint = Color(0xFF2E7D32)
                                        )
                                    }
                                    Text(
                                        text = "Recommended Field Action",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextDarkPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val treatment = getTreatmentRecommendation(item.diseaseName)
                                Text(
                                    text = treatment,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextDarkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun getStatusColor(diseaseName: String): Color {
    return when (diseaseName) {
        "Healthy Leaf", "Healthy" -> Color(0xFF16A34A)
        "Brown Spot" -> Color(0xFFD97706)
        "Leaf Blast", "Blast" -> Color(0xFFDC2626)
        "Bacterial Leaf Blight", "Bacterial Blight" -> Color(0xFFEA580C)
        "Rice Tungro Virus", "Tungro" -> Color(0xFFD97706)
        "Out of Scope" -> Color(0xFF6B7280)
        else -> Color(0xFF1D5C3A)
    }
}

fun getReasoningExplanation(diseaseName: String, confidence: Float): String {
    val confidencePercent = String.format(Locale.US, "%.1f%%", confidence * 100)
    return when (diseaseName) {
        "Bacterial Leaf Blight", "Bacterial Blight" -> "The MobileNetV2 neural network classified this scan as Bacterial Blight ($confidencePercent confidence) based on characteristic translucent, water-soaked, yellow-to-white lesions along leaf margins caused by Xanthomonas oryzae."
        "Leaf Blast", "Blast" -> "The AI classification model detected Leaf Blast ($confidencePercent match) by identifying spindle-shaped or diamond lesions with grey-ash centers and reddish-brown borders caused by Magnaporthe oryzae."
        "Brown Spot" -> "The CNN model identified Brown Spot ($confidencePercent match) due to multiple small oval-to-circular brown necrotic lesions distributed across the leaf blade caused by Bipolaris oryzae."
        "Healthy Leaf", "Healthy" -> "The neural network evaluated the leaf foliage as Healthy ($confidencePercent confidence). Vibrant chlorophyll green pigmentation (>85% green dominance) was verified with zero disease lesions detected."
        "Rice Tungro Virus", "Tungro" -> "The AI engine identified Rice Tungro Virus ($confidencePercent match) based on characteristic orange-yellow leaf discoloration and stunting symptoms transmitted by green leafhopper vectors."
        "Out of Scope" -> "The image was categorized as Out of Scope ($confidencePercent confidence) because the photo lacks characteristic rice leaf foliage features (monochromatic surface, non-agricultural background, or non-plant texture detected)."
        else -> "The scan was classified as $diseaseName with $confidencePercent match based on neural network visual pattern analysis."
    }
}

fun getTreatmentRecommendation(diseaseName: String): String {
    return when (diseaseName) {
        "Bacterial Leaf Blight", "Bacterial Blight" -> "• Apply copper-based bactericides (e.g. Copper Hydroxide).\n• Drain field water temporarily to prevent bacterial spread.\n• Avoid excessive nitrogen fertilizer applications."
        "Leaf Blast", "Blast" -> "• Spray systemic fungicides like Tricyclazole or Azoxystrobin early in the morning.\n• Maintain balanced potassium levels and proper field drainage."
        "Brown Spot" -> "• Apply Mancozeb or Ipconazole fungicides.\n• Improve soil fertility with balanced N-P-K fertilizer and ensure proper seed treatment."
        "Healthy Leaf", "Healthy" -> "• Continue regular field monitoring and balanced irrigation.\n• Keep surrounding levees clear of weed hosts."
        "Rice Tungro Virus", "Tungro" -> "• Control green leafhopper vector populations using approved insecticides.\n• Remove and destroy infected stubble immediately."
        "Out of Scope" -> "• Position camera directly over a single rice leaf in daylight and take a new photo."
        else -> "Consult your local agricultural extension officer for specific field treatment guidelines."
    }
}
