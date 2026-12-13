package com.rishtanikah.app.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.rishtanikah.app.data.SupabaseClient
import com.rishtanikah.app.data.models.Profile
import com.rishtanikah.app.data.repository.RishtaRepository
import com.rishtanikah.app.ui.theme.GreenPrimary
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ProfileViewModel : ViewModel() {
    private val repository = RishtaRepository()
    
    private val _saveStatus = MutableStateFlow<SaveStatus>(SaveStatus.Idle)
    val saveStatus: StateFlow<SaveStatus> = _saveStatus

    private val _profile = MutableStateFlow<Profile?>(null)
    val profile: StateFlow<Profile?> = _profile

    fun loadProfile(id: String) {
        viewModelScope.launch {
            _profile.value = repository.getProfileById(id)
        }
    }

    private suspend fun uploadImage(uri: Uri, context: android.content.Context): String? {
        return try {
            val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: return null
            val fileName = "${UUID.randomUUID()}.jpg"
            val bucket = SupabaseClient.client.storage.from("profile_photos")
            bucket.upload(fileName, bytes)
            bucket.publicUrl(fileName)
        } catch (e: Exception) {
            null
        }
    }

    fun saveProfile(profile: Profile, imageUri: Uri?, context: android.content.Context, isEdit: Boolean) {
        viewModelScope.launch {
            _saveStatus.value = SaveStatus.Loading
            try {
                var finalProfile = profile
                if (imageUri != null) {
                    val url = uploadImage(imageUri, context)
                    if (url != null) {
                        finalProfile = profile.copy(photoUrl = url)
                    }
                }
                
                if (isEdit) {
                    repository.updateProfile(finalProfile)
                } else {
                    repository.insertProfile(finalProfile)
                }
                _saveStatus.value = SaveStatus.Success
            } catch (e: Exception) {
                _saveStatus.value = SaveStatus.Error(e.message ?: "Error saving profile")
            }
        }
    }
    
    fun resetStatus() {
        _saveStatus.value = SaveStatus.Idle
    }
}

sealed class SaveStatus {
    object Idle : SaveStatus()
    object Loading : SaveStatus()
    object Success : SaveStatus()
    data class Error(val message: String) : SaveStatus()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileFormScreen(
    profileId: String? = null,
    onBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val saveStatus by viewModel.saveStatus.collectAsState()
    val existingProfile by viewModel.profile.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("male") }
    var age by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var caste by remember { mutableStateOf("") }
    var maritalStatus by remember { mutableStateOf("") }
    var education by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf<String?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var prefAgeMin by remember { mutableStateOf("") }
    var prefAgeMax by remember { mutableStateOf("") }
    var prefCity by remember { mutableStateOf("") }
    var prefCaste by remember { mutableStateOf("") }
    var prefEducation by remember { mutableStateOf("") }
    var prefMaritalStatus by remember { mutableStateOf("") }
    var additionalRequirements by remember { mutableStateOf("") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    LaunchedEffect(profileId) {
        if (profileId != null) viewModel.loadProfile(profileId)
    }

    LaunchedEffect(existingProfile) {
        existingProfile?.let { p ->
            name = p.name; gender = p.gender; age = p.age.toString()
            city = p.city; caste = p.caste; maritalStatus = p.maritalStatus
            education = p.education; occupation = p.occupation; height = p.height
            phone = p.phone; photoUrl = p.photoUrl; notes = p.notes ?: ""
            prefAgeMin = p.preferredAgeMin?.toString() ?: ""
            prefAgeMax = p.preferredAgeMax?.toString() ?: ""
            prefCity = p.preferredCity ?: ""; prefCaste = p.preferredCaste ?: ""
            prefEducation = p.preferredEducation ?: ""; prefMaritalStatus = p.preferredMaritalStatus ?: ""
            additionalRequirements = p.additionalRequirements ?: ""
        }
    }

    LaunchedEffect(saveStatus) {
        if (saveStatus is SaveStatus.Success) {
            onSaveSuccess()
            viewModel.resetStatus()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (profileId == null) "نیا رشتہ شامل کریں" else "پروفائل میں تبدیلی") },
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
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(scrollState).padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .border(2.dp, GreenPrimary, CircleShape)
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (selectedImageUri != null || photoUrl != null) {
                    Image(
                        painter = rememberAsyncImagePainter(selectedImageUri ?: photoUrl),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(50.dp),
                        tint = Color.Gray
                    )
                }
            }
            Text("تصویر منتخب کریں", modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp), fontSize = 12.sp, color = GreenPrimary)

            Spacer(modifier = Modifier.height(24.dp))
            Text("امیدوار کی معلومات", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenPrimary)
            
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("مکمل نام") }, modifier = Modifier.fillMaxWidth())
            
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                Text("لڑکا"); RadioButton(selected = gender == "male", onClick = { gender = "male" })
                Spacer(modifier = Modifier.width(16.dp))
                Text("لڑکی"); RadioButton(selected = gender == "female", onClick = { gender = "female" })
            }
            
            OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("عمر") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("شہر") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = caste, onValueChange = { caste = it }, label = { Text("قوم / برادری") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = maritalStatus, onValueChange = { maritalStatus = it }, label = { Text("ازدواجی حیثیت") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = education, onValueChange = { education = it }, label = { Text("تعلیم") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = occupation, onValueChange = { occupation = it }, label = { Text("پیشہ") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("قد") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("موبائل نمبر") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("امیدوار کے بارے میں اضافی معلومات") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

            Spacer(modifier = Modifier.height(24.dp))
            Text("شریک حیات کی ترجیحات", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenPrimary)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = prefAgeMin, onValueChange = { prefAgeMin = it }, label = { Text("کم از کم عمر") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = prefAgeMax, onValueChange = { prefAgeMax = it }, label = { Text("زیادہ سے زیادہ عمر") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = prefCity, onValueChange = { prefCity = it }, label = { Text("پسندیدہ شہر") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = prefCaste, onValueChange = { prefCaste = it }, label = { Text("پسندیدہ قوم") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = prefEducation, onValueChange = { prefEducation = it }, label = { Text("پسندیدہ تعلیم") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = prefMaritalStatus, onValueChange = { prefMaritalStatus = it }, label = { Text("پسندیدہ ازدواجی حیثیت") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = additionalRequirements, onValueChange = { additionalRequirements = it }, label = { Text("دیگر شرائط") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

            Spacer(modifier = Modifier.height(24.dp))

            if (saveStatus is SaveStatus.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = GreenPrimary)
            } else {
                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank()) return@Button
                        val profileData = Profile(
                            id = profileId, registrationNo = existingProfile?.registrationNo, name = name, gender = gender, age = age.toIntOrNull() ?: 0, city = city, caste = caste, maritalStatus = maritalStatus, education = education, occupation = occupation, height = height, phone = phone, photoUrl = photoUrl, notes = notes,
                            preferredAgeMin = prefAgeMin.toIntOrNull(), preferredAgeMax = prefAgeMax.toIntOrNull(), preferredCity = prefCity, preferredCaste = prefCaste, preferredEducation = prefEducation, preferredMaritalStatus = prefMaritalStatus, additionalRequirements = additionalRequirements,
                            status = existingProfile?.status ?: "approved"
                        )
                        viewModel.saveProfile(profileData, selectedImageUri, context, profileId != null)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                ) {
                    Text(if (profileId == null) "محفوظ کریں" else "تبدیلی محفوظ کریں", fontSize = 18.sp, color = Color.White)
                }
            }
            if (saveStatus is SaveStatus.Error) {
                Text(text = (saveStatus as SaveStatus.Error).message, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
