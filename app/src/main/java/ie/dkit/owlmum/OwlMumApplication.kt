package ie.dkit.owlmum

import android.app.Application
import android.util.Log
import ie.dkit.owlmum.data.AppContainer
import ie.dkit.owlmum.data.DefaultAppContainer

class OwlMumApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        Log.d("OwlMumApplication", "App container created")
    }
}
