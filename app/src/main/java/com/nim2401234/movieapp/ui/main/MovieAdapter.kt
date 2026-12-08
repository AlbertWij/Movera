package com.nim2401234.movieapp.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.nim2401234.movieapp.R
import com.nim2401234.movieapp.data.model.Show
import com.nim2401234.movieapp.databinding.ItemMovieBinding

class MovieAdapter(
    private val onClick: (Show) -> Unit
) : ListAdapter<Show, MovieAdapter.MovieViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class MovieViewHolder(private val b: ItemMovieBinding) : RecyclerView.ViewHolder(b.root) {

        fun bind(show: Show, position: Int) {
            b.tvRank.text = "#${position + 1}"
            b.tvTitle.text = show.name ?: "-"
            b.tvYear.text = show.year ?: "-"
            b.tvRating.text = show.ratingText
            b.tvGenre.text = show.genres?.takeIf { it.isNotEmpty() }?.take(2)?.joinToString(" • ")
                ?: show.language ?: ""

            Glide.with(b.ivPoster)
                .load(show.image?.medium)
                .placeholder(R.drawable.bg_poster_placeholder)
                .error(R.drawable.bg_poster_placeholder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(b.ivPoster)

            b.root.setOnClickListener { onClick(show) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Show>() {
            override fun areItemsTheSame(oldItem: Show, newItem: Show) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Show, newItem: Show) = oldItem == newItem
        }
    }
}
