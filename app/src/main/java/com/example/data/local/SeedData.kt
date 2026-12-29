package com.example.data.local

import com.example.data.model.AppSettingEntity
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
import com.example.data.model.RxFulfillmentStatus
import com.example.data.model.SecretaryEntity
import com.example.data.model.UserRole
import com.example.data.model.VisitRecordEntity

object SeedData {
    const val KEY_CURRENT_ROLE = "current_role"
    const val KEY_DOCTOR_LOGGED_IN = "doctor_logged_in"
    const val KEY_DOCTOR_ID = "doctor_id"
    const val KEY_DOCTOR_PIN_LOCKED = "doctor_pin_locked"
    const val KEY_SECRETARY_LOGGED_IN = "secretary_logged_in"
    const val KEY_SECRETARY_ID = "secretary_id"
    const val KEY_PATIENT_LOGGED_IN = "patient_logged_in"
    const val KEY_PATIENT_ID = "patient_id"
    const val KEY_DAY_DOCTOR_NOTE = "day_doctor_note"

    const val BOOKING_DEPOSIT_IQD = 10000.0
    const val SUBSCRIPTION_YEARLY_IQD = 15000.0
    const val PHARMACY_HOTLINE = "+9647801234567"

    val doctors = listOf(
        DoctorEntity(
            id = "doc_1",
            fullName = "د. جلال حامد",
            phoneOrEmail = "07801234567",
            password = "1234",
            specialty = "الباطنية والسكري والغدد",
            clinicName = "عيادة شفاء التخصصية",
            clinicAddress = "ذي قار، الناصرية - سوق الشيوخ، شارع الأطباء، مجاور صيدلية النخيل",
            bookingPhone = "07801234567",
            workHours = "السبت - الخميس: 04:00 عصراً - 09:00 مساءً",
            consultationFee = 25000.0,
            licenseImageUri = "",
            licenseStatus = LicenseStatus.VERIFIED.name,
            pinCode = "1234",
            clinicLinkCode = "SHF-4821",
            clinicLinkActive = true,
            isPrimary = true
        ),
        DoctorEntity(
            id = "doc_2",
            fullName = "د. حسن شاكر",
            phoneOrEmail = "07702345678",
            password = "1234",
            specialty = "أمراض القلب والأوعية الدموية",
            clinicName = "مركز الفرات الطبي",
            clinicAddress = "البصرة، العشار، شارع الكويت، بناية النور، الطابق 3",
            bookingPhone = "07702345678",
            workHours = "الأحد - الخميس: 03:30 عصراً - 08:30 مساءً",
            consultationFee = 35000.0,
            licenseImageUri = "",
            licenseStatus = LicenseStatus.VERIFIED.name,
            pinCode = "1234",
            clinicLinkCode = "FRT-7392",
            clinicLinkActive = true,
            isPrimary = false
        ),
        DoctorEntity(
            id = "doc_3",
            fullName = "د. مريم حسين",
            phoneOrEmail = "07503456789",
            password = "1234",
            specialty = "طب الأسرة والأطفال",
            clinicName = "عيادات بغداد الحديثة",
            clinicAddress = "بغداد، الكرادة، تقاطع المسبح، بناية السلام الطبية، الطابق 2",
            bookingPhone = "07503456789",
            workHours = "السبت - الأربعاء: 02:00 ظهراً - 07:30 مساءً",
            consultationFee = 20000.0,
            licenseImageUri = "",
            licenseStatus = LicenseStatus.UNDER_REVIEW.name,
            pinCode = "1234",
            clinicLinkCode = "BGD-2910",
            clinicLinkActive = true,
            isPrimary = false
        )
    )

    val secretaries = listOf(
        SecretaryEntity(
            id = "sec_1",
            fullName = "زينب كاظم الموسوي",
            email = "zainab@shifa.iq",
            phone = "07815554433",
            password = "1234",
            doctorId = "doc_1"
        )
    )

