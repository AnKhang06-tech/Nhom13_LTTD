package com.example.baitapcuoiky.ui.delivery

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
<<<<<<< HEAD
=======
import android.widget.CheckBox
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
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
<<<<<<< HEAD
        val orderCode = arguments?.getString("ORDER_CODE").orEmpty()

        val tvBadge = view.findViewById<TextView>(R.id.tvFailOrderBadge)
        val etReason = view.findViewById<EditText>(R.id.etFailReason)
        val etNote = view.findViewById<EditText>(R.id.etFailNote)

        if (orderCode.isNotEmpty()) {
            tvBadge.text = "$orderCode • Tình huống thay thế"
=======
        val orderCode = arguments?.getString("ORDER_CODE") ?: "#NM10248"

        val etFailReason = view.findViewById<EditText>(R.id.etFailReason)
        val cbConfirmDispatch = view.findViewById<CheckBox>(R.id.cbConfirmDispatch)
        val tvFailBadge = view.findViewById<TextView>(R.id.tvFailBadge)
        val tvFailCodInfo = view.findViewById<TextView>(R.id.tvFailCodInfo)

        tvFailBadge.text = "$orderCode • Báo cáo sự cố giao hàng"

        orderViewModel.getOrderByCode(orderCode).observe(viewLifecycleOwner) { order ->
            if (order != null) {
                tvFailCodInfo.text = "${CustomerStore.formatMoney(order.totalAmount)} • Đơn chuyển sang trạng thái chờ điều phối xử lý."
            }
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
        }

        view.findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<Button>(R.id.btnConfirmFail).setOnClickListener {
<<<<<<< HEAD
            val reason = etReason.text.toString().trim()
            val note = etNote.text.toString().trim()
            val combined = listOf(reason, note).filter { it.isNotEmpty() }.joinToString(" — ")
            if (orderCode.isNotEmpty()) {
                orderViewModel.updateOrderFail(orderCode, combined.ifEmpty { "Không liên hệ được người nhận" })
=======
            val reason = etFailReason.text?.toString()?.trim().orEmpty()
            if (reason.isEmpty()) {
                etFailReason.error = "Vui lòng nhập lý do giao thất bại"
                etFailReason.requestFocus()
                return@setOnClickListener
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
            }

            if (!cbConfirmDispatch.isChecked) {
                Toast.makeText(
                    requireContext(),
                    "Vui lòng xác nhận đã liên hệ điều phối trước khi báo thất bại",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận giao thất bại")
                .setMessage("Xác nhận báo giao thất bại cho đơn $orderCode với lý do: \"$reason\"?")
                .setPositiveButton("Xác nhận") { _, _ ->
                    orderViewModel.updateOrderStatus(orderCode, "Giao thất bại")
                    Toast.makeText(requireContext(), "Đã ghi nhận giao thất bại", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack(R.id.deliveryWorkFragment, false)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }
}