package com.nim31230021nim31230018.movera.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.nim31230021nim31230018.movera.R
import com.nim31230021nim31230018.movera.model.Show

/**
 * Adapter untuk list 100 serial di Activity Utama.
 * Setiap item menampilkan: poster, judul, tahun rilis, rating.
 * Poster dimuat via Coil (library image loader ringan).
 */
class ShowAdapter(
    private val items: List<Show>
) : RecyclerView.Adapter<ShowAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val ivPoster: ImageView = view.findViewById(R.id.ivPoster)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvYear: TextView = view.findViewById(R.id.tvYear)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvRating: TextView = view.findViewById(R.id.tvRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_show, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = items[position]
        holder.tvTitle.text = s.name.ifBlank { "—" }

        // Tahun rilis
        val year = s.releaseYear()
        if (year != null) {
            holder.tvYear.text = year
        } else {
            holder.tvYear.text = "Tahun tidak diketahui"
        }

        // Status (Running / Ended / To Be Determined)
        val status = s.status?.let {
            when (it) {
                "Running" -> "Masih tayang"
                "Ended" -> "Berakhir"
                else -> it
            }
        } ?: "Status tidak diketahui"
        holder.tvStatus.text = status

        // Rating
        val avg = s.ratingAverage()
        if (avg != null) {
            holder.tvRating.text = String.format("%.1f", avg)
        } else {
            holder.tvRating.text = "—"
        }

        // Poster
        val url = s.imageUrl()
        if (url.isNullOrBlank()) {
            holder.ivPoster.setImageResource(R.drawable.poster_placeholder)
        } else {
            holder.ivPoster.load(url) {
                placeholder(R.drawable.poster_placeholder)
                error(R.drawable.poster_placeholder)
            }
        }
    }

    override fun getItemCount() = items.size
}
