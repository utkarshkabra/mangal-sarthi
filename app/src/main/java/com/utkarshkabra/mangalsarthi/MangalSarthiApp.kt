package com.utkarshkabra.mangalsarthi

import android.app.Application
import com.utkarshkabra.mangalsarthi.data.Live
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import com.utkarshkabra.mangalsarthi.data.Samples
import com.utkarshkabra.mangalsarthi.reminders.LiveSyncWorker
import com.utkarshkabra.mangalsarthi.reminders.Notifications

class MangalSarthiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
        Repo.init(this)
        Live.init(this)
        runCatching { Samples.refresh() }
        Notifications.createChannel(this)
        // Live plans are checked every ~15 minutes even when the app is closed.
        if (Live.available) LiveSyncWorker.schedule(this)
    }
}
