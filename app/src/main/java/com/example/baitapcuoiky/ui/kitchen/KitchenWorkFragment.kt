package com.example.baitapcuoiky.ui.kitchen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.OrderViewModel

class KitchenWorkFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kitchen_work, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]
        val rvOrders = view.findViewById<RecyclerView>(R.id.rvOrders)
        rvOrders.layoutManager = LinearLayoutManager(requireContext())

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
            val kitchenOrders = entities
                .filter { it.status in listOf("Đang chế biến", "Chờ chế biến", "Đang chuẩn bị") }
                .map { entity ->
                    KitchenOrder(
                        id = entity.orderCode,
                        status = entity.status,
                        deadline = "Hạn ${entity.deliverySlot}",
                        content = "${entity.customerName} • ${entity.itemsSummary.replace("\n", " • ")}",
                        hasNote = entity.note.isNotBlank() || entity.orderCode == "#NM10248"
                    )
                }

            rvOrders.adapter = KitchenOrderAdapter(kitchenOrders) { order ->
                val args = Bundle().apply { putString("ORDER_CODE", order.id) }
                findNavController().navigate(R.id.kitchenOrderDetailFragment, args)
            }
        }
    }
}
