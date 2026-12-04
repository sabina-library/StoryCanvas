package com.example.storycanvas

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class BookDetailActivity : AppCompatActivity() {

    private lateinit var dao: StoryDao
    private lateinit var book: Book

    private lateinit var tvTitle: TextView
    private lateinit var tvAuthor: TextView
    private lateinit var tvProgress: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var scrollView: ScrollView

    private var bookId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_book_detail)

        scrollView = findViewById(R.id.detailScroll)

        ViewCompat.setOnApplyWindowInsetsListener(
            scrollView
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        dao = StoryDatabase
            .getDatabase(this)
            .storyDao()

        bookId = intent.getIntExtra("book_id", -1)

        if (bookId == -1) {

            showMessage("Кітап табылмады")

            finish()

            return
        }

        tvTitle = findViewById(R.id.tvDetailTitle)

        tvAuthor = findViewById(R.id.tvDetailAuthor)

        tvProgress = findViewById(R.id.tvDetailProgress)

        progressBar = findViewById(R.id.detailProgressBar)

        // АРТҚА ҚАЙТУ

        findViewById<MaterialButton>(
            R.id.btnDetailBack
        ).setOnClickListener {

            finish()
        }

        // КЕЙІПКЕРЛЕР

        findViewById<MaterialButton>(
            R.id.btnCharacters
        ).setOnClickListener {

            openSection("characters")
        }

        // БАЙЛАНЫСТАР

        findViewById<MaterialButton>(
            R.id.btnRelationships
        ).setOnClickListener {

            openSection("relationships")
        }

        // ОҚИҒАЛАР

        findViewById<MaterialButton>(
            R.id.btnEvents
        ).setOnClickListener {

            openSection("events")
        }

        // ОРЫНДАР

        findViewById<MaterialButton>(
            R.id.btnPlaces
        ).setOnClickListener {

            openSection("places")
        }

        // ГАЛЕРЕЯ

        findViewById<MaterialButton>(
            R.id.btnGallery
        ).setOnClickListener {

            openSection("gallery")
        }

        // ОҚУ ПРОГРЕСІ

        findViewById<MaterialButton>(
            R.id.btnReadingProgress
        ).setOnClickListener {

            changeProgress()
        }

        // БАЙЛАНЫСУ ЖӘНЕ БӨЛІСУ БӨЛІМІНЕ ӨТУ

        findViewById<MaterialButton>(
            R.id.btnGoToShare
        ).setOnClickListener {

            scrollView.post {

                scrollView.fullScroll(
                    View.FOCUS_DOWN
                )
            }
        }

        // ИНТЕРНЕТТЕН ІЗДЕУ

        findViewById<MaterialButton>(
            R.id.btnWebSearch
        ).setOnClickListener {

            openWebSearch()
        }

        // ОҚУ ПРОГРЕСІМЕН БӨЛІСУ

        findViewById<MaterialButton>(
            R.id.btnShareBook
        ).setOnClickListener {

            shareBook()
        }

        // ЭЛЕКТРОНДЫҚ ПОШТА

        findViewById<MaterialButton>(
            R.id.btnEmail
        ).setOnClickListener {

            sendEmail()
        }

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: onCreate"
        )
    }

    // ДЕРЕКҚОРДАН КІТАПТЫ АЛУ

    private fun loadBook() {

        lifecycleScope.launch {

            val result = dao.getBookById(bookId)

            if (result == null) {

                showMessage("Кітап табылмады")

                finish()

            } else {

                book = result

                showBookInformation()
            }
        }
    }

    // КІТАП АҚПАРАТЫН КӨРСЕТУ

    private fun showBookInformation() {

        if (!::book.isInitialized) return

        tvTitle.text = book.title

        tvAuthor.text = book.author

        tvProgress.text =
            "${book.readChapters} / " +
                    "${book.totalChapters} тарау · " +
                    "${book.getProgress()}%"

        progressBar.max = 100

        progressBar.progress = book.getProgress()
    }

    // FRAGMENT ЖӘНЕ ACTIVITY БӨЛІМДЕРІН АШУ

    private fun openSection(section: String) {

        if (!::book.isInitialized) {

            showMessage("Кітап жүктелуде")

            return
        }

        val targetActivity = when (section) {

            "characters",
            "events",
            "places" -> {

                WorldFragmentsActivity::class.java
            }

            else -> {

                WorldActivity::class.java
            }
        }

        val intent = Intent(
            this,
            targetActivity
        )

        intent.putExtra(
            "book_id",
            book.id
        )

        intent.putExtra(
            "section",
            section
        )

        startActivity(intent)

        Log.d(
            "StoryFragment",
            "$section бөлімі ашылды"
        )
    }

    // ОҚУ ПРОГРЕСІН ӨЗГЕРТУ

    private fun changeProgress() {

        if (!::book.isInitialized) return

        val input = EditText(this)

        input.inputType =
            InputType.TYPE_CLASS_NUMBER

        input.hint = "Оқылған тараулар саны"

        input.setText(
            book.readChapters.toString()
        )

        input.setSelection(input.text.length)

        val container = android.widget.LinearLayout(this)

        container.orientation =
            android.widget.LinearLayout.VERTICAL

        val padding =
            (24 * resources.displayMetrics.density).toInt()

        container.setPadding(
            padding,
            padding / 2,
            padding,
            0
        )

        container.addView(input)

        val dialog = MaterialAlertDialogBuilder(this)

            .setTitle("Оқу прогресі")

            .setMessage(
                "Кітап: ${book.title}\n\n" +
                        "Жалпы тараулар саны: " +
                        "${book.totalChapters}\n\n" +
                        "Қанша тарау оқыдыңыз?"
            )

            .setView(container)

            .setPositiveButton("Сақтау", null)

            .setNegativeButton("Бас тарту", null)

            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                android.app.AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val read = input.text
                    .toString()
                    .trim()
                    .toIntOrNull()

                if (read == null) {

                    input.error = "Сан енгізіңіз"

                    return@setOnClickListener
                }

                if (read < 0 ||
                    read > book.totalChapters
                ) {

                    input.error =
                        "0 мен ${book.totalChapters} " +
                                "аралығында енгізіңіз"

                    return@setOnClickListener
                }

                lifecycleScope.launch {

                    val updatedBook = book.copy(
                        readChapters = read
                    )

                    dao.updateBook(updatedBook)

                    book = updatedBook

                    showBookInformation()

                    showMessage(
                        "Оқу прогресі жаңартылды"
                    )

                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    // ИНТЕРНЕТТЕН КІТАПТЫ ІЗДЕУ

    private fun openWebSearch() {

        if (!::book.isInitialized) return

        MaterialAlertDialogBuilder(this)

            .setTitle("Спойлер туралы ескерту")

            .setMessage(
                "Интернеттегі ақпаратта оқылмаған " +
                        "тараулардың мазмұны болуы мүмкін.\n\n" +
                        "Іздеуді жалғастырасыз ба?"
            )

            .setPositiveButton("Жалғастыру") { _, _ ->

                val query = Uri.encode(
                    "${book.title} ${book.author}"
                )

                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "https://www.google.com/search?q=$query"
                    )
                )

                try {

                    startActivity(intent)

                } catch (e: ActivityNotFoundException) {

                    showMessage(
                        "Браузер табылмады"
                    )
                }
            }

            .setNegativeButton(
                "Бас тарту",
                null
            )

            .show()
    }

    // СПОЙЛЕРСІЗ БӨЛІСУ МӘТІНІ

    private fun createShareText(): String {

        return """
            StoryCanvas — менің әдеби әлемім

            Кітап: ${book.title}
            Автор: ${book.author}

            Оқылды: ${book.readChapters}/${book.totalChapters} тарау

            Оқу прогресі: ${book.getProgress()}%

            READ · IMAGINE · CREATE
        """.trimIndent()
    }

    // IMPLICIT INTENT АРҚЫЛЫ БӨЛІСУ

    private fun shareBook() {

        if (!::book.isInitialized) return

        val intent = Intent(
            Intent.ACTION_SEND
        ).apply {

            type = "text/plain"

            putExtra(
                Intent.EXTRA_TEXT,
                createShareText()
            )
        }

        try {

            startActivity(
                Intent.createChooser(
                    intent,
                    "Оқу прогресімен бөлісу"
                )
            )

        } catch (e: ActivityNotFoundException) {

            showMessage(
                "Бөлісу қосымшасы табылмады"
            )
        }
    }

    // ЭЛЕКТРОНДЫҚ ПОШТАҒА ЖІБЕРУ

    private fun sendEmail() {

        if (!::book.isInitialized) return

        val subject = Uri.encode(
            "StoryCanvas — ${book.title}"
        )

        val body = Uri.encode(
            createShareText()
        )

        val intent = Intent(
            Intent.ACTION_SENDTO,
            Uri.parse(
                "mailto:?subject=$subject&body=$body"
            )
        )

        try {

            startActivity(intent)

        } catch (e: ActivityNotFoundException) {

            showMessage(
                "Электрондық пошта қосымшасы табылмады"
            )
        }
    }

    // ХАБАРЛАМА КӨРСЕТУ

    private fun showMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    // ACTIVITY ӨМІРЛІК ЦИКЛІ

    override fun onStart() {

        super.onStart()

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: onStart"
        )
    }

    override fun onResume() {

        super.onResume()

        loadBook()

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: onResume"
        )
    }

    override fun onPause() {

        super.onPause()

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: onPause"
        )
    }

    override fun onStop() {

        super.onStop()

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: onStop"
        )
    }

    override fun onRestart() {

        super.onRestart()

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: onRestart"
        )
    }

    override fun onDestroy() {

        super.onDestroy()

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: onDestroy"
        )
    }

    // ЭКРАН КҮЙІН САҚТАУ

    override fun onSaveInstanceState(
        outState: Bundle
    ) {

        super.onSaveInstanceState(outState)

        outState.putInt(
            "detailPosition",
            scrollView.scrollY
        )

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: күй сақталды"
        )
    }

    // ЭКРАН КҮЙІН ҚАЛПЫНА КЕЛТІРУ

    override fun onRestoreInstanceState(
        savedInstanceState: Bundle
    ) {

        super.onRestoreInstanceState(
            savedInstanceState
        )

        val position = savedInstanceState.getInt(
            "detailPosition",
            0
        )

        scrollView.post {

            scrollView.scrollTo(
                0,
                position
            )
        }

        Log.d(
            "StoryLifecycle",
            "BookDetailActivity: күй қалпына келтірілді"
        )
    }
}