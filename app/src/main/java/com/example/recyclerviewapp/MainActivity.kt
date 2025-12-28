package com.example.recyclerviewapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ContactAdapter
    private lateinit var database: AppDatabase
    private lateinit var contactDao: ContactDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ініціалізація БД
        database = AppDatabase.getDatabase(this)
        contactDao = database.contactDao()

        // Налаштування RecyclerView з обробниками кліків
        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = ContactAdapter(
            onContactClick = { contact ->
                // Звичайний клік - показати інформацію
                showContactInfo(contact)
            },
            onContactLongClick = { contact ->
                // Довгий клік - діалог видалення
                showDeleteDialog(contact)
            }
        )
        recyclerView.adapter = adapter

        // Заповнити БД тестовими даними (один раз)
        initializeDatabase()

        // Спостерігати за змінами в БД
        observeContacts()

        // Кнопка додавання нового контакту
        setupFabButton()
    }

    private fun initializeDatabase() {
        lifecycleScope.launch {

            val testContacts = listOf(
                Contact(name = "Іван Петренко", phone = "+380501234567", email = "ivan@example.com"),
                Contact(name = "Марія Коваль", phone = "+380672345678", email = "maria@example.com"),
                Contact(name = "Олександр Шевченко", phone = "+380933456789", email = "oleksandr@example.com"),
                Contact(name = "Олена Бондаренко", phone = "+380504567890", email = "olena@example.com"),
                Contact(name = "Дмитро Мельник", phone = "+380675678901", email = "dmytro@example.com")
            )
            contactDao.insertContacts(testContacts)

        }
    }

    private fun observeContacts() {
        lifecycleScope.launch {
            contactDao.getAllContacts().collect { contacts ->
                // Створити список з Header + Contacts
                val items = mutableListOf<ListItem>()
                items.add(Header("Мої контакти (${contacts.size})"))
                items.addAll(contacts)

                // Оновити адаптер
                adapter.submitList(items)
            }
        }
    }

    private fun setupFabButton() {
        val fab = findViewById<FloatingActionButton>(R.id.fabAddContact)
        fab?.setOnClickListener {
            addNewContact()
        }
    }

    private fun showContactInfo(contact: Contact) {
        val message = """
            Ім'я: ${contact.name}
            Телефон: ${contact.phone}
            Email: ${contact.email ?: "Не вказано"}
        """.trimIndent()

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showDeleteDialog(contact: Contact) {
        AlertDialog.Builder(this)
            .setTitle("Видалити контакт?")
            .setMessage("Ви дійсно хочете видалити ${contact.name}?")
            .setPositiveButton("Видалити") { _, _ ->
                deleteContact(contact)
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun addNewContact() {
        val newContact = Contact(
            name = "Новий контакт ${System.currentTimeMillis()}",
            phone = "+380501111111",
            email = "new@example.com"
        )

        lifecycleScope.launch {
            contactDao.insertContact(newContact)
            Toast.makeText(
                this@MainActivity,
                "Контакт додано",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun deleteContact(contact: Contact) {
        lifecycleScope.launch {
            contactDao.deleteContact(contact)
            Toast.makeText(
                this@MainActivity,
                "Контакт видалено",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}