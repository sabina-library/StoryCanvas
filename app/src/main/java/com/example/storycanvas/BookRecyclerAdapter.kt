package com.example.storycanvas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ProgressBar
import androidx.recyclerview.widget.RecyclerView
import android.graphics.Color
import android.graphics.Typeface
import android.util.Log
import android.widget.LinearLayout
import com.google.android.material.card.MaterialCardView

class BookRecyclerAdapter(
    private val onBookClick: (Book) -> Unit
) : RecyclerView.Adapter<BookRecyclerAdapter.BookViewHolder>() {

    private val books = mutableListOf<Book>()

    class BookViewHolder(
        itemView: View,
        val title: TextView,
        val author: TextView,
        val progressText: TextView,
        val progressBar: ProgressBar
    ) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BookViewHolder {

        val context = parent.context

        val card = MaterialCardView(context)

        card.layoutParams = RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(parent, 12)
        }

        card.radius = dp(parent, 18).toFloat()
        card.strokeWidth = dp(parent, 1)
        card.strokeColor = Color.parseColor("#B18B52")
        card.cardElevation = dp(parent, 2).toFloat()

        val container = LinearLayout(context).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(parent, 20),
                dp(parent, 18),
                dp(parent, 20),
                dp(parent, 18)
            )
        }

        val label = TextView(context).apply {

            text = "STORYCANVAS · MY LIBRARY"
            textSize = 10f
            setTextColor(Color.parseColor("#B18B52"))
            letterSpacing = 0.12f
        }

        val title = TextView(context).apply {

            textSize = 24f
            typeface = Typeface.SERIF
        }

        val author = TextView(context).apply {

            textSize = 15f
        }

        val progressText = TextView(context).apply {

            textSize = 13f
            setPadding(0, dp(parent, 12), 0, dp(parent, 6))
        }

        val progressBar = ProgressBar(
            context,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {

            max = 100

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(parent, 6)
            )

            progressTintList =
                android.content.res.ColorStateList.valueOf(
                    Color.parseColor("#B18B52")
                )
        }

        val open = TextView(context).apply {

            text = "Кітап әлемін ашу →"
            textSize = 14f
            setTextColor(Color.parseColor("#B18B52"))
            setPadding(0, dp(parent, 14), 0, 0)
        }

        container.addView(label)
        container.addView(title)
        container.addView(author)
        container.addView(progressText)
        container.addView(progressBar)
        container.addView(open)

        card.addView(container)

        Log.d(
            "StoryRecycler",
            "onCreateViewHolder"
        )

        return BookViewHolder(
            card,
            title,
            author,
            progressText,
            progressBar
        )
    }

    override fun onBindViewHolder(
        holder: BookViewHolder,
        position: Int
    ) {

        val book = books[position]

        val progress = if (book.totalChapters > 0) {

            (book.readChapters.toDouble() /
                    book.totalChapters * 100)
                .toInt()
                .coerceIn(0, 100)

        } else {
            0
        }

        holder.title.text = book.title

        holder.author.text = book.author

        holder.progressText.text =
            "${book.readChapters}/${book.totalChapters} тарау · $progress%"

        holder.progressBar.progress = progress

        holder.itemView.setOnClickListener {

            val index = holder.bindingAdapterPosition

            if (index != RecyclerView.NO_POSITION) {

                onBookClick(books[index])
            }
        }

        Log.d(
            "StoryRecycler",
            "onBindViewHolder: ${book.title}"
        )
    }

    override fun getItemCount(): Int {

        return books.size
    }

    fun submitBooks(newBooks: List<Book>) {

        books.clear()
        books.addAll(newBooks)

        notifyDataSetChanged()
    }

    private fun dp(
        parent: ViewGroup,
        value: Int
    ): Int {

        return (
                value * parent.resources
                    .displayMetrics.density
                ).toInt()
    }
}