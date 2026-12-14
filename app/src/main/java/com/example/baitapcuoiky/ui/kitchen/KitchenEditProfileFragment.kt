package com.example.baitapcuoiky.ui.kitchen

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.UserViewModel
import com.google.android.material.textfield.TextInputEditText

class KitchenEditProfileFragment : Fragment() {

    private lateinit var userViewModel: UserViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kitchen_edit_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userViewModel = ViewModelProvider(requireActivity())[UserViewModel::class.java]
        val etName = view.findViewById<TextInputEditText>(R.id.etKitchenName)
        val etPhone = view.findViewById<TextInputEditText>(R.id.etKitchenPhone)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etKitchenEmail)

        val btnCancel = view.findViewById<Button>(R.id.btnCancel)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        val prefs = requireContext().getSharedPreferences("kitchen_profile_prefs", Context.MODE_PRIVATE)
        val savedName = prefs.getString("full_name", "Cao Phạm Nhật Quang") ?: "Cao Phạm Nhật Quang"
        val savedPhone = prefs.getString("phone", "0903 567 890") ?: "0903 567 890"
        val savedEmail = prefs.getString("email", "nhatquang123@gmail.com") ?: "nhatquang123@gmail.com"

        etName?.setText(savedName)
        etPhone?.setText(savedPhone)
        etEmail?.setText(savedEmail)
        view.findViewById<TextView>(R.id.tvEditHeaderName)?.text = savedName
        view.findViewById<TextView>(R.id.tvEditAvatar)?.text =
            savedName.trim().split(" ").lastOrNull()?.firstOrNull()?.uppercaseChar()?.toString() ?: "Q"

        btnCancel?.setOnClickListener {
            findNavController().popBackStack()
        }

        btnSave?.setOnClickListener {
            val newName = etName?.text?.toString()?.trim().orEmpty().ifEmpty { CustomerStore.userName }
            val newPhone = etPhone?.text?.toString()?.trim().orEmpty().ifEmpty { CustomerStore.userPhone }
            CustomerStore.userName = newName
            CustomerStore.userPhone = newPhone
            userViewModel.updateProfile(
                email = CustomerStore.userEmail,
                name = newName,
                phone = newPhone,
                goal = CustomerStore.userGoal
            )
            Toast.makeText(requireContext(), "Đã lưu thông tin bếp trưởng", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        view.findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
