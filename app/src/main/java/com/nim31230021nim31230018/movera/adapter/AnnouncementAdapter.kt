package com.nim31230021nim31230018.movera.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nim31230021nim31230018.movera.R
import com.nim31230021nim31230018.movera.model.Announcement

/**
 * Adapter untuk list pengumuman di Activity Utama.
 * Menampilkan: judul, isi (max 4 baris), tanggal.
 * Sudah diurutkan dari yang terbaru (disejajarkan dengan
 * createdAt DESC di [com.nim31230021nim31230018.movera.api.FirebaseRepository.getAnnouncements]).
 */
class AnnouncementAdapter(
    private val items: List<Announcement>
) : RecyclerView.Adapter<AnnouncementAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvJudul: TextView = view.findViewById(R.id.tvJudul)
        val tvIsi: TextView = view.findViewById(R.id.tvIsi)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_announcement, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val a = items[position]
        holder.tvJudul.text = a.judul
        holder.tvIsi.text = a.isi
        holder.tvDate.text = a.date
    }

    override fun getItemCount() = items.size
}
