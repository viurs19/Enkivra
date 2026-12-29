package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        DoctorEntity::class,
        SecretaryEntity::class,
        PatientEntity::class,
        VisitRecordEntity::class,
        LabResultEntity::class,
        AppointmentEntity::class,
        CatalogDrugEntity::class,
        PrescriptionEntity::class,
        PrescriptionItemEntity::class,
        PharmacyOrderEntity::class,
        AppSettingEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ClinicDatabase : RoomDatabase() {
    abstract fun clinicDao(): ClinicDao

    companion object {
        @Volatile
        private var INSTANCE: ClinicDatabase? = null

        fun getInstance(context: Context): ClinicDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClinicDatabase::class.java,
                    "shifa_clinic_mvp.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
