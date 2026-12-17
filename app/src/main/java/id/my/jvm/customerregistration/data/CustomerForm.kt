package id.my.jvm.customerregistration.data

import android.util.Patterns
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 14/12/26
 * Time: 19.28
 */

/** Data form pendaftaran customer (UI state saja, belum terhubung ke backend). */
data class CustomerForm(
    // Step 1 - Data Pribadi
    val fullName: String = "",
    val nik: String = "",
    val birthPlace: String = "",
    val birthDateMillis: Long? = null,
    val gender: String = "",
    // Step 2 - Kontak & Alamat
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val province: String = "",
    val city: String = "",
    val postalCode: String = "",
    // Step 3 - Akun
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val agreeTerms: Boolean = false,
    val subscribeNewsletter: Boolean = false,
) {
    val birthDateText: String
        get() = birthDateMillis?.let { DATE_FORMAT.format(it.toLocalDate()) } ?: ""

    companion object {
        val GENDERS = listOf("Laki-laki", "Perempuan")

        val PROVINCES = mapOf(
            "DKI Jakarta" to listOf("Jakarta Pusat", "Jakarta Selatan", "Jakarta Barat", "Jakarta Timur", "Jakarta Utara"),
            "Jawa Barat" to listOf("Bandung", "Bekasi", "Bogor", "Depok", "Cimahi", "Tasikmalaya"),
            "Jawa Tengah" to listOf("Semarang", "Surakarta", "Magelang", "Pekalongan"),
            "DI Yogyakarta" to listOf("Yogyakarta", "Sleman", "Bantul"),
            "Jawa Timur" to listOf("Surabaya", "Malang", "Sidoarjo", "Kediri"),
            "Bali" to listOf("Denpasar", "Badung", "Gianyar"),
        )

        private val DATE_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"))

        val Saver: Saver<CustomerForm, Any> = listSaver(
            save = {
                listOf(
                    it.fullName, it.nik, it.birthPlace, it.birthDateMillis, it.gender,
                    it.email, it.phone, it.address, it.province, it.city, it.postalCode,
                    it.username, it.password, it.confirmPassword, it.agreeTerms, it.subscribeNewsletter,
                )
            },
            restore = {
                CustomerForm(
                    fullName = it[0] as String,
                    nik = it[1] as String,
                    birthPlace = it[2] as String,
                    birthDateMillis = it[3] as Long?,
                    gender = it[4] as String,
                    email = it[5] as String,
                    phone = it[6] as String,
                    address = it[7] as String,
                    province = it[8] as String,
                    city = it[9] as String,
                    postalCode = it[10] as String,
                    username = it[11] as String,
                    password = it[12] as String,
                    confirmPassword = it[13] as String,
                    agreeTerms = it[14] as Boolean,
                    subscribeNewsletter = it[15] as Boolean,
                )
            },
        )
    }
}

/** Nama field, dipakai sebagai key pada map error. */
enum class Field {
    FullName, Nik, BirthPlace, BirthDate, Gender,
    Email, Phone, Address, Province, City, PostalCode,
    Username, Password, ConfirmPassword, AgreeTerms,
}

fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/** Validasi per step. Mengembalikan map field -> pesan error (kosong berarti valid). */
object CustomerFormValidator {

    fun validateStep(step: Int, form: CustomerForm): Map<Field, String> = when (step) {
        0 -> validatePersonal(form)
        1 -> validateContact(form)
        else -> validateAccount(form)
    }

    private fun validatePersonal(f: CustomerForm) = buildMap {
        if (f.fullName.isBlank()) put(Field.FullName, "Nama lengkap wajib diisi")
        else if (f.fullName.trim().length < 3) put(Field.FullName, "Nama minimal 3 karakter")

        if (!f.nik.matches(Regex("\\d{16}"))) put(Field.Nik, "NIK harus 16 digit angka")

        if (f.birthPlace.isBlank()) put(Field.BirthPlace, "Tempat lahir wajib diisi")

        val birth = f.birthDateMillis?.toLocalDate()
        if (birth == null) put(Field.BirthDate, "Tanggal lahir wajib dipilih")
        else if (Period.between(birth, LocalDate.now()).years < 17) put(Field.BirthDate, "Usia minimal 17 tahun")

        if (f.gender.isBlank()) put(Field.Gender, "Pilih jenis kelamin")
    }

    private fun validateContact(f: CustomerForm) = buildMap {
        if (!Patterns.EMAIL_ADDRESS.matcher(f.email.trim()).matches()) put(Field.Email, "Format email tidak valid")
        if (!f.phone.matches(Regex("08\\d{8,11}"))) put(Field.Phone, "Nomor HP diawali 08, 10–13 digit")
        if (f.address.isBlank()) put(Field.Address, "Alamat wajib diisi")
        if (f.province.isBlank()) put(Field.Province, "Pilih provinsi")
        if (f.city.isBlank()) put(Field.City, "Pilih kota/kabupaten")
        if (!f.postalCode.matches(Regex("\\d{5}"))) put(Field.PostalCode, "Kode pos harus 5 digit")
    }

    private fun validateAccount(f: CustomerForm) = buildMap {
        if (!f.username.matches(Regex("[a-zA-Z0-9_.]{4,20}")))
            put(Field.Username, "4–20 karakter: huruf, angka, titik, atau underscore")
        if (f.password.length < 8 || !f.password.any(Char::isLetter) || !f.password.any(Char::isDigit))
            put(Field.Password, "Minimal 8 karakter, kombinasi huruf dan angka")
        if (f.confirmPassword != f.password || f.confirmPassword.isEmpty())
            put(Field.ConfirmPassword, "Konfirmasi password tidak sama")
        if (!f.agreeTerms) put(Field.AgreeTerms, "Anda harus menyetujui syarat & ketentuan")
    }

    /** Skor kekuatan password 0..4 untuk indikator UI. */
    fun passwordStrength(password: String): Int {
        if (password.isEmpty()) return 0
        var score = 0
        if (password.length >= 8) score++
        if (password.any(Char::isUpperCase) && password.any(Char::isLowerCase)) score++
        if (password.any(Char::isDigit)) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return score
    }
}
