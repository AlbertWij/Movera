package com.nim2401234.movieapp.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nim2401234.movieapp.data.model.Announcement
import com.nim2401234.movieapp.databinding.ItemAdminAnnouncementBinding
import com.nim2401234.movieapp.util.DateUtil

class AdminAnnouncementAdapter(
    private val onDelete: (Announcement) -> Unit
) : ListAdapter<Announcement, AdminAnnouncementAdapter.AnnouncementViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnnouncementViewHolder {
        val binding = ItemAdminAnnouncementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AnnouncementViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AnnouncementViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class AnnouncementViewHolder(private val b: ItemAdminAnnouncementBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(item: Announcement) {
            b.tvTitle.text = item.title
            b.tvDate.text = DateUtil.pretty(item.createdAt)
            b.tvContent.text = item.content
            b.btnDelete.setOnClickListener { onDelete(item) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Announcement>() {
            override fun areItemsTheSame(oldItem: Announcement, newItem: Announcement) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Announcement, newItem: Announcement) = oldItem == newItem
        }
    }
}
