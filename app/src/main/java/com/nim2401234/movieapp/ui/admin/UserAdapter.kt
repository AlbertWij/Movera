package com.nim2401234.movieapp.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nim2401234.movieapp.data.model.User
import com.nim2401234.movieapp.databinding.ItemUserBinding
import com.nim2401234.movieapp.util.DateUtil

class UserAdapter(
    private val onDelete: (User) -> Unit
) : ListAdapter<User, UserAdapter.UserViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) = holder.bind(getItem(position))

    inner class UserViewHolder(private val b: ItemUserBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(user: User) {
            b.tvAvatar.text = initials(user.fullName)
            b.tvFullName.text = user.fullName
            b.tvUsername.text = "@${user.username}"
            b.tvJoined.text = "Terdaftar ${DateUtil.pretty(user.createdAt)}"
            b.btnDelete.setOnClickListener { onDelete(user) }
        }
    }

    private fun initials(name: String): String =
        name.trim().split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "?" }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<User>() {
            override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
        }
    }
}
