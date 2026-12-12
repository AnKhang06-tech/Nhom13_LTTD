package com.example.baitapcuoiky.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.databinding.ActivityAdminUserDetailBinding
import com.example.baitapcuoiky.viewmodel.UserViewModel

class AdminUserDetailActivity : AppCompatActivity() {

    private var _binding: ActivityAdminUserDetailBinding? = null
    private val binding get() = _binding!!
    private val userViewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminUserDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarUserDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarUserDetail.setNavigationOnClickListener { finish() }

        val email = intent.getStringExtra("USER_EMAIL").orEmpty()
        val name = intent.getStringExtra("USER_NAME") ?: "Nguyễn Văn An"
        val contact = intent.getStringExtra("USER_CONTACT") ?: "nguyenvanan@gmail.com • 0905123456"
        val goal = intent.getStringExtra("USER_GOAL") ?: "Mục tiêu: Giảm cân (Eat Clean)"
        var isBlocked = intent.getBooleanExtra("USER_BLOCKED", false)

        binding.tvUserName.text = "Họ tên: $name"
        binding.tvUserContact.text = "Liên hệ: $contact"
        binding.tvUserGoal.text = goal
        binding.btnBlockUser.text = if (isBlocked) "Mở khóa tài khoản" else "Khóa tài khoản"

        binding.btnBlockUser.setOnClickListener {
            if (email.isNotEmpty()) {
                isBlocked = !isBlocked
                userViewModel.updateBlockStatus(email, isBlocked)
                val msg = if (isBlocked) "Đã khóa tài khoản người dùng!" else "Đã mở khóa tài khoản người dùng!"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Đã khóa tài khoản người dùng!", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
