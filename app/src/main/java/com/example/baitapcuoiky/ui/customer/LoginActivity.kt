package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.admin.AdminDashboardActivity
import com.example.baitapcuoiky.ui.delivery.DeliveryMainActivity
import com.example.baitapcuoiky.ui.kitchen.KitchenMainActivity
import com.example.baitapcuoiky.viewmodel.UserViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * Đăng nhập chung với phân quyền 4 vai trò qua Room Database (UserViewModel):
 * - Admin (Nguyễn An Khang): ankhang123@gmail.com / ankhang123 -> AdminDashboardActivity
 * - Khách hàng (Nguyễn Quang Nhật): quangnhat123@gmail.com / quangnhat123 -> ProfileSetupActivity -> MainActivity
 * - Bếp (Cao Phạm Nhật Quang): nhatquang123@gmail.com / nhatquang123 -> KitchenMainActivity
 * - Giao hàng (Nguyễn Phú Huy): phuhuy123@gmail.com / phuhuy123 -> DeliveryMainActivity
 */
class LoginActivity : AppCompatActivity() {

    private companion object {
        const val MAX_ATTEMPTS = 5
    }

    private var attemptsLeft = MAX_ATTEMPTS
    private val userViewModel: UserViewModel by viewModels()

    private lateinit var tilAccount: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etAccount: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var bannerError: View
    private lateinit var tvBanner: TextView
    private lateinit var btnLogin: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        tilAccount = findViewById(R.id.tilAccount)
        tilPassword = findViewById(R.id.tilPassword)
        etAccount = findViewById(R.id.etAccount)
        etPassword = findViewById(R.id.etPassword)
        bannerError = findViewById(R.id.bannerError)
        tvBanner = findViewById(R.id.tvBanner)
        btnLogin = findViewById(R.id.btnLogin)

        btnLogin.setOnClickListener { attemptLogin() }
        findViewById<TextView>(R.id.tvRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        findViewById<TextView>(R.id.tvForgot).setOnClickListener {
            Toast.makeText(this, "Tính năng quên mật khẩu", Toast.LENGTH_SHORT).show()
        }
    }

    private fun attemptLogin() {
        tilAccount.error = null
        tilPassword.error = null
        bannerError.visibility = View.GONE

        val account = etAccount.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString().orEmpty()

        if (account.isEmpty()) {
            tilAccount.error = "Vui lòng nhập tài khoản hoặc email."
            return
        }
        if (password.isEmpty()) {
            tilPassword.error = "Vui lòng nhập mật khẩu."
            return
        }

        btnLogin.isEnabled = false
        userViewModel.login(account, password) { user ->
            btnLogin.isEnabled = true
            if (user == null) {
                showError()
                return@login
            }
            if (user.isBlocked) {
                val blockedMsg = "Tài khoản của bạn đã bị khóa bởi quản trị viên"
                tilAccount.error = blockedMsg
                tvBanner.text = blockedMsg
                bannerError.visibility = View.VISIBLE
                Toast.makeText(this, blockedMsg, Toast.LENGTH_LONG).show()
                return@login
            }

            CustomerStore.userName = user.name
            CustomerStore.userEmail = user.email
            CustomerStore.userPhone = user.phone
            CustomerStore.userGoal = user.goal
            CustomerStore.userAddressTitle = user.addressTitle
            CustomerStore.userAddressDetail = user.addressDetail
            CustomerStore.userDailyKcalTarget = user.dailyKcalTarget
            CustomerStore.userAllergyNote = user.allergyNote

            val targetIntent = when (user.role) {
                "admin" -> {
                    Toast.makeText(this, "Xin chào Admin ${user.name}!", Toast.LENGTH_SHORT).show()
                    Intent(this, AdminDashboardActivity::class.java)
                }
                "kitchen" -> {
                    Toast.makeText(this, "Xin chào Bếp trưởng ${user.name}!", Toast.LENGTH_SHORT).show()
                    Intent(this, KitchenMainActivity::class.java)
                }
                "delivery" -> {
                    Toast.makeText(this, "Xin chào Shipper ${user.name}!", Toast.LENGTH_SHORT).show()
                    Intent(this, DeliveryMainActivity::class.java)
                }
                else -> {
                    Toast.makeText(this, "Xin chào ${user.name}!", Toast.LENGTH_SHORT).show()
                    Intent(this, ProfileSetupActivity::class.java)
                }
            }

            targetIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(targetIntent)
            finish()
        }
    }

    private fun showError() {
        attemptsLeft = (attemptsLeft - 1).coerceAtLeast(0)
        tilPassword.error = "Email hoặc mật khẩu chưa đúng."
        tvBanner.text = "Không thể đăng nhập. Bạn còn $attemptsLeft lần thử."
        bannerError.visibility = View.VISIBLE
    }
}
