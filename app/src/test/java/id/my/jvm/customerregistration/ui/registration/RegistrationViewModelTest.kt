package id.my.jvm.customerregistration.ui.registration

import androidx.lifecycle.SavedStateHandle
import id.my.jvm.customerregistration.data.CustomerForm
import id.my.jvm.customerregistration.data.Field
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 06.51
 */

@OptIn(ExperimentalCoroutinesApi::class)
class RegistrationViewModelTest {

    private val validPersonal = CustomerForm(
        fullName = "Budi Santoso",
        nik = "3273010101900001",
        birthPlace = "Bandung",
        birthDateMillis = 631_152_000_000, // 1 Januari 1990
        gender = "Laki-laki",
    )

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `state awal berada di step pertama tanpa error`() {
        val state = RegistrationViewModel(SavedStateHandle()).uiState.value

        assertEquals(0, state.step)
        assertFalse(state.showErrors)
        assertTrue(state.errors.isEmpty())
    }

    @Test
    fun `lanjut dengan form kosong menampilkan error dan tetap di step pertama`() {
        val vm = RegistrationViewModel(SavedStateHandle())

        vm.onNext()

        val state = vm.uiState.value
        assertEquals(0, state.step)
        assertTrue(state.showErrors)
        assertEquals("Nama lengkap wajib diisi", state.errors[Field.FullName])
    }

    @Test
    fun `lanjut dengan data pribadi valid pindah ke step kedua`() {
        val vm = RegistrationViewModel(SavedStateHandle())

        vm.onFormChange(validPersonal)
        vm.onNext()

        assertEquals(1, vm.uiState.value.step)
        assertFalse(vm.uiState.value.showErrors)
    }

    @Test
    fun `kembali dari step kedua ke step pertama`() {
        val vm = RegistrationViewModel(SavedStateHandle())
        vm.onFormChange(validPersonal)
        vm.onNext()

        vm.onBack()

        assertEquals(0, vm.uiState.value.step)
    }

    @Test
    fun `form disimpan ke SavedStateHandle tanpa password`() {
        val handle = SavedStateHandle()
        val vm = RegistrationViewModel(handle)

        vm.onFormChange(validPersonal.copy(password = "rahasia123", confirmPassword = "rahasia123"))

        val saved = Json.decodeFromString<CustomerForm>(handle.get<String>(RegistrationViewModel.KEY_FORM)!!)
        assertEquals("Budi Santoso", saved.fullName)
        assertEquals("", saved.password)
        assertEquals("", saved.confirmPassword)
    }

    @Test
    fun `state dipulihkan dari SavedStateHandle setelah process death`() {
        val handle = SavedStateHandle()
        RegistrationViewModel(handle).apply {
            onFormChange(validPersonal)
            onNext()
        }

        val restored = RegistrationViewModel(handle).uiState.value

        assertEquals(1, restored.step)
        assertEquals("Budi Santoso", restored.form.fullName)
    }
}
