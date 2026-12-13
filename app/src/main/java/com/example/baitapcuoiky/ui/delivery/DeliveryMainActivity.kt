package com.example.baitapcuoiky.ui.delivery

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.baitapcuoiky.R
import com.google.android.material.bottomnavigation.BottomNavigationView

class DeliveryMainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delivery_main)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.deliveryNavHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNav = findViewById<BottomNavigationView>(R.id.deliveryBottomNav)
        bottomNav.setupWithNavController(navController)
    }
}