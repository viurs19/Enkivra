package com.example.ui.screens.patient

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CatalogDrugEntity
import com.example.data.model.PrescriptionWithItems
import com.example.data.model.toPriceIqd
import com.example.ui.components.CompactPrimaryButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FulfillmentStepper
import com.example.ui.components.LtrText
import com.example.ui.components.QueueBadgeCircle
import com.example.ui.components.RxStatusPill
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusPill
import com.example.ui.state.ClinicUiState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberOnContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralOnContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnContainer
import com.example.ui.theme.TealPrimary

@Composable
fun PatientArchivesTab(
    uiState: ClinicUiState,
    isLoggedIn: Boolean,
    onRequireAuth: () -> Unit,
    onSendRxForDelivery: (PrescriptionWithItems, String, String) -> Unit
) {
    if (!isLoggedIn) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionTitle(title = "السجل الطبي والوصفات", subtitle = "الوصفات الطبية ونتائج التحاليل المحفوظة")
            }
            item {
                SubscriptionPromptCard(
                    title = "سجّل الدخول لعرض وصفاتك وتحاليلك",
                    message = "ميزة أرشيف الوصفات الطبية ونتائج التحاليل متاحة للمراجعين المسجلين والمشتركين فقط.",
                    onAction = onRequireAuth
                )
            }
        }
        return
    }

    val patient = uiState.activePatient ?: return
    var subTab by remember { mutableStateOf(0) }
    var deliveryRx by remember { mutableStateOf<PrescriptionWithItems?>(null) }

    val myPrescriptions = uiState.prescriptions.filter { it.prescription.patientId == patient.id }
    val myLabs = uiState.labs.filter { it.patientId == patient.id }.sortedByDescending { it.dateStr }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(title = "السجل الطبي والوصفات", subtitle = "محدّث تلقائياً بعد كل مراجعة طبية")
        }
        item {
            TabRow(selectedTabIndex = subTab, containerColor = MaterialTheme.colorScheme.surface) {
                Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("الوصفات (${myPrescriptions.size})") })
                Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("التحاليل (${myLabs.size})") })
            }
        }

        if (subTab == 0) {
            if (myPrescriptions.isEmpty()) {
                item {
                    EmptyStateCard(Icons.Rounded.Medication, "لا توجد وصفات بعد", "عند إنهاء الطبيب للمراجعة ستظهر وصفتك هنا فوراً.")
                }
            } else {
                items(myPrescriptions, key = { it.prescription.id }) { rxWithItems ->
                    val rx = rxWithItems.prescription
                    val doc = uiState.doctorById(rx.doctorId)
                    val total = rxWithItems.items.sumOf { it.price }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth().testTag("pat_rx_card_${rx.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                QueueBadgeCircle(rx.queueNumber, sizeDp = 48)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(doc?.fullName ?: "الطبيب", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        RxStatusPill(rx.fulfillmentStatus)
                                    }
                                    LtrText("${rx.createdDate} • ${total.toPriceIqd()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            rxWithItems.items.forEach { item ->
                                Text("• ${item.drugName} — ${item.dose} | ${item.frequency} | ${item.duration}", style = MaterialTheme.typography.bodySmall)
                            }
                            FulfillmentStepper(rx.fulfillmentStatus)
                            if (!rx.isDeliveryRequested) {
                                CompactPrimaryButton(
                                    text = "إرسال الوصفة للصيدلية للتوصيل",
                                    icon = Icons.Rounded.LocalShipping,
                                    onClick = { deliveryRx = rxWithItems },
                                    modifier = Modifier.fillMaxWidth().testTag("pat_send_rx_${rx.id}")
                                )
                            } else {
                                Text("عنوان التوصيل: ${rx.deliveryAddress}", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                            }
                        }
                    }
                }
            }
        } else {
            if (myLabs.isEmpty()) {
                item {
                    EmptyStateCard(Icons.Rounded.Science, "لا توجد تحاليل مسجلة", "ستظهر هنا جميع نتائج تحاليلك ومرفقات العيادة.")
                }
            } else {
                items(myLabs, key = { it.id }) { lab ->
                    val (bg, fg) = when (lab.statusFlag) {
                        "مرتفع" -> CoralContainer to CoralOnContainer
                        "منخفض" -> AmberContainer to AmberOnContainer
                        else -> EmeraldContainer to EmeraldOnContainer
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lab.testName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                LtrText("${lab.dateStr} • المعدل الطبيعي: ${lab.referenceRange}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LtrText("${lab.valueStr} ${lab.unit}", style = MaterialTheme.typography.titleMedium, color = TealPrimary, fontWeight = FontWeight.Bold)
                                StatusPill(lab.statusFlag, bg, fg)
                            }
                        }
                    }
                }
            }
        }
    }

    deliveryRx?.let { rx ->
        DeliveryAddressDialog(
            title = "إرسال الوصفة #${rx.prescription.queueNumber} للتوصيل",
            defaultAddress = patient.address,
            onDismiss = { deliveryRx = null },
            onConfirm = { addr, note ->
                onSendRxForDelivery(rx, addr, note)
                deliveryRx = null
            }
        )
    }
}

