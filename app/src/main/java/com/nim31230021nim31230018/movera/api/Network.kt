package com.nim31230021nim31230018.movera.api

import android.app.Application
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley

object Network {

    lateinit var queue: RequestQueue
        private set

    fun init(app: Application) {
        queue = Volley.newRequestQueue(app)
    }
}
