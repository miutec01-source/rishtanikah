package com.rishtanikah.app.ui.matching

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rishtanikah.app.data.models.Profile
import com.rishtanikah.app.data.models.ContactLog
import com.rishtanikah.app.data.repository.RishtaRepository
import com.rishtanikah.app.ui.theme.GreenPrimary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.URLEncoder
import kotlin.math.abs

data class MatchResult(
    val profile: Profile,
    val score: Int,
    val scoreLabel: String,
    val matchingReasons: List<String>,
    val differences: List<String>
)

class MatchingViewModel : ViewModel() {
    private val repository = RishtaRepository()
    
    private val _results = MutableStateFlow<List<MatchResult>>(emptyList())
    val results: StateFlow<List<MatchResult>> = _results

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _sourceProfile = MutableStateFlow<Profile?>(null)
    val sourceProfile: StateFlow<Profile?> = _sourceProfile

    fun findMatches(sourceProfileId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val source = repository.getProfileById(sourceProfileId) ?: return@launch
                _sourceProfile.value = source
                val allProfiles = repository.getProfiles()
                
                val matches = allProfiles
                    .filter { it.id != source.id && it.status == "approved" && it.gender != source.gender }
                    .map { target -> calculateMatch(source, target) }
                    .filter { it.score >= 50 } // Showing results from 50% for staff utility
                    .sortedByDescending { it.score }
                
                _results.value = matches
            } catch (e: Exception) {
                // Error handling
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun calculateMatch(source: Profile, target: Profile): MatchResult {
        var score = 0
        val reasons = mutableListOf<String>()
        val differences = mutableListOf<String>()

        // 1. Age (30 points)
        val prefMin = source.preferredAgeMin ?: 18
        val prefMax = source.preferredAgeMax ?: 100
        if (target.age in prefMin..prefMax) {
            score += 30
            reasons.add("عمر پسند کے مطابق ہے")
        } else if (abs(source.age - target.age) <= 5) {
            score += 15
            reasons.add("عمر میں تھوڑا فرق ہے")
        } else {
            differences.add("عمر میں بڑا فرق ہے")
        }

        // 2. City (20 points)
        if (!source.preferredCity.isNullOrBlank() && source.preferredCity.equals(target.city, ignoreCase = true)) {
            score += 20
            reasons.add("شہر پسند کے مطابق ہے")
        } else if (source.city.equals(target.city, ignoreCase = true)) {
            score += 10
            reasons.add("شہر یکساں ہے")
        } else {
            differences.add("شہر مختلف ہے")
        }

        // 3. Education (15 points)
        if (!source.preferredEducation.isNullOrBlank() && source.preferredEducation.equals(target.education, ignoreCase = true)) {
            score += 15
            reasons.add("تعلیم پسند کے مطابق ہے")
        }

        // 4. Caste (15 points)
        if (!source.preferredCaste.isNullOrBlank() && source.preferredCaste.equals(target.caste, ignoreCase = true)) {
            score += 15
            reasons.add("قوم / برادری یکساں ہے")
        } else {
            differences.add("قوم مختلف ہے")
        }

        // 5. Height (10 points)
        if (!source.preferredHeight.isNullOrBlank() && source.preferredHeight.equals(target.height, ignoreCase = true)) {
            score += 10
            reasons.add("قد پسند کے مطابق ہے")
        }

        // 6. Occupation (10 points)
        if (source.occupation.equals(target.occupation, ignoreCase = true)) {
            score += 10
            reasons.add("پیشہ یکساں ہے")
        }

        // Score Labeling
        val finalScore = score.coerceIn(0, 100)
        val label = when {
            finalScore >= 90 -> "بہترین مطابقت"
            finalScore >= 80 -> "بہت اچھا رشتہ"
            finalScore >= 70 -> "مناسب رشتہ"
            else -> "کم مطابقت"
        }

        return MatchResult(target, finalScore, label, reasons, differences)
    }

    fun logContact(sourceId: String, matchedId: String) {
        viewModelScope.launch {
            repository.insertContactLog(
                ContactLog(
                    profileId = sourceId,
                    matchedProfileId = matchedId,
                    notes = "WhatsApp contact from matching screen",
                    status = "contacted"
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchingScreen(
    profileId: String,
    onBack: () -> Unit,
    onProfileClick: (String) -> Unit,
    viewModel: MatchingViewModel = viewModel()
) {
    val results by viewModel.results.collectAsState()
    val sourceProfile by viewModel.sourceProfile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(profileId) {
        viewModel.findMatches(profileId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("مناسب رشتے تلاش کریں", fontSize = 18.sp)
                        sourceProfile?.let { 
                            Text("برائے: ${it.name}", fontSize = 12.sp, fontWeight = FontWeight.Normal)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "پیچھے")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Surface(
                color = Color(0xFFFFF9C4),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "نوٹ: یہ مطابقت صرف فراہم کردہ معلومات پر مبنی ہے۔ کامیاب ازدواجی زندگی کی کوئی ضمانت نہیں دی جا سکتی۔",
                    modifier = Modifier.padding(8.dp),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = Color.Black
                )
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GreenPrimary)
                }
            } else if (results.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("کوئی مناسب رشتہ نہیں ملا", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(results) { result ->
                        MatchCard(
                            result = result, 
                            onViewClick = { result.profile.id?.let { onProfileClick(it) } },
                            onWhatsAppClick = {
                                val p = result.profile
                                sourceProfile?.let { source ->
                                    viewModel.logContact(source.id!!, p.id!!)
                                }
                                val message = "السلام علیکم، رشتہ نکاح ایپ کے ذریعے آپ کے پروفائل (${p.registrationNo}) کے لیے رابطہ کیا جا رہا ہے۔"
                                try {
                                    val url = "https://wa.me/${p.phone}?text=${URLEncoder.encode(message, "UTF-8")}"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Handle missing apps
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MatchCard(result: MatchResult, onViewClick: () -> Unit, onWhatsAppClick: () -> Unit) {
    val p = result.profile
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.End) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${result.score}% مطابقت",
                        color = getScoreColor(result.score),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = result.scoreLabel,
                        color = getScoreColor(result.score),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(p.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = GreenPrimary)
            }
            
            Text("${p.age} سال | ${p.city} | ${p.education}", fontSize = 14.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("وجوہات:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            result.matchingReasons.forEach { reason ->
                Text("• $reason", fontSize = 12.sp, color = Color(0xFF4CAF50))
            }
            
            if (result.differences.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("فرق:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                result.differences.forEach { diff ->
                    Text("• $diff", fontSize = 12.sp, color = Color(0xFFF44336))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onWhatsAppClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                ) {
                    Text("WhatsApp رابطہ", color = Color.White)
                }
                
                OutlinedButton(
                    onClick = onViewClick,
                    modifier = Modifier.weight(1f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GreenPrimary)
                ) {
                    Text("تفصیل دیکھیں", color = GreenPrimary)
                }
            }
        }
    }
}

fun getScoreColor(score: Int): Color {
    return when {
        score >= 90 -> Color(0xFF1B5E20)
        score >= 80 -> Color(0xFF2E7D32)
        score >= 70 -> Color(0xFF4CAF50)
        else -> Color(0xFF8BC34A)
    }
}
