package infosecadventures.allsafe

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

class ArbitraryCodeExecution : Application() {

    override fun onCreate() {
        super.onCreate()

        AppCompatDelegate.setDefaultNightMode(
            AppCompatDelegate.MODE_NIGHT_YES
        )
    }
}