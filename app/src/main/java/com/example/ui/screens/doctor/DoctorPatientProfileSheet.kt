package com.example.ui.screens.doctor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.LabResultEntity
import com.example.data.model.PatientEntity
import com.example.data.model.VisitRecordEntity
import com.example.ui.components.CompactPrimaryButton
import com.example.ui.components.LtrText
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralOnContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorPatientProfileSheet(
    patient: PatientEntity,
    visits: List<VisitRecordEntity>,
    labs: List<LabResultEntity>,
    onDismiss: () -> Unit,
    onCallToRx: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(patient.fullName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${patient.age} سنة • ${patient.gender} • فصيلة ${patient.bloodType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LtrText(patient.phone, style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                }
                StatusPill(
                    text = if (patient.shareConsentWithDoctor) "مصرح بمشاركة السجل" else "بدون موافقة مشاركة",
                    containerColor = if (patient.shareConsentWithDoctor) EmeraldContainer else AmberContainer,
                    contentColor = if (patient.shareConsentWithDoctor) EmeraldOnContainer else AmberOnContainer
                )
            }

            if (onCallToRx != null) {
                CompactPrimaryButton(
                    text = "استدعاء المريض وفتح محرر الوصفة (Rx)",
                    icon = Icons.Rounded.Medication,
                    onClick = onCallToRx,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!patient.shareConsentWithDoctor) {
                Surface(
                    color = AmberContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = AmberOnContainer)
                        Text(
                            text = "لم يفعّل المريض بعد خيار مشاركة سجله الطبي الكامل من بوابة المريض. البيانات التاريخية محجوبة مؤقتاً احتراماً للخصوصية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberOnContainer
                        )
                    }
                }
            }

            // Allergy Highlight
            Surface(
                color = CoralContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CoralError.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = "حساسية", tint = CoralError)
                    Column {
                        Text("الحساسيات الدوائية / الغذائية", style = MaterialTheme.typography.labelSmall, color = CoralOnContainer, fontWeight = FontWeight.Bold)
                        Text(patient.allergies, style = MaterialTheme.typography.bodyMedium, color = CoralOnContainer, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Medical History Grid Card
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileDetailItem(Icons.Rounded.Healing, "الأمراض المزمنة", patient.chronicConditions)
                    HorizontalDivider(color = BorderHairline)
                    ProfileDetailItem(Icons.Rounded.LocalHospital, "العمليات الجراحية السابقة", patient.surgeries)
                    HorizontalDivider(color = BorderHairline)
                    ProfileDetailItem(Icons.Rounded.Medication, "الأدوية الحالية", patient.currentMeds)
                    HorizontalDivider(color = BorderHairline)
                    ProfileDetailItem(Icons.Rounded.FamilyRestroom, "التاريخ العائلي", patient.familyHistory)
                }
            }

            // Chronological Lab Trend Summary + Mandatory Disclaimer
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Science, contentDescription = null, tint = TealPrimary)
                        Text("الملخص الزمني لاتجاه التحاليل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }

                    // Mandatory disclaimer
                    Surface(
                        color = TealContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "ملخص مساعد للطبيب وليس تشخيصاً نهائياً",
                                style = MaterialTheme.typography.labelSmall,
                                color = TealPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val numericGroups = labs.filter { it.numericValue > 0f }.groupBy { it.testName }
                    val trendGroup = numericGroups.entries.maxByOrNull { it.value.size }
                    if (trendGroup != null && trendGroup.value.size >= 2) {
                        val pts = trendGroup.value.sortedBy { it.dateStr }
                        val firstVal = pts.first().numericValue
                        val lastVal = pts.last().numericValue
                        val trendText = when {
                            lastVal < firstVal -> "اتجاه تنازلي (تحسّن نسبي من $firstVal إلى $lastVal ${pts.last().unit})"
                            lastVal > firstVal -> "اتجاه تصاعدي (من $firstVal إلى $lastVal ${pts.last().unit})"
                            else -> "قراءة مستقرة ($lastVal ${pts.last().unit})"
                        }
                        Text(trendGroup.key, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(trendText, style = MaterialTheme.typography.bodySmall, color = TealPrimary)
                        LabTrendCanvasChart(points = pts)
                    }

                    labs.sortedByDescending { it.dateStr }.forEach { lab ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lab.testName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                LtrText("${lab.dateStr} • المرجع: ${lab.referenceRange}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                LtrText("${lab.valueStr} ${lab.unit}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                val (bg, fg) = when (lab.statusFlag) {
                                    "مرتفع" -> CoralContainer to CoralOnContainer
                                    "منخفض" -> AmberContainer to AmberOnContainer
                                    else -> EmeraldContainer to EmeraldOnContainer
                                }
                                StatusPill(lab.statusFlag, bg, fg)
                            }
                        }
                    }
                    if (labs.isEmpty()) {
                        Text("لا توجد تحاليل مسجلة حتى الآن.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Visit Timeline
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = TealPrimary)
                        Text("الجدول الزمني للزيارات السابقة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    if (visits.isEmpty()) {
                        Text("لا توجد زيارات مسجلة.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        visits.sortedByDescending { it.dateStr }.forEach { visit ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LtrText(visit.dateStr, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontWeight = FontWeight.Bold)
                                    StatusPill(visit.diagnosisTag, TealContainer, TealPrimary)
                                }
                                Text(visit.complaint, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(visit.summaryNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailItem(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LabTrendCanvasChart(points: List<LabResultEntity>) {
    val lineColor = TealPrimary
    val dotColor = AmberWarning
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            if (points.size < 2) return@Canvas
            val minV = points.minOf { it.numericValue }
            val maxV = points.maxOf { it.numericValue }
            val range = (maxV - minV).coerceAtLeast(0.5f)
            val stepX = size.width / (points.size - 1)

            val coords = points.mapIndexed { idx, p ->
                val x = idx * stepX
                val normalized = (p.numericValue - minV) / range
                val y = size.height - (normalized * (size.height - 20f)) - 10f
                Offset(x, y)
            }

            // Grid baseline
            drawLine(
                color = Color(0xFFDCE5E6),
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 2f
            )

            val path = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                coords.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            coords.forEach { offset ->
                drawCircle(color = Color.White, radius = 10f, center = offset)
                drawCircle(color = dotColor, radius = 6f, center = offset)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { p ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LtrText(p.valueStr, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    LtrText(p.dateStr.takeLast(5), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
