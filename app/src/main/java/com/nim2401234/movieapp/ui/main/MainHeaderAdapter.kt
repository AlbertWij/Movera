package com.nim2401234.movieapp.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.nim2401234.movieapp.R
import com.nim2401234.movieapp.data.model.Announcement
import com.nim2401234.movieapp.databinding.ItemAnnouncementBinding
import com.nim2401234.movieapp.databinding.ItemMainHeaderBinding
import com.nim2401234.movieapp.util.DateUtil

class MainHeaderAdapter(
    private val onRetry: () -> Unit
) : RecyclerView.Adapter<MainHeaderAdapter.HeaderViewHolder>() {

    private var announcements: List<Announcement> = emptyList()
    private var announcementError: String? = null
    private var announcementsLoaded = false
    private var movieState: MovieState = MovieState.Loading

    fun setAnnouncements(list: List<Announcement>) {
        if (announcementsLoaded && announcementError == null && list == announcements) return
        announcements = list
        announcementError = null
        announcementsLoaded = true
        notifyItemChanged(0)
    }

    fun setAnnouncementError(message: String) {
        if (announcementsLoaded && announcementError == message) return
        announcementError = message
        announcementsLoaded = true
        notifyItemChanged(0)
    }

    fun setMovieState(state: MovieState) {
        if (state == movieState) return
        movieState = state
        notifyItemChanged(0)
    }

    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HeaderViewHolder {
        val binding = ItemMainHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HeaderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HeaderViewHolder, position: Int) = holder.bind()

    inner class HeaderViewHolder(private val b: ItemMainHeaderBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind() {
            val ctx = b.root.context

            b.progressAnnouncements.isVisible = !announcementsLoaded
            b.containerAnnouncements.removeAllViews()

            val error = announcementError
            when {
                !announcementsLoaded -> b.tvAnnouncementInfo.isVisible = false
                announcements.isEmpty() && error != null -> {
                    b.tvAnnouncementInfo.isVisible = true
                    b.tvAnnouncementInfo.text = "Gagal memuat pengumuman. $error"
                }
                announcements.isEmpty() -> {
                    b.tvAnnouncementInfo.isVisible = true
                    b.tvAnnouncementInfo.setText(R.string.no_announcement)
                }
                else -> {
                    b.tvAnnouncementInfo.isVisible = false
                    val inflater = LayoutInflater.from(ctx)
                    announcements.forEach { item ->
                        val ib = ItemAnnouncementBinding.inflate(inflater, b.containerAnnouncements, true)
                        ib.tvTitle.text = item.title
                        ib.tvDate.text = DateUtil.pretty(item.createdAt)
                        ib.tvContent.text = item.content
                        ib.root.setOnClickListener {
                            ib.tvContent.maxLines =
                                if (ib.tvContent.maxLines == Int.MAX_VALUE) 4 else Int.MAX_VALUE
                        }
                    }
                }
            }
            b.tvAnnouncementCount.isVisible = announcements.isNotEmpty()
            b.tvAnnouncementCount.text = announcements.size.toString()

            val state = movieState
            b.layoutLoading.isVisible = state is MovieState.Loading
            b.layoutError.isVisible = state is MovieState.Error
            b.tvMovieCount.isVisible = state is MovieState.Success
            when (state) {
                is MovieState.Error -> b.tvErrorMessage.text = state.message
                is MovieState.Success -> b.tvMovieCount.text = ctx.getString(R.string.movie_count, state.count)
                MovieState.Loading -> Unit
            }
            b.btnRetry.setOnClickListener { onRetry() }
        }
    }
}
