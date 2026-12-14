package com.example.baitapcuoiky

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.baitapcuoiky.ui.customer.HomeFragment
import com.example.baitapcuoiky.ui.customer.MenuFragment
import com.example.baitapcuoiky.ui.customer.OrdersFragment
import com.example.baitapcuoiky.ui.customer.ProfileFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
<<<<<<< HEAD

    private var pendingMenuGoal: String? = null

=======
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        nav.setOnItemSelectedListener { item ->
            show(
                when (item.itemId) {
                    R.id.nav_home -> HomeFragment()
                    R.id.nav_menu -> MenuFragment()
                    R.id.nav_orders -> OrdersFragment()
                    else -> ProfileFragment()
                }
            )
            true
        }
        if (savedInstanceState == null) {
            nav.selectedItemId = R.id.nav_home
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra("OPEN_ORDERS", false)) {
            openTab(R.id.nav_orders)
        }
    }

    fun openTab(itemId: Int) {
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = itemId
    }

<<<<<<< HEAD
    fun openMenuWithGoal(goal: String) {
        pendingMenuGoal = goal
        openTab(R.id.nav_menu)
    }

    fun consumeMenuGoal(): String? {
        val goal = pendingMenuGoal
        pendingMenuGoal = null
        return goal
    }

    private fun show(f: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, f).commit()
    }
}
=======
    private fun show(f: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, f).commit()
    }
}
>>>>>>> origin/GiaoDienApp_KitchenDelivery_Quang
