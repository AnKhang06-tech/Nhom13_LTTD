package com.example.baitapcuoiky.ui.kitchen

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
<<<<<<< HEAD
=======
import android.widget.TextView
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
<<<<<<< HEAD
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.UserViewModel
import com.google.android.material.textfield.TextInputEditText
=======
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang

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

<<<<<<< HEAD
        userViewModel = ViewModelProvider(requireActivity())[UserViewModel::class.java]
        val etName = view.findViewById<TextInputEditText>(R.id.etKitchenName)
        val etPhone = view.findViewById<TextInputEditText>(R.id.etKitchenPhone)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etKitchenEmail)

        etName.setText(CustomerStore.userName)
        etPhone.setText(CustomerStore.userPhone)
        etEmail.setText(CustomerStore.userEmail)
=======
        val tilFullName = view.findViewById<TextInputLayout>(R.id.tilFullName)
        val tilPhone = view.findViewById<TextInputLayout>(R.id.tilPhone)
        val tilEmail = view.findViewById<TextInputLayout>(R.id.tilEmail)

        val etFullName = view.findViewById<TextInputEditText>(R.id.etFullName)
        val etPhone = view.findViewById<TextInputEditText>(R.id.etPhone)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etEmail)

        val tvEditHeaderName = view.findViewById<TextView>(R.id.tvEditHeaderName)
        val tvEditAvatar = view.findViewById<TextView>(R.id.tvEditAvatar)
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang

        val btnCancel = view.findViewById<Button>(R.id.btnCancel)
        val btnSave = view.findViewById<Button>(R.id.btnSave)

        // Nạp dữ liệu hiện tại từ SharedPreferences
        val prefs = requireContext().getSharedPreferences("kitchen_profile_prefs", Context.MODE_PRIVATE)
        val savedName = prefs.getString("full_name", "Cao Phạm Nhật Quang") ?: "Cao Phạm Nhật Quang"
        val savedPhone = prefs.getString("phone", "0903 567 890") ?: "0903 567 890"
        val savedEmail = prefs.getString("email", "nhatquang123@gmail.com") ?: "nhatquang123@gmail.com"

        etFullName.setText(savedName)
        etPhone.setText(savedPhone)
        etEmail.setText(savedEmail)
        tvEditHeaderName.text = savedName
        tvEditAvatar.text = savedName.trim().split(" ").lastOrNull()?.firstOrNull()?.uppercaseChar()?.toString() ?: "Q"

        btnCancel.setOnClickListener {
            findNavController().popBackStack()
<<<<<<< HEAD
        }

        btnSave.setOnClickListener {
            val newName = etName.text?.toString()?.trim().orEmpty().ifEmpty { CustomerStore.userName }
            val newPhone = etPhone.text?.toString()?.trim().orEmpty().ifEmpty { CustomerStore.userPhone }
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
=======
        }

        view.findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            findNavController().popBackStack()
        }

        btnSave.setOnClickListener {
            tilFullName.error = null
            tilPhone.error = null
            tilEmail.error = null

            val fullName = etFullName.text?.toString()?.trim().orEmpty()
            val rawPhone = etPhone.text?.toString()?.trim().orEmpty()
            val cleanPhone = rawPhone.replace("\\s+".toRegex(), "")
            val email = etEmail.text?.toString()?.trim().orEmpty()

            var isValid = true

            if (fullName.isEmpty()) {
                tilFullName.error = "Vui lòng nhập họ và tên"
                isValid = false
            }

            if (!cleanPhone.matches(Regex("^0\\d{9}$"))) {
                tilPhone.error = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0"
                isValid = false
            }

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Email không đúng định dạng"
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            prefs.edit()
                .putString("full_name", fullName)
                .putString("phone", rawPhone)
                .putString("email", email)
                .apply()

            Toast.makeText(requireContext(), "Đã cập nhật hồ sơ thành công", Toast.LENGTH_SHORT).show()
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
            findNavController().popBackStack()
        }
    }
}
