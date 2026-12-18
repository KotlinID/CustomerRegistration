package id.my.jvm.customerregistration.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.my.jvm.customerregistration.data.repository.FakeCustomerRepository
import id.my.jvm.customerregistration.data.repository.FakeRegionRepository
import id.my.jvm.customerregistration.domain.repository.CustomerRepository
import id.my.jvm.customerregistration.domain.repository.RegionRepository
import javax.inject.Singleton

/**
 * Created by IntelliJ IDEA.
 * Project : CustomerRegistration
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 18/12/26
 * Time: 07.05
 */

/**
 * Memetakan interface domain ke implementasinya. Mengganti sumber data (mis. ke Retrofit di Sesi 3)
 * cukup dengan mengubah binding di sini; ViewModel tidak ikut berubah.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCustomerRepository(impl: FakeCustomerRepository): CustomerRepository

    @Binds
    @Singleton
    abstract fun bindRegionRepository(impl: FakeRegionRepository): RegionRepository
}
