package com.example.ui.screens.secretary

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AppointmentEntity
import com.example.data.model.PatientEntity
import com.example.data.model.toWesternDigits
import com.example.ui.components.CompactOutlinedButton
import com.example.ui.components.CompactPrimaryButton
import com.example.ui.components.LtrText
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun ApproveBookingDialog(
    patientName: String,
    suggestedQueue: Int,
    defaultTime: String,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var queueText by remember { mutableStateOf(suggestedQueue.toString()) }
    var estTime by remember { mutableStateOf(defaultTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اعتماد حجز: $patientName", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("حدد رقم الدور والوقت المتوقع ليظهر فوراً لدى الطبيب والمريض:", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = queueText,
                    onValueChange = { queueText = it.toWesternDigits().filter { ch -> ch.isDigit() } },
                    label = { Text("رقم الدور") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("approve_queue_input")
                )
                OutlinedTextField(
                    value = estTime,
                    onValueChange = { estTime = it },
                    label = { Text("الوقت المتوقع (مثال: 11:15 صباحاً)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("approve_time_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val q = queueText.toIntOrNull() ?: suggestedQueue
                    onConfirm(q, estTime.ifBlank { defaultTime })
                },
                modifier = Modifier.testTag("approve_confirm_btn")
            ) {
                Text("تأكيد وإصدار الدور")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecretaryPatientDrawerSheet(
    appointment: AppointmentEntity,
    patient: PatientEntity,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit,
    onAddAttachment: (String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteText by remember(appointment.operationalNote) { mutableStateOf(appointment.operationalNote) }
    var pendingAttachType by remember { mutableStateOf("صورة وصفة طبية") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddAttachment(uri.toString(), pendingAttachType)
        }
    }

    val attachments = appointment.attachmentUrisCsv.split(",").filter { it.isNotBlank() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("درج المريض التشغيلي", style = MaterialTheme.typography.labelMedium, color = TealPrimary, fontWeight = FontWeight.Bold)
            Text(patient.fullName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            LtrText("${patient.phone} • دور #${appointment.queueNumber ?: "—"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Photo uploads (zero-permission Photo Picker)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = TealPrimary)
                        Text("إرفاق صور الوصفات أو التحاليل", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactOutlinedButton(
                            text = "صورة وصفة",
                            icon = Icons.Rounded.Medication,
                            onClick = {
                                pendingAttachType = "صورة وصفة طبية"
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).testTag("sec_upload_rx_btn")
                        )
                        CompactOutlinedButton(
                            text = "صورة تحليل",
                            icon = Icons.Rounded.Science,
                            onClick = {
                                pendingAttachType = "صورة تحليل طبي"
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).testTag("sec_upload_lab_btn")
                        )
                    }
                    if (attachments.isNotEmpty()) {
                        Text("المرفقات (${attachments.size}):", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(attachments) { uri ->
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "مرفق مريض",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }
                }
            }

            // Operational notes with quick templates (e.g., partial purchase/payment)
            Text("ملاحظات تشغيلية (مثال: دفع جزئي / شراء جزئي)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("تم دفع جزء من الرسوم", "شراء جزئي للأدوية", "تأمين طبي قيد المراجعة").forEach { quick ->
                    Surface(
                        color = TealContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                noteText = if (noteText.isBlank()) quick else "$noteText\n$quick"
                            }
                    ) {
                        Text(
                            text = quick,
                            style = MaterialTheme.typography.labelSmall,
                            color = TealPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("الملاحظات التشغيلية") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("sec_drawer_note_input")
            )
            CompactPrimaryButton(
                text = "حفظ الملاحظة التشغيلية",
                icon = Icons.Rounded.Save,
                onClick = { onSaveNote(noteText) },
                modifier = Modifier.fillMaxWidth().testTag("sec_drawer_save_note_btn")
            )
        }
    }
}
