package id.my.jvm.customerregistration.di

import id.my.jvm.customerregistration.data.repository.FakeCustomerRepository
import id.my.jvm.customerregistration.data.repository.FakeRegionRepository
import id.my.jvm.customerregistration.domain.repository.CustomerRepository
import id.my.jvm.customerregistration.domain.repository.RegionRepository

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

/**
 * DI manual: satu tempat untuk membuat dan menyambungkan dependency.
 * Dibuat sekali di [id.my.jvm.customerregistration.App].
 */
class AppContainer {
    val customerRepository: CustomerRepository by lazy { FakeCustomerRepository() }
    val regionRepository: RegionRepository by lazy { FakeRegionRepository() }
}
