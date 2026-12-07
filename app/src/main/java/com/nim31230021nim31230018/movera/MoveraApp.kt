package com.nim31230021nim31230018.movera

import android.app.Application
import com.nim31230021nim31230018.movera.api.Network

class MoveraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        Network.init(this)
    }
}
