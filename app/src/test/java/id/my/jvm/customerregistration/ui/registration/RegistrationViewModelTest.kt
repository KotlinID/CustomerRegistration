package id.my.jvm.customerregistration.ui.registration

import androidx.lifecycle.SavedStateHandle
import id.my.jvm.customerregistration.data.repository.FakeCustomerRepository
import id.my.jvm.customerregistration.data.repository.FakeRegionRepository
import id.my.jvm.customerregistration.domain.model.CustomerForm
import id.my.jvm.customerregistration.domain.model.Field
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    private val validForm = validPersonal.copy(
        email = "budi@email.com",
        phone = "081234567890",
        address = "Jl. Merdeka No. 10",
        province = "Jawa Barat",
        city = "Bandung",
        postalCode = "40111",
        username = "budi_s",
        password = "rahasia123",
        confirmPassword = "rahasia123",
        agreeTerms = true,
    )

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) = RegistrationViewModel(
        savedStateHandle = handle,
        customerRepository = FakeCustomerRepository(latencyMs = 0),
        regionRepository = FakeRegionRepository(),
    )

    /** Isi form valid lalu tekan "Lanjut" sampai step terakhir. */
    private fun RegistrationViewModel.fillUntilLastStep(form: CustomerForm = validForm) {
        onFormChange(form)
        onNext()
        onNext()
    }

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `state awal berada di step pertama tanpa error dan provinsi termuat`() {
        val state = viewModel().uiState.value

        assertEquals(0, state.step)
        assertFalse(state.showErrors)
        assertTrue(state.errors.isEmpty())
        assertTrue("Jawa Barat" in state.provinces)
    }

    @Test
    fun `lanjut dengan form kosong menampilkan error dan tetap di step pertama`() {
        val vm = viewModel()

        vm.onNext()

        val state = vm.uiState.value
        assertEquals(0, state.step)
        assertTrue(state.showErrors)
        assertEquals("Nama lengkap wajib diisi", state.errors[Field.FullName])
    }

    @Test
    fun `lanjut dengan data pribadi valid pindah ke step kedua`() {
        val vm = viewModel()

        vm.onFormChange(validPersonal)
        vm.onNext()

        assertEquals(1, vm.uiState.value.step)
        assertFalse(vm.uiState.value.showErrors)
    }

    @Test
    fun `kembali dari step kedua ke step pertama`() {
        val vm = viewModel()
        vm.onFormChange(validPersonal)
        vm.onNext()

        vm.onBack()

        assertEquals(0, vm.uiState.value.step)
    }

    @Test
    fun `form disimpan ke SavedStateHandle tanpa password`() {
        val handle = SavedStateHandle()
        val vm = viewModel(handle)

        vm.onFormChange(validPersonal.copy(password = "rahasia123", confirmPassword = "rahasia123"))

        val saved = Json.decodeFromString<CustomerForm>(handle.get<String>(RegistrationViewModel.KEY_FORM)!!)
        assertEquals("Budi Santoso", saved.fullName)
        assertEquals("", saved.password)
        assertEquals("", saved.confirmPassword)
    }

    @Test
    fun `state dipulihkan dari SavedStateHandle setelah process death`() {
        val handle = SavedStateHandle()
        viewModel(handle).apply {
            onFormChange(validPersonal)
            onNext()
        }

        val restored = viewModel(handle).uiState.value

        assertEquals(1, restored.step)
        assertEquals("Budi Santoso", restored.form.fullName)
    }

    @Test
    fun `ganti provinsi mereset kota dan memuat daftar kota baru`() {
        val vm = viewModel()
        vm.onFormChange(validForm)

        vm.onFormChange(vm.uiState.value.form.copy(province = "Bali"))

        val state = vm.uiState.value
        assertEquals("", state.form.city)
        assertEquals(listOf("Denpasar", "Badung", "Gianyar"), state.cities)
    }

    @Test
    fun `submit berhasil menandai submitted`() = runTest {
        val vm = viewModel()
        vm.fillUntilLastStep()

        vm.onNext()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.submitting)
        assertTrue(vm.uiState.value.submitted)
    }

    @Test
    fun `submit dengan username terpakai menampilkan pesan error`() = runTest {
        val vm = viewModel()
        vm.fillUntilLastStep(validForm.copy(username = "admin"))

        vm.onNext()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.submitted)
        assertEquals("Username sudah dipakai, silakan pilih yang lain", state.submitError)

        vm.onSubmitErrorShown()
        assertNull(vm.uiState.value.submitError)
    }
}