    val patients = listOf(
        PatientEntity(
            id = "pat_1",
            fullName = "حيدر علي الشمري",
            phone = "07804455661",
            password = "1234",
            address = "ذي قار، الناصرية - سوق الشيوخ، حي الحسين",
            age = 46,
            gender = "ذكر",
            bloodType = "O+",
            chronicConditions = "السكري النوع الثاني، ارتفاع ضغط الدم",
            allergies = "حساسية من البنسلين (طفح جلدي)",
            surgeries = "استئصال الزائدة الدودية (2012)",
            currentMeds = "جلوكوفاج 1000 ملغ، كونكور 5 ملغ",
            familyHistory = "الأب مصاب بالسكري، الأم مصابة بارتفاع الضغط",
            shareConsentWithDoctor = true,
            selectedDoctorId = "doc_1",
            isSubscribed = true
        ),
        PatientEntity(
            id = "pat_2",
            fullName = "فاطمة كريم العبودي",
            phone = "07718822334",
            password = "1234",
            address = "البصرة، حي الجزائر، قرب جامع الموسوي",
            age = 34,
            gender = "أنثى",
            bloodType = "A+",
            chronicConditions = "فقر دم مزمن خفيف، خمول الغدة الدرقية",
            allergies = "لا توجد حساسيات معروفة",
            surgeries = "لا يوجد",
            currentMeds = "إلتروكسين 50 مكغ صباحاً",
            familyHistory = "الأخت مصابة بخمول الغدة الدرقية",
            shareConsentWithDoctor = true,
            selectedDoctorId = "doc_1",
            isSubscribed = true
        ),
        PatientEntity(
            id = "pat_3",
            fullName = "مصطفى سعد الدليمي",
            phone = "07506677889",
            password = "1234",
            address = "بغداد، المنصور، شارع 14 رمضان، محلة 609",
            age = 52,
            gender = "ذكر",
            bloodType = "B+",
            chronicConditions = "ارتفاع الكوليسترول",
            allergies = "حساسية من الأسبرين",
            surgeries = "قسطرة تشخيصية للقلب (2023)",
            currentMeds = "ليبيتور 20 ملغ مساءً",
            familyHistory = "تاريخ عائلي لأمراض الشرايين التاجية",
            shareConsentWithDoctor = true,
            selectedDoctorId = "doc_1",
            isSubscribed = true
        ),
        PatientEntity(
            id = "pat_4",
            fullName = "نور الهدى محمد الجبوري",
            phone = "07823344550",
            password = "1234",
            address = "ذي قار، الناصرية، حي أور، قرب مستشفى الحسين التعليمي",
            age = 29,
            gender = "أنثى",
            bloodType = "AB+",
            chronicConditions = "لا يوجد",
            allergies = "حساسية من السلفا",
            surgeries = "لا يوجد",
            currentMeds = "فيتامين د 50000 وحدة أسبوعياً",
            familyHistory = "غير مذكور",
            shareConsentWithDoctor = false,
            selectedDoctorId = "doc_1",
            isSubscribed = true
        )
    )

