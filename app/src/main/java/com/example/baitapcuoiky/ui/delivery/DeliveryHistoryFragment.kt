package com.example.baitapcuoiky.ui.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class DeliveryHistoryFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]

        view.findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.deliveryBottomNav)?.selectedItemId =
                R.id.deliveryWorkFragment
        }

        val rvHistory = view.findViewById<RecyclerView>(R.id.rvDeliveryHistory)
        rvHistory.layoutManager = LinearLayoutManager(requireContext())

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
            val historyOrders = entities
                .filter { it.status in listOf("Đã giao thành công", "Giao thất bại") }
                .map { entity ->
                    DeliveryOrder(
                        id = entity.orderCode,
                        status = entity.status,
                        customerName = entity.customerName,
                        address = entity.address,
                        time = entity.deliverySlot,
                        cod = CustomerStore.formatMoney(entity.totalAmount),
                        distance = if (entity.status == "Đã giao thành công") "Hoàn tất" else "Giao thất bại"
                    )
                }
            rvHistory.adapter = DeliveryOrderAdapter(historyOrders) { }
        }
    }
}
