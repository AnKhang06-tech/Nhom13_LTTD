package com.example.baitapcuoiky.ui.delivery

<<<<<<< HEAD
=======
import android.app.AlertDialog
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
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

class DeliveryOrderDetailFragment : Fragment() {

    private var currentStep = 0 // 0: Bếp đã hoàn tất, 1: Đã nhận đơn, 2: Đang giao hàng
    private var customerPhoneRaw = "0901234567"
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
        val ivCall = view.findViewById<ImageView>(R.id.ivCallCustomer)
        val tvCode = view.findViewById<TextView>(R.id.tvDeliveryOrderCode)
        val tvMeta = view.findViewById<TextView>(R.id.tvDeliveryOrderMeta)
        val tvStatus = view.findViewById<TextView>(R.id.tvOrderStatus)
        val tvSlot = view.findViewById<TextView>(R.id.tvDeliverySlot)
        val tvInitial = view.findViewById<TextView>(R.id.tvDeliveryCustomerInitial)
        val tvCustomerName = view.findViewById<TextView>(R.id.tvDeliveryCustomerName)
        val tvCustomerPhone = view.findViewById<TextView>(R.id.tvDeliveryCustomerPhone)
        val tvAddress = view.findViewById<TextView>(R.id.tvDeliveryAddress)
        val tvNote = view.findViewById<TextView>(R.id.tvDeliveryNote)
        val tvPaymentLabel = view.findViewById<TextView>(R.id.tvDeliveryPaymentLabel)
        val tvTotalAmount = view.findViewById<TextView>(R.id.tvDeliveryTotalAmount)
        val tvItemsSummary = view.findViewById<TextView>(R.id.tvDeliveryItemsSummary)
        val btnMainAction = view.findViewById<Button>(R.id.btnMainAction)
        val llSplitActions = view.findViewById<LinearLayout>(R.id.llSplitActions)
        val btnDeliveryFail = view.findViewById<Button>(R.id.btnDeliveryFail)
        val btnDeliverySuccess = view.findViewById<Button>(R.id.btnDeliverySuccess)
        val ivCallCustomer = view.findViewById<ImageView>(R.id.ivCallCustomer)

        val nowStr = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()).format(Date())
        view.findViewById<TextView>(R.id.tvDetailOrderCode)?.text = orderCode
        view.findViewById<TextView>(R.id.tvDetailDateTime)?.text = nowStr

        ivBack.setOnClickListener {
            findNavController().popBackStack()
        }

<<<<<<< HEAD
        ivCall.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$customerPhoneRaw"))
=======
        ivCallCustomer?.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:0901234567"))
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
            startActivity(dialIntent)
        }

        orderViewModel.getOrderByCode(orderCode).observe(viewLifecycleOwner) { order ->
            if (order != null) {
                customerPhoneRaw = order.customerPhone.replace(" ", "")
                tvCode.text = order.orderCode
                tvMeta.text = order.dateTime
                tvStatus.text = order.status
<<<<<<< HEAD
                tvSlot.text = "Nhận ${order.deliverySlot}"
                tvInitial.text = order.customerName.trim().takeLast(1).uppercase().ifEmpty { "K" }
                tvCustomerName.text = order.customerName
                tvCustomerPhone.text = "${order.customerPhone} • Gọi người nhận"
                tvAddress.text = order.address
                tvNote.text = order.note.ifEmpty { "Giao tại sảnh, gọi trước khi đến." }
                tvPaymentLabel.text = order.paymentMethod
                tvTotalAmount.text = CustomerStore.formatMoney(order.totalAmount)
                tvItemsSummary.text = order.itemsSummary

                if (order.status == "Đang giao") {
=======
                view.findViewById<TextView>(R.id.tvDetailSlot)?.text = "Nhận ${order.deliverySlot}"
                view.findViewById<TextView>(R.id.tvCustomerName)?.text = order.customerName
                view.findViewById<TextView>(R.id.tvCustomerAddress)?.text = order.address
                view.findViewById<TextView>(R.id.tvPaymentInfo)?.text = "Chi tiết phần ăn • ${order.paymentMethod}"
                view.findViewById<TextView>(R.id.tvDetailTotalAmount)?.text = CustomerStore.formatMoney(order.totalAmount)
                view.findViewById<TextView>(R.id.tvDetailItems)?.text = order.itemsSummary

                val initial = order.customerName.trim().split(" ").lastOrNull()?.firstOrNull()?.uppercaseChar()?.toString() ?: "K"
                view.findViewById<TextView>(R.id.tvCustomerInitial)?.text = initial

                if (order.status in listOf("Đang giao", "Đang giao hàng")) {
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
                    currentStep = 2
                    btnMainAction.visibility = View.GONE
                    llSplitActions.visibility = View.VISIBLE
                } else if (order.status in listOf("Đã giao thành công", "Giao thất bại")) {
                    btnMainAction.visibility = View.GONE
                    llSplitActions.visibility = View.GONE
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
<<<<<<< HEAD
            val args = Bundle().apply { putString("ORDER_CODE", orderCode) }
            findNavController().navigate(R.id.action_detail_to_success, args)
=======
            AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận giao thành công")
                .setMessage("Xác nhận đã bàn giao đầy đủ đơn $orderCode cho khách hàng?")
                .setPositiveButton("Xác nhận") { _, _ ->
                    findNavController().navigate(
                        R.id.action_detail_to_success,
                        bundleOf("ORDER_CODE" to orderCode)
                    )
                }
                .setNegativeButton("Hủy", null)
                .show()
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
        }

        btnDeliveryFail.setOnClickListener {
            val args = Bundle().apply { putString("ORDER_CODE", orderCode) }
            findNavController().navigate(R.id.action_detail_to_fail, args)
        }
    }
}