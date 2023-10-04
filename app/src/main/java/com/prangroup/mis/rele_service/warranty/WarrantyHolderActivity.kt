package com.prangroup.mis.rele_service.warranty

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.prangroup.mis.rele_service.R
import com.prangroup.mis.rele_service.databinding.ActivityWarrantyHolderBinding

class WarrantyHolderActivity : AppCompatActivity() {

    private val binding by lazy { ActivityWarrantyHolderBinding.inflate(layoutInflater) }
    private val viewModel: WarrantyVM by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        // setup bottom menu
        val navigationHost =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navigationHost.navController
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_nav)
        NavigationUI.setupWithNavController(bottomNavigationView, navController)
        // observe data
        observeData()
        // click event
        binding.toolbar.ibBack.setOnClickListener { finish() }
    }

    private fun observeData() {
        viewModel.toolbarTitle.observe(this) { item ->
            binding.toolbar.tvTitle.text = item
        }
    }

}