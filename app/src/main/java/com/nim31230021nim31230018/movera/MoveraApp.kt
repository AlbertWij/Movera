package com.nim31230021nim31230018.movera

import android.app.Application
import com.nim31230021nim31230018.movera.api.FirebaseClient
import com.nim31230021nim31230018.movera.api.TvmazeClient

/**
 * [Application] Movera. Inisialisasi semua singleton (RequestQueue
 * Volley, dsb.) sekali di start-up agar bisa dipakai semua Activity.
 */
class MoveraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        TvmazeClient.init(this)
        FirebaseClient.init(this)
    }
}
