package id.my.jvm.customerregistration.ui.registration

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import id.my.jvm.customerregistration.R
import id.my.jvm.customerregistration.data.CustomerForm
import id.my.jvm.customerregistration.data.CustomerFormValidator
import id.my.jvm.customerregistration.data.Field
import id.my.jvm.customerregistration.ui.components.AppTextField
import id.my.jvm.customerregistration.ui.components.DateField
import id.my.jvm.customerregistration.ui.components.DropdownField
import id.my.jvm.customerregistration.ui.components.PasswordField
import id.my.jvm.customerregistration.ui.components.PasswordStrengthIndicator
import id.my.jvm.customerregistration.ui.components.RadioGroupField
import id.my.jvm.customerregistration.ui.components.SectionTitle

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

private val digitsOnly: (String) -> String = { it.filter(Char::isDigit) }

@Composable
fun PersonalInfoStep(
    form: CustomerForm,
    errors: Map<Field, String>,
    onChange: (CustomerForm) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle("Data Pribadi", "Isi sesuai dengan KTP Anda")
        Spacer(Modifier.padding(4.dp))
        AppTextField(
            value = form.fullName,
            onValueChange = { onChange(form.copy(fullName = it)) },
            label = "Nama Lengkap",
            icon = R.drawable.ic_person,
            error = errors[Field.FullName],
        )
        AppTextField(
            value = form.nik,
            onValueChange = { onChange(form.copy(nik = digitsOnly(it))) },
            label = "NIK",
            icon = R.drawable.ic_badge,
            keyboardType = KeyboardType.Number,
            maxLength = 16,
            error = errors[Field.Nik],
        )
        AppTextField(
            value = form.birthPlace,
            onValueChange = { onChange(form.copy(birthPlace = it)) },
            label = "Tempat Lahir",
            icon = R.drawable.ic_place,
            error = errors[Field.BirthPlace],
        )
        DateField(
            valueText = form.birthDateText,
            selectedMillis = form.birthDateMillis,
            onDateSelected = { onChange(form.copy(birthDateMillis = it)) },
            label = "Tanggal Lahir",
            error = errors[Field.BirthDate],
        )
        RadioGroupField(
            label = "Jenis Kelamin",
            options = CustomerForm.GENDERS,
            selected = form.gender,
            onSelected = { onChange(form.copy(gender = it)) },
            error = errors[Field.Gender],
        )
    }
}

@Composable
fun ContactAddressStep(
    form: CustomerForm,
    errors: Map<Field, String>,
    onChange: (CustomerForm) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle("Kontak & Alamat", "Kami akan menghubungi Anda melalui data ini")
        Spacer(Modifier.padding(4.dp))
        AppTextField(
            value = form.email,
            onValueChange = { onChange(form.copy(email = it.trim())) },
            label = "Email",
            placeholder = "nama@email.com",
            icon = R.drawable.ic_email,
            keyboardType = KeyboardType.Email,
            error = errors[Field.Email],
        )
        AppTextField(
            value = form.phone,
            onValueChange = { onChange(form.copy(phone = digitsOnly(it))) },
            label = "Nomor HP",
            placeholder = "08xxxxxxxxxx",
            icon = R.drawable.ic_phone,
            keyboardType = KeyboardType.Phone,
            maxLength = 13,
            error = errors[Field.Phone],
        )
        AppTextField(
            value = form.address,
            onValueChange = { onChange(form.copy(address = it)) },
            label = "Alamat Lengkap",
            placeholder = "Nama jalan, nomor rumah, RT/RW",
            icon = R.drawable.ic_home,
            singleLine = false,
            minLines = 3,
            imeAction = ImeAction.Default,
            error = errors[Field.Address],
        )
        DropdownField(
            value = form.province,
            options = CustomerForm.PROVINCES.keys.toList(),
            onSelected = { if (it != form.province) onChange(form.copy(province = it, city = "")) },
            label = "Provinsi",
            icon = R.drawable.ic_place,
            error = errors[Field.Province],
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DropdownField(
                value = form.city,
                options = CustomerForm.PROVINCES[form.province].orEmpty(),
                onSelected = { onChange(form.copy(city = it)) },
                label = "Kota/Kab.",
                icon = R.drawable.ic_place,
                enabled = form.province.isNotBlank(),
                error = errors[Field.City],
                modifier = Modifier.weight(1.4f),
            )
            AppTextField(
                value = form.postalCode,
                onValueChange = { onChange(form.copy(postalCode = digitsOnly(it).take(5))) },
                label = "Kode Pos",
                icon = R.drawable.ic_home,
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                error = errors[Field.PostalCode],
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun AccountStep(
    form: CustomerForm,
    errors: Map<Field, String>,
    onChange: (CustomerForm) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle("Buat Akun", "Gunakan untuk masuk ke aplikasi")
        Spacer(Modifier.padding(4.dp))
        AppTextField(
            value = form.username,
            onValueChange = { onChange(form.copy(username = it.trim())) },
            label = "Username",
            icon = R.drawable.ic_account_circle,
            error = errors[Field.Username],
        )
        PasswordField(
            value = form.password,
            onValueChange = { onChange(form.copy(password = it)) },
            label = "Password",
            error = errors[Field.Password],
        )
        if (form.password.isNotEmpty()) {
            PasswordStrengthIndicator(
                score = CustomerFormValidator.passwordStrength(form.password),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
        PasswordField(
            value = form.confirmPassword,
            onValueChange = { onChange(form.copy(confirmPassword = it)) },
            label = "Konfirmasi Password",
            imeAction = ImeAction.Done,
            error = errors[Field.ConfirmPassword],
        )

        CheckboxRow(
            checked = form.subscribeNewsletter,
            onCheckedChange = { onChange(form.copy(subscribeNewsletter = it)) },
        ) {
            Text("Kirimi saya info promo & penawaran terbaru")
        }
        CheckboxRow(
            checked = form.agreeTerms,
            onCheckedChange = { onChange(form.copy(agreeTerms = it)) },
        ) {
            Text(
                buildAnnotatedString {
                    append("Saya menyetujui ")
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) {
                        append("Syarat & Ketentuan")
                    }
                    append(" serta ")
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) {
                        append("Kebijakan Privasi")
                    }
                },
            )
        }
        errors[Field.AgreeTerms]?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
    }
}

@Composable
private fun CheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    content: @Composable () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(4.dp))
        content()
    }
}
