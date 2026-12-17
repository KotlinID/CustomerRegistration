package id.my.jvm.customerregistration.domain.validation

import id.my.jvm.customerregistration.domain.model.CustomerForm
import id.my.jvm.customerregistration.domain.model.Field
import id.my.jvm.customerregistration.domain.model.toLocalDate
import java.time.LocalDate
import java.time.Period

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 06.53
 */

/** Validasi per step. Mengembalikan map field -> pesan error (kosong berarti valid). */
object CustomerFormValidator {

    /** Pengganti android.util.Patterns agar validator bisa diuji sebagai Kotlin murni. */
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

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
        if (!f.email.trim().matches(EMAIL_REGEX)) put(Field.Email, "Format email tidak valid")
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
