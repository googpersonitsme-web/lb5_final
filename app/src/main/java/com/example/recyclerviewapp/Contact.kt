package com.example.recyclerviewapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String? = null
) : ListItem {
    override fun getType(): Int = ListItem.TYPE_CONTACT
}