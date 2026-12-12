package com.example.baitapcuoiky.ui.kitchen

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

        tvEditProfile?.setOnClickListener {
            findNavController().navigate(R.id.kitchenEditProfileFragment)
        }

        tvHistory?.setOnClickListener {
            findNavController().navigate(R.id.kitchenHistoryFragment)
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
}