package com.example.baitapcuoiky.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.databinding.ActivityAdminProfileBinding
import com.example.baitapcuoiky.ui.customer.LoginActivity

class AdminProfileActivity : AppCompatActivity() {

    private var _binding: ActivityAdminProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarProfile)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarProfile.setNavigationOnClickListener { finish() }

        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(this, "Chỉnh sửa hồ sơ thành công!", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            Toast.makeText(this, "Đăng xuất thành công", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}


