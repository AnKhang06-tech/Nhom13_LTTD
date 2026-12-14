package com.example.baitapcuoiky.ui.customer

import android.os.Bundle
<<<<<<< HEAD
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.data.local.entity.MealLogEntity
import com.example.baitapcuoiky.viewmodel.NutritionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NutritionStatsActivity : AppCompatActivity() {

    private val nutritionViewModel: NutritionViewModel by viewModels()

    private val quickSnacks = listOf(
        Triple("Sữa chua Hy Lạp & hạt chia", 230, Triple(14, 18, 8)),
        Triple("Sinh tố xanh bơ chuối protein", 310, Triple(18, 34, 11)),
        Triple("Trứng luộc & 1 quả táo", 180, Triple(12, 19, 6)),
        Triple("Ức gà áp chảo (phần nhỏ)", 260, Triple(30, 4, 9))
    )
=======
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.baitapcuoiky.R

class NutritionStatsActivity : AppCompatActivity() {

    private var currentKcal = 1560
    private var currentProtein = 82
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nutrition_stats)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

<<<<<<< HEAD
        val targetKcal = CustomerStore.userDailyKcalTarget
        val targetProtein = (targetKcal * 0.22 / 4).toInt().coerceAtLeast(80)
        val targetCarb = (targetKcal * 0.48 / 4).toInt().coerceAtLeast(180)
        val targetFat = (targetKcal * 0.30 / 9).toInt().coerceAtLeast(50)

        findViewById<TextView>(R.id.tvTargetKcal).text = "/ ${CustomerStore.formatMoney(targetKcal).removeSuffix("đ")} kcal"
        val pbProtein = findViewById<ProgressBar>(R.id.pbProtein).apply { max = targetProtein }
        val pbCarb = findViewById<ProgressBar>(R.id.pbCarb).apply { max = targetCarb }
        val pbFat = findViewById<ProgressBar>(R.id.pbFat).apply { max = targetFat }

        val container = findViewById<LinearLayout>(R.id.llMealLogs)

        nutritionViewModel.allLogs.observe(this) { logs ->
            val totalKcal = logs.sumOf { it.kcal }
            val totalProtein = logs.sumOf { it.protein }
            val totalCarb = logs.sumOf { it.carb }
            val totalFat = logs.sumOf { it.fat }
            val remaining = (targetKcal - totalKcal).coerceAtLeast(0)

            findViewById<TextView>(R.id.tvTotalKcalToday).text =
                CustomerStore.formatMoney(totalKcal).removeSuffix("đ")
            findViewById<TextView>(R.id.tvRemainingKcal).text =
                "${CustomerStore.userGoal} • Còn $remaining kcal"
            findViewById<TextView>(R.id.tvMacroProtein).text = "${totalProtein}g / ${targetProtein}g"
            findViewById<TextView>(R.id.tvMacroCarb).text = "${totalCarb}g / ${targetCarb}g"
            findViewById<TextView>(R.id.tvMacroFat).text = "${totalFat}g / ${targetFat}g"

            pbProtein.progress = totalProtein.coerceAtMost(targetProtein)
            pbCarb.progress = totalCarb.coerceAtMost(targetCarb)
            pbFat.progress = totalFat.coerceAtMost(targetFat)

            container.removeAllViews()
            logs.forEachIndexed { index, log ->
                val title = TextView(this).apply {
                    text = "${log.mealType} • ${log.timeLabel} — ${log.dishName}"
                    textSize = 13f
                    setTextColor(0xFF18241E.toInt())
                    setTypeface(null, android.graphics.Typeface.BOLD)
                }
                val sub = TextView(this).apply {
                    text = "${log.kcal} kcal • ${log.protein}g protein • ${log.carb}g carb • ${log.fat}g fat"
                    textSize = 11f
                    setTextColor(0xFF1B5E3A.toInt())
                }
                container.addView(title)
                container.addView(sub)

                if (index < logs.lastIndex) {
                    val divider = View(this).apply {
                        setBackgroundColor(0xFFE5ECE8.toInt())
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            (1 * resources.displayMetrics.density).toInt()
                        ).apply {
                            val m = (8 * resources.displayMetrics.density).toInt()
                            topMargin = m
                            bottomMargin = m
                        }
                    }
                    container.addView(divider)
                }
            }
        }

        findViewById<TextView>(R.id.btnLogExtraMeal).setOnClickListener {
            val labels = quickSnacks.map { (name, kcal, macros) ->
                "$name ($kcal kcal • ${macros.first}g protein)"
            }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Ghi nhận bữa phụ vào nhật ký")
                .setItems(labels) { _, idx ->
                    val (name, kcal, macros) = quickSnacks[idx]
                    val timeNow = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    nutritionViewModel.insertLog(
                        MealLogEntity(
                            mealType = "Bữa phụ",
                            timeLabel = timeNow,
                            dishName = name,
                            kcal = kcal,
                            protein = macros.first,
                            carb = macros.second,
                            fat = macros.third
                        )
                    )
                    Toast.makeText(this, "Đã lưu $name (+$kcal kcal)", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
    }
}
=======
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
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
