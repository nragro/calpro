package com.bengalbytes.calpro

import android.app.Application
import com.bengalbytes.calpro.currency.CurrencyRepository
import com.bengalbytes.calpro.database.CalProDatabase
import com.bengalbytes.calpro.datastore.SettingsRepository

class AppContainer(val application: Application) {
    val database: CalProDatabase by lazy {
        CalProDatabase.getInstance(application)
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(application)
    }

    val currencyRepository: CurrencyRepository by lazy {
        CurrencyRepository(database.currencyRateDao())
    }
}

class CalProApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
