package com.example.baitapcuoiky.ui.customer

import com.example.baitapcuoiky.R
import com.example.baitapcuoiky.MainActivity

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.baitapcuoiky.viewmodel.UserViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import android.widget.FrameLayout
import android.widget.LinearLayout

/** Hồ sơ dinh dưỡng: 4 bước (mục tiêu, thể trạng, khẩu vị, ngân sách). */
class ProfileSetupActivity : AppCompatActivity() {

    private val goals = listOf(
        Option("Tăng cân", "Bổ sung năng lượng phù hợp", R.drawable.ic_trending_up),
        Option("Giảm cân", "Bữa ăn có kiểm soát năng lượng", R.drawable.ic_scale),
        Option("Duy trì cân nặng", "Giữ nhịp ăn uống cân bằng", R.drawable.ic_heart),
        Option("Tăng cơ", "Ưu tiên bữa ăn giàu protein", R.drawable.ic_dumbbell),
        Option("Ăn uống cân bằng", "Đa dạng nhóm thực phẩm", R.drawable.ic_sprout)
    )
    private val activities = listOf(
        Option("Ít vận động", "Làm văn phòng, ít tập luyện", R.drawable.ic_laptop),
        Option("Vận động nhẹ", "1–3 buổi tập mỗi tuần", R.drawable.ic_footprints),
        Option("Vận động vừa", "3–5 buổi tập mỗi tuần", R.drawable.ic_bike),
        Option("Vận động cao", "6–7 buổi tập hoặc công việc thể lực", R.drawable.ic_zap)
    )
    private val budgets = listOf(
        Option("Dưới 60.000đ", "Gọn nhẹ, tiết kiệm"),
        Option("60.000 – 90.000đ", "Đa dạng món ăn hằng ngày"),
        Option("Trên 90.000đ", "Nhiều lựa chọn nguyên liệu hơn")
    )
    private val diets = listOf("Bình thường", "Ít tinh bột", "Giàu protein", "Ăn chay")
    private val avoids = listOf("Đậu phộng", "Hải sản", "Sữa", "Trứng", "Đậu nành")

    // trạng thái đã chọn
    private var step = 0
    private var goal = 3
    private var activity = 2
    private var budget = 1
    private var diet = 2
    private val avoidSelected = mutableSetOf("Đậu phộng")
    private var age = "28"; private var height = "172"; private var weight = "68"
    private var dislike = "Hành sống, mướp đắng"; private var allergy = "Đậu phộng"

    private val userViewModel: UserViewModel by viewModels()

