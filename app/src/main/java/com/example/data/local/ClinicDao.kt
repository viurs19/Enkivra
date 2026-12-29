package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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

@Dao
interface ClinicDao {

    // Doctors
    @Query("SELECT * FROM doctors ORDER BY isPrimary DESC, fullName ASC")
    fun observeDoctors(): Flow<List<DoctorEntity>>

    @Query("SELECT COUNT(*) FROM doctors")
    suspend fun countDoctors(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDoctor(doctor: DoctorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDoctors(doctors: List<DoctorEntity>)

    // Secretaries
    @Query("SELECT * FROM secretaries")
    fun observeSecretaries(): Flow<List<SecretaryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSecretaries(secretaries: List<SecretaryEntity>)

    // Patients
    @Query("SELECT * FROM patients ORDER BY fullName ASC")
    fun observePatients(): Flow<List<PatientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPatient(patient: PatientEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPatients(patients: List<PatientEntity>)

    // Visit records
    @Query("SELECT * FROM visit_records ORDER BY dateStr DESC")
    fun observeVisits(): Flow<List<VisitRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVisits(visits: List<VisitRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVisit(visit: VisitRecordEntity)

    // Lab results
    @Query("SELECT * FROM lab_results ORDER BY dateStr ASC")
    fun observeLabs(): Flow<List<LabResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLabs(labs: List<LabResultEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLab(lab: LabResultEntity)

    // Appointments
    @Query("SELECT * FROM appointments ORDER BY CASE WHEN queueNumber IS NULL THEN 999 ELSE queueNumber END ASC, updatedAt DESC")
    fun observeAppointments(): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppointment(appointment: AppointmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppointments(appointments: List<AppointmentEntity>)

    @Update
    suspend fun updateAppointment(appointment: AppointmentEntity)

    // Catalog drugs
    @Query("SELECT * FROM catalog_drugs ORDER BY brandName ASC")
    fun observeCatalogDrugs(): Flow<List<CatalogDrugEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalogDrugs(drugs: List<CatalogDrugEntity>)

    // Prescriptions
    @Query("SELECT * FROM prescriptions ORDER BY updatedAt DESC")
    fun observePrescriptions(): Flow<List<PrescriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrescription(prescription: PrescriptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrescriptions(prescriptions: List<PrescriptionEntity>)

    // Prescription items
    @Query("SELECT * FROM prescription_items")
    fun observePrescriptionItems(): Flow<List<PrescriptionItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrescriptionItems(items: List<PrescriptionItemEntity>)

    // Pharmacy orders
    @Query("SELECT * FROM pharmacy_orders ORDER BY updatedAt DESC")
    fun observePharmacyOrders(): Flow<List<PharmacyOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPharmacyOrder(order: PharmacyOrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPharmacyOrders(orders: List<PharmacyOrderEntity>)

    // App settings (session, role, day note, active user ids)
    @Query("SELECT * FROM app_settings")
    fun observeSettings(): Flow<List<AppSettingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: AppSettingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSettings(settings: List<AppSettingEntity>)
}
