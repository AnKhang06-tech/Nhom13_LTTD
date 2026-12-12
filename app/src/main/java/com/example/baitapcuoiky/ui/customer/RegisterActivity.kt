package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.UserEntity
import com.example.baitapcuoiky.viewmodel.UserViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : AppCompatActivity() {

    private val userViewModel: UserViewModel by viewModels()

    private lateinit var tilName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPhone: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirm: TextInputLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        tilName = findViewById(R.id.tilName)
        tilEmail = findViewById(R.id.tilEmail)
        tilPhone = findViewById(R.id.tilPhone)
        tilPassword = findViewById(R.id.tilPassword)
        tilConfirm = findViewById(R.id.tilConfirm)

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        findViewById<MaterialButton>(R.id.btnRegister).setOnClickListener { submit() }
    }

    private fun text(id: Int) = findViewById<TextInputEditText>(id).text?.toString()?.trim().orEmpty()

    private fun submit() {
        listOf(tilName, tilEmail, tilPhone, tilPassword, tilConfirm).forEach { it.error = null }

        val name = text(R.id.etName)
        val email = text(R.id.etEmail)
        val phone = text(R.id.etPhone).replace(" ", "")
        val password = findViewById<TextInputEditText>(R.id.etPassword).text?.toString().orEmpty()
        val confirm = findViewById<TextInputEditText>(R.id.etConfirm).text?.toString().orEmpty()
        val agreed = findViewById<MaterialCheckBox>(R.id.cbTerms).isChecked

        var ok = true
        if (name.isEmpty()) { tilName.error = "Vui lòng nhập họ và tên."; ok = false }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { tilEmail.error = "Vui lòng nhập email hợp lệ."; ok = false }
        if (!phone.matches(Regex("^0\\d{9,10}$"))) { tilPhone.error = "Số điện thoại chưa hợp lệ."; ok = false }
        if (password.length < 6) { tilPassword.error = "Mật khẩu tối thiểu 6 ký tự."; ok = false }
        if (confirm != password) { tilConfirm.error = "Mật khẩu xác nhận chưa khớp."; ok = false }
        if (!agreed) {
            Toast.makeText(this, "Bạn cần đồng ý Điều khoản & Chính sách bảo mật.", Toast.LENGTH_SHORT).show()
            ok = false
        }
        if (!ok) return

        val newUser = UserEntity(
            email = email,
            username = email.substringBefore("@"),
            password = password,
            name = name,
            phone = phone,
            role = "customer"
        )
        userViewModel.register(newUser) { created ->
            if (!created) {
                tilEmail.error = "Email này đã được đăng ký."
                return@register
            }
            CustomerStore.userName = name
            CustomerStore.userEmail = email
            CustomerStore.userPhone = phone
            Toast.makeText(this, "Tạo tài khoản thành công", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ProfileSetupActivity::class.java))
            finish()
        }
    }
}
