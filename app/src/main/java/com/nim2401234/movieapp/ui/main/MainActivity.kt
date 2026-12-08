package com.nim2401234.movieapp.ui.main

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.nim2401234.movieapp.R
import com.nim2401234.movieapp.data.SessionManager
import com.nim2401234.movieapp.data.model.Show
import com.nim2401234.movieapp.data.remote.ApiClient
import com.nim2401234.movieapp.databinding.ActivityMainBinding
import com.nim2401234.movieapp.ui.auth.LoginActivity
import com.nim2401234.movieapp.util.isOnline
import com.nim2401234.movieapp.util.snack
import com.nim2401234.movieapp.util.startFresh
import com.nim2401234.movieapp.util.toFriendlyMessage
import com.nim2401234.movieapp.util.toast

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    private val headerAdapter = MainHeaderAdapter(onRetry = { loadShows() })
    private val movieAdapter = MovieAdapter(onClick = { showDetail(it) })

    private val mainHandler = Handler(Looper.getMainLooper())
    private val announcementRunnable = object : Runnable {
        override fun run() {
            refreshAnnouncements()
            mainHandler.postDelayed(this, ANNOUNCEMENT_REFRESH_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)

        if (!session.isUserLoggedIn) {
            startFresh(LoginActivity::class.java); return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvHello.text = getString(R.string.hello_user, session.userFullName)
        binding.btnLogout.setOnClickListener { confirmLogout() }

        setupList()

        binding.swipeRefresh.setColorSchemeResources(R.color.primary, R.color.secondary)
        binding.swipeRefresh.setOnRefreshListener {
            refreshAnnouncements()
            loadShows()
        }

        loadShows()

        refreshAnnouncements()
        mainHandler.postDelayed(announcementRunnable, ANNOUNCEMENT_REFRESH_MS)
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacks(announcementRunnable)
        ApiClient.cancelAll(this)
    }

    private fun setupList() {
        val layoutManager = GridLayoutManager(this, 2)
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int = if (position == 0) 2 else 1
        }
        binding.rvMain.layoutManager = layoutManager
        binding.rvMain.adapter = ConcatAdapter(headerAdapter, movieAdapter)
    }

    private fun refreshAnnouncements() {
        ApiClient.announcements(
            this,
            tag = this,
            onSuccess = { res ->
                if (res.success) headerAdapter.setAnnouncements(res.data.orEmpty())
                else headerAdapter.setAnnouncementError(res.message)
            },
            onError = { e ->
                headerAdapter.setAnnouncementError(e.toFriendlyMessage(isBackend = true))
            }
        )
    }

    private fun loadShows() {
        ApiClient.cancelAll(TAG_LOAD_SHOWS)

        val hasData = movieAdapter.itemCount > 0

        if (!isOnline()) {
            binding.swipeRefresh.isRefreshing = false
            val msg = "Tidak ada koneksi internet. Aktifkan data seluler atau Wi-Fi, lalu coba lagi."
            if (hasData) binding.root.snack(msg) else headerAdapter.setMovieState(MovieState.Error(msg))
            return
        }

        if (!hasData) headerAdapter.setMovieState(MovieState.Loading)

        fetchShows(TARGET_COUNT, page = 0, result = mutableListOf())
    }

    private fun fetchShows(target: Int, page: Int, result: MutableList<Show>) {
        if (page >= MAX_PAGES) {
            finishFetchingShows(result.take(target))
            return
        }

        ApiClient.tvMazeShows(
            this,
            page,
            tag = TAG_LOAD_SHOWS,
            onSuccess = { pageData ->
                if (pageData.isEmpty()) {
                    finishFetchingShows(result.take(target))
                } else {
                    result += pageData.filter { !it.name.isNullOrBlank() && it.image?.medium != null }
                    if (result.size < target) {
                        fetchShows(target, page + 1, result)
                    } else {
                        finishFetchingShows(result.take(target))
                    }
                }
            },
            onError = { e ->
                val msg = e.toFriendlyMessage()
                if (movieAdapter.itemCount > 0) binding.root.snack(msg)
                else headerAdapter.setMovieState(MovieState.Error(msg))
                binding.swipeRefresh.isRefreshing = false
            }
        )
    }

    private fun finishFetchingShows(shows: List<Show>) {
        movieAdapter.submitList(shows)
        headerAdapter.setMovieState(
            if (shows.isEmpty()) MovieState.Error("Data film kosong. Coba beberapa saat lagi.")
            else MovieState.Success(shows.size)
        )
        binding.swipeRefresh.isRefreshing = false
    }

    private fun showDetail(show: Show) {
        val summary = show.summary
            ?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim() }
            .takeUnless { it.isNullOrBlank() } ?: "Sinopsis tidak tersedia."
        val genres = show.genres?.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "-"

        val message = buildString {
            appendLine("Tahun rilis : ${show.year ?: "-"}")
            appendLine("Rating      : ${show.ratingText}")
            appendLine("Genre       : $genres")
            appendLine("Bahasa      : ${show.language ?: "-"}")
            appendLine()
            appendLine(summary)
            appendLine()
            append(getString(R.string.data_source))
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(show.name)
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.logout) { _, _ ->
                session.clearUser()
                toast("Anda telah logout")
                startFresh(LoginActivity::class.java)
            }
            .show()
    }

    companion object {
        private const val TARGET_COUNT = 100
        private const val MAX_PAGES = 5
        private const val ANNOUNCEMENT_REFRESH_MS = 10_000L

        private const val TAG_LOAD_SHOWS = "TAG_LOAD_SHOWS"
    }
}
