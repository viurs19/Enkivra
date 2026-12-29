package com.example.ui.screens.secretary

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.BookingType
import com.example.data.model.SecretaryTab
import com.example.data.model.toPriceIqd
import com.example.ui.components.AppointmentStatusPill
import com.example.ui.components.ClinicalTopBar
import com.example.ui.components.CompactOutlinedButton
import com.example.ui.components.CompactPrimaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LtrText
import com.example.ui.components.QueueBadgeCircle
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusPill
import com.example.ui.state.ClinicUiState
import com.example.ui.state.ClinicViewModel
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CoralError
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun SecretaryPortalScreen(
    uiState: ClinicUiState,
    viewModel: ClinicViewModel,
    onBackToEntry: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Dedicated Secretary Login screen (no access to Doctor or Patient portals)
    if (!uiState.secretaryLoggedIn) {
        BackHandler { onBackToEntry() }
        val activeCode = uiState.primaryClinicDoctor?.clinicLinkCode ?: "SHF-4821"
        SecretaryAuthScreen(
            currentActiveCodeHint = activeCode,
            isCodeActive = uiState.primaryClinicDoctor?.clinicLinkActive ?: true,
            onBack = onBackToEntry,
            onLogin = { account, pass, code -> viewModel.loginSecretary(account, pass, code) },
            modifier = modifier
        )
        return
    }

    var currentTab by remember { mutableStateOf(SecretaryTab.REQUESTS) }
    var approvingAppointment by remember { mutableStateOf<AppointmentEntity?>(null) }
    var drawerAppointmentId by remember { mutableStateOf<String?>(null) }
    val sec = uiState.activeSecretary
    val clinicDoc = uiState.primaryClinicDoctor

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ClinicalTopBar(
                title = sec?.fullName ?: "بوابة السكرتير",
                subtitle = clinicDoc?.let { "${it.clinicName} • ${it.fullName}" },
                logoutLabel = "خروج",
                onLogout = { viewModel.logoutSecretary() }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                val tabs = listOf(
                    Triple(SecretaryTab.REQUESTS, Icons.Rounded.Inbox, "sec_tab_requests"),
                    Triple(SecretaryTab.LIVE_QUEUE, Icons.Rounded.Groups, "sec_tab_queue"),
                    Triple(SecretaryTab.SETTINGS, Icons.Rounded.Settings, "sec_tab_settings")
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
                SecretaryTab.REQUESTS -> SecretaryRequestsTab(
                    uiState = uiState,
                    onApproveClick = { approvingAppointment = it },
                    onRejectClick = { viewModel.rejectAppointment(it.id, "مرفوض من السكرتير") },
                    onOpenDrawer = { drawerAppointmentId = it.id }
                )

                SecretaryTab.LIVE_QUEUE -> SecretaryLiveQueueTab(
                    uiState = uiState,
                    onOpenDrawer = { drawerAppointmentId = it.id }
                )

                SecretaryTab.SETTINGS -> SecretarySettingsTab(
                    uiState = uiState,
                    onSaveClinicSettings = { addr, phone, hours ->
                        viewModel.updateClinicSettings(addr, phone, hours)
                    },
                    onSaveDayNote = { viewModel.updateDayDoctorNote(it) },
                    onLogout = { viewModel.logoutSecretary() }
                )
            }
        }
    }

    approvingAppointment?.let { apt ->
        val pat = uiState.patientById(apt.patientId)
        val suggestedQ = viewModel.nextQueueNumberForDoctor(apt.doctorId)
        ApproveBookingDialog(
            patientName = pat?.fullName ?: "مراجع",
            suggestedQueue = suggestedQ,
            defaultTime = apt.requestedTime.ifBlank { "05:00 عصراً" },
            onDismiss = { approvingAppointment = null },
            onConfirm = { q, est ->
                viewModel.approveBooking(apt.id, q, est)
                approvingAppointment = null
            }
        )
    }

    drawerAppointmentId?.let { aptId ->
        val apt = uiState.appointmentById(aptId)
        val pat = apt?.let { uiState.patientById(it.patientId) }
        if (apt != null && pat != null) {
            SecretaryPatientDrawerSheet(
                appointment = apt,
                patient = pat,
                onDismiss = { drawerAppointmentId = null },
                onSaveNote = { note -> viewModel.addOperationalNote(apt.id, note) },
                onAddAttachment = { uri, label -> viewModel.addAttachmentToAppointment(apt.id, uri, label) }
            )
        }
    }
}

