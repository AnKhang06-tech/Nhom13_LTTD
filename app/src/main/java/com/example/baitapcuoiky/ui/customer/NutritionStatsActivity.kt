package com.example.baitapcuoiky.ui.customer

import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R

class NutritionStatsActivity : AppCompatActivity() {

    private var currentKcal = 1560
    private var currentProtein = 82

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nutrition_stats)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        fun refreshStats() {
            val remaining = (2100 - currentKcal).coerceAtLeast(0)
            findViewById<TextView>(R.id.tvTotalKcalToday).text = CustomerStore.formatMoney(currentKcal).removeSuffix("đ")
            findViewById<TextView>(R.id.tvRemainingKcal).text = "Mục tiêu do bạn đặt • Còn $remaining kcal"
            findViewById<TextView>(R.id.tvMacroProtein).text = "${currentProtein}g / 110g"
            findViewById<ProgressBar>(R.id.pbProtein).progress = currentProtein.coerceAtMost(110)
        }
        refreshStats()

        findViewById<TextView>(R.id.btnLogExtraMeal).setOnClickListener {
            currentKcal += 230
            currentProtein += 8
            refreshStats()
            Toast.makeText(this, "Đã ghi nhận bữa phụ (+230 kcal • +8g protein)", Toast.LENGTH_SHORT).show()
        }
    }
}