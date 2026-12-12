package com.example.baitapcuoiky.ui.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class DeliveryOrderDetailFragment : Fragment() {

    private var currentStep = 0 // 0: Bếp đã hoàn tất, 1: Đã nhận đơn, 2: Đang giao hàng
    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_order_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]
        val orderCode = arguments?.getString("ORDER_CODE") ?: "#NM10248"

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        val tvStatus = view.findViewById<TextView>(R.id.tvOrderStatus)
        val btnMainAction = view.findViewById<Button>(R.id.btnMainAction)
        val llSplitActions = view.findViewById<LinearLayout>(R.id.llSplitActions)
        val btnDeliveryFail = view.findViewById<Button>(R.id.btnDeliveryFail)
        val btnDeliverySuccess = view.findViewById<Button>(R.id.btnDeliverySuccess)

        ivBack.setOnClickListener {
            findNavController().popBackStack()
        }

        orderViewModel.getOrderByCode(orderCode).observe(viewLifecycleOwner) { order ->
            if (order != null) {
                tvStatus.text = order.status
                if (order.status == "Đang giao") {
                    currentStep = 2
                    btnMainAction.visibility = View.GONE
                    llSplitActions.visibility = View.VISIBLE
                }
            }
        }

        btnMainAction.setOnClickListener {
            if (currentStep == 0) {
                currentStep = 1
                tvStatus.text = "Đã nhận đơn"
                btnMainAction.text = "Bắt đầu giao"
            } else if (currentStep == 1) {
                currentStep = 2
                tvStatus.text = "Đang giao hàng"
                btnMainAction.visibility = View.GONE
                llSplitActions.visibility = View.VISIBLE
                orderViewModel.updateOrderStatus(orderCode, "Đang giao")
            }
        }

        btnDeliverySuccess.setOnClickListener {
            findNavController().navigate(
                R.id.action_detail_to_success,
                bundleOf("ORDER_CODE" to orderCode)
            )
        }

        btnDeliveryFail.setOnClickListener {
            findNavController().navigate(
                R.id.action_detail_to_fail,
                bundleOf("ORDER_CODE" to orderCode)
            )
        }
    }
}
