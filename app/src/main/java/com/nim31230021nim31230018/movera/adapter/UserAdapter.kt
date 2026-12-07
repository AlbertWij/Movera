package com.nim31230021nim31230018.movera.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nim31230021nim31230018.movera.R
import com.nim31230021nim31230018.movera.model.User

/**
 * Adapter untuk list pengguna terdaftar di halaman admin.
 * Setiap item menampilkan nama & username, plus tombol "Hapus".
 */
class UserAdapter(
    private val items: List<User>,
    private val onDelete: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNama)
        val tvUsername: TextView = view.findViewById(R.id.tvUsername)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val u = items[position]
        holder.tvNama.text = u.nama
        holder.tvUsername.text = "@" + u.username
        holder.btnDelete.setOnClickListener { onDelete(u) }
    }

    override fun getItemCount() = items.size
}
