package com.nim31230021nim31230018.movera

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.nim31230021nim31230018.movera.adapter.AnnouncementAdapter
import com.nim31230021nim31230018.movera.adapter.ShowAdapter
import com.nim31230021nim31230018.movera.api.Api
import com.nim31230021nim31230018.movera.api.FirebaseException
import com.nim31230021nim31230018.movera.api.FirebaseRepository
import com.nim31230021nim31230018.movera.api.TvmazeClient
import com.nim31230021nim31230018.movera.model.Announcement
import com.nim31230021nim31230018.movera.model.Show
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Activity Utama (role pengguna).
 *
 * Persyaratan yang diimplementasikan:
 *  (a) Kiri atas: "Hello, [nama lengkap pengguna]"
 *  (b) Kanan atas: tombol Logout -> kembali ke Login, tidak bisa Back
 *  (c) List pengumuman/berita dari admin (judul, isi, tanggal) urut terbaru
 *  (d) List 100 film/serial via RecyclerView (poster, judul, tahun, rating)
 *  (e) Indikator loading + pesan error yang jelas (mis. tidak ada koneksi)
 */
class main : AppCompatActivity() {

    private lateinit var tvHello: TextView
    private lateinit var tvUsername: TextView
    private lateinit var btnLogout: Button

    private lateinit var rvAnnouncements: RecyclerView
    private lateinit var tvNoAnnouncement: TextView
    private lateinit var annAdapter: AnnouncementAdapter
    private val announcements = mutableListOf<Announcement>()

    private lateinit var rvShows: RecyclerView
    private lateinit var tvListSubtitle: TextView
    private lateinit var tvErrorMsg: TextView
    private lateinit var tvErrorDetail: TextView
    private lateinit var loadingIndicator: View
    private lateinit var errorIndicator: View

    private val showItems = mutableListOf<Show>()
    private lateinit var showAdapter: ShowAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // (a) Cek sesi pengguna; kalau tidak ada -> balik ke Login
        if (!SessionManager.requireUser(this)) {
            goLoginAndFinish()
            return
        }

        bindViews()
        fillToolbar()
        setupLists()
        wireButtons()

        loadAnnouncements()
        loadShows()
    }

    private fun bindViews() {
        tvHello = findViewById(R.id.tvHello)
        tvUsername = findViewById(R.id.tvUsername)
        btnLogout = findViewById(R.id.btnLogout)

        rvAnnouncements = findViewById(R.id.rvAnnouncements)
        tvNoAnnouncement = findViewById(R.id.tvNoAnnouncement)
        tvListSubtitle = findViewById(R.id.tvListSubtitle)
        rvShows = findViewById(R.id.rvShows)
        tvErrorMsg = findViewById(R.id.tvErrorMsg)
        tvErrorDetail = findViewById(R.id.tvErrorDetail)
        loadingIndicator = findViewById(R.id.loadingIndicator)
        errorIndicator = findViewById(R.id.errorIndicator)
    }

    /** (a) kiri atas: "Hello, [nama lengkap pengguna]" */
    private fun fillToolbar() {
        val nama = SessionManager.userName(this) ?: "Pengguna"
        tvHello.text = getString(R.string.hello_user, nama)
        val uname = SessionManager.userUsername(this)
        tvUsername.text = uname?.let { "@$it" } ?: ""
    }

    private fun setupLists() {
        // List pengumuman
        annAdapter = AnnouncementAdapter(announcements)
        rvAnnouncements.layoutManager = LinearLayoutManager(this)
        rvAnnouncements.adapter = annAdapter

        // List serial
        showAdapter = ShowAdapter(showItems)
        rvShows.layoutManager = LinearLayoutManager(this)
        rvShows.adapter = showAdapter
    }

    private fun wireButtons() {
        // (b) tombol logout
        btnLogout.setOnClickListener { onLogout() }
        findViewById<Button>(R.id.btnRetry).setOnClickListener {
            showIndicator(true)
            errorIndicator.visibility = View.GONE
            loadShows()
        }
    }

    private fun onLogout() {
        AlertDialog.Builder(this)
            .setTitle("Yakin logout?")
            .setMessage("Setelah logout, Anda kembali ke halaman Login dan tidak bisa kembali ke halaman ini lewat tombol Back.")
            .setPositiveButton("Logout") { _, _ ->
                SessionManager.clear(this)
                Snackbar.make(
                    findViewById(R.id.main),
                    getString(R.string.success_logout),
                    Snackbar.LENGTH_LONG
                ).show()
                goLoginAndFinish()
            }
            .setNegativeButton(getString(R.string.cancel_btn), null)
            .show()
    }

    /**
     * Setelah logout, pengguna tidak bisa kembali ke Activity Utama
     * dengan tombol Back karena sesi sudah dihapus & task di-cleared.
     */
    private fun goLoginAndFinish() {
        val intent = Intent(this, login::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    /** (c) muat pengumuman/berita dari admin (urut terbaru) */
    private fun loadAnnouncements() {
        lifecycleScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    FirebaseRepository.getAnnouncements()
                }
                announcements.clear()
                announcements.addAll(list)
                annAdapter.notifyDataSetChanged()
                rvAnnouncements.visibility =
                    if (announcements.isEmpty()) View.GONE else View.VISIBLE
                tvNoAnnouncement.visibility =
                    if (announcements.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: FirebaseException) {
                rvAnnouncements.visibility = View.GONE
                tvNoAnnouncement.visibility = View.VISIBLE
                tvNoAnnouncement.text = "Gagal memuat pengumuman: ${e.message}"
            }
        }
    }

    /**
     * (d) Muat 100 serial dari TVMaze API.
     * (e) Indikator loading & pesan error yang jelas.
     */
    private fun loadShows() {
        showIndicator(true)
        errorIndicator.visibility = View.GONE
        rvShows.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    TvmazeClient.fetchShows(Api.LIST_SIZE)
                }
                showItems.clear()
                showItems.addAll(list)
                showAdapter.notifyDataSetChanged()

                showIndicator(false)
                rvShows.visibility = View.VISIBLE
                tvListSubtitle.text =
                    "${list.size} serial dari TVMaze"

            } catch (e: Exception) {
                showIndicator(false)
                rvShows.visibility = View.GONE
                errorIndicator.visibility = View.VISIBLE
                tvErrorMsg.text = getString(R.string.error_loading)

                // Pesan berbeda berdasarkan jenis error
                val detail = when {
                    e is java.io.IOException ->
                        getString(R.string.error_no_internet)
                    e is com.google.gson.JsonSyntaxException ->
                        "Format data dari server tidak dikenali"
                    else ->
                        getString(R.string.error_generic, e.message ?: "kesalahan tak dikenal")
                }
                tvErrorDetail.text = detail
            }
        }
    }

    private fun showIndicator(loading: Boolean) {
        loadingIndicator.visibility = if (loading) View.VISIBLE else View.GONE
    }
}
