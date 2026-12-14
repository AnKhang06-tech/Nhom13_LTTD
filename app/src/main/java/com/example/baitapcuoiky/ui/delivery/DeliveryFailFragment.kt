package com.example.baitapcuoiky.ui.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class DeliveryFailFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_fail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]
        val orderCode = arguments?.getString("ORDER_CODE").orEmpty()

        val tvBadge = view.findViewById<TextView>(R.id.tvFailOrderBadge)
        val etReason = view.findViewById<EditText>(R.id.etFailReason)
        val etNote = view.findViewById<EditText>(R.id.etFailNote)

        if (orderCode.isNotEmpty()) {
            tvBadge.text = "$orderCode • Tình huống thay thế"
        }

        view.findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<Button>(R.id.btnConfirmFail).setOnClickListener {
            val reason = etReason.text.toString().trim()
            val note = etNote.text.toString().trim()
            val combined = listOf(reason, note).filter { it.isNotEmpty() }.joinToString(" — ")
            if (orderCode.isNotEmpty()) {
                orderViewModel.updateOrderFail(orderCode, combined.ifEmpty { "Không liên hệ được người nhận" })
            }
            Toast.makeText(requireContext(), "Đã ghi nhận giao thất bại", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack(R.id.deliveryWorkFragment, false)
        }
    }
}
