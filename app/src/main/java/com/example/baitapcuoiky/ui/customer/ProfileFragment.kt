package com.example.baitapcuoiky.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
<<<<<<< HEAD
<<<<<<< HEAD
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
=======
import androidx.fragment.app.viewModels
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.UserViewModel
>>>>>>> origin/GiaoDienApp_Customer_Nhat
=======
import com.example.baitapcuoiky.MainActivity
import com.example.baitapcuoiky.R
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
import com.google.android.material.button.MaterialButton

class ProfileFragment : Fragment() {

<<<<<<< HEAD
<<<<<<< HEAD
=======
    private val userViewModel: UserViewModel by viewModels()

>>>>>>> origin/GiaoDienApp_Customer_Nhat
=======
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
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

<<<<<<< HEAD
<<<<<<< HEAD
        // Xác nhận đăng xuất khỏi NutriMeal (Màn 15 Hồ sơ • Xác nhận)
=======
        // Lắng nghe dữ liệu người dùng thật từ bảng users trong Room
        userViewModel.getUserByEmailLive(CustomerStore.userEmail).observe(viewLifecycleOwner) { user ->
            val name = user?.name ?: CustomerStore.userName
            val email = user?.email ?: CustomerStore.userEmail
            val phone = user?.phone ?: CustomerStore.userPhone
            val goal = user?.goal ?: CustomerStore.userGoal

            if (user != null) {
                CustomerStore.userName = user.name
                CustomerStore.userPhone = user.phone
                CustomerStore.userGoal = user.goal
                CustomerStore.userDailyKcalTarget = user.dailyKcalTarget
                CustomerStore.userAddressDetail = user.addressDetail
                CustomerStore.userAllergyNote = user.allergyNote
            }

            val initial = name.trim().substringAfterLast(' ').take(1).uppercase().ifEmpty { "N" }
            view.findViewById<TextView>(R.id.tvProfileInitial).text = initial
            view.findViewById<TextView>(R.id.tvProfileName).text = name
            view.findViewById<TextView>(R.id.tvProfileEmailPhone).text = "$email • $phone"
            view.findViewById<TextView>(R.id.tvProfileGoalBadge).text = goal
        }

>>>>>>> origin/GiaoDienApp_Customer_Nhat
=======
        // Xác nhận đăng xuất khỏi NutriMeal (Màn 15 Hồ sơ • Xác nhận)
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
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
<<<<<<< HEAD
<<<<<<< HEAD
=======
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang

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
<<<<<<< HEAD
=======
>>>>>>> origin/GiaoDienApp_Customer_Nhat
=======
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
}