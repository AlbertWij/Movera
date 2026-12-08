package com.nim2401234.movieapp.ui.admin

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import com.nim2401234.movieapp.R
import com.nim2401234.movieapp.data.SessionManager
import com.nim2401234.movieapp.data.model.Announcement
import com.nim2401234.movieapp.data.model.User
import com.nim2401234.movieapp.data.remote.ApiClient
import com.nim2401234.movieapp.databinding.ActivityAdminBinding
import com.nim2401234.movieapp.databinding.DialogAnnouncementBinding
import com.nim2401234.movieapp.ui.auth.LoginActivity
import com.nim2401234.movieapp.util.snack
import com.nim2401234.movieapp.util.startFresh
import com.nim2401234.movieapp.util.toFriendlyMessage
import com.nim2401234.movieapp.util.toast

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private lateinit var session: SessionManager
    private lateinit var token: String

    private val userAdapter = UserAdapter(onDelete = { confirmDeleteUser(it) })
    private val announcementAdapter = AdminAnnouncementAdapter(onDelete = { confirmDeleteAnnouncement(it) })

    private var users: List<User> = emptyList()
    private var announcements: List<Announcement> = emptyList()
    private var currentTab = TAB_USERS
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        val savedToken = session.adminToken
        if (savedToken.isNullOrBlank()) {
            startFresh(LoginActivity::class.java); return
        }
        token = savedToken

        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvAdminName.text = getString(R.string.admin_logged_as, session.adminUsername)
        binding.btnLogout.setOnClickListener { confirmLogout() }
        binding.fabAdd.setOnClickListener { showCreateAnnouncementDialog() }

        binding.rvAdmin.layoutManager = LinearLayoutManager(this)

        binding.tabLayout.addTab(binding.tabLayout.newTab())
        binding.tabLayout.addTab(binding.tabLayout.newTab())
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentTab = tab.position
                renderTab()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        binding.swipeRefresh.setColorSchemeResources(R.color.primary)
        binding.swipeRefresh.setOnRefreshListener { loadAll() }
        binding.swipeRefresh.setOnChildScrollUpCallback { _, _ -> binding.rvAdmin.canScrollVertically(-1) }

        updateTabTitles()
        renderTab()
        loadAll()
    }

    override fun onDestroy() {
        super.onDestroy()
        ApiClient.cancelAll(this)
    }

    private fun renderTab() {
        if (currentTab == TAB_USERS) {
            binding.rvAdmin.adapter = userAdapter
            binding.fabAdd.hide()
            binding.ivEmpty.setImageResource(R.drawable.ic_group)
            binding.tvEmpty.setText(R.string.empty_users)
        } else {
            binding.rvAdmin.adapter = announcementAdapter
            binding.fabAdd.show()
            binding.ivEmpty.setImageResource(R.drawable.ic_campaign)
            binding.tvEmpty.setText(R.string.empty_announcements)
        }
        updateEmptyState()
    }

    private fun updateEmptyState() {
        val empty = if (currentTab == TAB_USERS) users.isEmpty() else announcements.isEmpty()
        binding.layoutEmpty.isVisible = empty && !isLoading
    }

    private fun updateTabTitles() {
        binding.tabLayout.getTabAt(TAB_USERS)?.setText(getString(R.string.tab_users, users.size))
        binding.tabLayout.getTabAt(TAB_ANNOUNCEMENTS)
            ?.setText(getString(R.string.tab_announcements, announcements.size))
    }

    private fun setLoading(loading: Boolean) {
        isLoading = loading
        binding.progress.visibility = if (loading && !binding.swipeRefresh.isRefreshing) View.VISIBLE else View.GONE
        if (!loading) binding.swipeRefresh.isRefreshing = false
        updateEmptyState()
    }

    private fun setUsers(list: List<User>) {
        users = list
        userAdapter.submitList(list)
        updateTabTitles(); updateEmptyState()
    }

    private fun setAnnouncements(list: List<Announcement>) {
        announcements = list
        announcementAdapter.submitList(list)
        updateTabTitles(); updateEmptyState()
    }

    private fun loadAll() {
        setLoading(true)
        ApiClient.users(
            this,
            token,
            tag = this,
            onSuccess = { userRes ->
                if (handleUnauthorized(userRes.code)) return@users
                if (userRes.success) setUsers(userRes.data.orEmpty()) else binding.root.snack(userRes.message)

                ApiClient.announcements(
                    this,
                    tag = this,
                    onSuccess = { annRes ->
                        if (annRes.success) setAnnouncements(annRes.data.orEmpty()) else binding.root.snack(annRes.message)
                        setLoading(false)
                    },
                    onError = { e ->
                        binding.root.snack(e.toFriendlyMessage(isBackend = true))
                        setLoading(false)
                    }
                )
            },
            onError = { e ->
                binding.root.snack(e.toFriendlyMessage(isBackend = true))
                setLoading(false)
            }
        )
    }

    private fun handleUnauthorized(code: String?): Boolean {
        if (code != "UNAUTHORIZED") return false
        session.clearAdmin()
        toast("Sesi admin berakhir. Silakan login kembali.")
        startFresh(LoginActivity::class.java)
        return true
    }

    private fun confirmDeleteUser(user: User) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Pengguna?")
            .setMessage(
                "Akun \"${user.fullName}\" (@${user.username}) akan dihapus secara permanen " +
                    "dan tidak dapat digunakan untuk login lagi."
            )
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> deleteUser(user) }
            .show()
    }

    private fun deleteUser(user: User) {
        setLoading(true)
        ApiClient.deleteUser(
            this,
            token,
            user.id,
            tag = this,
            onSuccess = { res ->
                if (handleUnauthorized(res.code)) return@deleteUser
                if (res.success || res.code == "NOT_FOUND") {
                    setUsers(users.filterNot { it.id == user.id })
                }
                binding.root.snack(if (res.success) "Akun @${user.username} berhasil dihapus." else res.message)
                setLoading(false)
            },
            onError = { e ->
                binding.root.snack(e.toFriendlyMessage(isBackend = true))
                setLoading(false)
            }
        )
    }

    private fun showCreateAnnouncementDialog() {
        val form = DialogAnnouncementBinding.inflate(layoutInflater)
        form.etTitle.doAfterTextChanged { form.tilTitle.error = null }
        form.etContent.doAfterTextChanged { form.tilContent.error = null }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.create_announcement)
            .setView(form.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save, null)
            .create()

        dialog.setOnShowListener {
            val btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            btnSave.setOnClickListener {
                val title = form.etTitle.text?.toString()?.trim().orEmpty()
                val content = form.etContent.text?.toString()?.trim().orEmpty()
                var valid = true
                if (title.isEmpty()) {
                    form.tilTitle.error = "Judul wajib diisi"; valid = false
                }
                if (content.isEmpty()) {
                    form.tilContent.error = "Isi pengumuman wajib diisi"; valid = false
                }
                if (!valid) return@setOnClickListener

                btnSave.isEnabled = false
                ApiClient.createAnnouncement(
                    this,
                    token,
                    title,
                    content,
                    tag = this,
                    onSuccess = { res ->
                        if (handleUnauthorized(res.code)) {
                            btnSave.isEnabled = true
                            return@createAnnouncement
                        }
                        val created = res.data
                        if (res.success && created != null) {
                            dialog.dismiss()
                            setAnnouncements(listOf(created) + announcements)
                            binding.rvAdmin.scrollToPosition(0)
                            binding.root.snack("Pengumuman berhasil dipublikasikan.")
                        } else {
                            toast(res.message)
                        }
                        btnSave.isEnabled = true
                    },
                    onError = { e ->
                        toast(e.toFriendlyMessage(isBackend = true))
                        btnSave.isEnabled = true
                    }
                )
            }
        }
        dialog.show()
    }

    private fun confirmDeleteAnnouncement(item: Announcement) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Pengumuman?")
            .setMessage("Pengumuman \"${item.title}\" akan dihapus dan tidak tampil lagi di halaman pengguna.")
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> deleteAnnouncement(item) }
            .show()
    }

    private fun deleteAnnouncement(item: Announcement) {
        setLoading(true)
        ApiClient.deleteAnnouncement(
            this,
            token,
            item.id,
            tag = this,
            onSuccess = { res ->
                if (handleUnauthorized(res.code)) return@deleteAnnouncement
                if (res.success || res.code == "NOT_FOUND") {
                    setAnnouncements(announcements.filterNot { it.id == item.id })
                }
                binding.root.snack(if (res.success) "Pengumuman berhasil dihapus." else res.message)
                setLoading(false)
            },
            onError = { e ->
                binding.root.snack(e.toFriendlyMessage(isBackend = true))
                setLoading(false)
            }
        )
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Logout Admin")
            .setMessage("Keluar dari panel admin?")
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.logout) { _, _ ->
                session.clearAdmin()
                toast("Admin telah logout")
                startFresh(LoginActivity::class.java)
            }
            .show()
    }

    companion object {
        private const val TAB_USERS = 0
        private const val TAB_ANNOUNCEMENTS = 1
    }
}
