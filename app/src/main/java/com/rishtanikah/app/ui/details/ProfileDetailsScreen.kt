package com.rishtanikah.app.ui.details

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.rishtanikah.app.data.models.Profile
import com.rishtanikah.app.data.models.ContactLog
import com.rishtanikah.app.data.repository.RishtaRepository
import com.rishtanikah.app.ui.theme.GreenPrimary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.URLEncoder

class DetailsViewModel : ViewModel() {
    private val repository = RishtaRepository()
    private val _profile = MutableStateFlow<Profile?>(null)
    val profile: StateFlow<Profile?> = _profile

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadProfile(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _profile.value = repository.getProfileById(id)
            } catch (e: Exception) {
                // Error handling
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateStatus(id: String, status: String) {
        viewModelScope.launch {
            val current = _profile.value ?: return@launch
            val updated = current.copy(status = status)
            repository.updateProfile(updated)
            _profile.value = updated
        }
    }

    fun deleteProfile(id: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteProfile(id)
            onSuccess()
        }
    }

    fun logContact(profileId: String, matchedId: String?) {
        viewModelScope.launch {
            repository.insertContactLog(
                ContactLog(
                    profileId = profileId,
                    matchedProfileId = matchedId ?: profileId,
                    notes = "WhatsApp contact initiated",
                    status = "contacted"
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailsScreen(
    profileId: String,
    onBack: () -> Unit,
    onNavigateToMatching: (String) -> Unit,
    onNavigateToEdit: (String) -> Unit,
    onDeleteSuccess: () -> Unit,
    viewModel: DetailsViewModel = viewModel()
) {
    val profile by viewModel.profile.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(profileId) {
        viewModel.loadProfile(profileId)
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("کیا آپ مطمئن ہیں؟") },
            text = { Text("کیا آپ واقعی اس رشتہ پروفائل کو حذف کرنا چاہتے ہیں؟ یہ عمل واپس نہیں لیا جا سکے گا۔") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteProfile(profileId, onDeleteSuccess)
                }) {
                    Text("ہاں، حذف کریں", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("کینسل")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("پروفائل کی تفصیل") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "پیچھے")
                    }
                },
                actions = {
                    profile?.id?.let { id ->
                        IconButton(onClick = { onNavigateToEdit(id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "ایڈٹ")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف کریں")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GreenPrimary)
            }
        } else if (profile == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("ڈیٹا لوڈ نہیں ہو سکا")
            }
        } else {
            val p = profile!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Profile Photo
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(CircleShape)
                        .border(2.dp, GreenPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (!p.photoUrl.isNullOrEmpty()) {
                        Image(
                            painter = rememberAsyncImagePainter(p.photoUrl),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp),
                            tint = Color.Gray
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                Text("رجسٹریشن نمبر: ${p.registrationNo ?: "-"}", color = Color.Gray, fontSize = 14.sp)
                Text(p.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                DetailSection("بنیادی معلومات") {
                    DetailRow("صنف", if (p.gender == "male") "لڑکا" else "لڑکی")
                    DetailRow("عمر", "${p.age} سال")
                    DetailRow("رنگت", p.complexion ?: "-")
                    DetailRow("شناختی کارڈ", p.cnic ?: "-")
                    DetailRow("مسلک", p.maslak ?: "-")
                    DetailRow("قوم / برادری", p.caste)
                    DetailRow("قد", p.height)
                    DetailRow("فون نمبر", p.phone)
                }

                Spacer(modifier = Modifier.height(16.dp))

                DetailSection("رہائش اور تعلیم") {
                    DetailRow("موجودہ پتہ", p.address ?: "-")
                    DetailRow("شہر", p.city)
                    DetailRow("رہائش کی صورتحال", p.houseStatus ?: "-")
                    DetailRow("تعلیم", p.education)
                    DetailRow("ازدواجی حیثیت", p.maritalStatus)
                    DetailRow("پیشہ", p.occupation)
                    DetailRow("ماہانہ آمدن", p.monthlyIncome ?: "-")
                }

                Spacer(modifier = Modifier.height(16.dp))

                DetailSection("فیملی کی تفصیلات") {
                    DetailRow("شادی شدہ بھائی", p.brothersMarried?.toString() ?: "0")
                    DetailRow("غیر شادی شدہ بھائی", p.brothersUnmarried?.toString() ?: "0")
                    DetailRow("شادی شدہ بہنیں", p.sistersMarried?.toString() ?: "0")
                    DetailRow("غیر شادی شدہ بہنیں", p.sistersUnmarried?.toString() ?: "0")
                    DetailRow("والد کی حالت", p.fatherAlive ?: "-")
                    DetailRow("والدہ کی حالت", p.motherAlive ?: "-")
                }

                if (p.gender == "female" && !p.householdSkills.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    DetailSection("گھر کے کام کاج") {
                        Text(p.householdSkills ?: "-", fontSize = 15.sp)
                    }
                }

                if (p.maritalStatus != "غیر شادی شدہ") {
                    Spacer(modifier = Modifier.height(16.dp))
                    DetailSection("بچوں کی تفصیل") {
                        DetailRow("تعداد اور عمر", p.childrenDetails ?: "-")
                        DetailRow("کفالت", p.childrenCustody ?: "-")
                    }
                }

                if (!p.demand.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    DetailSection("ڈیمانڈ (مطالبات)") {
                        Text(p.demand ?: "-", fontSize = 15.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                DetailSection("شریک حیات کی ترجیحات") {
                    DetailRow("عمر کی حد", "${p.preferredAgeMin ?: "-" } سے ${p.preferredAgeMax ?: "-"}")
                    DetailRow("پسندیدہ شہر", p.preferredCity ?: "-")
                    DetailRow("پسندیدہ قوم", p.preferredCaste ?: "-")
                    DetailRow("پسندیدہ تعلیم", p.preferredEducation ?: "-")
                    DetailRow("پسندیدہ حیثیت", p.preferredMaritalStatus ?: "-")
                    DetailRow("مزید تفصیل", p.additionalRequirements ?: "-")
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onNavigateToMatching(p.id!!) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Text("مناسب رشتے تلاش کریں", fontSize = 14.sp)
                    }
                    
                    Button(
                        onClick = {
                            viewModel.logContact(p.id!!, null)
                            val message = "السلام علیکم، رشتہ نکاح ایپ کے ذریعے آپ کے پروفائل (${p.registrationNo}) کے لیے رابطہ کیا جا رہا ہے۔"
                            val url = "https://wa.me/${p.phone}?text=${URLEncoder.encode(message, "UTF-8")}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                    ) {
                        Text("WhatsApp رابطہ", fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (p.status == "pending") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.updateStatus(p.id!!, "approved") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("منظور کریں")
                        }
                        Button(
                            onClick = { viewModel.updateStatus(p.id!!, "rejected") },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("مسترد کریں")
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun DetailSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = GreenPrimary, fontSize = 16.sp)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            content()
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(value, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Start)
        Text(label, color = Color.Gray, modifier = Modifier.padding(start = 8.dp))
    }
}
