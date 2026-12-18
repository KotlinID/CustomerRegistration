package id.my.jvm.customerregistration.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import id.my.jvm.customerregistration.ui.registration.RegistrationStepRoute
import id.my.jvm.customerregistration.ui.registration.RegistrationViewModel
import id.my.jvm.customerregistration.ui.success.SuccessRoute

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 06.57
 */

private const val TRANSITION_MS = 300

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = RegistrationGraph,
        modifier = modifier,
        enterTransition = { slideIntoContainer(SlideDirection.Start, tween(TRANSITION_MS)) + fadeIn() },
        exitTransition = { slideOutOfContainer(SlideDirection.Start, tween(TRANSITION_MS)) + fadeOut() },
        popEnterTransition = { slideIntoContainer(SlideDirection.End, tween(TRANSITION_MS)) + fadeIn() },
        popExitTransition = { slideOutOfContainer(SlideDirection.End, tween(TRANSITION_MS)) + fadeOut() },
    ) {
        navigation<RegistrationGraph>(startDestination = PersonalStep) {
            composable<PersonalStep> { entry ->
                RegistrationStepRoute(
                    step = 0,
                    viewModel = entry.registrationViewModel(navController),
                    onNavigateNext = { navController.navigate(ContactStep) },
                    onNavigateBack = navController::navigateUp,
                    onRegistered = navController::navigateToSuccess,
                )
            }
            composable<ContactStep> { entry ->
                RegistrationStepRoute(
                    step = 1,
                    viewModel = entry.registrationViewModel(navController),
                    onNavigateNext = { navController.navigate(AccountStep) },
                    onNavigateBack = navController::navigateUp,
                    onRegistered = navController::navigateToSuccess,
                )
            }
            composable<AccountStep> { entry ->
                RegistrationStepRoute(
                    step = 2,
                    viewModel = entry.registrationViewModel(navController),
                    onNavigateNext = {},
                    onNavigateBack = navController::navigateUp,
                    onRegistered = navController::navigateToSuccess,
                )
            }
        }
        composable<Success> {
            SuccessRoute(
                onRegisterAnother = {
                    navController.navigate(RegistrationGraph) {
                        popUpTo<Success> { inclusive = true }
                    }
                },
            )
        }
    }
}

/** Setelah sukses, seluruh alur pendaftaran dibuang sehingga tombol back tidak kembali ke form. */
private fun NavController.navigateToSuccess(customerId: Long) {
    navigate(Success(customerId)) {
        popUpTo<RegistrationGraph> { inclusive = true }
    }
}

/**
 * ViewModel bersama untuk satu alur: owner-nya entri [RegistrationGraph],
 * sehingga ketiga step memakai instance yang sama.
 */
@Composable
private fun NavBackStackEntry.registrationViewModel(navController: NavController): RegistrationViewModel {
    val parentEntry = remember(this) { navController.getBackStackEntry<RegistrationGraph>() }
    return viewModel(viewModelStoreOwner = parentEntry, factory = RegistrationViewModel.Factory)
}
