package com.example.ui.screens.patient

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.data.model.PatientTab
import com.example.data.model.toPriceIqd
import com.example.data.model.toWesternDigits
import com.example.ui.components.ClinicalTopBar
import com.example.ui.state.ClinicUiState
import com.example.ui.state.ClinicViewModel
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun PatientPortalScreen(
    uiState: ClinicUiState,
    viewModel: ClinicViewModel,
    onBackToEntry: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Patients enter directly for browsing & booking (starts on BOOK tab for guests, HOME when logged in)
    var currentTab by remember(uiState.patientLoggedIn) {
        mutableStateOf(if (uiState.patientLoggedIn) PatientTab.HOME else PatientTab.BOOK)
    }
    var showAuthSheet by remember { mutableStateOf(false) }

    BackHandler {
        if (!uiState.patientLoggedIn) {
            onBackToEntry()
        } else {
            viewModel.logoutPatient()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ClinicalTopBar(
                title = if (uiState.patientLoggedIn) {
                    uiState.activePatient?.fullName ?: "بوابة المراجع"
                } else {
                    "بوابة المراجع"
                },
                subtitle = if (uiState.patientLoggedIn) "حساب مشترك مفعّل" else "تصفح الأطباء والحجز المباشر",
                onBack = if (!uiState.patientLoggedIn) onBackToEntry else null,
                trailing = {
                    if (!uiState.patientLoggedIn) {
                        TextButton(
                            onClick = { showAuthSheet = true },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("pat_open_auth_btn")
                        ) {
                            Icon(Icons.Rounded.Login, contentDescription = null, tint = TealPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "دخول / اشتراك",
                                style = MaterialTheme.typography.labelMedium,
                                color = TealPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                logoutLabel = if (uiState.patientLoggedIn) "خروج" else null,
                onLogout = if (uiState.patientLoggedIn) { { viewModel.logoutPatient() } } else null
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                val tabs = listOf(
                    Triple(PatientTab.BOOK, Icons.Rounded.CalendarMonth, "pat_tab_book"),
                    Triple(PatientTab.PHARMACY, Icons.Rounded.LocalPharmacy, "pat_tab_pharmacy"),
                    Triple(PatientTab.ARCHIVE, Icons.Rounded.FolderShared, "pat_tab_archive"),
                    Triple(PatientTab.HOME, Icons.Rounded.Person, "pat_tab_home")
                )
                tabs.forEach { (tab, icon, tag) ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(icon, contentDescription = tab.labelAr) },
                        label = { Text(tab.labelAr, style = MaterialTheme.typography.labelSmall) },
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
                PatientTab.BOOK -> PatientBookingTab(
                    uiState = uiState,
                    isLoggedIn = uiState.patientLoggedIn,
                    onRequireAuth = { showAuthSheet = true },
                    onCreateBooking = { docId, date, time, type, reason ->
                        viewModel.createPatientBooking(docId, date, time, type, reason)
                    }
                )

                PatientTab.PHARMACY -> PatientPharmacyTab(
                    uiState = uiState,
                    isLoggedIn = uiState.patientLoggedIn,
                    onRequireAuth = { showAuthSheet = true },
                    onOrderDrug = { drug, addr -> viewModel.orderCatalogDrugForDelivery(drug, addr) },
                    onSendRxForDelivery = { rx, addr, note -> viewModel.sendRxForDelivery(rx, addr, note) }
                )

                PatientTab.ARCHIVE -> PatientArchivesTab(
                    uiState = uiState,
                    isLoggedIn = uiState.patientLoggedIn,
                    onRequireAuth = { showAuthSheet = true },
                    onSendRxForDelivery = { rx, address, note ->
                        viewModel.sendRxForDelivery(rx, address, note)
                    }
                )

                PatientTab.HOME -> PatientProfileTab(
                    uiState = uiState,
                    isLoggedIn = uiState.patientLoggedIn,
                    onRequireAuth = { showAuthSheet = true },
                    onToggleConsent = { viewModel.togglePatientShareConsent(it) },
                    onSelectDoctor = { viewModel.updatePatientSelectedDoctor(it) },
                    onUpdateProfile = { name, age, addr, chronic, allergy, meds ->
                        viewModel.updatePatientProfile(name, age, addr, chronic, allergy, meds)
                    },
                    onGoToBooking = { currentTab = PatientTab.BOOK },
                    onLogout = { viewModel.logoutPatient() }
                )
            }
        }
    }

    if (showAuthSheet) {
        PatientAuthBottomSheet(
            onDismiss = { showAuthSheet = false },
            onLogin = { phone, pass ->
                val ok = viewModel.loginPatientWithCredentials(phone, pass)
                if (ok) showAuthSheet = false
                ok
            },
            onRegister = { name, phone, pass, address ->
                val ok = viewModel.registerPatientAccount(name, phone, pass, address)
                if (ok) showAuthSheet = false
                ok
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientAuthBottomSheet(
    onDismiss: () -> Unit,
    onLogin: (String, String) -> Boolean,
    onRegister: (String, String, String, String) -> Boolean
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableStateOf(0) } // 0 = login, 1 = subscribe/register
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("ذي قار، الناصرية - سوق الشيوخ") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = TealPrimary)
                Column {
                    Text("تسجيل الدخول / الاشتراك", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("للوصول إلى حجوزاتك المحفوظة ووصفاتك وطلبات التوصيل", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("تسجيل الدخول") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("اشتراك جديد") })
            }

            if (tab == 0) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.toWesternDigits() },
                    label = { Text("رقم الهاتف (+964 / 07xx)") },
                    placeholder = { Text("07804455661") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pat_login_phone")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("كلمة المرور") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pat_login_password")
                )
                Button(
                    onClick = { onLogin(phone, password) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("pat_login_submit")
                ) {
                    Text("تسجيل الدخول", style = MaterialTheme.typography.labelLarge)
                }
                Text(
                    text = "حساب تجريبي: 07804455661 • كلمة المرور: 1234",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable {
                        phone = "07804455661"
                        password = "1234"
                    }
                )
            } else {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("الاسم الكامل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.toWesternDigits() },
                    label = { Text("رقم الهاتف العراقي (+964 / 07xx)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("كلمة المرور (4 أحرف فأكثر)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("المحافظة والمنطقة") },
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    color = TealContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("اشتراك المراجع السنوي (يشمل حفظ الوصفات والأرشيف)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TealPrimary)
                        Text("الرسوم التوضيحية: ${SeedData.SUBSCRIPTION_YEARLY_IQD.toPriceIqd()} سنوياً", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Button(
                    onClick = { onRegister(fullName, phone, password, address) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("pat_register_submit")
                ) {
                    Text("تفعيل الحساب والاشتراك", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun SubscriptionPromptCard(
    title: String,
    message: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = TealPrimary)
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Login, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("تسجيل الدخول / الاشتراك", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
