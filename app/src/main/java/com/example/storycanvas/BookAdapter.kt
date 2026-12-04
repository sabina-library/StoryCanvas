package com.example.storycanvas

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import android.widget.ProgressBar

class BookAdapter(
    private val context: Context,
    private val books: List<Book>
) : BaseAdapter() {

    override fun getCount(): Int {

        return books.size
    }

    override fun getItem(position: Int): Book {

        return books[position]
    }

    override fun getItemId(position: Int): Long {

        return books[position].id.toLong()
    }

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {

        val view = convertView
            ?: LayoutInflater.from(context).inflate(
                R.layout.item_book,
                parent,
                false
            )

        val book = getItem(position)

        val tvTitle = view.findViewById<TextView>(
            R.id.tvItemTitle
        )

        val tvAuthor = view.findViewById<TextView>(
            R.id.tvItemAuthor
        )

        val tvCoverTitle = view.findViewById<TextView>(
            R.id.tvCoverTitle
        )

        val tvProgress = view.findViewById<TextView>(
            R.id.tvItemProgress
        )

        val progressBar = view.findViewById<ProgressBar>(
            R.id.itemProgressBar
        )

        tvTitle.text = book.title

        tvAuthor.text = book.author

        tvCoverTitle.text = book.title

        tvProgress.text =
            "${book.readChapters}/${book.totalChapters} тарау · " +
                    "${book.getProgress()}%"

        progressBar.progress = book.getProgress()

        return view
    }
}