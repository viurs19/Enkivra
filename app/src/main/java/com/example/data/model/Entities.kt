package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "doctors")
data class DoctorEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val phoneOrEmail: String,
    val password: String,
    val specialty: String,
    val clinicName: String,
    val clinicAddress: String,
    val bookingPhone: String,
    val workHours: String,
    val consultationFee: Double,
    val licenseImageUri: String,
    val licenseStatus: String,
    val pinCode: String,
    val clinicLinkCode: String,
    val clinicLinkActive: Boolean = true,
    val isPrimary: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "secretaries")
data class SecretaryEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val phone: String = "",
    val password: String,
    val doctorId: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val phone: String,
    val password: String = "1234",
    val address: String = "ذي قار، الناصرية - سوق الشيوخ",
    val age: Int,
    val gender: String,
    val bloodType: String,
    val chronicConditions: String,
    val allergies: String,
    val surgeries: String,
    val currentMeds: String,
    val familyHistory: String,
    val shareConsentWithDoctor: Boolean = true,
    val selectedDoctorId: String = "doc_1",
    val isSubscribed: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "visit_records")
data class VisitRecordEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val doctorId: String,
    val dateStr: String,
    val complaint: String,
    val summaryNotes: String,
    val diagnosisTag: String
)

@Entity(tableName = "lab_results")
data class LabResultEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val testName: String,
    val valueStr: String,
    val numericValue: Float,
    val unit: String,
    val referenceRange: String,
    val dateStr: String,
    val statusFlag: String, // طبيعي / مرتفع / منخفض
    val imageUri: String = ""
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val doctorId: String,
    val requestedDate: String,
    val requestedTime: String,
    val bookingType: String,
    val depositPaid: Double,
    val status: String,
    val queueNumber: Int?,
    val estimatedTime: String?,
    val reason: String,
    val operationalNote: String = "",
    val attachmentUrisCsv: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "catalog_drugs")
data class CatalogDrugEntity(
    @PrimaryKey val id: String,
    val brandName: String,
    val genericName: String,
    val form: String,
    val defaultDose: String,
    val defaultFrequency: String,
    val defaultDuration: String,
    val defaultInstructions: String,
    val price: Double
)

@Entity(tableName = "prescriptions")
data class PrescriptionEntity(
    @PrimaryKey val id: String,
    val appointmentId: String,
    val patientId: String,
    val doctorId: String,
    val queueNumber: Int,
    val createdDate: String,
    val notes: String,
    val fulfillmentStatus: String,
    val isDeliveryRequested: Boolean = false,
    val deliveryAddress: String = "",
    val pharmacistNote: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prescription_items")
data class PrescriptionItemEntity(
    @PrimaryKey val id: String,
    val prescriptionId: String,
    val drugName: String,
    val form: String,
    val dose: String,
    val frequency: String,
    val duration: String,
    val instructions: String,
    val price: Double
)

@Entity(tableName = "pharmacy_orders")
data class PharmacyOrderEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val prescriptionId: String?,
    val itemsSummary: String,
    val totalPrice: Double,
    val deliveryAddress: String,
    val status: String,
    val createdDate: String,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val key: String,
    val value: String
)

data class RxDraftItem(
    val id: String,
    val drugName: String,
    val form: String,
    val dose: String,
    val frequency: String,
    val duration: String,
    val instructions: String,
    val price: Double
)

data class PrescriptionWithItems(
    val prescription: PrescriptionEntity,
    val items: List<PrescriptionItemEntity>
)
