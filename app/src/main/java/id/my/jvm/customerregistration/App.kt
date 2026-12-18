package id.my.jvm.customerregistration

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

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

/** Titik awal graph dependency Hilt; menggantikan AppContainer dari DI manual. */
@HiltAndroidApp
class App : Application()
