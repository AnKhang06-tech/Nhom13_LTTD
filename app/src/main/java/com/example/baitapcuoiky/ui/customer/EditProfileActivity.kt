package com.example.baitapcuoiky.ui.customer

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.UserViewModel
import com.google.android.material.button.MaterialButton

class EditProfileActivity : AppCompatActivity() {

    private val userViewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btnCancelEdit).setOnClickListener { finish() }

        val etName = findViewById<EditText>(R.id.etFullName).apply { setText(CustomerStore.userName) }
        val etPhone = findViewById<EditText>(R.id.etPhone).apply { setText(CustomerStore.userPhone) }
        val etEmail = findViewById<EditText>(R.id.etEmail).apply { setText(CustomerStore.userEmail) }
        val tvPhoneErr = findViewById<TextView>(R.id.tvPhoneError)
        val tvBanner = findViewById<TextView>(R.id.tvProfileStatusBanner)

        val spinnerGoal = findViewById<Spinner>(R.id.spinnerGoal)
        val goals = listOf("Tăng cơ • Giàu protein", "Giảm cân • Kiểm soát calo", "Ăn chay • Đạm thực vật", "Cân bằng dinh dưỡng")
        spinnerGoal.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, goals)
        val currentIdx = goals.indexOfFirst { it.equals(CustomerStore.userGoal, ignoreCase = true) }
        if (currentIdx >= 0) spinnerGoal.setSelection(currentIdx)

        findViewById<MaterialButton>(R.id.btnSaveEdit).setOnClickListener {
            val rawPhone = etPhone.text.toString().replace(" ", "").trim()
            if (rawPhone.length != 10) {
                tvPhoneErr.visibility = View.VISIBLE
                tvBanner.setBackgroundResource(R.drawable.bg_banner_error)
                tvBanner.setTextColor(0xFFB91C1C.toInt())
                tvBanner.text = "Chưa lưu thay đổi. Vui lòng sửa trường được đánh dấu."
                tvBanner.visibility = View.VISIBLE
                return@setOnClickListener
            }

            tvPhoneErr.visibility = View.GONE
            val currentEmail = CustomerStore.userEmail
            CustomerStore.userName = etName.text.toString().trim().ifEmpty { CustomerStore.userName }
            CustomerStore.userPhone = etPhone.text.toString().trim()
            CustomerStore.userEmail = etEmail.text.toString().trim().ifEmpty { currentEmail }
            CustomerStore.userGoal = spinnerGoal.selectedItem.toString()

            userViewModel.updateProfile(
                email = currentEmail,
                name = CustomerStore.userName,
                phone = CustomerStore.userPhone,
                goal = CustomerStore.userGoal
            )

            tvBanner.setBackgroundResource(R.drawable.bg_banner_mint)
            tvBanner.setTextColor(0xFF1B5E3A.toInt())
            tvBanner.text = "Đã lưu thông tin cá nhân thành công."
            tvBanner.visibility = View.VISIBLE
        }
    }
}
