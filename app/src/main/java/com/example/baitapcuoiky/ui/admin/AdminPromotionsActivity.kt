package com.example.baitapcuoiky.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.PromotionEntity
import com.example.baitapcuoiky.databinding.ActivityAdminPromotionsBinding
import com.example.baitapcuoiky.viewmodel.PromotionViewModel

class PromotionAdapter(
    private val promotions: List<PromotionEntity>,
    private val onItemClick: (PromotionEntity) -> Unit
) : RecyclerView.Adapter<PromotionAdapter.PromoViewHolder>() {

    class PromoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCode: TextView = view.findViewById(R.id.tvPromoCode)
        val tvDesc: TextView = view.findViewById(R.id.tvPromoDesc)
        val tvExpiry: TextView = view.findViewById(R.id.tvPromoExpiry)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PromoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_promotion, parent, false)
        return PromoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PromoViewHolder, position: Int) {
        val promo = promotions[position]
        holder.tvCode.text = if (promo.isActive) promo.code else "${promo.code} (Tạm tắt)"
        holder.tvDesc.text = promo.description
        holder.tvExpiry.text = promo.expiry
        holder.itemView.setOnClickListener { onItemClick(promo) }
    }

    override fun getItemCount() = promotions.size
}

class AdminPromotionsActivity : AppCompatActivity() {

    private var _binding: ActivityAdminPromotionsBinding? = null
    private val binding get() = _binding!!
    private val promotionViewModel: PromotionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAdminPromotionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarPromotions)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarPromotions.setNavigationOnClickListener { finish() }

        binding.recyclerViewPromotions.layoutManager = LinearLayoutManager(this)
        promotionViewModel.allPromotions.observe(this) { promos ->
            binding.recyclerViewPromotions.adapter = PromotionAdapter(promos) { promo ->
                val toggleLabel = if (promo.isActive) "Tạm tắt mã" else "Kích hoạt lại mã"
                AlertDialog.Builder(this)
                    .setTitle("Mã ưu đãi ${promo.code}")
                    .setMessage(promo.description)
                    .setPositiveButton(toggleLabel) { _, _ ->
                        promotionViewModel.updateActiveStatus(promo.code, !promo.isActive)
                        Toast.makeText(this, "Đã cập nhật trạng thái ${promo.code}", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Xóa mã") { _, _ ->
                        promotionViewModel.deletePromotion(promo)
                        Toast.makeText(this, "Đã xóa ${promo.code}", Toast.LENGTH_SHORT).show()
                    }
                    .setNeutralButton("Đóng", null)
                    .show()
            }
        }

        binding.fabAddPromotion.setOnClickListener {
            val etCode = EditText(this).apply { hint = "Mã voucher (VD: GIAM30)" }
            val etAmount = EditText(this).apply {
                hint = "Số tiền giảm (VNĐ, VD: 30000)"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
            val etMin = EditText(this).apply {
                hint = "Đơn tối thiểu (VNĐ, VD: 120000)"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 8)
                addView(etCode)
                addView(etAmount)
                addView(etMin)
            }
            AlertDialog.Builder(this)
                .setTitle("Tạo mã khuyến mãi mới")
                .setView(layout)
                .setPositiveButton("Tạo mã") { _, _ ->
                    val code = etCode.text.toString().trim().uppercase()
                    val amount = etAmount.text.toString().toIntOrNull() ?: 20000
                    val minOrder = etMin.text.toString().toIntOrNull() ?: 100000
                    if (code.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập mã!", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    promotionViewModel.insertPromotion(
                        PromotionEntity(
                            code = code,
                            description = "Giảm ${amount / 1000}K cho đơn từ ${minOrder / 1000}K",
                            discountType = "FIXED",
                            discountValue = amount,
                            minOrderAmount = minOrder,
                            expiry = "Hạn: 31/12/2026",
                            isActive = true
                        )
                    )
                    Toast.makeText(this, "Đã tạo mã $code!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
