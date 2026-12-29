package com.example.data.repository

import com.example.data.local.ClinicDao
import com.example.data.local.SeedData
import com.example.data.model.AppSettingEntity
import com.example.data.model.AppointmentEntity
import com.example.data.model.CatalogDrugEntity
import com.example.data.model.DoctorEntity
import com.example.data.model.LabResultEntity
import com.example.data.model.PatientEntity
import com.example.data.model.PharmacyOrderEntity
import com.example.data.model.PrescriptionEntity
import com.example.data.model.PrescriptionItemEntity
import com.example.data.model.SecretaryEntity
import com.example.data.model.VisitRecordEntity
import kotlinx.coroutines.flow.Flow

class ClinicRepository(private val dao: ClinicDao) {

    val doctors: Flow<List<DoctorEntity>> = dao.observeDoctors()
    val secretaries: Flow<List<SecretaryEntity>> = dao.observeSecretaries()
    val patients: Flow<List<PatientEntity>> = dao.observePatients()
    val visits: Flow<List<VisitRecordEntity>> = dao.observeVisits()
    val labs: Flow<List<LabResultEntity>> = dao.observeLabs()
    val appointments: Flow<List<AppointmentEntity>> = dao.observeAppointments()
    val catalogDrugs: Flow<List<CatalogDrugEntity>> = dao.observeCatalogDrugs()
    val prescriptions: Flow<List<PrescriptionEntity>> = dao.observePrescriptions()
    val prescriptionItems: Flow<List<PrescriptionItemEntity>> = dao.observePrescriptionItems()
    val pharmacyOrders: Flow<List<PharmacyOrderEntity>> = dao.observePharmacyOrders()
    val settings: Flow<List<AppSettingEntity>> = dao.observeSettings()

    suspend fun ensureSeeded() {
        if (dao.countDoctors() == 0) {
            dao.upsertDoctors(SeedData.doctors)
            dao.upsertSecretaries(SeedData.secretaries)
            dao.upsertPatients(SeedData.patients)
            dao.upsertVisits(SeedData.visits)
            dao.upsertLabs(SeedData.labs)
            dao.upsertCatalogDrugs(SeedData.catalogDrugs)
            dao.upsertAppointments(SeedData.appointments)
            dao.upsertPrescriptions(SeedData.prescriptions)
            dao.upsertPrescriptionItems(SeedData.prescriptionItems)
            dao.upsertPharmacyOrders(SeedData.pharmacyOrders)
            dao.setSettings(SeedData.defaultSettings)
        }
    }

    suspend fun setSetting(key: String, value: String) {
        dao.setSetting(AppSettingEntity(key, value))
    }

    suspend fun upsertDoctor(doctor: DoctorEntity) = dao.upsertDoctor(doctor)

    suspend fun upsertPatient(patient: PatientEntity) = dao.upsertPatient(patient)

    suspend fun upsertAppointment(appointment: AppointmentEntity) = dao.upsertAppointment(appointment)

    suspend fun upsertVisit(visit: VisitRecordEntity) = dao.upsertVisit(visit)

    suspend fun upsertLab(lab: LabResultEntity) = dao.upsertLab(lab)

    suspend fun savePrescriptionWithItems(
        prescription: PrescriptionEntity,
        items: List<PrescriptionItemEntity>
    ) {
        dao.upsertPrescription(prescription)
        dao.upsertPrescriptionItems(items)
    }

    suspend fun upsertPrescription(prescription: PrescriptionEntity) =
        dao.upsertPrescription(prescription)

    suspend fun upsertPharmacyOrder(order: PharmacyOrderEntity) = dao.upsertPharmacyOrder(order)
}
