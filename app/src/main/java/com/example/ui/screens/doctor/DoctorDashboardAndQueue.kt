package com.example.ui.screens.doctor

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.PatientEntity
import com.example.data.model.toWestern
import com.example.data.model.toWesternDigits
import com.example.ui.components.AppointmentStatusPill
import com.example.ui.components.CompactOutlinedButton
import com.example.ui.components.CompactPrimaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LtrText
import com.example.ui.components.QueueBadgeCircle
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatMetricCard
import com.example.ui.components.StatusPill
import com.example.ui.state.ClinicUiState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealDark
import com.example.ui.theme.TealPrimary

@Composable
fun DoctorDashboardTab(
    uiState: ClinicUiState,
    onRotateLinkCode: () -> Unit,
    onRevokeLinkCode: () -> Unit,
    onActivateLinkCode: () -> Unit,
    onLockPin: () -> Unit,
    onOpenPatientProfile: (String) -> Unit,
    onCallPatient: (String) -> Unit,
    onGoToQueue: () -> Unit
) {
    val doctor = uiState.activeDoctor ?: return
    var searchQuery by remember { mutableStateOf("") }

    val docAppointments = uiState.appointments.filter { it.doctorId == doctor.id }
    val waitingAtPharmacy = docAppointments.count { it.status == AppointmentStatus.PHARMACY_WAITING.name }
    val todayBookings = docAppointments.count { it.status != AppointmentStatus.REJECTED.name }

    val filteredPatients = remember(searchQuery, uiState.patients) {
        val q = searchQuery.trim().toWesternDigits()
        if (q.isBlank()) emptyList()
        else uiState.patients.filter {
            it.fullName.contains(q, ignoreCase = true) || it.phone.contains(q)
        }
    }

    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_doctor_avatar) else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // KPI metrics
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard(
                    title = "إجمالي المرضى",
                    value = uiState.patients.size.toWestern(),
                    icon = Icons.Rounded.Groups,
                    tint = TealPrimary,
                    containerBg = TealContainer,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "حجوزات اليوم",
                    value = todayBookings.toWestern(),
                    icon = Icons.Rounded.EventAvailable,
                    tint = AmberWarning,
                    containerBg = AmberContainer,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "بانتظار الصيدلية",
                    value = waitingAtPharmacy.toWestern(),
                    icon = Icons.Rounded.LocalPharmacy,
                    tint = InfoBlue,
                    containerBg = InfoBlueContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Search patients by name / phone
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث عن مريض بالاسم أو رقم الجوال...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TealPrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("doctor_patient_search")
            )
        }

        if (searchQuery.isNotBlank()) {
            if (filteredPatients.isEmpty()) {
                item {
                    EmptyStateCard(Icons.Rounded.Search, "لا توجد نتائج", "لم يتم العثور على مريض مطابق لعبارة البحث.")
                }
            } else {
                items(filteredPatients, key = { it.id }) { pat ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenPatientProfile(pat.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(pat.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                LtrText(pat.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill("عرض الملف", TealContainer, TealPrimary)
                        }
                    }
                }
            }
        }

        // Clinic Link Code card (generate / rotate / revoke)
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Key, contentDescription = null, tint = TealPrimary)
                            Text("رمز ربط العيادة للسكرتارية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        StatusPill(
                            text = if (doctor.clinicLinkActive) "نشط" else "موقوف",
                            containerColor = if (doctor.clinicLinkActive) EmeraldContainer else CoralContainer,
                            contentColor = if (doctor.clinicLinkActive) EmeraldOnContainer else CoralError
                        )
                    }
                    Surface(
                        color = TealContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("الرمز الحالي:", style = MaterialTheme.typography.bodyMedium)
                            LtrText(
                                text = doctor.clinicLinkCode,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TealDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactPrimaryButton(
                            text = "تدوير / توليد رمز",
                            icon = Icons.Rounded.Refresh,
                            onClick = onRotateLinkCode,
                            modifier = Modifier.weight(1f).testTag("rotate_link_code_btn")
                        )
                        if (doctor.clinicLinkActive) {
                            CompactOutlinedButton(
                                text = "إلغاء التفعيل",
                                icon = Icons.Rounded.Block,
                                tint = CoralError,
                                onClick = onRevokeLinkCode,
                                modifier = Modifier.weight(1f).testTag("revoke_link_code_btn")
                            )
                        } else {
                            CompactOutlinedButton(
                                text = "إعادة تفعيل",
                                icon = Icons.Rounded.CheckCircle,
                                tint = TealPrimary,
                                onClick = onActivateLinkCode,
                                modifier = Modifier.weight(1f).testTag("activate_link_code_btn")
                            )
                        }
                    }
                }
            }
        }

        // Day doctor note synced from secretary
        if (uiState.dayDoctorNote.isNotBlank()) {
            item {
                Surface(
                    color = AmberContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.NoteAlt, contentDescription = null, tint = AmberOnContainer)
                        Column {
                            Text("ملاحظة اليوم المرتبطة بالطابور", style = MaterialTheme.typography.labelMedium, color = AmberOnContainer, fontWeight = FontWeight.Bold)
                            Text(uiState.dayDoctorNote, style = MaterialTheme.typography.bodySmall, color = AmberOnContainer)
                        }
                    }
                }
            }
        }

        // Quick preview of next confirmed patient
        val nextUp = docAppointments.firstOrNull {
            it.status == AppointmentStatus.CONFIRMED.name || it.status == AppointmentStatus.CALLED.name
        }
        item {
            SectionTitle(
                title = "المريض التالي في الطابور",
                trailing = {
                    CompactOutlinedButton(text = "كل الطابور", icon = Icons.Rounded.Groups, onClick = onGoToQueue)
                }
            )
        }
        if (nextUp != null) {
            val pat = uiState.patientById(nextUp.patientId)
            if (pat != null) {
                item {
                    DoctorQueuePatientCard(
                        appointment = nextUp,
                        patient = pat,
                        onOpenProfile = { onOpenPatientProfile(pat.id) },
                        onCall = { onCallPatient(nextUp.id) },
                        onDelay = null,
                        onReject = null
                    )
                }
            }
        } else {
            item {
                EmptyStateCard(Icons.Rounded.EventAvailable, "لا يوجد مرضى بانتظار الدخول حالياً", "انتظر تأكيد حجوزات جديدة من بوابة السكرتارية.")
            }
        }
    }
}

