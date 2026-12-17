package id.my.jvm.customerregistration.ui.registration

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.my.jvm.customerregistration.R
import id.my.jvm.customerregistration.data.CustomerForm
import id.my.jvm.customerregistration.data.CustomerFormValidator
import id.my.jvm.customerregistration.data.Field
import id.my.jvm.customerregistration.ui.components.StepIndicator
import id.my.jvm.customerregistration.ui.theme.CustomerRegistrationTheme
import kotlinx.coroutines.delay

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

private val STEPS = listOf("Data Pribadi", "Kontak & Alamat", "Akun")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(modifier: Modifier = Modifier) {
    var form by rememberSaveable(stateSaver = CustomerForm.Saver) { mutableStateOf(CustomerForm()) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    // Error hanya ditampilkan setelah user menekan "Lanjut" pada step tersebut.
    var showErrors by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val errors: Map<Field, String> =
        if (showErrors) CustomerFormValidator.validateStep(step, form) else emptyMap()

    // Simulasi proses kirim data (UI only, tanpa backend).
    LaunchedEffect(submitting) {
        if (submitting) {
            delay(1500)
            submitting = false
            submitted = true
        }
    }

    if (submitted) {
        SuccessScreen(
            form = form,
            onDone = {
                form = CustomerForm()
                step = 0
                showErrors = false
                submitted = false
            },
            modifier = modifier,
        )
        return
    }

    BackHandler(enabled = step > 0 && !submitting) {
        showErrors = false
        step--
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pendaftaran Customer") },
                navigationIcon = {
                    if (step > 0) {
                        IconButton(onClick = { showErrors = false; step-- }, enabled = !submitting) {
                            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Kembali")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { showErrors = false; step-- },
                            enabled = !submitting,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                        ) { Text("Kembali") }
                    }
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            if (CustomerFormValidator.validateStep(step, form).isEmpty()) {
                                showErrors = false
                                if (step < STEPS.lastIndex) step++ else submitting = true
                            } else {
                                showErrors = true
                            }
                        },
                        enabled = !submitting,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        if (submitting) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        } else {
                            Text(if (step < STEPS.lastIndex) "Lanjut" else "Daftar Sekarang")
                        }
                    }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            StepIndicator(steps = STEPS, current = step)
            Spacer(Modifier.height(20.dp))
            ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.padding(20.dp)) {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = {
                            val forward = targetState > initialState
                            (slideInHorizontally { if (forward) it / 3 else -it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { if (forward) -it / 3 else it / 3 } + fadeOut())
                        },
                        label = "stepContent",
                    ) { target ->
                        val update: (CustomerForm) -> Unit = { form = it }
                        when (target) {
                            0 -> PersonalInfoStep(form, errors, update)
                            1 -> ContactAddressStep(form, errors, update)
                            else -> AccountStep(form, errors, update)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Langkah ${step + 1} dari ${STEPS.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally),
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RegistrationScreenPreview() {
    CustomerRegistrationTheme { RegistrationScreen() }
}
