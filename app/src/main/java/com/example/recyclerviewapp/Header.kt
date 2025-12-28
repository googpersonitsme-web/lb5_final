package com.example.recyclerviewapp

data class Header(
    val title: String
) : ListItem {
    override fun getType(): Int = ListItem.TYPE_HEADER
}