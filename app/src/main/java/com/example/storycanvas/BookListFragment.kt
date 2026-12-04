package com.example.storycanvas

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class BookListFragment :
    Fragment(R.layout.fragment_book_list) {

    private lateinit var adapter: BookRecyclerAdapter

    private var loadJob: Job? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        val recyclerView =
            view.findViewById<RecyclerView>(
                R.id.recyclerBooks
            )

        // RECYCLERVIEW ADAPTER

        adapter = BookRecyclerAdapter { book ->

            (activity as? LibraryActivity)
                ?.showBook(book.id)

            Log.d(
                "StoryRecycler",
                "Кітап таңдалды: ${book.title}"
            )
        }

        // LINEAR LAYOUT MANAGER

        recyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerView.adapter = adapter

        Log.d(
            "StoryRecycler",
            "RecyclerView іске қосылды"
        )
    }

    override fun onResume() {

        super.onResume()

        loadBooks()
    }

    // ROOM DATABASE

    private fun loadBooks() {

        val root = view ?: return

        val ids = arguments
            ?.getIntArray("book_ids")
            ?: intArrayOf()

        loadJob?.cancel()

        loadJob = viewLifecycleOwner
            .lifecycleScope.launch {

                val dao = StoryDatabase
                    .getDatabase(requireContext())
                    .storyDao()

                val loadedBooks =
                    mutableListOf<Book>()

                for (id in ids) {

                    val book = dao.getBookById(id)

                    if (book != null) {

                        loadedBooks.add(book)
                    }
                }

                // ADAPTER-ДІ ЖАҢАРТУ

                adapter.submitBooks(loadedBooks)

                // БОС КІТАПХАНА

                root.findViewById<TextView>(
                    R.id.tvEmptyBooks
                ).visibility =
                    if (loadedBooks.isEmpty()) {

                        View.VISIBLE

                    } else {

                        View.GONE
                    }

                root.findViewById<RecyclerView>(
                    R.id.recyclerBooks
                ).visibility =
                    if (loadedBooks.isEmpty()) {

                        View.GONE

                    } else {

                        View.VISIBLE
                    }

                Log.d(
                    "StoryRecycler",
                    "Жүктелген кітаптар: ${loadedBooks.size}"
                )
            }
    }

    override fun onDestroyView() {

        loadJob?.cancel()

        view?.findViewById<RecyclerView>(
            R.id.recyclerBooks
        )?.adapter = null

        loadJob = null

        super.onDestroyView()
    }
}