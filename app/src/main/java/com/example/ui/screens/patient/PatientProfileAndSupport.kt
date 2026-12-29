package com.example.ui.screens.patient

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.data.model.AppointmentStatus
import com.example.data.model.toWesternDigits
import com.example.ui.components.AppointmentStatusPill
import com.example.ui.components.CompactOutlinedButton
import com.example.ui.components.CompactPrimaryButton
import com.example.ui.components.LtrText
import com.example.ui.components.QueueBadgeCircle
import com.example.ui.state.ClinicUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralOnContainer
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun PatientProfileTab(
    uiState: ClinicUiState,
    isLoggedIn: Boolean,
    onRequireAuth: () -> Unit,
    onToggleConsent: (Boolean) -> Unit,
    onSelectDoctor: (String) -> Unit,
    onUpdateProfile: (String, Int, String, String, String, String) -> Unit,
    onGoToBooking: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    if (!isLoggedIn) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SubscriptionPromptCard(
                    title = "ملفي الصحي وحسابي",
                    message = "سجّل الدخول أو اشترك بحساب جديد لحفظ ملفك الصحي، التحكم بموافقة مشاركة السجل مع الطبيب، ومتابعة حجوزاتك ووصفاتك.",
                    onAction = onRequireAuth
                )
            }
            item {
                PharmacistSupportCard(
                    bookingPhone = uiState.doctors.firstOrNull()?.bookingPhone ?: SeedData.PHARMACY_HOTLINE,
                    onDial = { phone ->
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                        runCatching { context.startActivity(intent) }
                    }
                )
            }
        }
        return
    }

    val patient = uiState.activePatient ?: return
    var showEditDialog by remember { mutableStateOf(false) }

    val selectedDoctor = uiState.doctorById(patient.selectedDoctorId) ?: uiState.doctors.firstOrNull()
    val activeAppointment = uiState.appointments
        .filter { it.patientId == patient.id && it.status != AppointmentStatus.REJECTED.name && it.status != AppointmentStatus.COMPLETED.name }
        .maxByOrNull { it.updatedAt }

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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                        Text(patient.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${patient.age} سنة • ${patient.gender} • فصيلة ${patient.bloodType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(patient.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LtrText(patient.phone, style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                    }
                    Surface(
                        color = TealContainer,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showEditDialog = true }
                            .testTag("pat_edit_profile_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Edit, contentDescription = "تعديل الملف", tint = TealPrimary)
                        }
                    }
                }
            }
        }

        if (activeAppointment != null) {
            val aptDoc = uiState.doctorById(activeAppointment.doctorId)
            val aheadCount = uiState.appointments.count {
                it.doctorId == activeAppointment.doctorId &&
                    (it.status == AppointmentStatus.CONFIRMED.name || it.status == AppointmentStatus.CALLED.name) &&
                    (it.queueNumber ?: 999) < (activeAppointment.queueNumber ?: 999)
            }
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QueueBadgeCircle(activeAppointment.queueNumber, sizeDp = 54)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("موقعي في الطابور", style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontWeight = FontWeight.Bold)
                                AppointmentStatusPill(activeAppointment.status)
                            }
                            Text(aptDoc?.fullName ?: "الطبيب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = when {
                                    activeAppointment.status == AppointmentStatus.PENDING.name -> "بانتظار موافقة السكرتير لإصدار رقم الدور"
                                    activeAppointment.status == AppointmentStatus.PHARMACY_WAITING.name -> "انتهت المراجعة — وصفتك في الصيدلية الآن"
                                    activeAppointment.status == AppointmentStatus.CALLED.name -> "تم استدعاؤك الآن! توجه لغرفة الطبيب"
                                    else -> "أمامك في الانتظار: $aheadCount مراجع • ${activeAppointment.estimatedTime ?: activeAppointment.requestedTime}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            item {
                CompactPrimaryButton(
                    text = "احجز موعدك القادم",
                    icon = Icons.Rounded.CalendarMonth,
                    onClick = onGoToBooking,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Consent toggle
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = TealPrimary)
                        Text("موافقة مشاركة السجل الطبي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = "أوافق على مشاركة ملفي الطبي والتحاليل والوصفات مع ${selectedDoctor?.fullName ?: "الطبيب المختار"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = if (patient.shareConsentWithDoctor) "الحالة: المشاركة مفعّلة" else "الحالة: المشاركة متوقفة",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (patient.shareConsentWithDoctor) TealPrimary else CoralError,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = patient.shareConsentWithDoctor,
                            onCheckedChange = onToggleConsent,
                            modifier = Modifier.testTag("pat_consent_switch")
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        uiState.doctors.take(3).forEach { doc ->
                            val sel = doc.id == patient.selectedDoctorId
                            Surface(
                                color = if (sel) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectDoctor(doc.id) }
                            ) {
                                Text(
                                    text = doc.fullName.removePrefix("د. "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (sel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Core health summary
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Healing, contentDescription = null, tint = TealPrimary)
                        Text("ملخصي الصحي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text("الأمراض المزمنة: ${patient.chronicConditions}", style = MaterialTheme.typography.bodySmall)
                    Surface(color = CoralContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = CoralError, modifier = Modifier.size(18.dp))
                            Text("الحساسيات: ${patient.allergies}", style = MaterialTheme.typography.bodySmall, color = CoralOnContainer, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text("الأدوية الحالية: ${patient.currentMeds}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            PharmacistSupportCard(
                bookingPhone = selectedDoctor?.bookingPhone ?: SeedData.PHARMACY_HOTLINE,
                onDial = { phone ->
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                    runCatching { context.startActivity(intent) }
                }
            )
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CoralError.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("pat_logout_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CoralError)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل الخروج", color = CoralError)
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(patient.fullName) }
        var ageStr by remember { mutableStateOf(patient.age.toString()) }
        var address by remember { mutableStateOf(patient.address) }
        var chronic by remember { mutableStateOf(patient.chronicConditions) }
        var allergy by remember { mutableStateOf(patient.allergies) }
        var meds by remember { mutableStateOf(patient.currentMeds) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("تحديث ملفي الصحي", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم الكامل") }, singleLine = true)
                    OutlinedTextField(value = ageStr, onValueChange = { ageStr = it.toWesternDigits().filter { c -> c.isDigit() } }, label = { Text("العمر") }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("المحافظة والمنطقة") })
                    OutlinedTextField(value = chronic, onValueChange = { chronic = it }, label = { Text("الأمراض المزمنة") })
                    OutlinedTextField(value = allergy, onValueChange = { allergy = it }, label = { Text("الحساسيات") })
                    OutlinedTextField(value = meds, onValueChange = { meds = it }, label = { Text("الأدوية الحالية") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, ageStr.toIntOrNull() ?: patient.age, address, chronic, allergy, meds)
                    showEditDialog = false
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun PharmacistSupportCard(
    bookingPhone: String,
    onDial: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = TealPrimary)
                Text("التواصل مع الصيدلي والدعم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text("للاستفسارات الدوائية أو متابعة التوصيل تواصل معنا مباشرة:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactPrimaryButton(
                    text = "اتصال بالصيدلي",
                    icon = Icons.Rounded.LocalPharmacy,
                    onClick = { onDial(SeedData.PHARMACY_HOTLINE) },
                    modifier = Modifier.weight(1f).testTag("pat_call_pharmacist")
                )
                CompactOutlinedButton(
                    text = "دعم العيادة",
                    icon = Icons.Rounded.Call,
                    onClick = { onDial(bookingPhone) },
                    modifier = Modifier.weight(1f).testTag("pat_call_support")
                )
            }
        }
    }
}
