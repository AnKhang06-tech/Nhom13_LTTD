package com.example.baitapcuoiky.ui.delivery

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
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
            Toast.makeText(requireContext(), "Chưa có thông báo mới", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<LinearLayout>(R.id.llSupport).setOnClickListener {
            Toast.makeText(requireContext(), "Hotline hỗ trợ vận hành: 1900 1234", Toast.LENGTH_SHORT).show()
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
