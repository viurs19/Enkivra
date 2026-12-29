package com.example.ui.screens.doctor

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
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.RxFulfillmentStatus
import com.example.data.model.toPriceIqd
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FulfillmentStepper
import com.example.ui.components.LtrText
import com.example.ui.components.QueueBadgeCircle
import com.example.ui.components.RxStatusPill
import com.example.ui.components.SectionTitle
import com.example.ui.state.ClinicUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.TealPrimary

@Composable
fun PharmacyQueueTab(
    uiState: ClinicUiState,
    onUpdateRxStatus: (String, RxFulfillmentStatus) -> Unit,
    onUpdateOrderStatus: (String, RxFulfillmentStatus) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(
                title = "قائمة الصيدلية (Pharmacy Queue)",
                subtitle = "الوصفات الواردة من العيادة وحالات التجهيز والتوصيل"
            )
        }

        if (uiState.prescriptions.isEmpty()) {
            item {
                EmptyStateCard(
                    Icons.Rounded.LocalPharmacy,
                    "لا توجد وصفات في قائمة الصيدلية",
                    "عند إنهاء مراجعة المريض من محرر الوصفة (Rx) ستظهر هنا فوراً."
                )
            }
        } else {
            items(uiState.prescriptions, key = { it.prescription.id }) { rxWithItems ->
                val rx = rxWithItems.prescription
                val patient = uiState.patientById(rx.patientId)
                val total = rxWithItems.items.sumOf { it.price }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth().testTag("pharmacy_rx_card_${rx.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QueueBadgeCircle(rx.queueNumber)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(patient?.fullName ?: "مريض", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    RxStatusPill(rx.fulfillmentStatus)
                                }
                                LtrText("${rx.createdDate} • ${total.toPriceIqd()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            rxWithItems.items.forEach { item ->
                                Text(
                                    text = "• ${item.drugName} — ${item.dose} (${item.frequency})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        if (rx.notes.isNotBlank()) {
                            Text("ملاحظات الطبيب: ${rx.notes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        FulfillmentStepper(rx.fulfillmentStatus)
                        HorizontalDivider(color = BorderHairline)

                        Text("تحديث حالة الصرف:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        androidx.compose.foundation.lazy.LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(
                                listOf(
                                    RxFulfillmentStatus.RECEIVED,
                                    RxFulfillmentStatus.PREPARING,
                                    RxFulfillmentStatus.ON_THE_WAY,
                                    RxFulfillmentStatus.DISPENSED
                                )
                            ) { st ->
                                val active = rx.fulfillmentStatus == st.name
                                Surface(
                                    color = if (active) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onUpdateRxStatus(rx.id, st) }
                                        .testTag("rx_status_btn_${rx.id}_${st.name}")
                                ) {
                                    Text(
                                        text = st.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.pharmacyOrders.isNotEmpty()) {
            item {
                SectionTitle(title = "طلبات التوصيل المباشرة", subtitle = "الطلبات المرسلة من بوابة المريض")
            }
            items(uiState.pharmacyOrders, key = { it.id }) { order ->
                val patient = uiState.patientById(order.patientId)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(patient?.fullName ?: "مريض", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            RxStatusPill(order.status)
                        }
                        Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall)
                        Text("العنوان: ${order.deliveryAddress}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LtrText(order.totalPrice.toPriceIqd(), style = MaterialTheme.typography.labelLarge, color = TealPrimary, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(RxFulfillmentStatus.RECEIVED, RxFulfillmentStatus.PREPARING, RxFulfillmentStatus.ON_THE_WAY).forEach { st ->
                                val active = order.status == st.name
                                Surface(
                                    color = if (active) TealPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onUpdateOrderStatus(order.id, st) }
                                ) {
                                    Text(
                                        text = st.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
