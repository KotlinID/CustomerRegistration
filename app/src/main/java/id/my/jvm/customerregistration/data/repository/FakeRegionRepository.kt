package id.my.jvm.customerregistration.data.repository

import id.my.jvm.customerregistration.domain.repository.RegionRepository
import javax.inject.Inject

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

/** Data wilayah statis. Kelak bisa diganti data dari API (single source of truth). */
class FakeRegionRepository @Inject constructor() : RegionRepository {

    private val regions = mapOf(
        "DKI Jakarta" to listOf("Jakarta Pusat", "Jakarta Selatan", "Jakarta Barat", "Jakarta Timur", "Jakarta Utara"),
        "Jawa Barat" to listOf("Bandung", "Bekasi", "Bogor", "Depok", "Cimahi", "Tasikmalaya"),
        "Jawa Tengah" to listOf("Semarang", "Surakarta", "Magelang", "Pekalongan"),
        "DI Yogyakarta" to listOf("Yogyakarta", "Sleman", "Bantul"),
        "Jawa Timur" to listOf("Surabaya", "Malang", "Sidoarjo", "Kediri"),
        "Bali" to listOf("Denpasar", "Badung", "Gianyar"),
    )

    override fun provinces(): List<String> = regions.keys.toList()

    override fun cities(province: String): List<String> = regions[province].orEmpty()
}