@Composable
private fun SecretaryAuthScreen(
    currentActiveCodeHint: String,
    isCodeActive: Boolean,
    onBack: () -> Unit,
    onLogin: (String, String, String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var account by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var clinicCode by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ClinicalTopBar(
                title = "دخول السكرتير",
                subtitle = "يتطلب رمز ربط العيادة الصادر من الطبيب",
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
                                    .background(AmberContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(24.dp))
                            }
                            Column {
                                Text("حساب السكرتير", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("خاص بموظفي الاستقبال وتنظيم الطابور", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        OutlinedTextField(
                            value = account,
                            onValueChange = { account = it },
                            label = { Text("رقم الهاتف أو البريد الإلكتروني") },
                            placeholder = { Text("07815554433 أو zainab@shifa.iq") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("sec_login_email")
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("كلمة المرور") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("sec_login_password")
                        )
                        OutlinedTextField(
                            value = clinicCode,
                            onValueChange = { clinicCode = it },
                            label = { Text("رمز ربط العيادة") },
                            placeholder = { Text("مثال: SHF-4821") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("sec_login_code")
                        )

                        if (!isCodeActive) {
                            Surface(color = AmberContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "تنبيه: رمز ربط العيادة موقوف حالياً من قِبل الطبيب.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoralError,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { onLogin(account, password, clinicCode) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("sec_login_submit")
                        ) {
                            Text("تسجيل الدخول وربط العيادة", style = MaterialTheme.typography.labelLarge)
                        }

                        Text(
                            text = "حساب تجريبي: 07815554433 • الرمز: 1234 • ربط: $currentActiveCodeHint",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable {
                                account = "07815554433"
                                password = "1234"
                                clinicCode = currentActiveCodeHint
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SecretaryRequestsTab(
    uiState: ClinicUiState,
    onApproveClick: (AppointmentEntity) -> Unit,
    onRejectClick: (AppointmentEntity) -> Unit,
    onOpenDrawer: (AppointmentEntity) -> Unit
) {
    val doctorId = uiState.primaryClinicDoctor?.id ?: "doc_1"
    val incoming = uiState.appointments.filter {
        it.doctorId == doctorId && it.status == AppointmentStatus.PENDING.name
    }
    val processed = uiState.appointments.filter {
        it.doctorId == doctorId && it.status != AppointmentStatus.PENDING.name
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(
                title = "الحجوزات الواردة",
                subtitle = "اعتمد الحجز وحدد رقم الدور والوقت المتوقع أو ارفض الطلب"
            )
        }
        if (incoming.isEmpty()) {
            item {
                EmptyStateCard(
                    Icons.Rounded.Inbox,
                    "لا توجد طلبات جديدة بانتظار التأكيد",
                    "عند إرسال حجز جديد من بوابة المراجع سيظهر هنا مباشرة."
                )
            }
        } else {
            items(incoming, key = { it.id }) { apt ->
                val pat = uiState.patientById(apt.patientId) ?: return@items
                val bType = runCatching { BookingType.valueOf(apt.bookingType) }.getOrNull()?.labelAr ?: apt.bookingType
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().testTag("sec_pending_card_${apt.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pat.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                LtrText("${pat.phone} • ${apt.requestedDate} (${apt.requestedTime})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            AppointmentStatusPill(apt.status)
                        }
                        Text("سبب الزيارة: ${apt.reason}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusPill(bType, TealContainer, TealPrimary)
                            if (apt.depositPaid > 0) {
                                StatusPill("عربون: ${apt.depositPaid.toPriceIqd()}", AmberContainer, AmberOnContainer)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactPrimaryButton(
                                text = "موافقة وتحديد دور",
                                icon = Icons.Rounded.CheckCircle,
                                onClick = { onApproveClick(apt) },
                                modifier = Modifier.weight(1.3f).testTag("sec_approve_${apt.id}")
                            )
                            CompactOutlinedButton(
                                text = "رفض",
                                icon = Icons.Rounded.Close,
                                tint = CoralError,
                                onClick = { onRejectClick(apt) },
                                modifier = Modifier.weight(0.8f).testTag("sec_reject_${apt.id}")
                            )
                        }
                    }
                }
            }
        }

        if (processed.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionTitle(title = "السجل اليومي للحجوزات المعالجة", subtitle = "اضغط لفتح درج المراجع والمرفقات")
            }
            items(processed, key = { it.id }) { apt ->
                val pat = uiState.patientById(apt.patientId) ?: return@items
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenDrawer(apt) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QueueBadgeCircle(apt.queueNumber, sizeDp = 46)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pat.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(apt.estimatedTime ?: apt.requestedTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AppointmentStatusPill(apt.status)
                    }
                }
            }
        }
    }
}

@Composable
private fun SecretaryLiveQueueTab(
    uiState: ClinicUiState,
    onOpenDrawer: (AppointmentEntity) -> Unit
) {
    val doctorId = uiState.primaryClinicDoctor?.id ?: "doc_1"
    val queue = uiState.appointments.filter {
        it.doctorId == doctorId &&
            it.status != AppointmentStatus.PENDING.name &&
            it.status != AppointmentStatus.REJECTED.name
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(
                title = "الطابور الحي (للقراءة فقط)",
                subtitle = "متزامن مباشرة مع الطبيب لنداء الأسماء"
            )
        }
        item {
            Surface(
                color = InfoBlueContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = InfoBlue, modifier = Modifier.size(18.dp))
                    Text(
                        text = "عرض للنداء فقط: الطبيب هو المتحكم الوحيد بتقديم الدور.",
                        style = MaterialTheme.typography.labelSmall,
                        color = InfoBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        if (uiState.dayDoctorNote.isNotBlank()) {
            item {
                Surface(
                    color = AmberContainer.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.NoteAlt, contentDescription = null, tint = AmberOnContainer)
                        Column {
                            Text("ملاحظة الطبيب لقائمة اليوم", style = MaterialTheme.typography.labelSmall, color = AmberOnContainer, fontWeight = FontWeight.Bold)
                            Text(uiState.dayDoctorNote, style = MaterialTheme.typography.bodySmall, color = AmberOnContainer)
                        }
                    }
                }
            }
        }
        if (queue.isEmpty()) {
            item {
                EmptyStateCard(Icons.Rounded.Groups, "الطابور فارغ حالياً", "اعتمد الحجوزات الواردة لتظهر هنا.")
            }
        } else {
            items(queue, key = { it.id }) { apt ->
                val pat = uiState.patientById(apt.patientId) ?: return@items
                val attachCount = apt.attachmentUrisCsv.split(",").count { it.isNotBlank() }
                Surface(
                    color = if (apt.status == AppointmentStatus.CALLED.name) TealContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        width = if (apt.status == AppointmentStatus.CALLED.name) 2.dp else 1.dp,
                        color = if (apt.status == AppointmentStatus.CALLED.name) TealPrimary else BorderHairline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenDrawer(apt) }
                        .testTag("sec_live_queue_item_${apt.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QueueBadgeCircle(apt.queueNumber)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pat.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    AppointmentStatusPill(apt.status)
                                }
                                Text(
                                    text = "الوقت المتوقع: ${apt.estimatedTime ?: apt.requestedTime}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (apt.operationalNote.isNotBlank()) {
                            Text("ملاحظة تشغيلية: ${apt.operationalNote}", style = MaterialTheme.typography.labelSmall, color = AmberOnContainer)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                                Text("مرفقات: $attachCount", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                Text("فتح الدرج والمرفقات", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SecretarySettingsTab(
    uiState: ClinicUiState,
    onSaveClinicSettings: (String, String, String) -> Unit,
    onSaveDayNote: (String) -> Unit,
    onLogout: () -> Unit
) {
    val doc = uiState.primaryClinicDoctor ?: return
    var address by remember(doc.clinicAddress) { mutableStateOf(doc.clinicAddress) }
    var phone by remember(doc.bookingPhone) { mutableStateOf(doc.bookingPhone) }
    var hours by remember(doc.workHours) { mutableStateOf(doc.workHours) }
    var dayNote by remember(uiState.dayDoctorNote) { mutableStateOf(uiState.dayDoctorNote) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionTitle(title = "إعدادات العيادة وملاحظة اليوم") }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ملاحظة الطبيب السريعة لقائمة اليوم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = dayNote,
                        onValueChange = { dayNote = it },
                        label = { Text("تعليمات أو تنبيهات الطبيب لليوم") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("sec_day_note_input")
                    )
                    CompactPrimaryButton(
                        text = "حفظ ومزامنة الملاحظة",
                        icon = Icons.Rounded.Save,
                        onClick = { onSaveDayNote(dayNote) },
                        modifier = Modifier.fillMaxWidth().testTag("sec_day_note_save")
                    )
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
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("عنوان العيادة") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("هاتف الحجز (+964 / 07xx)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("ساعات العمل") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { onSaveClinicSettings(address, phone, hours) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("sec_save_clinic_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("حفظ إعدادات العيادة")
                    }
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("sec_logout_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CoralError)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل الخروج", color = CoralError)
            }
        }
    }
}
