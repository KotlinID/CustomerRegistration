package id.my.jvm.customerregistration.ui.success

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.my.jvm.customerregistration.R
import id.my.jvm.customerregistration.domain.model.Customer
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import id.my.jvm.customerregistration.ui.theme.CustomerRegistrationTheme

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

/** Route layar sukses: ViewModel mengambil data customer berdasarkan id dari argumen navigasi. */
@Composable
fun SuccessRoute(
    onRegisterAnother: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SuccessViewModel = viewModel(factory = SuccessViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        SuccessUiState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is SuccessUiState.Loaded -> SuccessScreen(state.customer, onRegisterAnother, modifier)
        SuccessUiState.NotFound -> CustomerNotFound(onRegisterAnother, modifier)
    }
}

@Composable
fun SuccessScreen(customer: Customer, onDone: () -> Unit, modifier: Modifier = Modifier) {
    var appeared by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.3f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "successScale",
    )
    LaunchedEffect(Unit) { appeared = true }

    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(32.dp))
            Icon(
                painterResource(R.drawable.ic_check_circle),
                contentDescription = null,
                tint = Color.Success,
                modifier = Modifier
                    .size(96.dp)
                    .scale(scale),
            )
            Spacer(Modifier.height(16.dp))
            Text("Pendaftaran Berhasil!", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(
                "Terima kasih, ${customer.fullName.substringBefore(' ')}. Akun Anda telah terdaftar. " +
                    "Link verifikasi telah dikirim ke ${customer.email}.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))

            OutlinedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ringkasan Data", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    SummaryRow("ID Customer", "#${customer.id}")
                    SummaryRow("Nama", customer.fullName)
                    SummaryRow("NIK", customer.nik.maskNik())
                    SummaryRow("TTL", "${customer.birthPlace}, ${DATE_FORMAT.format(customer.birthDate)}")
                    SummaryRow("Jenis Kelamin", customer.gender)
                    SummaryRow("Email", customer.email)
                    SummaryRow("No. HP", customer.phone)
                    SummaryRow("Alamat", "${customer.address}, ${customer.city}, ${customer.province} ${customer.postalCode}")
                    SummaryRow("Username", customer.username)
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onDone,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) { Text("Daftarkan Customer Lain") }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f),
        )
        Text(value, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.6f))
    }
}

/**
 * Data customer tidak ditemukan, mis. setelah proses aplikasi dimatikan sistem:
 * repository palsu menyimpan data di memori saja.
 */
@Composable
private fun CustomerNotFound(onRegisterAnother: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Data customer tidak ditemukan", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRegisterAnother, shape = RoundedCornerShape(12.dp)) { Text("Kembali ke Pendaftaran") }
    }
}

private val DATE_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID"))

/** Tampilkan hanya 4 digit awal dan akhir NIK. */
private fun String.maskNik(): String =
    if (length == 16) take(4) + "*".repeat(8) + takeLast(4) else this

private object Color {
    val Success = androidx.compose.ui.graphics.Color(0xFF2E9E4F)
}

@Preview(showBackground = true)
@Composable
private fun SuccessScreenPreview() {
    CustomerRegistrationTheme {
        SuccessScreen(
            customer = Customer(
                id = 1,
                fullName = "Budi Santoso",
                nik = "3273010101900001",
                birthPlace = "Bandung",
                birthDate = LocalDate.of(1990, 1, 1),
                gender = "Laki-laki",
                email = "budi@email.com",
                phone = "081234567890",
                address = "Jl. Merdeka No. 10",
                province = "Jawa Barat",
                city = "Bandung",
                postalCode = "40111",
                username = "budi_s",
                subscribeNewsletter = false,
            ),
            onDone = {},
        )
    }
}
