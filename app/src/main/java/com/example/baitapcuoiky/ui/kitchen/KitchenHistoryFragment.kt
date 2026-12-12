package com.example.baitapcuoiky.ui.kitchen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class KitchenHistoryFragment : Fragment() {

    private lateinit var orderViewModel: OrderViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kitchen_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderViewModel = ViewModelProvider(requireActivity())[OrderViewModel::class.java]
        val rvHistoryOrders = view.findViewById<RecyclerView>(R.id.rvHistoryOrders)
        rvHistoryOrders.layoutManager = LinearLayoutManager(requireContext())

        view.findViewById<ImageView>(R.id.ivBack)?.setOnClickListener {
            if (!findNavController().popBackStack()) {
                requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)?.selectedItemId =
                    R.id.kitchenWorkFragment
            }
        }

        orderViewModel.allOrders.observe(viewLifecycleOwner) { entities ->
            val historyOrders = entities
                .filter { it.status in listOf("Chờ giao hàng", "Đang giao", "Đã hoàn tất", "Đã giao thành công") }
                .map { entity ->
                    KitchenOrder(
                        id = entity.orderCode,
                        status = entity.status,
                        deadline = entity.deliverySlot,
                        content = entity.itemsSummary.replace("\n", " • "),
                        hasNote = false
                    )
                }
            rvHistoryOrders.adapter = KitchenOrderAdapter(historyOrders) { order ->
                findNavController().navigate(
                    R.id.kitchenOrderDetailFragment,
                    bundleOf("ORDER_CODE" to order.id)
                )
            }
        }
    }
}
