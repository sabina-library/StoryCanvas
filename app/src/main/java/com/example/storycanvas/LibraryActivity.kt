package com.example.storycanvas

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class LibraryActivity : AppCompatActivity() {

    private var isTablet = false

    private var selectedBookId = -1

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_library)

        val root = findViewById<View>(
            R.id.libraryRoot
        )

        val left = root.paddingLeft
        val top = root.paddingTop
        val right = root.paddingRight
        val bottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                left + bars.left,
                top + bars.top,
                right + bars.right,
                bottom + bars.bottom
            )

            insets
        }

        isTablet = findViewById<View>(
            R.id.detailContainer
        ) != null

        selectedBookId = savedInstanceState
            ?.getInt("selected_book", -1)
            ?: -1

        val bookIds = intent
            .getIntArrayExtra("book_ids")
            ?: intArrayOf()

        findViewById<MaterialButton>(
            R.id.btnLibraryBack
        ).setOnClickListener {

            if (
                !isTablet &&
                supportFragmentManager.backStackEntryCount > 0
            ) {

                supportFragmentManager.popBackStack()

            } else {

                finish()
            }
        }

        if (savedInstanceState == null) {

            val listFragment = BookListFragment()

            listFragment.arguments = Bundle().apply {

                putIntArray(
                    "book_ids",
                    bookIds
                )
            }

            supportFragmentManager
                .beginTransaction()
                .replace(
                    R.id.masterContainer,
                    listFragment
                )
                .commit()

            if (isTablet) {

                showBook(-1)
            }
        }
    }

    fun showBook(bookId: Int) {

        selectedBookId = bookId

        val detailFragment = BookInfoFragment()

        detailFragment.arguments = Bundle().apply {

            putInt(
                "book_id",
                bookId
            )
        }

        if (isTablet) {

            supportFragmentManager
                .beginTransaction()
                .replace(
                    R.id.detailContainer,
                    detailFragment
                )
                .commit()

        } else {

            supportFragmentManager
                .beginTransaction()
                .replace(
                    R.id.masterContainer,
                    detailFragment
                )
                .addToBackStack("book_detail")
                .commit()
        }
    }

    override fun onSaveInstanceState(
        outState: Bundle
    ) {

        outState.putInt(
            "selected_book",
            selectedBookId
        )

        super.onSaveInstanceState(outState)
    }
}