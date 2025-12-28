package com.example.recyclerviewapp

interface ListItem {
    fun getType(): Int

    companion object {
        const val TYPE_HEADER = 0
        const val TYPE_CONTACT = 1
    }
}