    val visits = listOf(
        VisitRecordEntity(
            id = "vis_1",
            patientId = "pat_1",
            doctorId = "doc_1",
            dateStr = "2026-10-14",
            complaint = "مراجعة دورية للسكر التراكمي وإرهاق صباحي",
            summaryNotes = "تم تعديل جرعة الميتفورمين والتوصية بالالتزام بالمشي 30 دقيقة يومياً وتقليل السكريات.",
            diagnosisTag = "سكري نوع 2"
        ),
        VisitRecordEntity(
            id = "vis_2",
            patientId = "pat_1",
            doctorId = "doc_1",
            dateStr = "2026-07-02",
            complaint = "ارتفاع طفيف في ضغط الدم مساءً",
            summaryNotes = "القراءة 142/90، تم بدء كونكور 5 ملغ ومتابعة الضغط منزلياً لمدة أسبوعين.",
            diagnosisTag = "ارتفاع ضغط"
        ),
        VisitRecordEntity(
            id = "vis_3",
            patientId = "pat_2",
            doctorId = "doc_1",
            dateStr = "2026-11-05",
            complaint = "تعب عام وتساقط شعر",
            summaryNotes = "تحليل مخزون الحديد منخفض، تم وصف مكمل حديد مع فيتامين سي.",
            diagnosisTag = "نقص حديد"
        ),
        VisitRecordEntity(
            id = "vis_4",
            patientId = "pat_3",
            doctorId = "doc_1",
            dateStr = "2026-09-20",
            complaint = "متابعة تحاليل الدهون الثلاثية",
            summaryNotes = "تحسن ملحوظ في الكوليسترول الضار LDL بعد الالتزام بالحمية والعلاج.",
            diagnosisTag = "متابعة دهون"
        )
    )

    val labs = listOf(
        LabResultEntity("lab_1", "pat_1", "السكر التراكمي (HbA1c)", "8.4", 8.4f, "%", "4.0 - 5.6", "2026-03-10", "مرتفع"),
        LabResultEntity("lab_2", "pat_1", "السكر التراكمي (HbA1c)", "7.8", 7.8f, "%", "4.0 - 5.6", "2026-06-15", "مرتفع"),
        LabResultEntity("lab_3", "pat_1", "السكر التراكمي (HbA1c)", "7.1", 7.1f, "%", "4.0 - 5.6", "2026-09-22", "مرتفع"),
        LabResultEntity("lab_4", "pat_1", "السكر التراكمي (HbA1c)", "6.7", 6.7f, "%", "4.0 - 5.6", "2026-12-10", "مرتفع"),
        LabResultEntity("lab_5", "pat_1", "سكر صائم (FBS)", "134", 134f, "mg/dL", "70 - 100", "2026-12-10", "مرتفع"),
        LabResultEntity("lab_6", "pat_1", "الكوليسترول الكلي", "188", 188f, "mg/dL", "125 - 200", "2026-12-10", "طبيعي"),
        LabResultEntity("lab_7", "pat_2", "الهيموغلوبين (Hb)", "10.6", 10.6f, "g/dL", "12.0 - 15.5", "2026-08-12", "منخفض"),
        LabResultEntity("lab_8", "pat_2", "الهيموغلوبين (Hb)", "11.4", 11.4f, "g/dL", "12.0 - 15.5", "2026-11-01", "منخفض"),
        LabResultEntity("lab_9", "pat_2", "TSH (الغدة الدرقية)", "3.2", 3.2f, "mIU/L", "0.4 - 4.0", "2026-11-01", "طبيعي"),
        LabResultEntity("lab_10", "pat_3", "LDL الكوليسترول الضار", "162", 162f, "mg/dL", "< 100", "2026-05-11", "مرتفع"),
        LabResultEntity("lab_11", "pat_3", "LDL الكوليسترول الضار", "128", 128f, "mg/dL", "< 100", "2026-09-18", "مرتفع")
    )

