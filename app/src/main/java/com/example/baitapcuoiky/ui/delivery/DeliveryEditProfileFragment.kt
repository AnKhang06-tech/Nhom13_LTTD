package com.example.baitapcuoiky.ui.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.UserViewModel

class DeliveryEditProfileFragment : Fragment() {

    private lateinit var userViewModel: UserViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_edit_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userViewModel = ViewModelProvider(requireActivity())[UserViewModel::class.java]
        val etName = view.findViewById<EditText>(R.id.etFullName)
        val etPhone = view.findViewById<EditText>(R.id.etPhone)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)

        etName.setText(CustomerStore.userName)
        etPhone.setText(CustomerStore.userPhone)
        etEmail.setText(CustomerStore.userEmail)

        view.findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
            val newName = etName.text.toString().trim().ifEmpty { CustomerStore.userName }
            val newPhone = etPhone.text.toString().trim().ifEmpty { CustomerStore.userPhone }
            CustomerStore.userName = newName
            CustomerStore.userPhone = newPhone
            userViewModel.updateProfile(
                email = CustomerStore.userEmail,
                name = newName,
                phone = newPhone,
                goal = CustomerStore.userGoal
            )
            Toast.makeText(requireContext(), "Đã lưu thông tin hồ sơ", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }
}
