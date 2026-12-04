package com.example.storycanvas

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout

class WorldFragmentsActivity : AppCompatActivity() {

    private var bookId = -1

    private var selectedTab = 0

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_world_fragments)

        val root = findViewById<android.view.View>(
            R.id.worldFragmentRoot
        )

        val padding = (18 * resources.displayMetrics.density).toInt()

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left + padding,
                bars.top + padding,
                bars.right + padding,
                bars.bottom + padding
            )

            insets
        }

        bookId = intent.getIntExtra("book_id", -1)

        if (bookId == -1) {
            finish()
            return
        }

        selectedTab = savedInstanceState?.getInt("selected_tab")
            ?: when (intent.getStringExtra("section")) {

                "events" -> 1

                "places" -> 2

                else -> 0
            }

        findViewById<MaterialButton>(
            R.id.btnFragmentBack
        ).setOnClickListener {

            finish()
        }

        val tabs = findViewById<TabLayout>(
            R.id.worldTabs
        )

        tabs.getTabAt(selectedTab)?.select()

        if (savedInstanceState == null) {

            openFragment(selectedTab)
        }

        tabs.addOnTabSelectedListener(
            object : TabLayout.OnTabSelectedListener {

                override fun onTabSelected(
                    tab: TabLayout.Tab
                ) {

                    selectedTab = tab.position

                    openFragment(selectedTab)
                }

                override fun onTabUnselected(
                    tab: TabLayout.Tab
                ) {
                }

                override fun onTabReselected(
                    tab: TabLayout.Tab
                ) {
                }
            }
        )
    }

    private fun openFragment(position: Int) {

        val fragment: Fragment = when (position) {

            0 -> CharactersFragment()

            1 -> EventsFragment()

            2 -> PlacesFragment()

            else -> CharactersFragment()
        }

        fragment.arguments = Bundle().apply {

            putInt("book_id", bookId)
        }

        supportFragmentManager
            .beginTransaction()
            .replace(
                R.id.worldFragmentContainer,
                fragment
            )
            .commit()

        Log.d(
            "StoryFragment",
            "${fragment.javaClass.simpleName} ашылды"
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {

        outState.putInt(
            "selected_tab",
            selectedTab
        )

        super.onSaveInstanceState(outState)
    }
}