package com.example.riceguard_project_prototype.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
fun HistoryScreen(
    onItemClick: (id: Int) -> Unit = {},
    onStartScanClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val database = remember { RiceGuardDatabase.getDatabase(context) }
    val repository = remember { DiagnosisRepository(database.diagnosisDao()) }

    val historyList by repository.getAllResults().collectAsState(initial = emptyList())
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }

    val filteredList = remember(historyList, selectedCategoryFilter) {
        if (selectedCategoryFilter == null) {
            historyList
        } else {
            historyList.filter {
                it.diseaseName.equals(selectedCategoryFilter, ignoreCase = true) ||
                        (selectedCategoryFilter == "Leaf Blast" && it.diseaseName == "Blast") ||
                        (selectedCategoryFilter == "Bacterial Leaf Blight" && it.diseaseName == "Bacterial Blight")
            }
        }
    }

    val categories = listOf(
        CategoryFolderInfo("Bacterial Blight", "Bacterial Blight", Color(0xFFEA580C)),
        CategoryFolderInfo("Leaf Blast", "Leaf Blast", Color(0xFFDC2626)),
        CategoryFolderInfo("Brown Spot", "Brown Spot", Color(0xFFD97706)),
        CategoryFolderInfo("Healthy Leaf", "Healthy Leaf", Color(0xFF16A34A)),
        CategoryFolderInfo("Tungro", "Tungro", Color(0xFFD97706)),
        CategoryFolderInfo("Out of Scope", "Out of Scope", Color(0xFF6B7280))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Diagnosis History", fontWeight = FontWeight.Bold, color = TextLightPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1D5C3A))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F9F5))
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (historyList.isEmpty()) {
                // Requirement 1: New User / Empty State UI
                EmptyHistoryState(onStartScanClick = onStartScanClick)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Requirement 2: Chronological History Above Category Folders
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedCategoryFilter != null) "Scans in '$selectedCategoryFilter'" else "Recent Scan Records",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D5C3A)
                            )
                            if (selectedCategoryFilter != null) {
                                TextButton(onClick = { selectedCategoryFilter = null }) {
                                    Text("Show All (${historyList.size})", fontSize = 13.sp, color = Color(0xFF1D5C3A), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Chronological recent scan items
                    if (filteredList.isEmpty() && selectedCategoryFilter != null) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Text(
                                    text = "No scans found under '$selectedCategoryFilter' yet.",
                                    fontSize = 14.sp,
                                    color = TextDarkSecondary,
                                    modifier = Modifier.padding(20.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(filteredList) { item ->
                            HistoryCard(item = item, onClick = { onItemClick(item.id) })
                        }
                    }

                    // Requirement 2: Category Folders Below Chronological Record
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Browse by Category Folders",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D5C3A)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap a category folder below to filter scan records by classification:",
                            fontSize = 13.sp,
                            color = TextDarkSecondary
                        )
                    }

                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(categories) { cat ->
                                val count = historyList.count {
                                    it.diseaseName.equals(cat.name, ignoreCase = true) ||
                                            (cat.name == "Leaf Blast" && it.diseaseName == "Blast") ||
                                            (cat.name == "Bacterial Blight" && it.diseaseName == "Bacterial Leaf Blight")
                                }
                                CategoryFolderCard(
                                    info = cat,
                                    itemCount = count,
                                    isSelected = selectedCategoryFilter == cat.name,
                                    onClick = {
                                        selectedCategoryFilter = if (selectedCategoryFilter == cat.name) null else cat.name
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class CategoryFolderInfo(
    val name: String,
    val displayName: String,
    val themeColor: Color
)

@Composable
fun EmptyHistoryState(onStartScanClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = "No History",
                    modifier = Modifier.size(48.dp),
                    tint = Color(0xFF1D5C3A)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "No Scan History Yet",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextDarkPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your scanned rice leaves, AI diagnostic reports, and classification history will automatically appear here once you picture an item.",
                fontSize = 14.sp,
                color = TextDarkSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onStartScanClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1D5C3A),
                    contentColor = TextLightPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Camera", tint = TextLightPrimary)
                    Text("Start First Scan", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextLightPrimary)
                }
            }
        }
    }
}

@Composable
fun HistoryCard(item: DiagnosisResult, onClick: () -> Unit) {
    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("MMM dd, yyyy · hh:mm a", Locale.getDefault())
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = item.diseaseName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = item.diseaseName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextDarkPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateStr,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDarkSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "${(item.confidenceScore * 100).toInt()}% match",
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Details",
                    tint = TextDarkSecondary
                )
            }
        }
    }
}

@Composable
fun CategoryFolderCard(
    info: CategoryFolderInfo,
    itemCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) info.themeColor.copy(alpha = 0.2f) else Color.White
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) info.themeColor else Color(0xFFE0E0E0)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FolderZip,
                contentDescription = info.name,
                tint = info.themeColor,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = info.displayName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextDarkPrimary
                )
                Text(
                    text = "$itemCount items",
                    fontSize = 11.sp,
                    color = TextDarkSecondary
                )
            }
        }
    }
}
