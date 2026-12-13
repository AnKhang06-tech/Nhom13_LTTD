package com.example.baitapcuoiky.ui.customer

import com.example.baitapcuoiky.R

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Màn tạm để nút "Về trang chủ" chạy được. Xóa file này khi đã có HomeActivity thật. */
class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = "Trang chủ (sẽ làm ở phần sau)"
            textSize = 18f
            setPadding(48, 96, 48, 48)
        })
    }
}



