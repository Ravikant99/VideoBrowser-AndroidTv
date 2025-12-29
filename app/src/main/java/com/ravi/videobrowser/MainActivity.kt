package com.ravi.videobrowser

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ravi.videobrowser.databinding.ActivityMainBinding
import com.ravi.videobrowser.ui.screen.HomeFragment

/**
 * This MainActivity is the Entry point of the app,
 * Which Manages fragment navigation and lifecycle
 * and Uses ViewBinding and ViewModel for MVVM architecture
 * and also Displays app_splash.png as splash screen on launch
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the main theme after splash
        setTheme(R.style.Theme_VideoBrowser)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupBackButtonHandler()

        // Load HomeFragment on first launch WITHOUT adding to back stack
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HomeFragment())
                .commit()
        }
    }

    // Back Press Handling
    private fun setupBackButtonHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // If there are fragments in back stack, pop them
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                } else {
                    // No fragments in back stack - we're on HomeFragment - exit app
                    finish()
                }
            }
        })
    }


    fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }
}