package com.example.recyclerviewapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView

class ContactAdapter(
    private val onContactClick: ((Contact) -> Unit)? = null,
    private val onContactLongClick: ((Contact) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {


    private var itemList = listOf<ListItem>()


    class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageViewAvatar: ImageView = itemView.findViewById(R.id.imageViewAvatar)
        val textViewName: TextView = itemView.findViewById(R.id.textViewName)
        val textViewPhone: TextView = itemView.findViewById(R.id.textViewPhone)
    }


    class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewHeader: TextView = itemView.findViewById(R.id.textViewHeader)
    }


    override fun getItemViewType(position: Int): Int {
        return itemList[position].getType()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ListItem.TYPE_HEADER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_header, parent, false)
                HeaderViewHolder(view)
            }
            ListItem.TYPE_CONTACT -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_contact, parent, false)
                ContactViewHolder(view)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is ContactViewHolder -> {
                val contact = itemList[position] as Contact


                holder.imageViewAvatar.setImageResource(R.drawable.ic_launcher_foreground)

                holder.textViewName.text = contact.name
                holder.textViewPhone.text = contact.phone

                holder.itemView.setOnClickListener {
                    onContactClick?.invoke(contact)
                }

                holder.itemView.setOnLongClickListener {
                    onContactLongClick?.invoke(contact)
                    true
                }
            }
            is HeaderViewHolder -> {
                val header = itemList[position] as Header
                holder.textViewHeader.text = header.title
            }
        }
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    fun submitList(newItems: List<ListItem>) {
        val diffCallback = ItemDiffCallback(itemList, newItems)
        val diffResult = DiffUtil.calculateDiff(diffCallback)

        itemList = newItems
        diffResult.dispatchUpdatesTo(this)
    }

    private class ItemDiffCallback(
        private val oldList: List<ListItem>,
        private val newList: List<ListItem>
    ) : DiffUtil.Callback() {

        override fun getOldListSize(): Int = oldList.size

        override fun getNewListSize(): Int = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldList[oldItemPosition]
            val newItem = newList[newItemPosition]

            if (oldItem.getType() != newItem.getType()) {
                return false
            }

            // Для контактів порівнюємо за ID
            return if (oldItem is Contact && newItem is Contact) {
                oldItem.id == newItem.id
            } else if (oldItem is Header && newItem is Header) {
                oldItem.title == newItem.title
            } else {
                false
            }
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldList[oldItemPosition]
            val newItem = newList[newItemPosition]

            return oldItem == newItem
        }
    }
}