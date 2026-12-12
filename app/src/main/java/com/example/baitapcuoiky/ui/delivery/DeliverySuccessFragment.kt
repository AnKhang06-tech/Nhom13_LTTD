package com.example.baitapcuoiky.ui.delivery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.viewmodel.OrderViewModel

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
        if (!orderCode.isNullOrEmpty()) {
            orderViewModel.updateOrderStatus(orderCode, "Đã giao thành công")
        }

        view.findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<Button>(R.id.btnBackToList).setOnClickListener {
            findNavController().popBackStack(R.id.deliveryWorkFragment, false)
        }
    }
}
