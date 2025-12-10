package com.example.umt_shop_online

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.umt_shop_online.fragments.admin.DashboardFragment
import com.example.umt_shop_online.fragments.admin.MenuFragment
import com.example.umt_shop_online.fragments.admin.OrderListFragment
import com.example.umt_shop_online.fragments.admin.ReportFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class AdminActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val bottomNav = findViewById<BottomNavigationView>(R.id.admin_bottom_navigation)

        if (savedInstanceState == null) {
            loadFragment(DashboardFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    loadFragment(DashboardFragment())
                    true
                }
                R.id.nav_menu_admin -> {
                    loadFragment(MenuFragment())
                    true
                }
                R.id.nav_orders -> {
                    loadFragment(OrderListFragment())
                    true
                }
                R.id.nav_reports -> {
                    loadFragment(ReportFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.admin_fragment_container, fragment)
            .commit()
    }
}
