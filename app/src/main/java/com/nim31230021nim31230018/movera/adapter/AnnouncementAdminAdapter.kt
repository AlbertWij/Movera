package com.nim31230021nim31230018.movera.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nim31230021nim31230018.movera.R
import com.nim31230021nim31230018.movera.model.Announcement

/**
 * Adapter untuk list pengumuman di halaman admin.
 * Setiap item memiliki tombol "Hapus" yang memanggil [onDelete].
 */
class AnnouncementAdminAdapter(
    private val items: List<Announcement>,
    private val onDelete: (Announcement) -> Unit
) : RecyclerView.Adapter<AnnouncementAdminAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvJudul: TextView = view.findViewById(R.id.tvJudul)
        val tvIsi: TextView = view.findViewById(R.id.tvIsi)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_announcement_admin, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val a = items[position]
        holder.tvJudul.text = a.judul
        holder.tvIsi.text = a.isi
        holder.tvDate.text = a.date
        holder.btnDelete.setOnClickListener { onDelete(a) }
    }

    override fun getItemCount() = items.size
}
