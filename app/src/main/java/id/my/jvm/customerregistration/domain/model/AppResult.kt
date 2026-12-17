package id.my.jvm.customerregistration.domain.model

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

/** Hasil eksplisit dari data layer: sukses atau gagal, tanpa melempar exception ke UI. */
sealed interface AppResult<out T> {
    data class Ok<T>(val data: T) : AppResult<T>
    data class Err(val error: AppError) : AppResult<Nothing>
}

enum class AppError { NETWORK, SERVER, USERNAME_TAKEN, NOT_FOUND, UNKNOWN }