    private lateinit var container: FrameLayout
    private lateinit var tvStep: TextView
    private lateinit var segments: LinearLayout
    private lateinit var btnPrev: MaterialButton
    private lateinit var btnNext: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_setup)
        container = findViewById(R.id.stepContainer)
        tvStep = findViewById(R.id.tvStep)
        segments = findViewById(R.id.segments)
        btnPrev = findViewById(R.id.btnPrev)
        btnNext = findViewById(R.id.btnNext)

        findViewById<View>(R.id.btnBack).setOnClickListener { back() }
        btnPrev.setOnClickListener { back() }
        btnNext.setOnClickListener { next() }
        onBackPressedDispatcher.addCallback(this) { back() }
        showStep()
    }

    private fun back() { if (step == 0) finish() else { saveInputs(); step--; showStep() } }

    private fun next() {
        saveInputs()
        if (step < 3) { step++; showStep() }
        else {
            val selectedGoal = "${goals[goal].title} • ${diets[diet]}"
            val ageVal = age.toIntOrNull() ?: 28
            val heightVal = height.toIntOrNull() ?: 172
            val weightVal = weight.toIntOrNull() ?: 68
            val bmr = (10 * weightVal + 6.25 * heightVal - 5 * ageVal + 5).toInt()
            val factor = listOf(1.2, 1.375, 1.55, 1.725)[activity]
            val delta = when (goal) {
                0 -> 300   // Tăng cân
                1 -> -400  // Giảm cân
                3 -> 200   // Tăng cơ
                else -> 0
            }
            val kcalTarget = ((bmr * factor).toInt() + delta).coerceIn(1400, 3500)
            val allergyText = avoidSelected.joinToString(", ").ifEmpty { allergy }

            CustomerStore.userGoal = selectedGoal
            CustomerStore.userDailyKcalTarget = kcalTarget
            CustomerStore.userAllergyNote = allergyText
            userViewModel.updateNutritionProfile(
                email = CustomerStore.userEmail,
                goal = selectedGoal,
                kcalTarget = kcalTarget,
                age = ageVal,
                heightCm = heightVal,
                weightKg = weightVal,
                allergyNote = allergyText
            )
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun saveInputs() {
        if (step == 1) {
            age = container.findViewById<TextInputEditText>(R.id.etAge).text.toString()
            height = container.findViewById<TextInputEditText>(R.id.etHeight).text.toString()
            weight = container.findViewById<TextInputEditText>(R.id.etWeight).text.toString()
        }
        if (step == 2) {
            dislike = container.findViewById<TextInputEditText>(R.id.etDislike).text.toString()
            allergy = container.findViewById<TextInputEditText>(R.id.etAllergy).text.toString()
        }
    }

    private fun showStep() {
        tvStep.text = "Bước ${step + 1}/4"
        for (i in 0 until segments.childCount) {
            val tint = if (i <= step) R.color.nm_green_fresh else R.color.nm_border
            segments.getChildAt(i).backgroundTintList = ContextCompat.getColorStateList(this, tint)
        }
        btnPrev.text = "Quay lại"
        btnNext.text = if (step == 3) "Hoàn tất hồ sơ" else "Tiếp tục"

        val layout = listOf(R.layout.step_goal, R.layout.step_body, R.layout.step_taste, R.layout.step_budget)[step]
        container.removeAllViews()
        val v = LayoutInflater.from(this).inflate(layout, container, false)
        container.addView(v)

        when (step) {
            0 -> OptionList(this, v.findViewById(R.id.optionList), goals, goal) { goal = it }
            1 -> {
                OptionList(this, v.findViewById(R.id.optionList), activities, activity) { activity = it }
                v.findViewById<TextInputEditText>(R.id.etAge).setText(age)
                v.findViewById<TextInputEditText>(R.id.etHeight).setText(height)
                v.findViewById<TextInputEditText>(R.id.etWeight).setText(weight)
            }
            2 -> bindTaste(v)
            3 -> {
                OptionList(this, v.findViewById(R.id.optionList), budgets, budget) { budget = it; fillSummary(v) }
                fillSummary(v)
            }
        }
        findViewById<View>(R.id.scroll).scrollTo(0, 0)
    }

    private fun bindTaste(v: View) {
        v.findViewById<TextInputEditText>(R.id.etDislike).setText(dislike)
        v.findViewById<TextInputEditText>(R.id.etAllergy).setText(allergy)
        val dietGroup = v.findViewById<ChipGroup>(R.id.chipDiet)
        dietGroup.isSingleSelection = true
        diets.forEachIndexed { i, t ->
            dietGroup.addView(makeChip(dietGroup, t, i == diet) { checked -> if (checked) diet = i })
        }
        val avoidGroup = v.findViewById<ChipGroup>(R.id.chipAvoid)
        avoids.forEach { t ->
            avoidGroup.addView(makeChip(avoidGroup, t, t in avoidSelected) { checked -> if (checked) avoidSelected += t else avoidSelected -= t })
        }
    }

    private fun makeChip(group: ChipGroup, text: String, checked: Boolean, onChange: (Boolean) -> Unit): Chip =
        (LayoutInflater.from(this).inflate(R.layout.item_chip, group, false) as Chip).apply {
            this.text = text
            isChecked = checked
            setOnCheckedChangeListener { _, c -> onChange(c) }
        }

    private fun fillSummary(v: View) {
        v.findViewById<TextView>(R.id.tvSumTitle).text = "Hồ sơ của bạn"
        v.findViewById<TextView>(R.id.tvSumBody).text =
            "$age tuổi • $height cm • $weight kg\n${goals[goal].title} • ${activities[activity].title}\n${diets[diet]} • Tránh ${avoidSelected.joinToString(", ").lowercase().ifEmpty { "không có" }}"
        v.findViewById<TextView>(R.id.tvSumBudget).text = "Ngân sách ${budgets[budget].title.replace(" ", "")}/bữa"
    }
}
