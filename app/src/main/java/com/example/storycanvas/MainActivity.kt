package com.example.storycanvas

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        val btnStart = findViewById<MaterialButton>(
            R.id.btnStart
        )

        btnStart.setOnClickListener {

            val intent = Intent(
                this,
                DashboardActivity::class.java
            )

            startActivity(intent)
        }

        Log.d("StoryCanvas", "onCreate")
    }

    override fun onStart() {
        super.onStart()
        Log.d("StoryCanvas", "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("StoryCanvas", "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("StoryCanvas", "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("StoryCanvas", "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("StoryCanvas", "onDestroy")
    }
}