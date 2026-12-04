package com.example.storycanvas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class BookInfoFragment :
    Fragment(R.layout.fragment_book_info) {

    private var loadJob: Job? = null

    override fun onResume() {

        super.onResume()

        loadBook()
    }

    private fun loadBook() {

        val root = view ?: return

        val bookId = arguments
            ?.getInt("book_id", -1)
            ?: -1

        val button = root.findViewById<MaterialButton>(
            R.id.btnMasterOpenWorld
        )

        button.isEnabled = false

        if (bookId == -1) return

        loadJob?.cancel()

        loadJob = viewLifecycleOwner.lifecycleScope.launch {

            val dao = StoryDatabase
                .getDatabase(requireContext())
                .storyDao()

            val book = dao.getBookById(bookId)

            if (book == null) {

                root.findViewById<TextView>(
                    R.id.tvMasterTitle
                ).text = "Кітап табылмады"

                return@launch
            }

            root.findViewById<TextView>(
                R.id.tvMasterTitle
            ).text = book.title

            root.findViewById<TextView>(
                R.id.tvMasterAuthor
            ).text = book.author

            root.findViewById<TextView>(
                R.id.tvMasterProgress
            ).text =
                "${book.readChapters} / " +
                        "${book.totalChapters} тарау · " +
                        "${book.getProgress()}%"

            root.findViewById<ProgressBar>(
                R.id.masterProgressBar
            ).progress = book.getProgress()

            button.isEnabled = true

            button.setOnClickListener {

                val intent = Intent(
                    requireContext(),
                    BookDetailActivity::class.java
                )

                intent.putExtra(
                    "book_id",
                    book.id
                )

                startActivity(intent)
            }
        }
    }

    override fun onDestroyView() {

        loadJob?.cancel()

        super.onDestroyView()
    }
}