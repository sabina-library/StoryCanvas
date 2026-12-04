package com.example.storycanvas

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class WorldPanelFragment :
    Fragment(R.layout.fragment_world_panel) {

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        val type = arguments
            ?.getString("panel_type")
            ?: "spoiler"

        val title = view.findViewById<TextView>(
            R.id.tvPanelTitle
        )

        val description = view.findViewById<TextView>(
            R.id.tvPanelDescription
        )

        val image = view.findViewById<ImageView>(
            R.id.imgPanel
        )

        when (type) {

            "spoiler" -> {

                title.text = "Спойлерден қорғау"

                description.text =
                    "Әр кейіпкерге тарау нөмірі беріледі. " +
                            "Оқырман жетпеген тараулардың " +
                            "ақпараты жасырылуы тиіс."

                image.setImageResource(
                    R.drawable.ic_progress
                )
            }

            "encyclopedia" -> {

                title.text =
                    "Кейіпкерлер энциклопедиясы"

                description.text =
                    "Кейіпкерлердің есімдерін, тарихын, " +
                            "портреттерін және өзара байланыстарын " +
                            "бір әдеби әлемде сақта."

                image.setImageResource(
                    R.drawable.ic_characters
                )
            }
        }
    }

    companion object {

        fun newInstance(
            type: String
        ): WorldPanelFragment {

            val fragment = WorldPanelFragment()

            fragment.arguments = Bundle().apply {

                putString("panel_type", type)
            }

            return fragment
        }
    }
}