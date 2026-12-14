package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
import com.google.android.material.button.MaterialButton

class ProfileFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.rowEditProfile).setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }
        view.findViewById<View>(R.id.rowNutritionStats).setOnClickListener {
            startActivity(Intent(requireContext(), NutritionStatsActivity::class.java))
        }
        view.findViewById<View>(R.id.rowSetupGoal).setOnClickListener {
            startActivity(Intent(requireContext(), ProfileSetupActivity::class.java))
        }
        view.findViewById<View>(R.id.rowMyOrders).setOnClickListener {
            (activity as? MainActivity)?.openTab(R.id.nav_orders)
        }
        view.findViewById<View>(R.id.rowMyCart).setOnClickListener {
            startActivity(Intent(requireContext(), CartActivity::class.java))
        }

        // Xác nhận đăng xuất khỏi NutriMeal (Màn 15 Hồ sơ • Xác nhận)
        view.findViewById<MaterialButton>(R.id.btnCustomerLogout).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Đăng xuất khỏi NutriMeal?")
                .setMessage("Thông tin hồ sơ và lịch ăn của bạn vẫn được lưu. Bạn cần đăng nhập lại để đặt bữa ăn.")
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
        view?.let { v ->
            val initial = CustomerStore.userName.trim().takeLast(1).uppercase()
            v.findViewById<TextView>(R.id.tvProfileInitial).text = initial.ifEmpty { "N" }
            v.findViewById<TextView>(R.id.tvProfileName).text = CustomerStore.userName
            v.findViewById<TextView>(R.id.tvProfileEmailPhone).text =
                "${CustomerStore.userEmail} • ${CustomerStore.userPhone}"
            v.findViewById<TextView>(R.id.tvProfileGoalBadge).text = CustomerStore.userGoal
        }
    }
}
