package com.example.permissionanalyzer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.permissionanalyzer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // تفعيل ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // إعداد Toolbar
        setSupportActionBar(binding.toolbar)

        // إعداد Navigation
        setupNavigation()
    }

    private fun setupNavigation() {
        // الحصول على NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        navController = navHostFragment.navController

        // تحديد الشاشات الرئيسية (بدون زر الرجوع)
        appBarConfiguration = AppBarConfiguration(
            setOf(R.id.dashboardFragment)
        )

        // ربط ActionBar بالـ Navigation
        setupActionBarWithNavController(navController, appBarConfiguration)

        // إخفاء Toolbar في شاشة قائمة التطبيقات
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.appListFragment) {
                supportActionBar?.hide()
            } else {
                supportActionBar?.show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}

