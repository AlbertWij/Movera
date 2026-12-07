package com.nim31230021nim31230018.movera

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.nim31230021nim31230018.movera.adapter.AnnouncementAdminAdapter
import com.nim31230021nim31230018.movera.adapter.UserAdapter
import com.nim31230021nim31230018.movera.api.FirebaseException
import com.nim31230021nim31230018.movera.api.FirebaseRepository
import com.nim31230021nim31230018.movera.model.Announcement
import com.nim31230021nim31230018.movera.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Halaman dashboard untuk admin.
 *
 * Persyaratan yang diimplementasikan:
 *  - Menampilkan list nama & username seluruh pengguna terdaftar
 *  - Tombol Logout (hapus sesi, kembali ke Login, tidak bisa Back)
 *  - Buat pengumuman (judul + isi; tanggal tersimpan otomatis)
 *  - Hapus pengumuman dengan dialog konfirmasi
 *  - Hapus akun pengguna dengan dialog konfirmasi
 *  - Perubahan langsung tampil di Activity Utama pengguna
 *    (mengambil data dari Firebase yang sama)
 */
class adminDashboard : AppCompatActivity() {

    private lateinit var userAdapter: UserAdapter
    private lateinit var announcementAdapter: AnnouncementAdminAdapter

    private val userItems = mutableListOf<User>()
    private val announcementItems = mutableListOf<Announcement>()
    private val dateFmt = SimpleDateFormat("d MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_dashboard)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Cek sesi admin
        if (!SessionManager.isAdmin(this)) {
            goLoginAdminAndFinish()
            return
        }

        findViewById<TextView>(R.id.tvAdminInfo).text =
            getString(R.string.admin_logged_in, SessionManager.userUsername(this) ?: "admin")

        setupUserList()
        setupAnnouncementList()
        wireButtons()
    }

    // ============ USERS ============

    private fun setupUserList() {
        userAdapter = UserAdapter(userItems) { user ->
            confirmDeleteUser(user)
        }
        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvUsers)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = userAdapter
        rv.visibility = View.VISIBLE
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            try {
                val map = withContext(Dispatchers.IO) { FirebaseRepository.getUsers() }
                userItems.clear()
                userItems.addAll(map.values.sortedBy { it.username })
                userAdapter.notifyDataSetChanged()

                findViewById<TextView>(R.id.tvNoUser).visibility =
                    if (userItems.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: FirebaseException) {
                Snackbar.make(
                    findViewById(R.id.main),
                    "Gagal memuat pengguna: ${e.message}",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun confirmDeleteUser(user: User) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_confirmation_title))
            .setMessage(getString(R.string.delete_user_message, user.username))
            .setPositiveButton(getString(R.string.delete_btn)) { _, _ ->
                deleteUser(user)
            }
            .setNegativeButton(getString(R.string.cancel_btn), null)
            .show()
    }

    private fun deleteUser(user: User) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    FirebaseRepository.deleteUser(user.username)
                }
                Snackbar.make(
                    findViewById(R.id.main),
                    "Akun ${user.username} dihapus",
                    Snackbar.LENGTH_LONG
                ).show()
                loadUsers()
            } catch (e: FirebaseException) {
                Snackbar.make(
                    findViewById(R.id.main),
                    "Gagal hapus akun: ${e.message}",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    // ============ ANNOUNCEMENTS ============

    private fun setupAnnouncementList() {
        announcementAdapter = AnnouncementAdminAdapter(announcementItems) { ann ->
            confirmDeleteAnnouncement(ann)
        }
        val rv = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvAnnouncements)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = announcementAdapter
        rv.visibility = View.VISIBLE
    }

    private fun loadAnnouncements() {
        lifecycleScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    FirebaseRepository.getAnnouncements()
                }
                announcementItems.clear()
                announcementItems.addAll(list)
                announcementAdapter.notifyDataSetChanged()

                findViewById<TextView>(R.id.tvNoAnnouncement).visibility =
                    if (announcementItems.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: FirebaseException) {
                Snackbar.make(
                    findViewById(R.id.main),
                    "Gagal memuat pengumuman: ${e.message}",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun confirmDeleteAnnouncement(ann: Announcement) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.delete_confirmation_title))
            .setMessage(getString(R.string.delete_announcement_message, ann.judul))
            .setPositiveButton(getString(R.string.delete_btn)) { _, _ ->
                deleteAnnouncement(ann)
            }
            .setNegativeButton(getString(R.string.cancel_btn), null)
            .show()
    }

    private fun deleteAnnouncement(ann: Announcement) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    FirebaseRepository.deleteAnnouncement(ann.id)
                }
                Snackbar.make(
                    findViewById(R.id.main),
                    getString(R.string.success_deleted),
                    Snackbar.LENGTH_LONG
                ).show()
                loadAnnouncements()
            } catch (e: FirebaseException) {
                Snackbar.make(
                    findViewById(R.id.main),
                    "Gagal hapus pengumuman: ${e.message}",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    // ============ BUBBLE ============

    private fun wireButtons() {
        findViewById<Button>(R.id.btnCreateAnnouncement).setOnClickListener { onCreateAnnouncement() }
        findViewById<Button>(R.id.btnLogout).setOnClickListener { onLogout() }
    }

    private fun onCreateAnnouncement() {
        val judul = findViewById<EditText>(R.id.etJudul).text.toString().trim()
        val isi = findViewById<EditText>(R.id.etIsi).text.toString().trim()

        if (judul.isEmpty() || isi.isEmpty()) {
            Snackbar.make(
                findViewById(R.id.main),
                getString(R.string.valid_all_filled),
                Snackbar.LENGTH_LONG
            ).show()
            return
        }

        lifecycleScope.launch {
            try {
                val now = System.currentTimeMillis()
                val ann = Announcement(
                    id = UUID.randomUUID().toString(),
                    judul = judul,
                    isi = isi,
                    date = dateFmt.format(Date(now)),
                    createdAt = now
                )
                withContext(Dispatchers.IO) {
                    FirebaseRepository.createAnnouncement(ann)
                }
                Snackbar.make(
                    findViewById(R.id.main),
                    getString(R.string.success_announcement_created),
                    Snackbar.LENGTH_LONG
                ).show()
                findViewById<EditText>(R.id.etJudul).setText("")
                findViewById<EditText>(R.id.etIsi).setText("")
                loadAnnouncements()
            } catch (e: FirebaseException) {
                Snackbar.make(
                    findViewById(R.id.main),
                    "Gagal menyimpan pengumuman: ${e.message}",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun onLogout() {
        SessionManager.clear(this)
        Snackbar.make(
            findViewById(R.id.main),
            getString(R.string.success_logout),
            Snackbar.LENGTH_LONG
        ).show()
        goLoginAdminAndFinish()
    }

    /**
     * Setelah logout, admin tidak bisa kembali ke halaman ini lewat
     * tombol Back ( sesi sudah dihapus & task diganti).
     */
    private fun goLoginAdminAndFinish() {
        val intent = Intent(this, loginAdmin::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        loadUsers()
        loadAnnouncements()
    }
}
