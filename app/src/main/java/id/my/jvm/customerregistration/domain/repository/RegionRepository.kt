package id.my.jvm.customerregistration.domain.repository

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

/** Sumber data wilayah (provinsi & kota/kabupaten). */
interface RegionRepository {
    fun provinces(): List<String>
    fun cities(province: String): List<String>
}
