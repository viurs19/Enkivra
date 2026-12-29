package com.example.ui.screens.patient

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SeedData
import com.example.data.model.AppointmentStatus
import com.example.data.model.BookingType
import com.example.data.model.DoctorEntity
import com.example.data.model.toPriceIqd
import com.example.ui.components.AppointmentStatusPill
import com.example.ui.components.CompactOutlinedButton
import com.example.ui.components.CompactPrimaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LtrText
import com.example.ui.components.QueueBadgeCircle
import com.example.ui.components.SectionTitle
import com.example.ui.state.ClinicUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun PatientBookingTab(
    uiState: ClinicUiState,
    isLoggedIn: Boolean,
    onRequireAuth: () -> Unit,
    onCreateBooking: (String, String, String, BookingType, String) -> Unit
) {
    val context = LocalContext.current
    val patient = uiState.activePatient
    var search by remember { mutableStateOf("") }
    var bookingDoctor by remember { mutableStateOf<DoctorEntity?>(null) }

    val matchingDoctors = remember(search, uiState.doctors) {
        val q = search.trim()
        if (q.isBlank()) uiState.doctors
        else uiState.doctors.filter {
            it.fullName.contains(q, ignoreCase = true) ||
                it.specialty.contains(q, ignoreCase = true) ||
                it.clinicAddress.contains(q, ignoreCase = true)
        }
    }

    val myAppointments = if (isLoggedIn && patient != null) {
        uiState.appointments.filter { it.patientId == patient.id }
    } else emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(
                title = "الأطباء والحجز",
                subtitle = "ابحث بالاسم أو التخصص أو المحافظة (بغداد، البصرة، ذي قار)"
            )
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("ابحث عن طبيب أو تخصص أو محافظة...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TealPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("pat_doctor_search")
            )
        }
        items(matchingDoctors, key = { it.id }) { doc ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth().testTag("pat_doctor_card_${doc.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(doc.specialty, style = MaterialTheme.typography.bodySmall, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                            Text(doc.clinicAddress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(color = TealContainer, shape = RoundedCornerShape(10.dp)) {
                            LtrText(
                                text = doc.consultationFee.toPriceIqd(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TealPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Text(doc.workHours, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactPrimaryButton(
                            text = "حجز موعد",
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = {
                                if (isLoggedIn) bookingDoctor = doc else onRequireAuth()
                            },
                            modifier = Modifier.weight(1.3f).testTag("pat_book_btn_${doc.id}")
                        )
                        CompactOutlinedButton(
                            text = "اتصال مباشر",
                            icon = Icons.Rounded.Call,
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${doc.bookingPhone}"))
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }
            }
        }

        // Saved bookings (only shown when subscribed/logged in)
        item {
            SectionTitle(title = "حجوزاتي المحفوظة")
        }
        if (!isLoggedIn) {
            item {
                SubscriptionPromptCard(
                    title = "تابع حجوزاتك ورقم دورك",
                    message = "سجّل الدخول أو اشترك لعرض حجوزاتك المحفوظة ومتابعة رقم الدور والوقت المتوقع مباشرة.",
                    onAction = onRequireAuth
                )
            }
        } else if (myAppointments.isEmpty()) {
            item {
                EmptyStateCard(Icons.Rounded.CalendarMonth, "لا توجد حجوزات حالياً", "اختر طبيباً أعلاه لإرسال طلب حجز جديد.")
            }
        } else {
            items(myAppointments, key = { it.id }) { apt ->
                val doc = uiState.doctorById(apt.doctorId)
                val clearStateLabel = when (runCatching { AppointmentStatus.valueOf(apt.status) }.getOrNull()) {
                    AppointmentStatus.PENDING -> "بانتظار التأكيد"
                    AppointmentStatus.REJECTED -> "ملغي/مرفوض"
                    AppointmentStatus.CONFIRMED, AppointmentStatus.CALLED, AppointmentStatus.DELAYED, AppointmentStatus.PHARMACY_WAITING, AppointmentStatus.COMPLETED ->
                        "مؤكد • دور #${apt.queueNumber ?: "—"} (${apt.estimatedTime ?: apt.requestedTime})"
                    null -> apt.status
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth().testTag("pat_apt_card_${apt.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QueueBadgeCircle(apt.queueNumber, sizeDp = 50)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(doc?.fullName ?: "طبيب", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                AppointmentStatusPill(apt.status)
                            }
                            Text(clearStateLabel, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                            Text(apt.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    bookingDoctor?.let { doc ->
        CreateBookingDialog(
            doctor = doc,
            onDismiss = { bookingDoctor = null },
            onSubmit = { date, time, type, reason ->
                onCreateBooking(doc.id, date, time, type, reason)
                bookingDoctor = null
            }
        )
    }
}

@Composable
private fun CreateBookingDialog(
    doctor: DoctorEntity,
    onDismiss: () -> Unit,
    onSubmit: (String, String, BookingType, String) -> Unit
) {
    var date by remember { mutableStateOf("2026-12-25") }
    var time by remember { mutableStateOf("05:00 عصراً") }
    var reason by remember { mutableStateOf("") }
    var bookingType by remember { mutableStateOf(BookingType.PRELIMINARY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("حجز مع ${doctor.fullName}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("التاريخ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("الوقت المفضل") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("سبب الزيارة / الأعراض باختصار") }, modifier = Modifier.fillMaxWidth().testTag("booking_reason_input"))
                Text("نوع الحجز:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                BookingType.entries.forEach { bt ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { bookingType = bt }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(selected = bookingType == bt, onClick = { bookingType = bt })
                        Text(
                            text = if (bt == BookingType.DEPOSIT) "${bt.labelAr} (${SeedData.BOOKING_DEPOSIT_IQD.toPriceIqd()})" else bt.labelAr,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(date, time, bookingType, reason) },
                modifier = Modifier.testTag("booking_confirm_btn")
            ) {
                Text("إرسال طلب الحجز")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