    val catalogDrugs = listOf(
        CatalogDrugEntity("drug_1", "جلوكوفاج 1000 ملغ", "Metformin", "أقراص", "1000 ملغ", "مرتين يومياً", "30 يوم", "بعد الأكل مباشرة", 6500.0),
        CatalogDrugEntity("drug_2", "كونكور 5 ملغ", "Bisoprolol", "أقراص", "5 ملغ", "مرة واحدة يومياً", "30 يوم", "صباحاً قبل الفطور", 8000.0),
        CatalogDrugEntity("drug_3", "أوميبرازول 20 ملغ", "Omeprazole", "كبسولات", "20 ملغ", "مرة واحدة يومياً", "14 يوم", "قبل الفطور بنصف ساعة", 5000.0),
        CatalogDrugEntity("drug_4", "بانادول إكسترا", "Paracetamol + Caffeine", "أقراص", "500 ملغ", "عند اللزوم (حتى 3 مرات)", "5 أيام", "بعد الأكل عند وجود ألم", 3000.0),
        CatalogDrugEntity("drug_5", "ليبيتور 20 ملغ", "Atorvastatin", "أقراص", "20 ملغ", "مرة واحدة يومياً", "30 يوم", "مساءً قبل النوم", 14000.0),
        CatalogDrugEntity("drug_6", "فيروجلوبين ب12", "Iron + Folic Acid", "كبسولات", "كبسولة واحدة", "مرة واحدة يومياً", "60 يوم", "بعد الغداء بساعة وتجنب الشاي", 12000.0),
        CatalogDrugEntity("drug_7", "أزيثرومايسين 500 ملغ", "Azithromycin", "أقراص", "500 ملغ", "مرة واحدة يومياً", "3 أيام", "في نفس التوقيت يومياً", 9500.0),
        CatalogDrugEntity("drug_8", "فيتامين د3 5000 وحدة", "Cholecalciferol", "كبسولات هلامية", "5000 وحدة", "مرة واحدة يومياً", "60 يوم", "مع الوجبة الرئيسية", 11000.0),
        CatalogDrugEntity("drug_9", "زيرتك 10 ملغ", "Cetirizine", "أقراص", "10 ملغ", "مرة واحدة يومياً", "10 أيام", "مساءً لتجنب النعاس", 3500.0),
        CatalogDrugEntity("drug_10", "جارديانس 10 ملغ", "Empagliflozin", "أقراص", "10 ملغ", "مرة واحدة يومياً", "30 يوم", "صباحاً مع كمية كافية من الماء", 45000.0)
    )

    val appointments = listOf(
        AppointmentEntity(
            id = "apt_1",
            patientId = "pat_1",
            doctorId = "doc_1",
            requestedDate = "2026-12-25",
            requestedTime = "16:30",
            bookingType = BookingType.PRELIMINARY.name,
            depositPaid = 0.0,
            status = AppointmentStatus.CONFIRMED.name,
            queueNumber = 12,
            estimatedTime = "04:30 عصراً",
            reason = "مراجعة السكر التراكمي وفحص ضغط الدم",
            operationalNote = "تم تأكيد حضور المراجع واستلام جزء من الكشفية (15,000 د.ع)"
        ),
        AppointmentEntity(
            id = "apt_2",
            patientId = "pat_2",
            doctorId = "doc_1",
            requestedDate = "2026-12-25",
            requestedTime = "17:00",
            bookingType = BookingType.DEPOSIT.name,
            depositPaid = BOOKING_DEPOSIT_IQD,
            status = AppointmentStatus.PENDING.name,
            queueNumber = null,
            estimatedTime = null,
            reason = "متابعة تحاليل الحديد والغدة الدرقية"
        ),
        AppointmentEntity(
            id = "apt_3",
            patientId = "pat_3",
            doctorId = "doc_1",
            requestedDate = "2026-12-25",
            requestedTime = "16:00",
            bookingType = BookingType.DEPOSIT.name,
            depositPaid = BOOKING_DEPOSIT_IQD,
            status = AppointmentStatus.PHARMACY_WAITING.name,
            queueNumber = 11,
            estimatedTime = "04:05 عصراً",
            reason = "تجديد وصفة الكوليسترول الشهرية",
            operationalNote = "يرغب بصرف نصف الكمية فقط من الصيدلية اليوم"
        ),
        AppointmentEntity(
            id = "apt_4",
            patientId = "pat_4",
            doctorId = "doc_1",
            requestedDate = "2026-12-25",
            requestedTime = "17:30",
            bookingType = BookingType.PRELIMINARY.name,
            depositPaid = 0.0,
            status = AppointmentStatus.CONFIRMED.name,
            queueNumber = 13,
            estimatedTime = "05:30 مساءً",
            reason = "صداع خفيف واستشارة عامة"
        )
    )