@Composable
fun PatientPharmacyTab(
    uiState: ClinicUiState,
    isLoggedIn: Boolean,
    onRequireAuth: () -> Unit,
    onOrderDrug: (CatalogDrugEntity, String) -> Unit,
    onSendRxForDelivery: (PrescriptionWithItems, String, String) -> Unit
) {
    val patient = uiState.activePatient
    val myOrders = if (isLoggedIn && patient != null) {
        uiState.pharmacyOrders.filter { it.patientId == patient.id }
    } else emptyList()
    val unshippedRx = if (isLoggedIn && patient != null) {
        uiState.prescriptions.filter { it.prescription.patientId == patient.id && !it.prescription.isDeliveryRequested }
    } else emptyList()

    var orderingDrug by remember { mutableStateOf<CatalogDrugEntity?>(null) }
    var deliveryRx by remember { mutableStateOf<PrescriptionWithItems?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(
                title = "الصيدلية والتوصيل",
                subtitle = "الأسعار بالدينار العراقي (د.ع) • تتبع: تم الاستلام ← قيد التجهيز ← في الطريق"
            )
        }

        if (!isLoggedIn) {
            item {
                SubscriptionPromptCard(
                    title = "سجّل الدخول لطلب التوصيل",
                    message = "يمكنك تصفح الأدوية والأسعار بحرية، وسجّل الدخول لإرسال الوصفات وتتبع طلبات التوصيل.",
                    onAction = onRequireAuth
                )
            }
        }

        if (myOrders.isNotEmpty()) {
            item { Text("متابعة طلباتي الحالية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(myOrders, key = { it.id }) { ord ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth().testTag("pat_order_card_${ord.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ord.itemsSummary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            RxStatusPill(ord.status)
                        }
                        Text("العنوان: ${ord.deliveryAddress}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LtrText(ord.totalPrice.toPriceIqd(), style = MaterialTheme.typography.labelLarge, color = TealPrimary, fontWeight = FontWeight.Bold)
                        FulfillmentStepper(ord.status)
                    }
                }
            }
        }

        if (unshippedRx.isNotEmpty()) {
            item { Text("وصفات جاهزة لإرسالها للتوصيل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            items(unshippedRx, key = { it.prescription.id }) { rx ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("وصفة رقم #${rx.prescription.queueNumber} (${rx.items.size} أدوية)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(rx.items.joinToString("، ") { it.drugName }, style = MaterialTheme.typography.bodySmall)
                        CompactPrimaryButton(
                            text = "طلب توصيل الوصفة",
                            icon = Icons.Rounded.LocalShipping,
                            onClick = { deliveryRx = rx },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item {
            SectionTitle(title = "الأدوية والمكملات المتوفرة", subtitle = "أسعار إرشادية بالدينار العراقي (د.ع)")
        }
        items(uiState.catalogDrugs, key = { it.id }) { drug ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(drug.brandName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${drug.form} • ${drug.defaultInstructions}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LtrText(drug.price.toPriceIqd(), style = MaterialTheme.typography.labelLarge, color = TealPrimary, fontWeight = FontWeight.Bold)
                    }
                    CompactPrimaryButton(
                        text = "اطلب",
                        icon = Icons.Rounded.ShoppingBag,
                        onClick = {
                            if (isLoggedIn) orderingDrug = drug else onRequireAuth()
                        }
                    )
                }
            }
        }
    }

    orderingDrug?.let { drug ->
        DeliveryAddressDialog(
            title = "طلب توصيل: ${drug.brandName}",
            defaultAddress = patient?.address ?: "ذي قار، الناصرية - سوق الشيوخ",
            onDismiss = { orderingDrug = null },
            onConfirm = { addr, _ ->
                onOrderDrug(drug, addr)
                orderingDrug = null
            }
        )
    }

    deliveryRx?.let { rx ->
        DeliveryAddressDialog(
            title = "إرسال الوصفة #${rx.prescription.queueNumber} للتوصيل",
            defaultAddress = patient?.address ?: "ذي قار، الناصرية - سوق الشيوخ",
            onDismiss = { deliveryRx = null },
            onConfirm = { addr, note ->
                onSendRxForDelivery(rx, addr, note)
                deliveryRx = null
            }
        )
    }
}

@Composable
private fun DeliveryAddressDialog(
    title: String,
    defaultAddress: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var address by remember { mutableStateOf(defaultAddress) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("المحافظة وعنوان التوصيل") }, modifier = Modifier.fillMaxWidth().testTag("delivery_address_input"))
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("ملاحظات للمندوب أو الصيدلي (اختياري)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(address, note) },
                modifier = Modifier.testTag("delivery_confirm_btn")
            ) {
                Text("تأكيد وإرسال للصيدلية")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
