package com.example.storycanvas

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class CharactersFragment :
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
        ).setImageResource(R.drawable.ic_characters)

        view.findViewById<TextView>(
            R.id.tvSectionTitle
        ).text = "Кейіпкерлер"

        view.findViewById<TextView>(
            R.id.tvSectionDescription
        ).text =
            "Кейіпкерлердің портреттері, " +
                    "тұлғалары және жеке тарихы."

        val button = view.findViewById<MaterialButton>(
            R.id.btnOpenSection
        )

        button.text = "Кейіпкерлерді басқару →"

        button.isEnabled = false

        // ROOM ДЕРЕКҚОРЫ

        viewLifecycleOwner.lifecycleScope.launch {

            val book = StoryDatabase
                .getDatabase(requireContext())
                .storyDao()
                .getBookById(bookId)

            view.findViewById<TextView>(
                R.id.tvSectionBook
            ).text = book?.title
                ?: "Кітап табылмады"

            view.findViewById<TextView>(
                R.id.tvSectionProgress
            ).text = book?.let {

                "Оқылды: ${it.readChapters}/" +
                        "${it.totalChapters} тарау"

            } ?: ""

            button.isEnabled = book != null
        }

        // БҰРЫНҒЫ БАСҚАРУ ЭКРАНЫ

        button.setOnClickListener {

            val intent = Intent(
                requireContext(),
                WorldActivity::class.java
            )

            intent.putExtra("book_id", bookId)

            intent.putExtra(
                "section",
                "characters"
            )

            startActivity(intent)
        }

        // ДИНАМИКАЛЫҚ ПАНЕЛЬДІ КӨРСЕТУ

        view.findViewById<View>(
            R.id.dynamicPanel
        ).visibility = View.VISIBLE

        // ADD()

        view.findViewById<MaterialButton>(
            R.id.btnAddFragment
        ).setOnClickListener {

            addPanel()
        }

        // REPLACE()

        view.findViewById<MaterialButton>(
            R.id.btnReplaceFragment
        ).setOnClickListener {

            replacePanel()
        }

        // REMOVE()

        view.findViewById<MaterialButton>(
            R.id.btnRemoveFragment
        ).setOnClickListener {

            removePanel()
        }

        // BACK STACK

        view.findViewById<MaterialButton>(
            R.id.btnFragmentUndo
        ).setOnClickListener {

            restorePanel()
        }
    }

    // 1. FRAGMENT ҚОСУ

    private fun addPanel() {

        val manager = childFragmentManager

        if (manager.isStateSaved) return

        manager.executePendingTransactions()

        val current = manager.findFragmentById(
            R.id.nestedFragmentContainer
        )

        if (current != null) {

            showMessage("Панель қосылып тұр")

            return
        }

        val fragment =
            WorldPanelFragment.newInstance(
                "spoiler"
            )

        manager.beginTransaction()

            .setReorderingAllowed(true)

            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )

            .add(
                R.id.nestedFragmentContainer,
                fragment
            )

            .addToBackStack("add_panel")

            .commit()

        Log.d(
            "StoryFragment",
            "add(): Nested Fragment қосылды"
        )
    }

    // 2. FRAGMENT АУЫСТЫРУ

    private fun replacePanel() {

        val manager = childFragmentManager

        if (manager.isStateSaved) return

        manager.executePendingTransactions()

        val current = manager.findFragmentById(
            R.id.nestedFragmentContainer
        )

        if (current == null) {

            showMessage("Алдымен панель қосыңыз")

            return
        }

        val currentType = current.arguments
            ?.getString("panel_type")

        val newType = if (
            currentType == "encyclopedia"
        ) {

            "spoiler"

        } else {

            "encyclopedia"
        }

        val fragment =
            WorldPanelFragment.newInstance(
                newType
            )

        manager.beginTransaction()

            .setReorderingAllowed(true)

            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )

            .replace(
                R.id.nestedFragmentContainer,
                fragment
            )

            .addToBackStack("replace_panel")

            .commit()

        Log.d(
            "StoryFragment",
            "replace(): Fragment ауыстырылды"
        )
    }

    // 3. FRAGMENT ЖОЮ

    private fun removePanel() {

        val manager = childFragmentManager

        if (manager.isStateSaved) return

        manager.executePendingTransactions()

        val fragment =
            manager.findFragmentById(
                R.id.nestedFragmentContainer
            )

        if (fragment == null) {

            showMessage("Жоятын панель жоқ")

            return
        }

        manager.beginTransaction()

            .setReorderingAllowed(true)

            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )

            .remove(fragment)

            .addToBackStack("remove_panel")

            .commit()

        Log.d(
            "StoryFragment",
            "remove(): Fragment жойылды"
        )
    }

    // 4. АЛДЫҢҒЫ FRAGMENT-КЕ ҚАЙТУ

    private fun restorePanel() {

        val manager = childFragmentManager

        if (manager.isStateSaved) return

        manager.executePendingTransactions()

        if (manager.backStackEntryCount > 0) {

            manager.popBackStack()

            Log.d(
                "StoryFragment",
                "popBackStack(): Алдыңғы күй ашылды"
            )

        } else {

            showMessage("Алдыңғы панель жоқ")
        }
    }

    private fun showMessage(
        message: String
    ) {

        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}