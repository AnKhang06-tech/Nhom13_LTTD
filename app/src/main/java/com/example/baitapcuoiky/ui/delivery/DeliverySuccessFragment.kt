package com.example.baitapcuoiky.ui.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeliverySuccessFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_success, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]
        val orderCode = arguments?.getString("ORDER_CODE")
        val timeStamp = SimpleDateFormat("HH:mm 'ngày' dd/MM/yyyy", Locale.getDefault()).format(Date())

        if (!orderCode.isNullOrEmpty()) {
            orderViewModel.updateOrderStatus(orderCode, "Đã giao thành công")
            orderViewModel.getOrderByCode(orderCode).observe(viewLifecycleOwner) { order ->
                if (order != null) {
                    val lastName = order.customerName.trim().split(" ").lastOrNull() ?: order.customerName
                    view.findViewById<TextView>(R.id.tvSuccessHeadline)?.text = "Bữa ăn đã đến tay $lastName"
                    view.findViewById<TextView>(R.id.tvSuccessSub)?.text = "${order.orderCode} • Giao lúc $timeStamp"
                    view.findViewById<TextView>(R.id.tvSuccessAmount)?.text =
                        if (order.paymentMethod.contains("Tiền mặt", ignoreCase = true)) {
                            "Đã thu tiền mặt ${CustomerStore.formatMoney(order.totalAmount)}"
                        } else {
                            "Đã thanh toán (${order.paymentMethod}) • ${CustomerStore.formatMoney(order.totalAmount)}"
                        }
                    view.findViewById<TextView>(R.id.tvSuccessReceiver)?.text = "Người nhận: ${order.customerName}"
                    view.findViewById<TextView>(R.id.tvSuccessAddress)?.text = order.address
                }
            }
        }

        view.findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<Button>(R.id.btnBackToList).setOnClickListener {
            findNavController().popBackStack(R.id.deliveryWorkFragment, false)
        }
    }
}