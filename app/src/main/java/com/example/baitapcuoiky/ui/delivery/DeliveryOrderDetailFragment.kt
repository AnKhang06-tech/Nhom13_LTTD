package com.example.baitapcuoiky.ui.delivery

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.ui.customer.CustomerStore
import com.example.baitapcuoiky.viewmodel.OrderViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

class DeliveryOrderDetailFragment : Fragment() {

    private var currentStep = 0
    private var customerPhoneRaw = "0901234567"
    private lateinit var orderViewModel: OrderViewModel
    private var mapView: MapView? = null
    private var currentAddress: String = "28 Nguyễn Thị Minh Khai, P. Đa Kao, Quận 1, TP. Hồ Chí Minh"

    // Tọa độ Bếp NutriMeal (Trung tâm Quận 1, TP.HCM)
    private val kitchenPoint = GeoPoint(10.7769, 106.7009)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Khai báo UserAgent đầy đủ theo chuẩn chính sách tile server
        Configuration.getInstance().userAgentValue = "NutriMealDelivery/1.0 (${requireContext().packageName})"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_delivery_order_detail, container, false)
    }

    @SuppressLint("ClickableViewAccessibility")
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
        val tvMapDistanceInfo = view.findViewById<TextView>(R.id.tvMapDistanceInfo)
        val btnOpenGoogleMaps = view.findViewById<CardView>(R.id.btnOpenGoogleMaps)

        mapView = view.findViewById(R.id.mapDeliveryRoute)
        setupBaseMap()

        mapView?.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    v.parent?.requestDisallowInterceptTouchEvent(false)
            }
            false
        }

        val nowStr = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault()).format(Date())
        tvCode?.text = orderCode
        tvMeta?.text = nowStr

        ivBack?.setOnClickListener {
            findNavController().popBackStack()
        }

        ivCall?.setOnClickListener {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$customerPhoneRaw"))
            startActivity(dialIntent)
        }

        btnOpenGoogleMaps?.setOnClickListener {
            openExternalNavigation(currentAddress)
        }

        updateMapRoute(currentAddress, "Khách hàng", tvMapDistanceInfo)

        orderViewModel.getOrderByCode(orderCode).observe(viewLifecycleOwner) { order ->
            if (order != null) {
                customerPhoneRaw = order.customerPhone.replace(" ", "")
                currentAddress = order.address
                tvCode?.text = order.orderCode
                tvMeta?.text = order.dateTime
                tvStatus?.text = order.status
                val (textColor, bgColor) = when (order.status) {
                    "Chờ giao hàng", "Đã hoàn tất", "Chờ nhận", "Sẵn sàng giao" ->
                        Color.parseColor("#E65100") to Color.parseColor("#FFF3E0")
                    "Đang giao", "Đang giao hàng" ->
                        Color.parseColor("#1565C0") to Color.parseColor("#E3F2FD")
                    "Giao thất bại" ->
                        Color.parseColor("#C5221F") to Color.parseColor("#FCE8E6")
                    else ->
                        Color.parseColor("#186744") to Color.parseColor("#E8F5E9")
                }
                tvStatus?.setTextColor(textColor)
                tvStatus?.setBackgroundColor(bgColor)
                tvSlot?.text = "Nhận ${order.deliverySlot}"
                tvInitial?.text = order.customerName.trim().takeLast(1).uppercase().ifEmpty { "K" }
                tvCustomerName?.text = order.customerName
                tvCustomerPhone?.text = "${order.customerPhone} • Gọi người nhận"
                tvAddress?.text = order.address
                tvNote?.text = order.note.ifEmpty { "Giao tại sảnh, gọi trước khi đến." }
                tvPaymentLabel?.text = order.paymentMethod
                tvTotalAmount?.text = CustomerStore.formatMoney(order.totalAmount)
                tvItemsSummary?.text = order.itemsSummary

                updateMapRoute(order.address, order.customerName, tvMapDistanceInfo)

                if (order.status in listOf("Đang giao", "Đang giao hàng")) {
                    currentStep = 2
                    btnMainAction?.visibility = View.GONE
                    llSplitActions?.visibility = View.VISIBLE
                } else if (order.status in listOf("Đã giao thành công", "Giao thất bại")) {
                    btnMainAction?.visibility = View.GONE
                    llSplitActions?.visibility = View.GONE
                }
            }
        }

        btnMainAction?.setOnClickListener {
            if (currentStep == 0) {
                currentStep = 1
                tvStatus?.text = "Đã nhận đơn"
                btnMainAction.text = "Bắt đầu giao"
            } else if (currentStep == 1) {
                currentStep = 2
                tvStatus?.text = "Đang giao hàng"
                btnMainAction.visibility = View.GONE
                llSplitActions?.visibility = View.VISIBLE
                orderViewModel.updateOrderStatus(orderCode, "Đang giao")
            }
        }

        btnDeliverySuccess?.setOnClickListener {
            val args = Bundle().apply { putString("ORDER_CODE", orderCode) }
            findNavController().navigate(R.id.action_detail_to_success, args)
        }

        btnDeliveryFail?.setOnClickListener {
            val args = Bundle().apply { putString("ORDER_CODE", orderCode) }
            findNavController().navigate(R.id.action_detail_to_fail, args)
        }
    }

    private fun setupBaseMap() {
        val osmHot = XYTileSource(
            "OsmHot",
            0, 19, 256, ".png",
            arrayOf(
                "https://a.tile.openstreetmap.fr/hot/",
                "https://b.tile.openstreetmap.fr/hot/"
            )
        )

        mapView?.apply {
            setTileSource(osmHot)
            setMultiTouchControls(true)
            controller.setZoom(14.0)
            controller.setCenter(kitchenPoint)
        }
    }

    @Suppress("DEPRECATION")
    private fun updateMapRoute(address: String, customerName: String, infoView: TextView?) {
        val map = mapView ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            val destPoint = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(requireContext(), Locale("vi", "VN"))
                    val results = geocoder.getFromLocationName(address, 1)
                    if (!results.isNullOrEmpty()) {
                        GeoPoint(results[0].latitude, results[0].longitude)
                    } else {
                        GeoPoint(10.7885, 106.6980)
                    }
                } catch (_: Exception) {
                    GeoPoint(10.7885, 106.6980)
                }
            }

            map.overlays.clear()

            val routeLine = Polyline(map).apply {
                addPoint(kitchenPoint)
                addPoint(destPoint)
                outlinePaint.color = Color.parseColor("#186744")
                outlinePaint.strokeWidth = 9f
            }
            map.overlays.add(routeLine)

            val kitchenMarker = Marker(map).apply {
                position = kitchenPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = "Bếp NutriMeal"
                snippet = "Điểm lấy hàng"
            }
            map.overlays.add(kitchenMarker)

            val customerMarker = Marker(map).apply {
                position = destPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = customerName
                snippet = address
            }
            map.overlays.add(customerMarker)

            val results = FloatArray(1)
            Location.distanceBetween(
                kitchenPoint.latitude, kitchenPoint.longitude,
                destPoint.latitude, destPoint.longitude,
                results
            )
            val roadKm = max(0.4, (results[0] / 1000.0) * 1.35)
            val estMinutes = max(4, ((roadKm / 25.0) * 60).roundToInt())

            // Tự chỉnh mức zoom vừa khung để cả 2 ghim không bị thanh dưới che khuất
            val zoomLevel = when {
                roadKm < 1.5 -> 14.8
                roadKm < 3.5 -> 13.6
                roadKm < 8.0 -> 12.4
                else -> 11.2
            }
            val centerLat = (kitchenPoint.latitude + destPoint.latitude) / 2.0 - 0.0012
            val centerLon = (kitchenPoint.longitude + destPoint.longitude) / 2.0

            map.controller.setZoom(zoomLevel)
            map.controller.setCenter(GeoPoint(centerLat, centerLon))
            map.invalidate()

            infoView?.text = String.format(Locale("vi", "VN"), "%.1f km • Khoảng %d phút", roadKm, estMinutes)
        }
    }

    private fun openExternalNavigation(address: String) {
        val encodedDest = Uri.encode(address)
        val originCoords = "${kitchenPoint.latitude},${kitchenPoint.longitude}"
        // Truyền cả điểm đi (Bếp Q.1) và điểm đến để Google Maps vẽ tuyến đường thật tại TP.HCM
        val dirUri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1&origin=$originCoords&destination=$encodedDest&travelmode=driving"
        )
        val mapIntent = Intent(Intent.ACTION_VIEW, dirUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        try {
            startActivity(mapIntent)
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Intent.ACTION_VIEW, dirUri))
        }
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView?.onPause()
    }
}
