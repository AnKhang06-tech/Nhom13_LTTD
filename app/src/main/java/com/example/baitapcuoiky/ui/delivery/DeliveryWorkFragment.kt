package com.example.baitapcuoiky.ui.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class DeliveryWorkFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_work, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]
        val rvOrders = view.findViewById<RecyclerView>(R.id.rvDeliveryOrders)
        rvOrders.layoutManager = LinearLayoutManager(requireContext())

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
            val activeDeliveries = entities
                .filter { it.status in listOf("Chờ giao hàng", "Đã hoàn tất", "Đang giao", "Chờ nhận", "Đang chế biến") }
                .map { entity ->
                    DeliveryOrder(
                        id = entity.orderCode,
                        status = entity.status,
                        customerName = entity.customerName,
                        address = entity.address,
                        time = "Nhận ${entity.deliverySlot}",
                        cod = if (entity.paymentMethod.contains("Tiền mặt", ignoreCase = true)) {
                            "Thu hộ ${CustomerStore.formatMoney(entity.totalAmount)}"
                        } else {
                            "Đã thanh toán"
                        },
                        distance = "2,4 km • Khoảng 12 phút"
                    )
                }

            rvOrders.adapter = DeliveryOrderAdapter(activeDeliveries) { order ->
                findNavController().navigate(
                    R.id.action_work_to_detail,
                    bundleOf("ORDER_CODE" to order.id)
                )
            }
        }
    }
}
