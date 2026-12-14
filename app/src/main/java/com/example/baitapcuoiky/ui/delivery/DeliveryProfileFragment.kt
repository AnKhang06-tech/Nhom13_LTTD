package com.example.baitapcuoiky.ui.delivery

<<<<<<< HEAD
=======
import android.content.Context
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
<<<<<<< HEAD
import android.widget.Toast
=======
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
<<<<<<< HEAD
import com.example.baitapcuoiky.ui.customer.CustomerStore
=======
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
import com.example.baitapcuoiky.ui.customer.LoginActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class DeliveryProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

<<<<<<< HEAD
=======
        loadProfileInfo(view)

>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
        view.findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.deliveryBottomNav)?.selectedItemId =
                R.id.deliveryWorkFragment
        }

        view.findViewById<LinearLayout>(R.id.llEditProfile).setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_edit)
        }

        view.findViewById<LinearLayout>(R.id.llHistory).setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.deliveryBottomNav)?.selectedItemId =
                R.id.deliveryHistoryFragment
        }

        view.findViewById<LinearLayout>(R.id.llNotifications).setOnClickListener {
<<<<<<< HEAD
            Toast.makeText(requireContext(), "Chưa có thông báo mới", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<LinearLayout>(R.id.llSupport).setOnClickListener {
            Toast.makeText(requireContext(), "Hotline hỗ trợ vận hành: 1900 1234", Toast.LENGTH_SHORT).show()
=======
            AlertDialog.Builder(requireContext())
                .setTitle("Thông báo công việc")
                .setMessage("Bạn đang bật nhận thông báo đơn mới sẵn sàng tại bếp trong ca 09:00–18:00.")
                .setPositiveButton("Đóng", null)
                .show()
        }

        view.findViewById<LinearLayout>(R.id.llSupport).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Hỗ trợ vận hành")
                .setMessage("Hotline Điều phối Giao hàng: 1900 1234\nEmail hỗ trợ: delivery@nutrimeal.vn")
                .setPositiveButton("Đóng", null)
                .show()
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
        }

        view.findViewById<Button>(R.id.btnLogout).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn kết thúc ca làm và đăng xuất không?")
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
            val name = CustomerStore.userName.ifEmpty { "Nguyễn Phú Huy" }
            val email = CustomerStore.userEmail.ifEmpty { "phuhuy123@gmail.com" }
            val phone = CustomerStore.userPhone.ifEmpty { "0908 456 123" }
            v.findViewById<TextView>(R.id.tvDeliveryInitial)?.text = name.trim().takeLast(1).uppercase().ifEmpty { "H" }
            v.findViewById<TextView>(R.id.tvDeliveryName)?.text = name
            v.findViewById<TextView>(R.id.tvDeliveryEmail)?.text = email
            v.findViewById<TextView>(R.id.tvDeliveryPhone)?.text = phone
        }
    }
}
=======
        view?.let { loadProfileInfo(it) }
    }

    private fun loadProfileInfo(view: View) {
        val prefs = requireContext().getSharedPreferences("delivery_profile_prefs", Context.MODE_PRIVATE)
        val name = prefs.getString("full_name", "Nguyễn Phú Huy") ?: "Nguyễn Phú Huy"
        val phone = prefs.getString("phone", "0908 456 123") ?: "0908 456 123"
        val email = prefs.getString("email", "phuhuy123@gmail.com") ?: "phuhuy123@gmail.com"
        val vehicle = prefs.getString("vehicle", "Xe máy • 59-T1 248.36") ?: "Xe máy • 59-T1 248.36"

        view.findViewById<TextView>(R.id.tvDeliveryProfileName)?.text = name
        view.findViewById<TextView>(R.id.tvDeliveryProfilePhone)?.text = phone
        view.findViewById<TextView>(R.id.tvDeliveryProfileEmail)?.text = email
        view.findViewById<TextView>(R.id.tvDeliveryProfileVehicle)?.text = "$vehicle • Ca 09:00–18:00"

        val initial = name.trim().split(" ").lastOrNull()?.firstOrNull()?.uppercaseChar()?.toString() ?: "H"
        view.findViewById<TextView>(R.id.tvDeliveryAvatar)?.text = initial
    }
}
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
