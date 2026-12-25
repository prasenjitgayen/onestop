package pg.dev.onestop

import android.app.Application
import pg.dev.onestop.core.network.ApiClient
import pg.dev.onestop.core.network.OneStopApi
import pg.dev.onestop.core.storage.SessionManager

class OneStopApplication : Application() {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var api: OneStopApi
        private set

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(applicationContext)
        api = ApiClient.create(sessionManager)
    }
}
