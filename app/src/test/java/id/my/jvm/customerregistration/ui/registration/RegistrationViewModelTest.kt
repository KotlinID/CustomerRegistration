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

    private val validForm = CustomerForm(
        fullName = "Budi Santoso",
        nik = "3273010101900001",
        birthPlace = "Bandung",
        birthDateMillis = 631_152_000_000, // 1 Januari 1990
        gender = "Laki-laki",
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

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `state awal tanpa error dan provinsi termuat dari repository`() {
        val state = viewModel().uiState.value

        assertNull(state.errorStep)
        assertTrue(state.errorsFor(0).isEmpty())
        assertTrue("Jawa Barat" in state.provinces)
    }

    @Test
    fun `validasi step dengan form kosong gagal dan menampilkan error step itu saja`() {
        val vm = viewModel()

        assertFalse(vm.validateStep(0))

        val state = vm.uiState.value
        assertEquals("Nama lengkap wajib diisi", state.errorsFor(0)[Field.FullName])
        assertTrue(state.errorsFor(1).isEmpty())
    }

    @Test
    fun `validasi step dengan data valid berhasil dan menghapus error`() {
        val vm = viewModel()
        vm.validateStep(0)

        vm.onFormChange(validForm)

        assertTrue(vm.validateStep(0))
        assertNull(vm.uiState.value.errorStep)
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
    fun `form disimpan ke SavedStateHandle tanpa password`() {
        val handle = SavedStateHandle()

        viewModel(handle).onFormChange(validForm)

        val saved = Json.decodeFromString<CustomerForm>(handle.get<String>(RegistrationViewModel.KEY_FORM)!!)
        assertEquals("Budi Santoso", saved.fullName)
        assertEquals("", saved.password)
        assertEquals("", saved.confirmPassword)
    }

    @Test
    fun `form dipulihkan dari SavedStateHandle setelah process death`() {
        val handle = SavedStateHandle()
        viewModel(handle).onFormChange(validForm)

        val restored = viewModel(handle).uiState.value

        assertEquals("Budi Santoso", restored.form.fullName)
        assertEquals(listOf("Bandung", "Bekasi", "Bogor", "Depok", "Cimahi", "Tasikmalaya"), restored.cities)
    }

    @Test
    fun `submit berhasil menghasilkan event id customer`() = runTest {
        val vm = viewModel()
        vm.onFormChange(validForm)

        vm.submit()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.submitting)
        assertEquals(1L, vm.uiState.value.registeredCustomerId)

        vm.onRegistrationHandled()
        assertNull(vm.uiState.value.registeredCustomerId)
    }

    @Test
    fun `submit dengan step terakhir belum valid menampilkan error tanpa memanggil repository`() = runTest {
        val vm = viewModel()
        vm.onFormChange(validForm.copy(agreeTerms = false))

        vm.submit()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(RegistrationUiState.LAST_STEP, state.errorStep)
        assertNull(state.registeredCustomerId)
    }

    @Test
    fun `submit dengan username terpakai menampilkan pesan error`() = runTest {
        val vm = viewModel()
        vm.onFormChange(validForm.copy(username = "admin"))

        vm.submit()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertNull(state.registeredCustomerId)
        assertEquals("Username sudah dipakai, silakan pilih yang lain", state.submitError)

        vm.onSubmitErrorShown()
        assertNull(vm.uiState.value.submitError)
    }
}
