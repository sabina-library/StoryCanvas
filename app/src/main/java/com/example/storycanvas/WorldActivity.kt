package com.example.storycanvas

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import android.graphics.Typeface
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WorldActivity : AppCompatActivity() {

    private lateinit var dao: StoryDao
    private lateinit var book: Book
    private lateinit var container: LinearLayout

    private var bookId = -1
    private var section = "characters"

    private var selectedImage = ""

    private var imagePreview: ImageView? = null

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {

            try {

                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                selectedImage = uri.toString()

                imagePreview?.setImageURI(uri)

                showMessage("Сурет тіркелді")

            } catch (e: Exception) {

                showMessage("Суретті сақтау мүмкін болмады")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_world)

        bookId = intent.getIntExtra("book_id", -1)

        section = intent.getStringExtra("section")
            ?: "characters"

        dao = StoryDatabase.getDatabase(this).storyDao()

        container = findViewById(R.id.worldContainer)

        findViewById<MaterialButton>(
            R.id.btnWorldBack
        ).setOnClickListener {
            finish()
        }

        val title = when (section) {

            "characters" -> "Кейіпкерлер"

            "events" -> "Оқиғалар"

            "places" -> "Әлем картасы"

            "relationships" -> "Байланыстар"

            "gallery" -> "Галерея"

            else -> "Менің әлемім"
        }

        findViewById<TextView>(
            R.id.tvWorldTitle
        ).text = title

        val addButton = findViewById<MaterialButton>(
            R.id.btnWorldAdd
        )

        if (section == "gallery") {

            addButton.visibility = View.GONE
        }

        addButton.setOnClickListener {

            if (!::book.isInitialized) {
                return@setOnClickListener
            }

            if (section == "relationships") {

                showRelationshipForm()

            } else {

                showAddForm()
            }
        }

        loadData()
    }


    // ДЕРЕКҚОРДАН АҚПАРАТ АЛУ

    private fun loadData() {

        lifecycleScope.launch {

            val savedBook = dao.getBookById(bookId)

            if (savedBook == null) {

                finish()
                return@launch
            }

            book = savedBook

            findViewById<TextView>(
                R.id.tvWorldSubtitle
            ).text =
                "${book.title} · " +
                        "${book.readChapters}-тарауға дейін"

            container.removeAllViews()

            when (section) {

                "characters" -> loadCharacters()

                "events" -> loadEvents()

                "places" -> loadPlaces()

                "relationships" -> loadRelationships()

                "gallery" -> loadGallery()
            }

            if (container.childCount == 0) {

                showEmpty()
            }
        }
    }


    // КЕЙІПКЕРЛЕР

    private suspend fun loadCharacters() {

        val characters = dao.getCharacters(bookId).first()

        for (character in characters) {

            addCard(
                title = character.name,
                description = character.description,
                chapter = character.chapter,
                image = character.imageUri,
                onEdit = {
                    showAddForm(character = character)
                },
                onDelete = {
                    lifecycleScope.launch {
                        dao.deleteCharacter(character)
                        loadData()
                    }
                }
            )
        }
    }


    // ОҚИҒАЛАР

    private suspend fun loadEvents() {

        val events = dao.getEvents(bookId).first()

        for (event in events) {

            addCard(
                title = event.title,
                description = event.description,
                chapter = event.chapter,
                image = event.imageUri,
                onEdit = {
                    showAddForm(event = event)
                },
                onDelete = {
                    lifecycleScope.launch {
                        dao.deleteEvent(event)
                        loadData()
                    }
                }
            )
        }
    }


    // ОРЫНДАР

    private suspend fun loadPlaces() {

        val places = dao.getPlaces(bookId).first()

        for (place in places) {

            addCard(
                title = place.name,
                description = place.description,
                chapter = place.chapter,
                image = place.imageUri,
                onEdit = {
                    showAddForm(place = place)
                },
                onDelete = {
                    lifecycleScope.launch {
                        dao.deletePlace(place)
                        loadData()
                    }
                }
            )
        }
    }


    // КЕЙІПКЕРЛЕР БАЙЛАНЫСЫ

    private suspend fun loadRelationships() {

        val characters = dao.getCharacters(bookId).first()

        val characterMap = HashMap<Int, Character>()

        for (character in characters) {

            characterMap[character.id] = character
        }

        val relationships =
            dao.getRelationships(bookId).first()

        for (relation in relationships) {

            val first =
                characterMap[relation.firstCharacterId]

            val second =
                characterMap[relation.secondCharacterId]

            if (first == null || second == null) continue

            val revealChapter = maxOf(
                relation.chapter,
                first.chapter,
                second.chapter
            )

            addCard(
                title = "${first.name} ↔ ${second.name}",
                description =
                    "${relation.type}\n${relation.description}",
                chapter = revealChapter,
                image = "",
                onEdit = {
                    showRelationshipForm(relation)
                },
                onDelete = {
                    lifecycleScope.launch {
                        dao.deleteRelationship(relation)
                        loadData()
                    }
                }
            )
        }
    }


    // ШЫҒАРМАШЫЛЫҚ ГАЛЕРЕЯ

    private suspend fun loadGallery() {

        val usedImages = HashSet<String>()

        val characters = dao.getCharacters(bookId).first()

        val events = dao.getEvents(bookId).first()

        val places = dao.getPlaces(bookId).first()

        for (character in characters) {

            if (
                character.imageUri.isNotEmpty() &&
                character.chapter <= book.readChapters &&
                usedImages.add(character.imageUri)
            ) {

                addCard(
                    character.name,
                    "Кейіпкер портреті",
                    character.chapter,
                    character.imageUri
                )
            }
        }

        for (event in events) {

            if (
                event.imageUri.isNotEmpty() &&
                event.chapter <= book.readChapters &&
                usedImages.add(event.imageUri)
            ) {

                addCard(
                    event.title,
                    "Оқиға иллюстрациясы",
                    event.chapter,
                    event.imageUri
                )
            }
        }

        for (place in places) {

            if (
                place.imageUri.isNotEmpty() &&
                place.chapter <= book.readChapters &&
                usedImages.add(place.imageUri)
            ) {

                addCard(
                    place.name,
                    "Әлем иллюстрациясы",
                    place.chapter,
                    place.imageUri
                )
            }
        }
    }


    // ANTI-SPOILER ЖҮЙЕСІ ЖӘНЕ КАРТОЧКАЛАР

    private fun addCard(
        title: String,
        description: String,
        chapter: Int,
        image: String,
        onEdit: (() -> Unit)? = null,
        onDelete: (() -> Unit)? = null
    ) {

        val visible = chapter <= book.readChapters

        val card = MaterialCardView(this).apply {

            radius = dp(18).toFloat()

            cardElevation = dp(2).toFloat()

            strokeWidth = dp(1)

            strokeColor = getColor(R.color.gold)

            setCardBackgroundColor(
                themeColor(
                    com.google.android.material.R.attr.colorSurface
                )
            )

            layoutParams = LinearLayout.LayoutParams(
                -1, -2
            ).apply {
                bottomMargin = dp(14)
            }
        }

        val content = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(18), dp(18), dp(18), dp(18)
            )
        }

        if (visible && image.isNotEmpty()) {

            val picture = ImageView(this).apply {

                layoutParams = LinearLayout.LayoutParams(
                    -1, dp(240)
                )

                scaleType = ImageView.ScaleType.CENTER_CROP

                contentDescription = "Иллюстрация"

                try {

                    setImageURI(Uri.parse(image))

                } catch (e: Exception) {

                    setImageResource(R.drawable.ic_storycanvas)
                }
            }

            picture.setOnClickListener {

                showFullImage(image)
            }

            content.addView(picture)
        }

        val titleView = TextView(this).apply {

            text = if (visible) title
            else "🔒 Жасырылған ақпарат"

            textSize = 23f

            typeface = Typeface.SERIF

            setTextColor(
                themeColor(
                    com.google.android.material.R.attr.colorOnSurface
                )
            )

            setPadding(0, dp(10), 0, dp(8))
        }

        val descriptionView = TextView(this).apply {

            text = if (visible) {

                description

            } else {

                "$chapter-тарауға жеткенде ашылады"
            }

            textSize = 15f

            setTextColor(
                themeColor(
                    com.google.android.material.R.attr.colorOnSurface
                )
            )
        }

        val chapterView = TextView(this).apply {

            text = "$chapter-ТАРАУ"

            textSize = 11f

            setTextColor(getColor(R.color.gold))

            setPadding(0, dp(12), 0, dp(6))
        }

        content.addView(titleView)

        content.addView(descriptionView)

        content.addView(chapterView)

        if (visible && onEdit != null) {

            val editButton = MaterialButton(this).apply {

                text = "Өңдеу"

                isAllCaps = false

                setOnClickListener { onEdit() }
            }

            content.addView(editButton)
        }

        if (onDelete != null) {

            val deleteButton = MaterialButton(this).apply {

                text = "Жою"

                isAllCaps = false

                setOnClickListener {

                    MaterialAlertDialogBuilder(
                        this@WorldActivity
                    )

                        .setTitle("Жазбаны жою")

                        .setMessage("Осы жазбаны жоясыз ба?")

                        .setPositiveButton("Жою") { _, _ ->

                            onDelete()
                        }

                        .setNegativeButton("Бас тарту", null)

                        .show()
                }
            }

            content.addView(deleteButton)
        }

        card.addView(content)

        container.addView(card)
    }


    // КЕЙІПКЕР, ОҚИҒА НЕМЕСЕ ОРЫН ҚОСУ

    private fun showAddForm(
        character: Character? = null,
        event: StoryEvent? = null,
        place: Place? = null
    ) {

        selectedImage = character?.imageUri
            ?: event?.imageUri
                    ?: place?.imageUri
                    ?: ""

        val form = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(20), dp(10), dp(20), dp(10)
            )
        }

        val name = EditText(this).apply {

            hint = if (section == "characters") {

                "Кейіпкердің есімі"

            } else {

                "Атауы"
            }

            setText(
                character?.name
                    ?: event?.title
                    ?: place?.name
                    ?: ""
            )
        }

        val description = EditText(this).apply {

            hint = "Сипаттамасы"

            minLines = 3

            setText(
                character?.description
                    ?: event?.description
                    ?: place?.description
                    ?: ""
            )
        }

        val chapter = EditText(this).apply {

            hint = "Қай тарауда ашылады?"

            inputType = 2

            setText(
                (
                        character?.chapter
                            ?: event?.chapter
                            ?: place?.chapter
                            ?: 1
                        ).toString()
            )
        }

        val preview = ImageView(this).apply {

            layoutParams = LinearLayout.LayoutParams(
                -1, dp(170)
            )

            scaleType = ImageView.ScaleType.FIT_CENTER

            setImageResource(R.drawable.ic_storycanvas)

            if (selectedImage.isNotEmpty()) {

                setImageURI(Uri.parse(selectedImage))
            }
        }

        imagePreview = preview

        val imageButton = MaterialButton(this).apply {

            text = "Сурет тіркеу"

            isAllCaps = false

            setOnClickListener {

                imagePicker.launch(
                    arrayOf("image/*")
                )
            }
        }

        form.addView(name)

        form.addView(description)

        form.addView(chapter)

        form.addView(preview)

        form.addView(imageButton)

        val scroll = ScrollView(this)

        scroll.addView(form)

        val dialog = MaterialAlertDialogBuilder(this)

            .setTitle("Жазба ақпараты")

            .setView(scroll)

            .setPositiveButton("Сақтау", null)

            .setNegativeButton("Бас тарту", null)

            .create()

        dialog.setOnShowListener {

            dialog.getButton(-1).setOnClickListener {

                val title = name.text.toString().trim()

                val desc =
                    description.text.toString().trim()

                val number =
                    chapter.text.toString().toIntOrNull()

                if (title.isEmpty()) {

                    name.error = "Атауын енгізіңіз"

                    return@setOnClickListener
                }

                if (
                    number == null ||
                    number !in 1..book.totalChapters
                ) {

                    chapter.error =
                        "1–${book.totalChapters} аралығын енгізіңіз"

                    return@setOnClickListener
                }

                val image = selectedImage

                dialog.getButton(-1).isEnabled = false

                lifecycleScope.launch {

                    when (section) {

                        "characters" -> {

                            val item = Character(
                                id = character?.id ?: 0,
                                bookId = bookId,
                                name = title,
                                description = desc,
                                chapter = number,
                                imageUri = image
                            )

                            if (character == null) {

                                dao.insertCharacter(item)

                            } else {

                                dao.updateCharacter(item)
                            }
                        }

                        "events" -> {

                            val item = StoryEvent(
                                id = event?.id ?: 0,
                                bookId = bookId,
                                title = title,
                                description = desc,
                                chapter = number,
                                imageUri = image
                            )

                            if (event == null) {

                                dao.insertEvent(item)

                            } else {

                                dao.updateEvent(item)
                            }
                        }

                        "places" -> {

                            val item = Place(
                                id = place?.id ?: 0,
                                bookId = bookId,
                                name = title,
                                description = desc,
                                chapter = number,
                                imageUri = image
                            )

                            if (place == null) {

                                dao.insertPlace(item)

                            } else {

                                dao.updatePlace(item)
                            }
                        }
                    }

                    dialog.dismiss()

                    imagePreview = null

                    showMessage("Ақпарат сақталды")

                    loadData()
                }
            }
        }

        dialog.setOnDismissListener {

            imagePreview = null
        }

        dialog.show()
    }


    // ЕКІ КЕЙІПКЕР АРАСЫНДА БАЙЛАНЫС ҚҰРУ

    private fun showRelationshipForm(
        existing: Relationship? = null
    ) {

        lifecycleScope.launch {

            val characters =
                dao.getCharacters(bookId).first()
                    .filter {
                        it.chapter <= book.readChapters
                    }

            if (characters.size < 2) {

                showMessage(
                    "Алдымен кемінде екі ашық кейіпкер қосыңыз"
                )

                return@launch
            }

            val names = characters.map { it.name }

            val form = LinearLayout(
                this@WorldActivity
            ).apply {

                orientation = LinearLayout.VERTICAL

                setPadding(
                    dp(20), dp(10), dp(20), dp(10)
                )
            }

            fun createSpinner(): Spinner {

                return Spinner(this@WorldActivity).apply {

                    adapter = ArrayAdapter(
                        this@WorldActivity,
                        android.R.layout.simple_spinner_dropdown_item,
                        names
                    )
                }
            }

            val first = createSpinner()

            val second = createSpinner()

            second.setSelection(1)

            val type = EditText(this@WorldActivity).apply {

                hint = "Байланыс түрі"

                setText(existing?.type ?: "")
            }

            val description =
                EditText(this@WorldActivity).apply {

                    hint = "Байланыс сипаттамасы"

                    setText(existing?.description ?: "")
                }

            val chapter = EditText(this@WorldActivity).apply {

                hint = "Қай тарауда ашылады?"

                inputType = 2

                setText(
                    (existing?.chapter ?: 1).toString()
                )
            }

            if (existing != null) {

                val firstIndex = characters.indexOfFirst {
                    it.id == existing.firstCharacterId
                }

                val secondIndex = characters.indexOfFirst {
                    it.id == existing.secondCharacterId
                }

                if (firstIndex >= 0) {
                    first.setSelection(firstIndex)
                }

                if (secondIndex >= 0) {
                    second.setSelection(secondIndex)
                }
            }

            form.addView(TextView(this@WorldActivity).apply {
                text = "Бірінші кейіпкер"
            })

            form.addView(first)

            form.addView(TextView(this@WorldActivity).apply {
                text = "Екінші кейіпкер"
            })

            form.addView(second)

            form.addView(type)

            form.addView(description)

            form.addView(chapter)

            val dialog = MaterialAlertDialogBuilder(
                this@WorldActivity
            )

                .setTitle("Кейіпкерлер байланысы")

                .setView(form)

                .setPositiveButton("Сақтау", null)

                .setNegativeButton("Бас тарту", null)

                .create()

            dialog.setOnShowListener {

                dialog.getButton(-1).setOnClickListener {

                    val a =
                        characters[first.selectedItemPosition]

                    val b =
                        characters[second.selectedItemPosition]

                    val number =
                        chapter.text.toString().toIntOrNull()

                    val relationType =
                        type.text.toString().trim()

                    if (a.id == b.id) {

                        showMessage(
                            "Екі түрлі кейіпкер таңдаңыз"
                        )

                        return@setOnClickListener
                    }

                    if (relationType.isEmpty()) {

                        type.error =
                            "Байланыс түрін енгізіңіз"

                        return@setOnClickListener
                    }

                    if (
                        number == null ||
                        number !in 1..book.totalChapters ||
                        number < maxOf(a.chapter, b.chapter)
                    ) {

                        chapter.error =
                            "Байланыс тарауын дұрыс енгізіңіз"

                        return@setOnClickListener
                    }

                    val relationship = Relationship(

                        id = existing?.id ?: 0,

                        bookId = bookId,

                        firstCharacterId = a.id,

                        secondCharacterId = b.id,

                        type = relationType,

                        description =
                            description.text.toString(),

                        chapter = number
                    )

                    dialog.getButton(-1).isEnabled = false

                    lifecycleScope.launch {

                        if (existing == null) {

                            dao.insertRelationship(relationship)

                        } else {

                            dao.updateRelationship(relationship)
                        }

                        dialog.dismiss()

                        loadData()

                        showMessage("Байланыс сақталды")
                    }
                }
            }

            dialog.show()
        }
    }


    // СУРЕТТІ ҮЛКЕН ЭКРАНДА КӨРСЕТУ

    private fun showFullImage(image: String) {

        val view = ImageView(this).apply {

            adjustViewBounds = true

            scaleType = ImageView.ScaleType.FIT_CENTER

            setImageURI(Uri.parse(image))
        }

        MaterialAlertDialogBuilder(this)

            .setView(view)

            .setPositiveButton("Жабу", null)

            .show()
    }


    private fun showEmpty() {

        val text = TextView(this).apply {

            this.text = if (section == "gallery") {

                "Ашық иллюстрациялар әлі жоқ.\n" +
                        "Кейіпкерлерге, оқиғаларға немесе " +
                        "орындарға сурет тіркеңіз."

            } else {

                "Бұл бөлім әзірге бос.\n" +
                        "Жеке әлеміңізді құрастырыңыз."
            }

            textSize = 17f

            gravity = android.view.Gravity.CENTER

            setPadding(
                dp(16), dp(40), dp(16), dp(40)
            )
        }

        container.addView(text)
    }


    private fun themeColor(attribute: Int): Int {

        val value = android.util.TypedValue()

        theme.resolveAttribute(
            attribute,
            value,
            true
        )

        return if (value.resourceId != 0) {

            androidx.core.content.ContextCompat.getColor(
                this,
                value.resourceId
            )

        } else {

            value.data
        }
    }


    private fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }


    private fun showMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}