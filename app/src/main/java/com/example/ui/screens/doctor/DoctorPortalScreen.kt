package com.example.ui.screens.doctor

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DoctorTab
import com.example.data.model.LicenseStatus
import com.example.ui.components.ClinicalTopBar
import com.example.ui.components.CompactOutlinedButton
import com.example.ui.components.CompactPrimaryButton
import com.example.ui.components.LtrText
import com.example.ui.components.PinNumberPad
import com.example.ui.components.StatusPill
import com.example.ui.state.ClinicUiState
import com.example.ui.state.ClinicViewModel
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun DoctorPortalScreen(
    uiState: ClinicUiState,
    viewModel: ClinicViewModel,
    onBackToEntry: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. Dedicated Doctor Login screen (no access to Secretary or Patient portals)
    if (!uiState.doctorLoggedIn) {
        BackHandler { onBackToEntry() }
        DoctorAuthScreen(
            onBack = onBackToEntry,
            onLogin = { contact, pass -> viewModel.loginDoctor(contact, pass) },
            onRegister = { name, contact, pass, spec, addr, licUri, pin ->
                viewModel.registerDoctor(name, contact, pass, spec, addr, licUri, pin)
            },
            modifier = modifier
        )
        return
    }

    // 2. Quick PIN lock gate
    if (uiState.doctorPinLocked) {
        DoctorPinLockScreen(
            doctorName = uiState.activeDoctor?.fullName ?: "الطبيب",
            expectedHint = uiState.activeDoctor?.pinCode ?: "1234",
            onUnlock = { viewModel.unlockDoctorPin(it) },
            onLogout = { viewModel.logoutDoctor() },
            modifier = modifier
        )
        return
    }

    // 3. Active Rx Composer full view when calling a patient
    val activeRxAptId = uiState.activeRxAppointmentId
    if (activeRxAptId != null) {
        val apt = uiState.appointmentById(activeRxAptId)
        val pat = apt?.let { uiState.patientById(it.patientId) }
        if (apt != null && pat != null) {
            DoctorRxComposerScreen(
                appointment = apt,
                patient = pat,
                catalogDrugs = uiState.catalogDrugs,
                draftItems = uiState.rxDraftItems,
                generalNotes = uiState.rxGeneralNotes,
                onBack = { viewModel.closeRxComposer() },
                onAddDrug = { viewModel.addDrugToDraft(it) },
                onUpdateItem = { viewModel.updateDraftItem(it) },
                onRemoveItem = { viewModel.removeDraftItem(it) },
                onNotesChange = { viewModel.updateRxNotes(it) },
                onFinishVisit = { viewModel.finishConsultationAndSendToPharmacy() },
                modifier = modifier
            )
            return
        }
    }

    // 4. Main Doctor Scaffold with clean clinical top bar & discreet logout
    var currentTab by remember { mutableStateOf(DoctorTab.DASHBOARD) }
    var selectedPatientIdForSheet by remember { mutableStateOf<String?>(null) }
    val doctor = uiState.activeDoctor

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ClinicalTopBar(
                title = doctor?.fullName ?: "بوابة الطبيب",
                subtitle = doctor?.let { "${it.specialty} • ${it.clinicName}" },
                trailing = {
                    IconButton(
                        onClick = { viewModel.lockDoctorPin() },
                        modifier = Modifier.testTag("doctor_quick_lock_btn")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = "قفل PIN", tint = TealPrimary)
                    }
                },
                logoutLabel = "خروج",
                onLogout = { viewModel.logoutDoctor() }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                val tabs = listOf(
                    Triple(DoctorTab.DASHBOARD, Icons.Rounded.Dashboard, "doc_tab_dashboard"),
                    Triple(DoctorTab.QUEUE, Icons.Rounded.Groups, "doc_tab_queue"),
                    Triple(DoctorTab.PHARMACY, Icons.Rounded.LocalPharmacy, "doc_tab_pharmacy"),
                    Triple(DoctorTab.SETTINGS, Icons.Rounded.Settings, "doc_tab_settings")
                )
                tabs.forEach { (tab, icon, tag) ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(icon, contentDescription = tab.labelAr) },
                        label = { Text(tab.labelAr, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                        modifier = Modifier.testTag(tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
        ) {
            when (currentTab) {
                DoctorTab.DASHBOARD -> DoctorDashboardTab(
                    uiState = uiState,
                    onRotateLinkCode = { viewModel.rotateClinicLinkCode() },
                    onRevokeLinkCode = { viewModel.revokeClinicLinkCode() },
                    onActivateLinkCode = { viewModel.activateClinicLinkCode() },
                    onLockPin = { viewModel.lockDoctorPin() },
                    onOpenPatientProfile = { selectedPatientIdForSheet = it },
                    onCallPatient = { viewModel.callPatientToRx(it) },
                    onGoToQueue = { currentTab = DoctorTab.QUEUE }
                )

                DoctorTab.QUEUE -> DoctorQueueTab(
                    uiState = uiState,
                    onOpenPatientProfile = { selectedPatientIdForSheet = it },
                    onCallPatient = { viewModel.callPatientToRx(it) },
                    onDelayPatient = { viewModel.delayAppointment(it) },
                    onRejectPatient = { viewModel.rejectAppointment(it) }
                )

                DoctorTab.PHARMACY -> PharmacyQueueTab(
                    uiState = uiState,
                    onUpdateRxStatus = { rxId, st -> viewModel.updatePrescriptionStatus(rxId, st) },
                    onUpdateOrderStatus = { ordId, st -> viewModel.updatePharmacyOrderStatus(ordId, st) }
                )

                DoctorTab.SETTINGS -> DoctorSettingsTab(
                    uiState = uiState,
                    onUpdatePin = { viewModel.updateDoctorPin(it) },
                    onLockPin = { viewModel.lockDoctorPin() },
                    onLogout = { viewModel.logoutDoctor() }
                )
            }
        }
    }

    selectedPatientIdForSheet?.let { patId ->
        val pat = uiState.patientById(patId)
        if (pat != null) {
            val apt = uiState.appointments.find { it.patientId == patId && it.doctorId == uiState.activeDoctorId }
            DoctorPatientProfileSheet(
                patient = pat,
                visits = uiState.visits.filter { it.patientId == patId },
                labs = uiState.labs.filter { it.patientId == patId },
                onDismiss = { selectedPatientIdForSheet = null },
                onCallToRx = apt?.let {
                    {
                        selectedPatientIdForSheet = null
                        viewModel.callPatientToRx(it.id)
                    }
                }
            )
        }
    }
}

@Composable
private fun DoctorAuthScreen(
    onBack: () -> Unit,
    onLogin: (String, String) -> Boolean,
    onRegister: (String, String, String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(0) } // 0 = login, 1 = register
    var contact by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var regName by remember { mutableStateOf("") }
    var regContact by remember { mutableStateOf("") }
    var regPass by remember { mutableStateOf("") }
    var regSpecialty by remember { mutableStateOf("") }
    var regAddress by remember { mutableStateOf("") }
    var regPin by remember { mutableStateOf("1234") }
    var licenseUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) licenseUri = uri }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ClinicalTopBar(
                title = "دخول الطبيب",
                subtitle = "منصة شفاء لإدارة العيادات",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding(), bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(TealContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MedicalServices, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(24.dp))
                            }
                            Column {
                                Text("حساب الطبيب", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("خاص بالأطباء المعتمدين فقط", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        TabRow(selectedTabIndex = mode, containerColor = MaterialTheme.colorScheme.surface) {
                            Tab(selected = mode == 0, onClick = { mode = 0 }, text = { Text("تسجيل الدخول") })
                            Tab(selected = mode == 1, onClick = { mode = 1 }, text = { Text("طبيب جديد") })
                        }

                        if (mode == 0) {
                            OutlinedTextField(
                                value = contact,
                                onValueChange = { contact = it },
                                label = { Text("رقم الهاتف أو البريد الإلكتروني") },
                                placeholder = { Text("07801234567 أو +964...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("doctor_login_email")
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("كلمة المرور") },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("doctor_login_password")
                            )
                            Button(
                                onClick = { onLogin(contact, password) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("doctor_login_submit")
                            ) {
                                Text("تسجيل الدخول", style = MaterialTheme.typography.labelLarge)
                            }
                            // Discreet single-line test account hint
                            Text(
                                text = "حساب تجريبي: 07801234567 • الرمز: 1234",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable {
                                    contact = "07801234567"
                                    password = "1234"
                                }
                            )
                        } else {
                            OutlinedTextField(value = regName, onValueChange = { regName = it }, label = { Text("الاسم الكامل") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = regContact, onValueChange = { regContact = it }, label = { Text("رقم الهاتف (+964 / 07xx) أو البريد") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = regPass, onValueChange = { regPass = it }, label = { Text("كلمة المرور") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = regSpecialty, onValueChange = { regSpecialty = it }, label = { Text("التخصص الطبي") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = regAddress, onValueChange = { regAddress = it }, label = { Text("المحافظة وعنوان العيادة") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = regPin, onValueChange = { if (it.length <= 4) regPin = it }, label = { Text("رمز القفل السريع PIN (4 أرقام)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .testTag("doctor_license_upload")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (licenseUri != null) {
                                        AsyncImage(
                                            model = licenseUri,
                                            contentDescription = "صورة الإجازة الطبية",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp))
                                        )
                                    } else {
                                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(26.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (licenseUri != null) "تم إرفاق صورة الإجازة الطبية" else "رفع صورة إجازة الممارسة الطبية",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "تظهر بحالة قيد المراجعة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AmberOnContainer
                                        )
                                    }
                                    StatusPill(LicenseStatus.UNDER_REVIEW.labelAr, AmberContainer, AmberOnContainer)
                                }
                            }

                            Button(
                                onClick = {
                                    onRegister(regName, regContact, regPass, regSpecialty, regAddress, licenseUri?.toString() ?: "", regPin)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("doctor_register_submit")
                            ) {
                                Text("إنشاء الحساب وإرسال للمراجعة", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoctorPinLockScreen(
    doctorName: String,
    expectedHint: String,
    onUnlock: (String) -> Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var entered by remember { mutableStateOf("") }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("قفل سريع للحساب", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(doctorName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("أدخل رمز PIN المكون من 4 أرقام", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
        Box(modifier = Modifier.padding(vertical = 22.dp)) {
            PinNumberPad(
                enteredPin = entered,
                onDigit = { d ->
                    if (entered.length < 4) {
                        val next = entered + d
                        entered = next
                        if (next.length == 4) {
                            val ok = onUnlock(next)
                            if (!ok) entered = ""
                        }
                    }
                },
                onDelete = { if (entered.isNotEmpty()) entered = entered.dropLast(1) }
            )
        }
        CompactOutlinedButton(
            text = "تسجيل الخروج",
            icon = Icons.AutoMirrored.Rounded.Logout,
            tint = CoralError,
            onClick = onLogout
        )
    }
}

@Composable
private fun DoctorSettingsTab(
    uiState: ClinicUiState,
    onUpdatePin: (String) -> Unit,
    onLockPin: () -> Unit,
    onLogout: () -> Unit
) {
    val doctor = uiState.activeDoctor ?: return
    var newPin by remember(doctor.pinCode) { mutableStateOf(doctor.pinCode) }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_doctor_avatar) else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_doctor_avatar,
                        contentDescription = doctor.fullName,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(60.dp).clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(doctor.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(doctor.specialty, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val isVerified = doctor.licenseStatus == LicenseStatus.VERIFIED.name
                        StatusPill(
                            text = if (isVerified) "إجازة موثقة" else LicenseStatus.UNDER_REVIEW.labelAr,
                            containerColor = if (isVerified) EmeraldContainer else AmberContainer,
                            contentColor = if (isVerified) EmeraldOnContainer else AmberOnContainer
                        )
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("بيانات العيادة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SettingRow(Icons.Rounded.Badge, "اسم العيادة", doctor.clinicName)
                    SettingRow(Icons.Rounded.Person, "رقم الحساب", doctor.phoneOrEmail)
                    SettingRow(Icons.Rounded.Verified, "العنوان", doctor.clinicAddress)
                    SettingRow(Icons.Rounded.Key, "أوقات الدوام", doctor.workHours)
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("الأمان وقفل PIN السريع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 4) newPin = it },
                        label = { Text("رمز PIN (4 أرقام)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        CompactPrimaryButton(
                            text = "حفظ الرمز",
                            icon = Icons.Rounded.Key,
                            onClick = { onUpdatePin(newPin) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactOutlinedButton(
                            text = "قفل الآن",
                            icon = Icons.Rounded.Lock,
                            onClick = onLockPin,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("doctor_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CoralError)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل الخروج", color = CoralError, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SettingRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