@Composable
fun DoctorQueueTab(
    uiState: ClinicUiState,
    onOpenPatientProfile: (String) -> Unit,
    onCallPatient: (String) -> Unit,
    onDelayPatient: (String) -> Unit,
    onRejectPatient: (String) -> Unit
) {
    val docId = uiState.activeDoctorId
    var statusFilter by remember { mutableStateOf("الكل") }
    val allAppointments = uiState.appointments.filter { it.doctorId == docId }

    val filtered = remember(allAppointments, statusFilter) {
        when (statusFilter) {
            "بانتظار الدخول" -> allAppointments.filter {
                it.status == AppointmentStatus.CONFIRMED.name || it.status == AppointmentStatus.CALLED.name || it.status == AppointmentStatus.DELAYED.name
            }
            "الصيدلية" -> allAppointments.filter { it.status == AppointmentStatus.PHARMACY_WAITING.name }
            "بانتظار التأكيد" -> allAppointments.filter { it.status == AppointmentStatus.PENDING.name }
            else -> allAppointments
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(
                title = "طابور اليوم",
                subtitle = "اضغط على أي مريض لعرض الملف الطبي الشامل والمنحنى الزمني للتحاليل"
            )
        }
        item {
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("الكل", "بانتظار الدخول", "الصيدلية", "بانتظار التأكيد")) { f ->
                    val sel = statusFilter == f
                    Surface(
                        color = if (sel) TealPrimary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (sel) TealPrimary else BorderHairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { statusFilter = f }
                    ) {
                        Text(
                            text = f,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(Icons.Rounded.Groups, "القائمة فارغة", "لا توجد مواعيد مطابقة للفلتر المختار.")
            }
        } else {
            items(filtered, key = { it.id }) { apt ->
                val pat = uiState.patientById(apt.patientId) ?: return@items
                DoctorQueuePatientCard(
                    appointment = apt,
                    patient = pat,
                    onOpenProfile = { onOpenPatientProfile(pat.id) },
                    onCall = { onCallPatient(apt.id) },
                    onDelay = { onDelayPatient(apt.id) },
                    onReject = { onRejectPatient(apt.id) }
                )
            }
        }
    }
}

@Composable
private fun DoctorQueuePatientCard(
    appointment: AppointmentEntity,
    patient: PatientEntity,
    onOpenProfile: () -> Unit,
    onCall: () -> Unit,
    onDelay: (() -> Unit)?,
    onReject: (() -> Unit)?
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderHairline),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenProfile)
            .testTag("doctor_queue_card_${appointment.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QueueBadgeCircle(appointment.queueNumber)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(patient.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        AppointmentStatusPill(appointment.status)
                    }
                    Text(
                        text = appointment.reason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        LtrText(patient.phone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (!appointment.estimatedTime.isNullOrBlank()) {
                            Text("• ${appointment.estimatedTime}", style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (appointment.operationalNote.isNotBlank()) {
                Surface(
                    color = AmberContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ملاحظة السكرتارية: ${appointment.operationalNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberOnContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            val canAct = appointment.status != AppointmentStatus.REJECTED.name &&
                appointment.status != AppointmentStatus.COMPLETED.name

            if (canAct) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactPrimaryButton(
                        text = "استدعاء / وصفة",
                        icon = Icons.Rounded.Medication,
                        onClick = onCall,
                        modifier = Modifier.weight(1.3f).testTag("call_patient_${appointment.id}")
                    )
                    if (onDelay != null) {
                        CompactOutlinedButton(
                            text = "تأجيل",
                            icon = Icons.Rounded.Schedule,
                            tint = AmberWarning,
                            onClick = onDelay,
                            modifier = Modifier.weight(0.9f).testTag("delay_patient_${appointment.id}")
                        )
                    }
                    if (onReject != null) {
                        CompactOutlinedButton(
                            text = "عدم حضور",
                            icon = Icons.Rounded.Close,
                            tint = CoralError,
                            onClick = onReject,
                            modifier = Modifier.weight(1f).testTag("reject_patient_${appointment.id}")
                        )
                    }
                }
            }
        }
    }
}
