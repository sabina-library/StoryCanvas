package com.example.storycanvas

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.MotionEvent
import android.view.inputmethod.InputMethodManager
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope

import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class DashboardActivity : AppCompatActivity() {

    private lateinit var dao: StoryDao

    private val books = mutableListOf<Book>()
    private val filteredBooks = mutableListOf<Book>()

    private lateinit var bookAdapter: BookAdapter

    private lateinit var listBooks: ListView
    private lateinit var scrollView: ScrollView

    private lateinit var etTitle: TextInputEditText
    private lateinit var etAuthor: TextInputEditText
    private lateinit var etTotal: TextInputEditText
    private lateinit var etRead: TextInputEditText
    private lateinit var etSearch: TextInputEditText

    private lateinit var tvBookCount: TextView
    private lateinit var tvProgress: TextView
    private lateinit var tvResult: TextView

    private lateinit var progressBar: ProgressBar

    private lateinit var btnAdd: MaterialButton
    private lateinit var btnCancelEdit: MaterialButton

    private var editingBookId = -1
    private var writing = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_dashboard)

        val root = findViewById<View>(R.id.dashboard)

        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->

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

        // ROOM DATABASE

        dao = StoryDatabase
            .getDatabase(this)
            .storyDao()

        // XML КОМПОНЕНТТЕРІ

        scrollView = findViewById(R.id.dashboardScroll)

        etTitle = findViewById(R.id.etTitle)
        etAuthor = findViewById(R.id.etAuthor)
        etTotal = findViewById(R.id.etTotal)
        etRead = findViewById(R.id.etRead)
        etSearch = findViewById(R.id.etSearch)

        tvBookCount = findViewById(R.id.tvBookCount)
        tvProgress = findViewById(R.id.tvProgress)
        tvResult = findViewById(R.id.tvResult)

        progressBar = findViewById(R.id.progressBar)

        btnAdd = findViewById(R.id.btnAdd)
        btnCancelEdit = findViewById(R.id.btnCancelEdit)

        // LISTVIEW ЖӘНЕ ADAPTER

        listBooks = findViewById(R.id.listBooks)

        bookAdapter = BookAdapter(
            this,
            filteredBooks
        )

        listBooks.adapter = bookAdapter

        listBooks.setOnItemClickListener { _, _, position, _ ->

            val selectedBook =
                bookAdapter.getItem(position)

            openBook(selectedBook)
        }

        listBooks.setOnTouchListener { view, event ->

            when (event.actionMasked) {

                MotionEvent.ACTION_DOWN,
                MotionEvent.ACTION_MOVE -> {

                    view.parent
                        .requestDisallowInterceptTouchEvent(true)
                }

                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL -> {

                    view.parent
                        .requestDisallowInterceptTouchEvent(false)
                }
            }

            false
        }

        // КІТАП ҚОСУ

        btnAdd.setOnClickListener {
            saveBook()
        }

        // КІТАПТЫ ӨҢДЕУ

        findViewById<MaterialButton>(
            R.id.btnEdit
        ).setOnClickListener {
            selectBookForEdit()
        }

        // КІТАПТЫ ЖОЮ

        findViewById<MaterialButton>(
            R.id.btnDelete
        ).setOnClickListener {
            selectBookForDelete()
        }

        // ӨҢДЕУДЕН БАС ТАРТУ

        btnCancelEdit.setOnClickListener {

            if (!writing) {
                clearFields()
                hideKeyboard()
                showMessage("Өңдеу тоқтатылды")
            }
        }

        // КІТАП ӘЛЕМІН АШУ

        findViewById<MaterialButton>(
            R.id.btnOpenWorld
        ).setOnClickListener {
            selectBookToOpen()
        }

        // ЖОҒАРЫ ҚАЙТУ

        findViewById<MaterialButton>(
            R.id.btnLibraryTop
        ).setOnClickListener {

            hideKeyboard()

            scrollView.post {
                scrollView.smoothScrollTo(0, 0)
            }
        }

        // АРТҚА ҚАЙТУ

        findViewById<MaterialButton>(
            R.id.btnBack
        ).setOnClickListener {
            finish()
        }

        // КІТАПТАР САНЫН БАСУ

        tvBookCount.setOnClickListener {
            goToLibrary()
        }

        // КІТАПТЫ ІЗДЕУ

        etSearch.doAfterTextChanged {
            filterBooks(it.toString())
        }

        // BOTTOM NAVIGATION

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigation
            )

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {

                    hideKeyboard()

                    scrollView.post {
                        scrollView.smoothScrollTo(0, 0)
                    }

                    true
                }

                R.id.nav_library -> {

                    hideKeyboard()

                    openMasterDetailLibrary()

                    false
                }

                R.id.nav_add -> {

                    val addTitle =
                        findViewById<TextView>(
                            R.id.tvAddBookTitle
                        )

                    etTitle.requestFocus()

                    scrollView.post {

                        scrollView.smoothScrollTo(
                            0,
                            addTitle.top
                        )
                    }

                    true
                }

                R.id.nav_settings -> {

                    hideKeyboard()

                    showSettings()

                    false
                }

                else -> false
            }
        }

        bottomNavigation.setOnItemReselectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {

                    hideKeyboard()

                    scrollView.post {
                        scrollView.smoothScrollTo(0, 0)
                    }
                }

                R.id.nav_library -> {
                    openMasterDetailLibrary()
                }

                R.id.nav_add -> {

                    val title = findViewById<TextView>(
                        R.id.tvAddBookTitle
                    )

                    scrollView.post {
                        scrollView.smoothScrollTo(0, title.top)
                    }
                }

                R.id.nav_settings -> {
                    showSettings()
                }
            }
        }

        // ЭКРАН КҮЙІН ҚАЛПЫНА КЕЛТІРУ

        if (savedInstanceState != null) {

            editingBookId = savedInstanceState
                .getInt("editingBookId", -1)

            if (editingBookId != -1) {

                btnAdd.text = "Өзгерістерді сақтау"

                btnCancelEdit.visibility = View.VISIBLE
            }
        }

        observeBooks()

        Log.d(
            "StoryLifecycle",
            "DashboardActivity: onCreate"
        )
    }

    // ROOM DATABASE FLOW

    private fun observeBooks() {

        lifecycleScope.launch {

            dao.getAllBooks().collect { result ->

                books.clear()
                books.addAll(result)

                updateStatistics()

                filterBooks(
                    etSearch.text.toString()
                )
            }
        }
    }

    // КІТАП ҚОСУ ЖӘНЕ САҚТАУ

    private fun saveBook() {

        if (writing) return

        val title = etTitle.text
            .toString().trim()

        val author = etAuthor.text
            .toString().trim()

        val total = etTotal.text
            .toString().trim().toIntOrNull()

        val read = etRead.text
            .toString().trim().toIntOrNull()

        etTitle.error = null
        etAuthor.error = null
        etTotal.error = null
        etRead.error = null

        // ДЕРЕКТЕРДІ ТЕКСЕРУ

        if (title.isEmpty()) {

            etTitle.error =
                "Кітаптың атауын енгізіңіз"

            etTitle.requestFocus()

            return
        }

        if (author.isEmpty()) {

            etAuthor.error =
                "Автордың атын енгізіңіз"

            etAuthor.requestFocus()

            return
        }

        if (total == null || total <= 0) {

            etTotal.error =
                "Дұрыс тарау санын енгізіңіз"

            etTotal.requestFocus()

            return
        }

        if (read == null || read < 0) {

            etRead.error =
                "Оқылған тараулар санын енгізіңіз"

            etRead.requestFocus()

            return
        }

        if (read > total) {

            etRead.error =
                "Оқылған тараулар жалпы саннан аспауы керек"

            etRead.requestFocus()

            return
        }

        val currentEditingId = editingBookId

        writing = true
        btnAdd.isEnabled = false

        lifecycleScope.launch {

            try {

                if (currentEditingId == -1) {

                    val newBook = Book(

                        title = title,

                        author = author,

                        totalChapters = total,

                        readChapters = read
                    )

                    dao.insertBook(newBook)

                    showMessage("Жаңа кітап қосылды")

                } else {

                    val oldBook = dao.getBookById(
                        currentEditingId
                    )

                    if (oldBook == null) {

                        showMessage("Кітап табылмады")

                        return@launch
                    }

                    val updatedBook = oldBook.copy(

                        title = title,

                        author = author,

                        totalChapters = total,

                        readChapters = read
                    )

                    dao.updateBook(updatedBook)

                    showMessage("Өзгерістер сақталды")
                }

                clearFields()

                etSearch.text?.clear()

                hideKeyboard()

                goToLibrary()

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e(
                    "StoryCanvas",
                    "Кітапты сақтау қатесі",
                    e
                )

                showMessage(
                    "Кітапты сақтау мүмкін болмады"
                )

            } finally {

                writing = false

                btnAdd.isEnabled = true
            }
        }
    }

    // КІТАПТЫ ІЗДЕУ

    private fun filterBooks(query: String) {

        filteredBooks.clear()

        val search = query.trim()

        if (search.isEmpty()) {

            filteredBooks.addAll(books)

        } else {

            val result = books.filter { book ->

                book.title.contains(
                    search,
                    ignoreCase = true
                ) ||

                        book.author.contains(
                            search,
                            ignoreCase = true
                        )
            }

            filteredBooks.addAll(result)
        }

        showBooks()
    }

    // КІТАПТАР ТІЗІМІН КӨРСЕТУ

    private fun showBooks() {

        bookAdapter.notifyDataSetChanged()

        if (filteredBooks.isEmpty()) {

            tvResult.visibility = View.VISIBLE

            listBooks.visibility = View.GONE

            tvResult.text = if (books.isEmpty()) {

                "Кітапхана әзірге бос"

            } else {

                "Іздеу бойынша кітап табылмады"
            }

        } else {

            tvResult.visibility = View.GONE

            listBooks.visibility = View.VISIBLE
        }
    }

    // СТАТИСТИКАНЫ ЕСЕПТЕУ

    private fun updateStatistics() {

        tvBookCount.text = books.size.toString()

        var totalChapters = 0L
        var readChapters = 0L

        for (book in books) {

            totalChapters += book.totalChapters

            readChapters += book.readChapters
        }

        val progress = if (totalChapters > 0) {

            (
                    readChapters.toDouble() /
                            totalChapters.toDouble() * 100
                    ).toInt().coerceIn(0, 100)

        } else {

            0
        }

        tvProgress.text = "$progress%"

        progressBar.max = 100

        progressBar.progress = progress
    }

    // ӨҢДЕУ ҮШІН КІТАП ТАҢДАУ

    private fun selectBookForEdit() {

        if (writing) return

        if (filteredBooks.isEmpty()) {

            showMessage("Кітаптар табылмады")

            return
        }

        val availableBooks = filteredBooks.toList()

        val titles = availableBooks.map {

            "${it.title} — ${it.author}"

        }.toTypedArray()

        MaterialAlertDialogBuilder(this)

            .setTitle("Өңдейтін кітапты таңдаңыз")

            .setItems(titles) { _, position ->

                startEditing(
                    availableBooks[position]
                )
            }

            .setNegativeButton("Бас тарту", null)

            .show()
    }

    // ӨҢДЕУ РЕЖИМІ

    private fun startEditing(book: Book) {

        editingBookId = book.id

        etTitle.setText(book.title)

        etAuthor.setText(book.author)

        etTotal.setText(
            book.totalChapters.toString()
        )

        etRead.setText(
            book.readChapters.toString()
        )

        btnAdd.text = "Өзгерістерді сақтау"

        btnCancelEdit.visibility = View.VISIBLE

        val title = findViewById<TextView>(
            R.id.tvAddBookTitle
        )

        hideKeyboard()

        scrollView.post {

            scrollView.smoothScrollTo(
                0,
                title.top
            )
        }
    }

    // ЖОЮ ҮШІН КІТАП ТАҢДАУ

    private fun selectBookForDelete() {

        if (writing) return

        if (filteredBooks.isEmpty()) {

            showMessage("Кітаптар табылмады")

            return
        }

        val availableBooks = filteredBooks.toList()

        val titles = availableBooks.map {

            "${it.title} — ${it.author}"

        }.toTypedArray()

        MaterialAlertDialogBuilder(this)

            .setTitle("Жоятын кітапты таңдаңыз")

            .setItems(titles) { _, position ->

                confirmDelete(
                    availableBooks[position]
                )
            }

            .setNegativeButton("Бас тарту", null)

            .show()
    }

    // КІТАПТЫ ЖОЮДЫ РАСТАУ

    private fun confirmDelete(book: Book) {

        MaterialAlertDialogBuilder(this)

            .setTitle("Кітапты жою")

            .setMessage(
                "«${book.title}» кітабын жоясыз ба?"
            )

            .setPositiveButton("Жою") { _, _ ->

                if (!writing) {

                    writing = true
                    btnAdd.isEnabled = false

                    lifecycleScope.launch {

                        try {

                            dao.deleteBook(book)

                            if (editingBookId == book.id) {

                                clearFields()
                            }

                            showMessage("Кітап жойылды")

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            Log.e(
                                "StoryCanvas",
                                "Кітапты жою қатесі",
                                e
                            )

                            showMessage(
                                "Кітапты жою мүмкін болмады"
                            )

                        } finally {

                            writing = false

                            btnAdd.isEnabled = true
                        }
                    }
                }
            }

            .setNegativeButton("Бас тарту", null)

            .show()
    }

    // КІТАП ӘЛЕМІН ТАҢДАУ

    private fun selectBookToOpen() {

        if (filteredBooks.isEmpty()) {

            showMessage(
                "Алдымен кітап қосыңыз немесе іздеуді тазалаңыз"
            )

            return
        }

        val availableBooks = filteredBooks.toList()

        val titles = availableBooks.map {

            "${it.title} — ${it.author}"

        }.toTypedArray()

        MaterialAlertDialogBuilder(this)

            .setTitle("Қай әлемді ашамыз?")

            .setItems(titles) { _, position ->

                openBook(
                    availableBooks[position]
                )
            }

            .setNegativeButton("Бас тарту", null)

            .show()
    }

    // BOOK DETAIL ACTIVITY

    private fun openBook(book: Book) {

        hideKeyboard()

        val intent = Intent(
            this,
            BookDetailActivity::class.java
        )

        intent.putExtra(
            "book_id",
            book.id
        )

        startActivity(intent)
    }

    // MASTER–DETAIL КІТАПХАНАСЫ

    private fun openMasterDetailLibrary() {

        if (books.isEmpty()) {

            showMessage("Кітапхана әзірге бос")

            return
        }

        val intent = Intent(
            this,
            LibraryActivity::class.java
        )

        intent.putExtra(
            "book_ids",
            books.map { it.id }.toIntArray()
        )

        startActivity(intent)
    }

    // КІТАПХАНАҒА ЖЫЛЖУ

    private fun goToLibrary() {

        hideKeyboard()

        val title = findViewById<TextView>(
            R.id.tvLibraryTitle
        )

        scrollView.post {

            scrollView.smoothScrollTo(
                0,
                title.top
            )
        }
    }

    // ЕНГІЗУ ӨРІСТЕРІН ТАЗАЛАУ

    private fun clearFields() {

        etTitle.text?.clear()
        etAuthor.text?.clear()
        etTotal.text?.clear()
        etRead.text?.clear()

        etTitle.error = null
        etAuthor.error = null
        etTotal.error = null
        etRead.error = null

        editingBookId = -1

        btnAdd.text = "+ Кітап қосу"

        btnCancelEdit.visibility = View.GONE

        etTitle.clearFocus()
        etAuthor.clearFocus()
        etTotal.clearFocus()
        etRead.clearFocus()
    }

    // ПЕРНЕТАҚТАНЫ ЖАБУ

    private fun hideKeyboard() {

        val manager = getSystemService(
            Context.INPUT_METHOD_SERVICE
        ) as InputMethodManager

        val focusedView = currentFocus ?: etTitle

        manager.hideSoftInputFromWindow(
            focusedView.windowToken,
            0
        )

        currentFocus?.clearFocus()
    }

    // БАПТАУЛАР МӘЗІРІ

    private fun showSettings() {

        val options = arrayOf(

            "Интерфейс режимі",

            "StoryCanvas туралы",

            "Спойлерден қорғау",

            "Қосымшаның нұсқасы"
        )

        MaterialAlertDialogBuilder(this)

            .setTitle("Баптаулар")

            .setItems(options) { _, position ->

                when (position) {

                    0 -> {

                        showThemeDialog()
                    }

                    1 -> {

                        MaterialAlertDialogBuilder(this)

                            .setTitle("StoryCanvas")

                            .setMessage(

                                "Кітап оқитын және сурет салатын " +
                                        "адамдарға арналған жеке әдеби әлем.\n\n" +

                                        "Курстық жобаны әзірлегендер:\n" +
                                        "Сарсенбаева Сабина\n" +
                                        "Давлетбай Арай"
                            )

                            .setPositiveButton("Жабу", null)

                            .show()
                    }

                    2 -> {

                        MaterialAlertDialogBuilder(this)

                            .setTitle("Спойлерден қорғау")

                            .setMessage(

                                "Оқылмаған тарауларға тиесілі " +
                                        "кейіпкерлер мен оқиғалардың " +
                                        "ақпаратын жасыруға арналған функция."
                            )

                            .setPositiveButton("Түсінікті", null)

                            .show()
                    }

                    3 -> {

                        showMessage(
                            "StoryCanvas · Version 1.0"
                        )
                    }
                }
            }

            .setNegativeButton("Жабу", null)

            .show()
    }

    // LIGHT MODE, DARK MODE, SYSTEM MODE

    private fun showThemeDialog() {

        val modes = arrayOf(

            "☀ Light Mode",

            "☾ Dark Mode",

            "◐ System Mode"
        )

        val values = intArrayOf(

            AppCompatDelegate.MODE_NIGHT_NO,

            AppCompatDelegate.MODE_NIGHT_YES,

            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )

        val preferences = getSharedPreferences(

            "story_settings",

            MODE_PRIVATE
        )

        val savedMode = preferences.getInt(

            "theme_mode",

            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )

        val selected = values.indexOf(savedMode)
            .let { if (it == -1) 2 else it }

        MaterialAlertDialogBuilder(this)

            .setTitle("Интерфейс режимі")

            .setSingleChoiceItems(
                modes,
                selected
            ) { dialog, position ->

                preferences.edit()

                    .putInt(
                        "theme_mode",
                        values[position]
                    )

                    .apply()

                dialog.dismiss()

                AppCompatDelegate.setDefaultNightMode(
                    values[position]
                )

                Log.d(
                    "StoryTheme",
                    "Таңдалған режим: ${modes[position]}"
                )
            }

            .setNegativeButton("Бас тарту", null)

            .show()
    }

    // ХАБАРЛАМА КӨРСЕТУ

    private fun showMessage(message: String) {

        Toast.makeText(

            this,

            message,

            Toast.LENGTH_SHORT

        ).show()
    }

    // ACTIVITY LIFECYCLE

    override fun onStart() {

        super.onStart()

        Log.d(
            "StoryLifecycle",
            "DashboardActivity: onStart"
        )
    }

    override fun onResume() {

        super.onResume()

        Log.d(
            "StoryLifecycle",
            "DashboardActivity: onResume"
        )
    }

    override fun onPause() {

        super.onPause()

        Log.d(
            "StoryLifecycle",
            "DashboardActivity: onPause"
        )
    }

    override fun onStop() {

        super.onStop()

        Log.d(
            "StoryLifecycle",
            "DashboardActivity: onStop"
        )
    }

    override fun onRestart() {

        super.onRestart()

        Log.d(
            "StoryLifecycle",
            "DashboardActivity: onRestart"
        )
    }

    override fun onDestroy() {

        super.onDestroy()

        Log.d(
            "StoryLifecycle",
            "DashboardActivity: onDestroy"
        )
    }

    // ЭКРАН КҮЙІН САҚТАУ

    override fun onSaveInstanceState(
        outState: Bundle
    ) {

        outState.putInt(
            "editingBookId",
            editingBookId
        )

        outState.putString(
            "title",
            etTitle.text.toString()
        )

        outState.putString(
            "author",
            etAuthor.text.toString()
        )

        outState.putString(
            "total",
            etTotal.text.toString()
        )

        outState.putString(
            "read",
            etRead.text.toString()
        )

        outState.putString(
            "search",
            etSearch.text.toString()
        )

        outState.putInt(
            "scrollPosition",
            scrollView.scrollY
        )

        super.onSaveInstanceState(outState)

        Log.d(
            "StoryLifecycle",
            "DashboardActivity: күй сақталды"
        )
    }

    // ЭКРАН КҮЙІН ҚАЛПЫНА КЕЛТІРУ

    override fun onRestoreInstanceState(
        savedInstanceState: Bundle
    ) {

        super.onRestoreInstanceState(
            savedInstanceState
        )

        editingBookId = savedInstanceState.getInt(
            "editingBookId",
            -1
        )

        etTitle.setText(
            savedInstanceState.getString("title", "")
        )

        etAuthor.setText(
            savedInstanceState.getString("author", "")
        )

        etTotal.setText(
            savedInstanceState.getString("total", "")
        )

        etRead.setText(
            savedInstanceState.getString("read", "")
        )

        etSearch.setText(
            savedInstanceState.getString("search", "")
        )

        if (editingBookId != -1) {

            btnAdd.text = "Өзгерістерді сақтау"

            btnCancelEdit.visibility = View.VISIBLE

        } else {

            btnAdd.text = "+ Кітап қосу"

            btnCancelEdit.visibility = View.GONE
        }

        val position = savedInstanceState.getInt(
            "scrollPosition",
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
            "DashboardActivity: күй қалпына келтірілді"
        )
    }
}