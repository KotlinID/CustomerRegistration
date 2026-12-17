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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.my.jvm.customerregistration.R
import id.my.jvm.customerregistration.domain.model.CustomerForm
import id.my.jvm.customerregistration.ui.components.StepIndicator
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

/**
 * Route: mengambil [RegistrationViewModel] dan meneruskan state + event ke layar stateless.
 */
@Composable
fun RegistrationRoute(
    modifier: Modifier = Modifier,
    viewModel: RegistrationViewModel = viewModel(factory = RegistrationViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.submitted) {
        SuccessScreen(form = uiState.form, onDone = viewModel::onRegisterAnother, modifier = modifier)
        return
    }

    RegistrationScreen(
        uiState = uiState,
        onFormChange = viewModel::onFormChange,
        onNext = viewModel::onNext,
        onBack = viewModel::onBack,
        onSubmitErrorShown = viewModel::onSubmitErrorShown,
        modifier = modifier,
    )
}

/**
 * Screen stateless: hanya menggambar [uiState] dan meneruskan aksi user lewat lambda.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    uiState: RegistrationUiState,
    onFormChange: (CustomerForm) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSubmitErrorShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = uiState.step
    val submitting = uiState.submitting
    val focusManager = LocalFocusManager.current

    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = step > 0 && !submitting, onBack = onBack)

    // Event sekali jalan disimpan di state; UI memberi tahu ViewModel setelah ditampilkan.
    uiState.submitError?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message)
            onSubmitErrorShown()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pendaftaran Customer") },
                navigationIcon = {
                    if (step > 0) {
                        IconButton(onClick = onBack, enabled = !submitting) {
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
                            onClick = onBack,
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
                            onNext()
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
                            Text(if (uiState.isLastStep) "Daftar Sekarang" else "Lanjut")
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
            StepIndicator(steps = RegistrationUiState.STEPS, current = step)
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
                        when (target) {
                            0 -> PersonalInfoStep(uiState.form, uiState.errors, onFormChange)
                            1 -> ContactAddressStep(uiState.form, uiState.errors, uiState.provinces, uiState.cities, onFormChange)
                            else -> AccountStep(uiState.form, uiState.errors, onFormChange)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Langkah ${step + 1} dari ${RegistrationUiState.STEPS.size}",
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
    CustomerRegistrationTheme {
        RegistrationScreen(
            uiState = RegistrationUiState(),
            onFormChange = {},
            onNext = {},
            onBack = {},
            onSubmitErrorShown = {},
        )
    }
}
