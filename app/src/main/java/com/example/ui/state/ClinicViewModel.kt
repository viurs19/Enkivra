package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ClinicDatabase
import com.example.data.local.SeedData
import com.example.data.model.AppointmentEntity
import com.example.data.model.AppointmentStatus
import com.example.data.model.BookingType
import com.example.data.model.CatalogDrugEntity
import com.example.data.model.DoctorEntity
import com.example.data.model.LabResultEntity
import com.example.data.model.LicenseStatus
import com.example.data.model.PatientEntity
import com.example.data.model.PharmacyOrderEntity
import com.example.data.model.PrescriptionEntity
import com.example.data.model.PrescriptionItemEntity
import com.example.data.model.PrescriptionWithItems
import com.example.data.model.RxDraftItem
import com.example.data.model.RxFulfillmentStatus
import com.example.data.model.SecretaryEntity
import com.example.data.model.UserRole
import com.example.data.model.VisitRecordEntity
import com.example.data.model.normalizeIraqiPhone
import com.example.data.model.toWesternDigits
import com.example.data.repository.ClinicRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

data class ClinicUiState(
    val isLoading: Boolean = true,
    val currentRole: UserRole = UserRole.ROLE_SELECT,
    val doctors: List<DoctorEntity> = emptyList(),
    val secretaries: List<SecretaryEntity> = emptyList(),
    val patients: List<PatientEntity> = emptyList(),
    val visits: List<VisitRecordEntity> = emptyList(),
    val labs: List<LabResultEntity> = emptyList(),
    val appointments: List<AppointmentEntity> = emptyList(),
    val catalogDrugs: List<CatalogDrugEntity> = emptyList(),
    val prescriptions: List<PrescriptionWithItems> = emptyList(),
    val pharmacyOrders: List<PharmacyOrderEntity> = emptyList(),
    val doctorLoggedIn: Boolean = false,
    val activeDoctorId: String = "doc_1",
    val doctorPinLocked: Boolean = false,
    val secretaryLoggedIn: Boolean = false,
    val activeSecretaryId: String = "sec_1",
    val patientLoggedIn: Boolean = false,
    val activePatientId: String = "pat_1",
    val dayDoctorNote: String = "",
    val activeRxAppointmentId: String? = null,
    val rxDraftItems: List<RxDraftItem> = emptyList(),
    val rxGeneralNotes: String = ""
) {
    val activeDoctor: DoctorEntity? get() = doctors.find { it.id == activeDoctorId } ?: doctors.firstOrNull()
    val activeSecretary: SecretaryEntity? get() = secretaries.find { it.id == activeSecretaryId } ?: secretaries.firstOrNull()
    val activePatient: PatientEntity? get() = patients.find { it.id == activePatientId } ?: patients.firstOrNull()

    fun patientById(id: String): PatientEntity? = patients.find { it.id == id }
    fun doctorById(id: String): DoctorEntity? = doctors.find { it.id == id }
    fun appointmentById(id: String): AppointmentEntity? = appointments.find { it.id == id }

    val primaryClinicDoctor: DoctorEntity?
        get() = activeSecretary?.let { sec -> doctors.find { it.id == sec.doctorId } } ?: activeDoctor
}

private data class BaseDataBundle(
    val doctors: List<DoctorEntity>,
    val secretaries: List<SecretaryEntity>,
    val patients: List<PatientEntity>,
    val visits: List<VisitRecordEntity>,
    val labs: List<LabResultEntity>
)

private data class OpsDataBundle(
    val appointments: List<AppointmentEntity>,
    val drugs: List<CatalogDrugEntity>,
    val prescriptions: List<PrescriptionEntity>,
    val prescriptionItems: List<PrescriptionItemEntity>,
    val orders: List<PharmacyOrderEntity>,
    val settings: Map<String, String>
)

class ClinicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ClinicRepository(ClinicDatabase.getInstance(application).clinicDao())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _activeRxAppointmentId = MutableStateFlow<String?>(null)
    private val _rxDraftItems = MutableStateFlow<List<RxDraftItem>>(emptyList())
    private val _rxGeneralNotes = MutableStateFlow("")

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val baseFlow = combine(
        repository.doctors,
        repository.secretaries,
        repository.patients,
        repository.visits,
        repository.labs
    ) { docs, secs, pats, vis, lbs ->
        BaseDataBundle(docs, secs, pats, vis, lbs)
    }

    private val opsFlow = combine(
        combine(repository.appointments, repository.catalogDrugs, repository.prescriptions) { a, d, p -> Triple(a, d, p) },
        combine(repository.prescriptionItems, repository.pharmacyOrders, repository.settings) { pi, po, st -> Triple(pi, po, st) }
    ) { left, right ->
        val settingsMap = right.third.associate { it.key to it.value }
        OpsDataBundle(
            appointments = left.first,
            drugs = left.second,
            prescriptions = left.third,
            prescriptionItems = right.first,
            orders = right.second,
            settings = settingsMap
        )
    }

    val uiState: StateFlow<ClinicUiState> = combine(
        baseFlow,
        opsFlow,
        _activeRxAppointmentId,
        _rxDraftItems,
        _rxGeneralNotes
    ) { base, ops, rxAptId, draftItems, rxNotes ->
        val itemsByRx = ops.prescriptionItems.groupBy { it.prescriptionId }
        val fullRxList = ops.prescriptions.map { rx ->
            PrescriptionWithItems(rx, itemsByRx[rx.id].orEmpty())
        }
        val role = ops.settings[SeedData.KEY_CURRENT_ROLE]
            ?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
            ?: UserRole.ROLE_SELECT

        ClinicUiState(
            isLoading = base.doctors.isEmpty(),
            currentRole = role,
            doctors = base.doctors,
            secretaries = base.secretaries,
            patients = base.patients,
            visits = base.visits,
            labs = base.labs,
            appointments = ops.appointments,
            catalogDrugs = ops.drugs,
            prescriptions = fullRxList,
            pharmacyOrders = ops.orders,
            doctorLoggedIn = ops.settings[SeedData.KEY_DOCTOR_LOGGED_IN]?.toBooleanStrictOrNull() ?: false,
            activeDoctorId = ops.settings[SeedData.KEY_DOCTOR_ID] ?: base.doctors.firstOrNull()?.id ?: "doc_1",
            doctorPinLocked = ops.settings[SeedData.KEY_DOCTOR_PIN_LOCKED]?.toBooleanStrictOrNull() ?: false,
            secretaryLoggedIn = ops.settings[SeedData.KEY_SECRETARY_LOGGED_IN]?.toBooleanStrictOrNull() ?: false,
            activeSecretaryId = ops.settings[SeedData.KEY_SECRETARY_ID] ?: "sec_1",
            patientLoggedIn = ops.settings[SeedData.KEY_PATIENT_LOGGED_IN]?.toBooleanStrictOrNull() ?: false,
            activePatientId = ops.settings[SeedData.KEY_PATIENT_ID] ?: "pat_1",
            dayDoctorNote = ops.settings[SeedData.KEY_DAY_DOCTOR_NOTE] ?: "",
            activeRxAppointmentId = rxAptId,
            rxDraftItems = draftItems,
            rxGeneralNotes = rxNotes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ClinicUiState()
    )

    private fun toast(msg: String) {
        _events.tryEmit(msg)
    }

    // --- Role Navigation ---
    fun selectRole(role: UserRole) {
        viewModelScope.launch {
            repository.setSetting(SeedData.KEY_CURRENT_ROLE, role.name)
            if (role != UserRole.DOCTOR) {
                _activeRxAppointmentId.value = null
            }
        }
    }

    fun returnToEntryScreen() {
        viewModelScope.launch {
            _activeRxAppointmentId.value = null
            repository.setSetting(SeedData.KEY_CURRENT_ROLE, UserRole.ROLE_SELECT.name)
        }
    }

    // --- Doctor Auth, Registration & PIN Lock ---
    fun loginDoctor(phoneOrEmail: String, password: String): Boolean {
        val raw = phoneOrEmail.trim()
        val normalizedPhone = raw.normalizeIraqiPhone()
        val match = uiState.value.doctors.find { doc ->
            val docNorm = doc.phoneOrEmail.normalizeIraqiPhone()
            val bookingNorm = doc.bookingPhone.normalizeIraqiPhone()
            val idMatches = doc.phoneOrEmail.equals(raw, ignoreCase = true) ||
                (normalizedPhone.length >= 10 && (docNorm == normalizedPhone || bookingNorm == normalizedPhone))
            idMatches && doc.password == password.trim()
        }
        return if (match != null) {
            viewModelScope.launch {
                repository.setSetting(SeedData.KEY_DOCTOR_ID, match.id)
                repository.setSetting(SeedData.KEY_DOCTOR_LOGGED_IN, "true")
                repository.setSetting(SeedData.KEY_DOCTOR_PIN_LOCKED, "false")
            }
            toast("أهلاً بك ${match.fullName}")
            true
        } else {
            toast("بيانات الدخول غير صحيحة. جرّب: 07801234567 / 1234")
            false
        }
    }

    fun registerDoctor(
        fullName: String,
        phoneOrEmail: String,
        password: String,
        specialty: String,
        clinicAddress: String,
        licenseImageUri: String,
        pinCode: String
    ) {
        if (fullName.isBlank() || phoneOrEmail.isBlank() || password.isBlank() || specialty.isBlank()) {
            toast("يرجى إكمال جميع الحقول المطلوبة للتسجيل")
            return
        }
        val newId = "doc_${UUID.randomUUID().toString().take(6)}"
        val code = "SHF-${Random.nextInt(1000, 9999)}"
        val normalizedContact = if (phoneOrEmail.contains("@")) phoneOrEmail.trim() else phoneOrEmail.normalizeIraqiPhone()
        val doc = DoctorEntity(
            id = newId,
            fullName = if (fullName.startsWith("د.")) fullName.trim() else "د. ${fullName.trim()}",
            phoneOrEmail = normalizedContact,
            password = password.trim(),
            specialty = specialty.trim(),
            clinicName = "عيادة ${fullName.trim()}",
            clinicAddress = clinicAddress.ifBlank { "العراق" },
            bookingPhone = if (normalizedContact.startsWith("07")) normalizedContact else "07800000000",
            workHours = "السبت - الخميس: 04:00 عصراً - 09:00 مساءً",
            consultationFee = 25000.0,
            licenseImageUri = licenseImageUri,
            licenseStatus = LicenseStatus.UNDER_REVIEW.name,
            pinCode = pinCode.toWesternDigits().filter { it.isDigit() }.take(4).ifBlank { "1234" },
            clinicLinkCode = code,
            clinicLinkActive = true,
            isPrimary = false
        )
        viewModelScope.launch {
            repository.upsertDoctor(doc)
            repository.setSetting(SeedData.KEY_DOCTOR_ID, doc.id)
            repository.setSetting(SeedData.KEY_DOCTOR_LOGGED_IN, "true")
            repository.setSetting(SeedData.KEY_DOCTOR_PIN_LOCKED, "false")
            toast("تم إنشاء حساب الطبيب وحالة الترخيص: قيد المراجعة")
        }
    }

    fun logoutDoctor() {
        viewModelScope.launch {
            repository.setSetting(SeedData.KEY_DOCTOR_LOGGED_IN, "false")
            repository.setSetting(SeedData.KEY_DOCTOR_PIN_LOCKED, "false")
            repository.setSetting(SeedData.KEY_CURRENT_ROLE, UserRole.ROLE_SELECT.name)
            _activeRxAppointmentId.value = null
            toast("تم تسجيل الخروج بنجاح")
        }
    }

    fun lockDoctorPin() {
        viewModelScope.launch {
            repository.setSetting(SeedData.KEY_DOCTOR_PIN_LOCKED, "true")
        }
    }

    fun unlockDoctorPin(pin: String): Boolean {
        val expected = uiState.value.activeDoctor?.pinCode ?: "1234"
        return if (pin.toWesternDigits() == expected) {
            viewModelScope.launch { repository.setSetting(SeedData.KEY_DOCTOR_PIN_LOCKED, "false") }
            toast("تم فتح قفل الحساب")
            true
        } else {
            toast("رمز PIN غير صحيح")
            false
        }
    }

    fun updateDoctorPin(newPin: String) {
        val clean = newPin.toWesternDigits().filter { it.isDigit() }
        if (clean.length != 4) {
            toast("يجب أن يتكون رمز PIN من 4 أرقام")
            return
        }
        val doc = uiState.value.activeDoctor ?: return
        viewModelScope.launch {
            repository.upsertDoctor(doc.copy(pinCode = clean, updatedAt = System.currentTimeMillis()))
            toast("تم تحديث رمز PIN إلى $clean")
        }
    }

    // --- Clinic Link Code Management (Doctor) ---
    fun rotateClinicLinkCode() {
        val doc = uiState.value.activeDoctor ?: return
        val newCode = "SHF-${Random.nextInt(1000, 9999)}"
        viewModelScope.launch {
            repository.upsertDoctor(
                doc.copy(
                    clinicLinkCode = newCode,
                    clinicLinkActive = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم تحديث رمز ربط العيادة: $newCode")
        }
    }

    fun revokeClinicLinkCode() {
        val doc = uiState.value.activeDoctor ?: return
        viewModelScope.launch {
            repository.upsertDoctor(
                doc.copy(clinicLinkActive = false, updatedAt = System.currentTimeMillis())
            )
            toast("تم إيقاف رمز ربط العيادة")
        }
    }

    fun activateClinicLinkCode() {
        val doc = uiState.value.activeDoctor ?: return
        val code = if (doc.clinicLinkCode.isBlank()) "SHF-${Random.nextInt(1000, 9999)}" else doc.clinicLinkCode
        viewModelScope.launch {
            repository.upsertDoctor(
                doc.copy(
                    clinicLinkCode = code,
                    clinicLinkActive = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم إعادة تفعيل الرمز: $code")
        }
    }

    // --- Doctor Queue Actions ---
    fun callPatientToRx(appointmentId: String) {
        val apt = uiState.value.appointmentById(appointmentId) ?: return
        viewModelScope.launch {
            val nextQueue = apt.queueNumber ?: nextQueueNumberForDoctor(apt.doctorId)
            repository.upsertAppointment(
                apt.copy(
                    status = AppointmentStatus.CALLED.name,
                    queueNumber = nextQueue,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _activeRxAppointmentId.value = appointmentId
            _rxDraftItems.value = emptyList()
            _rxGeneralNotes.value = ""
            val name = uiState.value.patientById(apt.patientId)?.fullName ?: "المراجع"
            toast("تم استدعاء $name (دور #$nextQueue)")
        }
    }

    fun closeRxComposer() {
        _activeRxAppointmentId.value = null
        _rxDraftItems.value = emptyList()
        _rxGeneralNotes.value = ""
    }

    fun delayAppointment(appointmentId: String) {
        val apt = uiState.value.appointmentById(appointmentId) ?: return
        viewModelScope.launch {
            repository.upsertAppointment(
                apt.copy(
                    status = AppointmentStatus.DELAYED.name,
                    estimatedTime = "تأجيل 20 دقيقة",
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم تأجيل الموعد وإبلاغ الطابور")
        }
    }

    fun rejectAppointment(appointmentId: String, reasonNote: String = "رفض / عدم حضور") {
        val apt = uiState.value.appointmentById(appointmentId) ?: return
        viewModelScope.launch {
            val mergedNote = if (apt.operationalNote.isBlank()) reasonNote else "${apt.operationalNote}\n$reasonNote"
            repository.upsertAppointment(
                apt.copy(
                    status = AppointmentStatus.REJECTED.name,
                    operationalNote = mergedNote,
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم تحديث الحالة إلى: ملغي/مرفوض")
        }
    }

    // --- Rx Composer Actions ---
    fun addDrugToDraft(drug: CatalogDrugEntity) {
        if (_rxDraftItems.value.any { it.drugName == drug.brandName }) {
            toast("${drug.brandName} مضاف بالفعل للوصفة")
            return
        }
        val item = RxDraftItem(
            id = "draft_${UUID.randomUUID().toString().take(8)}",
            drugName = drug.brandName,
            form = drug.form,
            dose = drug.defaultDose,
            frequency = drug.defaultFrequency,
            duration = drug.defaultDuration,
            instructions = drug.defaultInstructions,
            price = drug.price
        )
        _rxDraftItems.value = _rxDraftItems.value + item
        toast("تمت إضافة ${drug.brandName}")
    }

    fun updateDraftItem(updated: RxDraftItem) {
        _rxDraftItems.value = _rxDraftItems.value.map { if (it.id == updated.id) updated else it }
        toast("تم تحديث تعليمات ${updated.drugName}")
    }

    fun removeDraftItem(draftId: String) {
        _rxDraftItems.value = _rxDraftItems.value.filterNot { it.id == draftId }
    }

    fun updateRxNotes(notes: String) {
        _rxGeneralNotes.value = notes
    }

    fun finishConsultationAndSendToPharmacy() {
        val aptId = _activeRxAppointmentId.value ?: return
        val apt = uiState.value.appointmentById(aptId) ?: return
        val drafts = _rxDraftItems.value
        if (drafts.isEmpty()) {
            toast("أضف دواءً واحداً على الأقل قبل إنهاء المراجعة")
            return
        }
        val rxId = "rx_${UUID.randomUUID().toString().take(8)}"
        val qNumber = apt.queueNumber ?: nextQueueNumberForDoctor(apt.doctorId)
        val rx = PrescriptionEntity(
            id = rxId,
            appointmentId = apt.id,
            patientId = apt.patientId,
            doctorId = apt.doctorId,
            queueNumber = qNumber,
            createdDate = "2026-12-25",
            notes = _rxGeneralNotes.value.trim().ifBlank { "الالتزام بالجرعات الموصوفة ومراجعة العيادة عند الحاجة." },
            fulfillmentStatus = RxFulfillmentStatus.RECEIVED.name,
            updatedAt = System.currentTimeMillis()
        )
        val rxItems = drafts.map {
            PrescriptionItemEntity(
                id = "rxi_${UUID.randomUUID().toString().take(8)}",
                prescriptionId = rxId,
                drugName = it.drugName,
                form = it.form,
                dose = it.dose,
                frequency = it.frequency,
                duration = it.duration,
                instructions = it.instructions,
                price = it.price
            )
        }
        val visit = VisitRecordEntity(
            id = "vis_${UUID.randomUUID().toString().take(8)}",
            patientId = apt.patientId,
            doctorId = apt.doctorId,
            dateStr = "2026-12-25",
            complaint = apt.reason,
            summaryNotes = "وصفة رقم $qNumber تضم ${drafts.size} أدوية. ${rx.notes}",
            diagnosisTag = "مراجعة مكتملة"
        )

        viewModelScope.launch {
            repository.savePrescriptionWithItems(rx, rxItems)
            repository.upsertVisit(visit)
            repository.upsertAppointment(
                apt.copy(
                    status = AppointmentStatus.PHARMACY_WAITING.name,
                    queueNumber = qNumber,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _activeRxAppointmentId.value = null
            _rxDraftItems.value = emptyList()
            _rxGeneralNotes.value = ""
            toast("تم إنهاء المراجعة وإرسال الوصفة للصيدلية (دور #$qNumber)")
        }
    }

    // --- Pharmacy Fulfillment Actions ---
    fun updatePrescriptionStatus(rxId: String, newStatus: RxFulfillmentStatus) {
        val rx = uiState.value.prescriptions.find { it.prescription.id == rxId }?.prescription ?: return
        viewModelScope.launch {
            val pharmacistNote = when (newStatus) {
                RxFulfillmentStatus.RECEIVED -> "تم استلام الوصفة في الصيدلية"
                RxFulfillmentStatus.PREPARING -> "الصيدلي يقوم بتجهيز الأدوية"
                RxFulfillmentStatus.ON_THE_WAY -> "الطلب في الطريق إلى عنوان المراجع"
                RxFulfillmentStatus.DISPENSED -> "تم صرف الوصفة بنجاح"
            }
            repository.upsertPrescription(
                rx.copy(
                    fulfillmentStatus = newStatus.name,
                    pharmacistNote = pharmacistNote,
                    updatedAt = System.currentTimeMillis()
                )
            )
            uiState.value.pharmacyOrders
                .filter { it.prescriptionId == rxId }
                .forEach { order ->
                    repository.upsertPharmacyOrder(
                        order.copy(status = newStatus.name, updatedAt = System.currentTimeMillis())
                    )
                }
            if (newStatus == RxFulfillmentStatus.DISPENSED) {
                val apt = uiState.value.appointmentById(rx.appointmentId)
                if (apt != null && apt.status == AppointmentStatus.PHARMACY_WAITING.name) {
                    repository.upsertAppointment(
                        apt.copy(status = AppointmentStatus.COMPLETED.name, updatedAt = System.currentTimeMillis())
                    )
                }
            }
            toast("تم تحديث الحالة: ${newStatus.labelAr}")
        }
    }

    fun updatePharmacyOrderStatus(orderId: String, newStatus: RxFulfillmentStatus) {
        val order = uiState.value.pharmacyOrders.find { it.id == orderId } ?: return
        viewModelScope.launch {
            repository.upsertPharmacyOrder(
                order.copy(status = newStatus.name, updatedAt = System.currentTimeMillis())
            )
            order.prescriptionId?.let { rxId ->
                val rx = uiState.value.prescriptions.find { it.prescription.id == rxId }?.prescription
                if (rx != null) {
                    repository.upsertPrescription(
                        rx.copy(fulfillmentStatus = newStatus.name, updatedAt = System.currentTimeMillis())
                    )
                }
            }
            toast("تم تحديث التوصيل: ${newStatus.labelAr}")
        }
    }

    // --- Secretary Auth & Actions ---
    fun loginSecretary(accountOrPhone: String, password: String, clinicCode: String): Boolean {
        val raw = accountOrPhone.trim()
        val norm = raw.normalizeIraqiPhone()
        val sec = uiState.value.secretaries.find { s ->
            val phoneMatch = norm.length >= 10 && s.phone.normalizeIraqiPhone() == norm
            val emailMatch = s.email.equals(raw, ignoreCase = true)
            (emailMatch || phoneMatch) && s.password == password.trim()
        }
        val doctor = uiState.value.doctors.find {
            it.clinicLinkCode.equals(clinicCode.trim(), ignoreCase = true) && it.clinicLinkActive
        }
        return when {
            sec == null -> {
                toast("بيانات السكرتير غير صحيحة (جرّب: 07815554433 / 1234)")
                false
            }
            doctor == null -> {
                toast("رمز ربط العيادة غير صالح أو موقوف من الطبيب")
                false
            }
            else -> {
                viewModelScope.launch {
                    repository.setSetting(SeedData.KEY_SECRETARY_ID, sec.id)
                    repository.setSetting(SeedData.KEY_SECRETARY_LOGGED_IN, "true")
                }
                toast("أهلاً بكِ ${sec.fullName}")
                true
            }
        }
    }

    fun logoutSecretary() {
        viewModelScope.launch {
            repository.setSetting(SeedData.KEY_SECRETARY_LOGGED_IN, "false")
            repository.setSetting(SeedData.KEY_CURRENT_ROLE, UserRole.ROLE_SELECT.name)
            toast("تم تسجيل الخروج بنجاح")
        }
    }

    fun approveBooking(appointmentId: String, queueNumber: Int, estimatedTime: String) {
        val apt = uiState.value.appointmentById(appointmentId) ?: return
        viewModelScope.launch {
            repository.upsertAppointment(
                apt.copy(
                    status = AppointmentStatus.CONFIRMED.name,
                    queueNumber = queueNumber,
                    estimatedTime = estimatedTime.trim().ifBlank { "05:00 عصراً" }.toWesternDigits(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم تأكيد الحجز برقم دور #$queueNumber")
        }
    }

    fun addOperationalNote(appointmentId: String, note: String) {
        val apt = uiState.value.appointmentById(appointmentId) ?: return
        viewModelScope.launch {
            repository.upsertAppointment(
                apt.copy(
                    operationalNote = note.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم حفظ الملاحظة التشغيلية")
        }
    }

    fun addAttachmentToAppointment(appointmentId: String, uri: String, label: String) {
        val apt = uiState.value.appointmentById(appointmentId) ?: return
        viewModelScope.launch {
            val current = apt.attachmentUrisCsv.split(",").filter { it.isNotBlank() }
            val updatedCsv = (current + uri).joinToString(",")
            val notePrefix = if (apt.operationalNote.isBlank()) "" else "${apt.operationalNote}\n"
            repository.upsertAppointment(
                apt.copy(
                    attachmentUrisCsv = updatedCsv,
                    operationalNote = "${notePrefix}تم إرفاق: $label",
                    updatedAt = System.currentTimeMillis()
                )
            )
            if (label.contains("تحليل")) {
                repository.upsertLab(
                    LabResultEntity(
                        id = "lab_${UUID.randomUUID().toString().take(8)}",
                        patientId = apt.patientId,
                        testName = "مرفق تحليل طبي (${apt.requestedDate})",
                        valueStr = "صورة مرفقة",
                        numericValue = 0f,
                        unit = "",
                        referenceRange = "قيد مراجعة الطبيب",
                        dateStr = "2026-12-25",
                        statusFlag = "طبيعي",
                        imageUri = uri
                    )
                )
            }
            toast("تم إرفاق الصورة بنجاح")
        }
    }

    fun updateClinicSettings(address: String, bookingPhone: String, workHours: String) {
        val doc = uiState.value.primaryClinicDoctor ?: return
        viewModelScope.launch {
            repository.upsertDoctor(
                doc.copy(
                    clinicAddress = address.trim(),
                    bookingPhone = bookingPhone.trim().toWesternDigits(),
                    workHours = workHours.trim().toWesternDigits(),
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم حفظ إعدادات العيادة")
        }
    }

    fun updateDayDoctorNote(note: String) {
        viewModelScope.launch {
            repository.setSetting(SeedData.KEY_DAY_DOCTOR_NOTE, note.trim())
            toast("تم حفظ ملاحظة اليوم للطبيب")
        }
    }

    // --- Patient Credential Auth & Subscription ---
    fun loginPatientWithCredentials(phoneOrId: String, password: String): Boolean {
        val normPhone = phoneOrId.normalizeIraqiPhone()
        val match = uiState.value.patients.find { pat ->
            (pat.phone.normalizeIraqiPhone() == normPhone || pat.fullName == phoneOrId.trim()) &&
                pat.password == password.trim()
        }
        return if (match != null) {
            viewModelScope.launch {
                repository.setSetting(SeedData.KEY_PATIENT_ID, match.id)
                repository.setSetting(SeedData.KEY_PATIENT_LOGGED_IN, "true")
            }
            toast("أهلاً بك ${match.fullName}")
            true
        } else {
            toast("رقم الهاتف أو كلمة المرور غير صحيحة (جرّب: 07804455661 / 1234)")
            false
        }
    }

    fun registerPatientAccount(
        fullName: String,
        phone: String,
        password: String,
        address: String
    ): Boolean {
        val cleanPhone = phone.normalizeIraqiPhone()
        if (fullName.isBlank() || cleanPhone.length < 10 || password.trim().length < 4) {
            toast("يرجى إدخال الاسم ورقم هاتف عراقي صحيح وكلمة مرور (4 أحرف فأكثر)")
            return false
        }
        val existing = uiState.value.patients.find { it.phone.normalizeIraqiPhone() == cleanPhone }
        val patId = existing?.id ?: "pat_${UUID.randomUUID().toString().take(6)}"
        val pat = existing?.copy(
            fullName = fullName.trim(),
            password = password.trim(),
            address = address.ifBlank { existing.address },
            isSubscribed = true,
            updatedAt = System.currentTimeMillis()
        ) ?: PatientEntity(
            id = patId,
            fullName = fullName.trim(),
            phone = cleanPhone,
            password = password.trim(),
            address = address.ifBlank { "ذي قار، الناصرية - سوق الشيوخ" },
            age = 30,
            gender = "غير محدد",
            bloodType = "O+",
            chronicConditions = "لا يوجد",
            allergies = "لا توجد حساسيات معروفة",
            surgeries = "لا يوجد",
            currentMeds = "لا يوجد",
            familyHistory = "غير مذكور",
            shareConsentWithDoctor = false,
            selectedDoctorId = "doc_1",
            isSubscribed = true
        )
        viewModelScope.launch {
            repository.upsertPatient(pat)
            repository.setSetting(SeedData.KEY_PATIENT_ID, patId)
            repository.setSetting(SeedData.KEY_PATIENT_LOGGED_IN, "true")
            toast("تم تفعيل حسابك بنجاح")
        }
        return true
    }

    fun logoutPatient() {
        viewModelScope.launch {
            repository.setSetting(SeedData.KEY_PATIENT_LOGGED_IN, "false")
            repository.setSetting(SeedData.KEY_CURRENT_ROLE, UserRole.ROLE_SELECT.name)
            toast("تم تسجيل الخروج بنجاح")
        }
    }

    fun togglePatientShareConsent(granted: Boolean) {
        val pat = uiState.value.activePatient ?: return
        viewModelScope.launch {
            repository.upsertPatient(
                pat.copy(shareConsentWithDoctor = granted, updatedAt = System.currentTimeMillis())
            )
            toast(
                if (granted) "تم تفعيل مشاركة السجل الطبي مع الطبيب المختار"
                else "تم إيقاف مشاركة السجل الطبي"
            )
        }
    }

    fun updatePatientSelectedDoctor(doctorId: String) {
        val pat = uiState.value.activePatient ?: return
        viewModelScope.launch {
            repository.upsertPatient(pat.copy(selectedDoctorId = doctorId, updatedAt = System.currentTimeMillis()))
        }
    }

    fun updatePatientProfile(
        fullName: String,
        age: Int,
        address: String,
        chronic: String,
        allergies: String,
        currentMeds: String
    ) {
        val pat = uiState.value.activePatient ?: return
        viewModelScope.launch {
            repository.upsertPatient(
                pat.copy(
                    fullName = fullName.trim().ifBlank { pat.fullName },
                    age = if (age in 1..120) age else pat.age,
                    address = address.trim().ifBlank { pat.address },
                    chronicConditions = chronic.trim().ifBlank { "لا يوجد" },
                    allergies = allergies.trim().ifBlank { "لا توجد حساسيات معروفة" },
                    currentMeds = currentMeds.trim().ifBlank { "لا يوجد" },
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم حفظ بيانات ملفك الصحي")
        }
    }

    // --- Patient Booking ---
    fun createPatientBooking(
        doctorId: String,
        requestedDate: String,
        requestedTime: String,
        bookingType: BookingType,
        reason: String
    ) {
        val pat = uiState.value.activePatient ?: return
        val deposit = if (bookingType == BookingType.DEPOSIT) SeedData.BOOKING_DEPOSIT_IQD else 0.0
        val apt = AppointmentEntity(
            id = "apt_${UUID.randomUUID().toString().take(8)}",
            patientId = pat.id,
            doctorId = doctorId,
            requestedDate = requestedDate.toWesternDigits(),
            requestedTime = requestedTime.toWesternDigits(),
            bookingType = bookingType.name,
            depositPaid = deposit,
            status = AppointmentStatus.PENDING.name,
            queueNumber = null,
            estimatedTime = null,
            reason = reason.trim().ifBlank { "استشارة طبية عامة" },
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertAppointment(apt)
            repository.upsertPatient(pat.copy(selectedDoctorId = doctorId))
            toast("تم إرسال طلب الحجز! بانتظار موافقة السكرتير")
        }
    }

    // --- Patient Pharmacy Delivery ---
    fun sendRxForDelivery(prescriptionWithItems: PrescriptionWithItems, deliveryAddress: String, note: String) {
        val pat = uiState.value.activePatient ?: return
        if (deliveryAddress.isBlank()) {
            toast("يرجى إدخال عنوان التوصيل")
            return
        }
        val total = prescriptionWithItems.items.sumOf { it.price }
        val summary = prescriptionWithItems.items.joinToString("، ") { it.drugName }
        val order = PharmacyOrderEntity(
            id = "ord_${UUID.randomUUID().toString().take(8)}",
            patientId = pat.id,
            prescriptionId = prescriptionWithItems.prescription.id,
            itemsSummary = summary,
            totalPrice = total,
            deliveryAddress = deliveryAddress.trim(),
            status = RxFulfillmentStatus.RECEIVED.name,
            createdDate = "2026-12-25",
            note = note.trim(),
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertPharmacyOrder(order)
            repository.upsertPrescription(
                prescriptionWithItems.prescription.copy(
                    isDeliveryRequested = true,
                    deliveryAddress = deliveryAddress.trim(),
                    fulfillmentStatus = RxFulfillmentStatus.RECEIVED.name,
                    updatedAt = System.currentTimeMillis()
                )
            )
            toast("تم إرسال الوصفة للصيدلية وبدأ التتبع")
        }
    }

    fun orderCatalogDrugForDelivery(drug: CatalogDrugEntity, deliveryAddress: String) {
        val pat = uiState.value.activePatient ?: return
        if (deliveryAddress.isBlank()) {
            toast("يرجى إدخال عنوان التوصيل")
            return
        }
        val order = PharmacyOrderEntity(
            id = "ord_${UUID.randomUUID().toString().take(8)}",
            patientId = pat.id,
            prescriptionId = null,
            itemsSummary = "${drug.brandName} (${drug.form})",
            totalPrice = drug.price,
            deliveryAddress = deliveryAddress.trim(),
            status = RxFulfillmentStatus.RECEIVED.name,
            createdDate = "2026-12-25",
            note = "طلب مباشر من صيدليتي",
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertPharmacyOrder(order)
            toast("تم طلب ${drug.brandName} للتوصيل")
        }
    }

    fun nextQueueNumberForDoctor(doctorId: String): Int {
        val maxQ = uiState.value.appointments
            .filter { it.doctorId == doctorId }
            .mapNotNull { it.queueNumber }
            .maxOrNull() ?: 10
        return maxQ + 1
    }
}
