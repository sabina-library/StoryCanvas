package com.example.storycanvas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class PlacesFragment :
    Fragment(R.layout.fragment_world_section) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        val bookId = requireArguments()
            .getInt("book_id", -1)

        view.findViewById<ImageView>(
            R.id.imgSection
        ).setImageResource(R.drawable.ic_places)

        view.findViewById<TextView>(
            R.id.tvSectionTitle
        ).text = "Орындар"

        view.findViewById<TextView>(
            R.id.tvSectionDescription
        ).text =
            "Қиялдағы қалалар, сарайлар және шығарманың ерекше мекендері."

        val button = view.findViewById<MaterialButton>(
            R.id.btnOpenSection
        )

        button.text = "Орындарды басқару →"

        button.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {

            val book = StoryDatabase
                .getDatabase(requireContext())
                .storyDao()
                .getBookById(bookId)

            view.findViewById<TextView>(
                R.id.tvSectionBook
            ).text = book?.title ?: "Кітап табылмады"

            view.findViewById<TextView>(
                R.id.tvSectionProgress
            ).text = book?.let {
                "Оқылды: ${it.readChapters}/${it.totalChapters} тарау"
            } ?: ""

            button.isEnabled = book != null
        }

        button.setOnClickListener {

            val intent = Intent(
                requireContext(),
                WorldActivity::class.java
            )

            intent.putExtra("book_id", bookId)
            intent.putExtra("section", "places")

            startActivity(intent)
        }
    }
}