    val prescriptions = listOf(
        PrescriptionEntity(
            id = "rx_1",
            appointmentId = "apt_3",
            patientId = "pat_3",
            doctorId = "doc_1",
            queueNumber = 11,
            createdDate = "2026-12-25",
            notes = "الاستمرار على الحمية قليلة الدهون وإعادة التحليل بعد 3 أشهر.",
            fulfillmentStatus = RxFulfillmentStatus.PREPARING.name,
            isDeliveryRequested = true,
            deliveryAddress = "بغداد، المنصور، شارع 14 رمضان، محلة 609",
            pharmacistNote = "تم التحقق من الجرعات وجاري التجهيز"
        ),
        PrescriptionEntity(
            id = "rx_2",
            appointmentId = "vis_1",
            patientId = "pat_1",
            doctorId = "doc_1",
            queueNumber = 7,
            createdDate = "2026-10-14",
            notes = "الالتزام بمراقبة السكر مرتين أسبوعياً قبل الفطور.",
            fulfillmentStatus = RxFulfillmentStatus.ON_THE_WAY.name,
            isDeliveryRequested = true,
            deliveryAddress = "ذي قار، الناصرية - سوق الشيوخ، حي الحسين",
            pharmacistNote = "المندوب في الطريق إليك"
        )
    )

    val prescriptionItems = listOf(
        PrescriptionItemEntity("rxi_1", "rx_1", "ليبيتور 20 ملغ", "أقراص", "20 ملغ", "مرة واحدة يومياً", "30 يوم", "مساءً قبل النوم", 14000.0),
        PrescriptionItemEntity("rxi_2", "rx_1", "فيتامين د3 5000 وحدة", "كبسولات هلامية", "5000 وحدة", "مرة واحدة يومياً", "60 يوم", "مع الوجبة الرئيسية", 11000.0),
        PrescriptionItemEntity("rxi_3", "rx_2", "جلوكوفاج 1000 ملغ", "أقراص", "1000 ملغ", "مرتين يومياً", "30 يوم", "بعد الأكل مباشرة", 6500.0),
        PrescriptionItemEntity("rxi_4", "rx_2", "كونكور 5 ملغ", "أقراص", "5 ملغ", "مرة واحدة يومياً", "30 يوم", "صباحاً قبل الفطور", 8000.0)
    )

    val pharmacyOrders = listOf(
        PharmacyOrderEntity(
            id = "ord_1",
            patientId = "pat_1",
            prescriptionId = "rx_2",
            itemsSummary = "جلوكوفاج 1000 ملغ، كونكور 5 ملغ",
            totalPrice = 14500.0,
            deliveryAddress = "ذي قار، الناصرية - سوق الشيوخ، حي الحسين",
            status = RxFulfillmentStatus.ON_THE_WAY.name,
            createdDate = "2026-12-25",
            note = "التوصيل خلال 45 دقيقة داخل قضاء سوق الشيوخ"
        )
    )

    val defaultSettings = listOf(
        AppSettingEntity(KEY_CURRENT_ROLE, UserRole.ROLE_SELECT.name),
        AppSettingEntity(KEY_DOCTOR_LOGGED_IN, "false"),
        AppSettingEntity(KEY_DOCTOR_ID, "doc_1"),
        AppSettingEntity(KEY_DOCTOR_PIN_LOCKED, "false"),
        AppSettingEntity(KEY_SECRETARY_LOGGED_IN, "false"),
        AppSettingEntity(KEY_SECRETARY_ID, "sec_1"),
        AppSettingEntity(KEY_PATIENT_LOGGED_IN, "false"),
        AppSettingEntity(KEY_PATIENT_ID, "pat_1"),
        AppSettingEntity(KEY_DAY_DOCTOR_NOTE, "يرجى إعطاء الأولوية لمراجعي السكري الصائمين وكبار السن في بداية الدوام.")
    )
}
