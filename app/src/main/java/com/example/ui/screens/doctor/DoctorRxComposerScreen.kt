package com.example.ui.screens.doctor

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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppointmentEntity
import com.example.data.model.CatalogDrugEntity
import com.example.data.model.PatientEntity
import com.example.data.model.RxDraftItem
import com.example.data.model.toPriceIqd
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LtrText
import com.example.ui.components.QueueBadgeCircle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralOnContainer
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary

@Composable
fun DoctorRxComposerScreen(
    appointment: AppointmentEntity,
    patient: PatientEntity,
    catalogDrugs: List<CatalogDrugEntity>,
    draftItems: List<RxDraftItem>,
    generalNotes: String,
    onBack: () -> Unit,
    onAddDrug: (CatalogDrugEntity) -> Unit,
    onUpdateItem: (RxDraftItem) -> Unit,
    onRemoveItem: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onFinishVisit: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var drugQuery by remember { mutableStateOf("") }
    var editingItem by remember { mutableStateOf<RxDraftItem?>(null) }

    val matchingDrugs = remember(drugQuery, catalogDrugs) {
        val q = drugQuery.trim()
        if (q.isBlank()) catalogDrugs.take(5)
        else catalogDrugs.filter {
            it.brandName.contains(q, ignoreCase = true) ||
                it.genericName.contains(q, ignoreCase = true)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("إجمالي الأدوية: ${draftItems.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        LtrText(draftItems.sumOf { it.price }.toPriceIqd(), style = MaterialTheme.typography.titleMedium, color = TealPrimary, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onFinishVisit,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("rx_finish_visit_btn")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إنهاء المراجعة وإرسال للصيدلية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        topBar = {
            com.example.ui.components.ClinicalTopBar(
                title = "كتابة الوصفة الطبية",
                subtitle = "${patient.fullName} • دور #${appointment.queueNumber ?: "—"}",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding(), bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Reason summary card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QueueBadgeCircle(appointment.queueNumber, sizeDp = 44)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("سبب المراجعة", style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontWeight = FontWeight.Bold)
                            Text(appointment.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Allergy warning banner
            if (!patient.allergies.contains("لا توجد")) {
                item {
                    Surface(
                        color = CoralContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Warning, contentDescription = "تحذير حساسية", tint = CoralError, modifier = Modifier.size(20.dp))
                            Text("تنبيه حساسية: ${patient.allergies}", style = MaterialTheme.typography.labelMedium, color = CoralOnContainer, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Autocomplete drug search
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("إضافة دواء من كتالوج الطبيب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = drugQuery,
                        onValueChange = { drugQuery = it },
                        placeholder = { Text("ابحث بالاسم التجاري أو العلمي (مثل: جلوكوفاج / Metformin)") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TealPrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("rx_drug_search")
                    )
                    matchingDrugs.forEach { drug ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onAddDrug(drug) }
                                .testTag("rx_catalog_add_${drug.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(drug.brandName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${drug.genericName} • ${drug.form} • ${drug.defaultFrequency}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LtrText(drug.price.toPriceIqd(), style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(TealContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "إضافة", tint = TealPrimary, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Added Rx items
            item {
                Text("الأدوية المضافة للوصفة (${draftItems.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            if (draftItems.isEmpty()) {
                item {
                    EmptyStateCard(
                        Icons.Rounded.Medication,
                        "لم يتم إضافة أدوية بعد",
                        "اضغط على أي دواء من القائمة أعلاه لإضافته بتعليماته الافتراضية ثم عدّله عبر اللمس."
                    )
                }
            } else {
                items(draftItems, key = { it.id }) { item ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, TealPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { editingItem = item }
                            .testTag("rx_draft_item_${item.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.drugName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${item.dose} • ${item.frequency} • ${item.duration}", style = MaterialTheme.typography.bodySmall, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                Row {
                                    IconButton(
                                        onClick = { editingItem = item },
                                        modifier = Modifier.testTag("rx_edit_item_${item.id}")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل الجرعة", tint = TealPrimary)
                                    }
                                    IconButton(
                                        onClick = { onRemoveItem(item.id) },
                                        modifier = Modifier.testTag("rx_delete_item_${item.id}")
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "حذف", tint = CoralError)
                                    }
                                }
                            }
                            Text("التعليمات: ${item.instructions}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("اضغط لتعديل الجرعة أو التكرار أو المدة أو الملاحظات", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        }
                    }
                }
            }

            // General Rx notes
            item {
                OutlinedTextField(
                    value = generalNotes,
                    onValueChange = onNotesChange,
                    label = { Text("ملاحظات عامة للوصفة والصيدلي") },
                    minLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("rx_general_notes")
                )
            }
        }
    }

    // Touch-friendly Bottom Sheet for editing Rx item
    editingItem?.let { item ->
        RxEditItemBottomSheet(
            item = item,
            onDismiss = { editingItem = null },
            onSave = { updated ->
                onUpdateItem(updated)
                editingItem = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RxEditItemBottomSheet(
    item: RxDraftItem,
    onDismiss: () -> Unit,
    onSave: (RxDraftItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dose by remember(item.id) { mutableStateOf(item.dose) }
    var frequency by remember(item.id) { mutableStateOf(item.frequency) }
    var duration by remember(item.id) { mutableStateOf(item.duration) }
    var instructions by remember(item.id) { mutableStateOf(item.instructions) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("تعديل تعليمات: ${item.drugName}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = dose, onValueChange = { dose = it }, label = { Text("الجرعة") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("rx_sheet_dose"))
            Text("خيارات سريعة للتكرار:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("مرة يومياً", "مرتين يومياً", "3 مرات يومياً").forEach { preset ->
                    val active = frequency == preset
                    Surface(
                        color = if (active) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { frequency = preset }
                    ) {
                        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(preset, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            OutlinedTextField(value = frequency, onValueChange = { frequency = it }, label = { Text("التكرار") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("rx_sheet_frequency"))
            OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("المدة") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("rx_sheet_duration"))
            OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("ملاحظات وتعليمات الاستخدام") }, minLines = 2, modifier = Modifier.fillMaxWidth().testTag("rx_sheet_notes"))
            Button(
                onClick = {
                    onSave(item.copy(dose = dose.trim(), frequency = frequency.trim(), duration = duration.trim(), instructions = instructions.trim()))
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("rx_sheet_save_btn")
            ) {
                Text("حفظ التعديلات", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
