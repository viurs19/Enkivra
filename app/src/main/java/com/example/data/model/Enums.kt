package com.example.data.model

import java.text.NumberFormat
import java.util.Locale

enum class UserRole(val labelAr: String, val shortLabelAr: String) {
    ROLE_SELECT("شفاء", "شفاء"),
    DOCTOR("بوابة الطبيب", "طبيب"),
    SECRETARY("بوابة السكرتير", "سكرتير"),
    PATIENT("بوابة المراجع", "مراجع")
}

enum class AppointmentStatus(val labelAr: String) {
    PENDING("بانتظار التأكيد"),
    CONFIRMED("مؤكد"),
    CALLED("تم الاستدعاء"),
    DELAYED("مؤجل"),
    PHARMACY_WAITING("بانتظار الصيدلية"),
    COMPLETED("مكتمل"),
    REJECTED("ملغي/مرفوض")
}

enum class RxFulfillmentStatus(val labelAr: String, val stepIndex: Int) {
    RECEIVED("تم الاستلام", 0),
    PREPARING("قيد التجهيز", 1),
    ON_THE_WAY("في الطريق", 2),
    DISPENSED("تم الصرف", 3)
}

enum class LicenseStatus(val labelAr: String) {
    UNDER_REVIEW("قيد المراجعة"),
    VERIFIED("موثق")
}

enum class BookingType(val labelAr: String) {
    PRELIMINARY("حجز مبدئي عبر التطبيق"),
    DEPOSIT("حجز مع عربون اختياري")
}

enum class DoctorTab(val labelAr: String) {
    DASHBOARD("الرئيسية"),
    QUEUE("طابور اليوم"),
    PHARMACY("الصيدلية"),
    SETTINGS("الحساب")
}

enum class SecretaryTab(val labelAr: String) {
    REQUESTS("الطلبات"),
    LIVE_QUEUE("الطابور الحي"),
    SETTINGS("العيادة")
}

enum class PatientTab(val labelAr: String) {
    HOME("حسابي"),
    BOOK("الحجز"),
    ARCHIVE("السجل"),
    PHARMACY("الصيدلية")
}

/**
 * Ensures all displayed numbers stay in Western ASCII digits (0-9).
 */
fun Int.toWestern(): String = String.format(Locale.US, "%d", this)

/**
 * Formats Iraqi Dinar amounts exclusively using Western digits (e.g., 25,000 د.ع).
 */
fun Double.toPriceIqd(): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
        isGroupingUsed = true
    }
    return "${nf.format(this.toLong())} د.ع"
}

fun String.toWesternDigits(): String {
    val map = mapOf(
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9',
        '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
        '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9'
    )
    return this.map { map[it] ?: it }.joinToString("")
}

/**
 * Normalizes Iraqi phone numbers for matching (+9647... vs 07...).
 */
fun String.normalizeIraqiPhone(): String {
    val digits = this.toWesternDigits().filter { it.isDigit() }
    return when {
        digits.startsWith("00964") -> "0${digits.removePrefix("00964")}"
        digits.startsWith("964") && digits.length >= 12 -> "0${digits.removePrefix("964")}"
        else -> digits
    }
}
