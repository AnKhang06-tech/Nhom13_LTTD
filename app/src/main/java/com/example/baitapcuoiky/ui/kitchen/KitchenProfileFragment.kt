package com.example.baitapcuoiky.ui.kitchen

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.ui.customer.LoginActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class KitchenProfileFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kitchen_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnLogout = view.findViewById<Button>(R.id.btnLogout)
        val tvEditProfile = view.findViewById<TextView>(R.id.tvEditProfile)
        val tvHistory = view.findViewById<TextView>(R.id.tvHistory)
        val tvWorkNotif = view.findViewById<TextView>(R.id.tvWorkNotif)
        val tvSupport = view.findViewById<TextView>(R.id.tvSupport)

        loadProfileInfo(view)

        tvEditProfile?.setOnClickListener {
            findNavController().navigate(R.id.kitchenEditProfileFragment)
        }

        tvHistory?.setOnClickListener {
            findNavController().navigate(R.id.kitchenHistoryFragment)
        }

        tvWorkNotif?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Thông báo công việc")
                .setMessage("Bạn đang bật nhận thông báo đơn mới và cảnh báo dị ứng trong ca sáng (08:00–14:00).")
                .setPositiveButton("Đóng", null)
                .show()
        }

        tvSupport?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Hỗ trợ vận hành")
                .setMessage("Hotline Quản lý Bếp Quận 1: 1900 6868\nEmail hỗ trợ: support@nutrimeal.vn")
                .setPositiveButton("Đóng", null)
                .show()
        }

        view.findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)?.selectedItemId =
                R.id.kitchenWorkFragment
        }

        btnLogout?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn kết thúc phiên làm việc?")
                .setPositiveButton("Đăng xuất") { _, _ ->
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
<<<<<<< HEAD
        view?.let { v ->
            val name = CustomerStore.userName.ifEmpty { "Cao Phạm Nhật Quang" }
            val email = CustomerStore.userEmail.ifEmpty { "nhatquang123@gmail.com" }
            val phone = CustomerStore.userPhone.ifEmpty { "0903 567 890" }
            v.findViewById<TextView>(R.id.tvKitchenInitial)?.text = name.trim().takeLast(1).uppercase().ifEmpty { "Q" }
            v.findViewById<TextView>(R.id.tvKitchenName)?.text = name
            v.findViewById<TextView>(R.id.tvKitchenEmail)?.text = email
            v.findViewById<TextView>(R.id.tvKitchenPhone)?.text = phone
        }
    }
}
=======
        view?.let { loadProfileInfo(it) }
    }

    private fun loadProfileInfo(view: View) {
        val prefs = requireContext().getSharedPreferences("kitchen_profile_prefs", Context.MODE_PRIVATE)
        val name = prefs.getString("full_name", "Cao Phạm Nhật Quang") ?: "Cao Phạm Nhật Quang"
        val phone = prefs.getString("phone", "0903 567 890") ?: "0903 567 890"
        val email = prefs.getString("email", "nhatquang123@gmail.com") ?: "nhatquang123@gmail.com"

        view.findViewById<TextView>(R.id.tvProfileName)?.text = name
        view.findViewById<TextView>(R.id.tvProfilePhone)?.text = phone
        view.findViewById<TextView>(R.id.tvProfileEmail)?.text = email

        val initial = name.trim().split(" ").lastOrNull()?.firstOrNull()?.uppercaseChar()?.toString() ?: "Q"
        view.findViewById<TextView>(R.id.tvAvatar)?.text = initial
    }
}
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
