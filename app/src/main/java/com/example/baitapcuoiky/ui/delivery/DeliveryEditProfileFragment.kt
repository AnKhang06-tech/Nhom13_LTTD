package com.example.baitapcuoiky.ui.delivery

<<<<<<< HEAD
import android.os.Bundle
=======
import android.content.Context
import android.os.Bundle
import android.util.Patterns
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
<<<<<<< HEAD
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.UserViewModel

class DeliveryEditProfileFragment : Fragment() {

    private lateinit var userViewModel: UserViewModel

=======
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R

class DeliveryEditProfileFragment : Fragment() {

>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_edit_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

<<<<<<< HEAD
        userViewModel = ViewModelProvider(requireActivity())[UserViewModel::class.java]
        val etName = view.findViewById<EditText>(R.id.etFullName)
        val etPhone = view.findViewById<EditText>(R.id.etPhone)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)

        etName.setText(CustomerStore.userName)
        etPhone.setText(CustomerStore.userPhone)
        etEmail.setText(CustomerStore.userEmail)
=======
        val etFullName = view.findViewById<EditText>(R.id.etFullName)
        val etPhone = view.findViewById<EditText>(R.id.etPhone)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etVehicle = view.findViewById<EditText>(R.id.etVehicle)

        val tvHeaderName = view.findViewById<TextView>(R.id.tvEditDeliveryHeaderName)
        val tvHeaderAvatar = view.findViewById<TextView>(R.id.tvEditDeliveryAvatar)

        val prefs = requireContext().getSharedPreferences("delivery_profile_prefs", Context.MODE_PRIVATE)
        val savedName = prefs.getString("full_name", "Nguyễn Phú Huy") ?: "Nguyễn Phú Huy"
        val savedPhone = prefs.getString("phone", "0908 456 123") ?: "0908 456 123"
        val savedEmail = prefs.getString("email", "phuhuy123@gmail.com") ?: "phuhuy123@gmail.com"
        val savedVehicle = prefs.getString("vehicle", "Xe máy • 59-T1 248.36") ?: "Xe máy • 59-T1 248.36"

        etFullName.setText(savedName)
        etPhone.setText(savedPhone)
        etEmail.setText(savedEmail)
        etVehicle.setText(savedVehicle)
        tvHeaderName.text = savedName
        tvHeaderAvatar.text = savedName.trim().split(" ").lastOrNull()?.firstOrNull()?.uppercaseChar()?.toString() ?: "H"
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang

        view.findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
<<<<<<< HEAD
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
=======
            val fullName = etFullName.text?.toString()?.trim().orEmpty()
            val rawPhone = etPhone.text?.toString()?.trim().orEmpty()
            val cleanPhone = rawPhone.replace("\\s+".toRegex(), "")
            val email = etEmail.text?.toString()?.trim().orEmpty()
            val vehicle = etVehicle.text?.toString()?.trim().orEmpty()

            if (fullName.isEmpty()) {
                etFullName.error = "Vui lòng nhập họ và tên"
                etFullName.requestFocus()
                return@setOnClickListener
            }

            if (!cleanPhone.matches(Regex("^0\\d{9}$"))) {
                etPhone.error = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0"
                etPhone.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Email không đúng định dạng"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (vehicle.isEmpty()) {
                etVehicle.error = "Vui lòng nhập thông tin phương tiện"
                etVehicle.requestFocus()
                return@setOnClickListener
            }

            prefs.edit()
                .putString("full_name", fullName)
                .putString("phone", rawPhone)
                .putString("email", email)
                .putString("vehicle", vehicle)
                .apply()

>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
            Toast.makeText(requireContext(), "Đã lưu thông tin hồ sơ", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
