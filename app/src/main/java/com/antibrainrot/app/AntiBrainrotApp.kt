package com.antibrainrot.app

import android.app.Application
import com.antibrainrot.app.browser.CookieManagerHelper
import com.antibrainrot.app.data.database.AntiBrainrotDatabase
import com.antibrainrot.app.data.preferences.UserPreferencesDataStore
import com.antibrainrot.app.data.repository.FilterRuleRepositoryImpl
import com.antibrainrot.app.data.repository.FocusRepositoryImpl
import com.antibrainrot.app.data.repository.PlatformRepositoryImpl
import com.antibrainrot.app.data.repository.UsageRepositoryImpl
import com.antibrainrot.app.domain.repository.FilterRuleRepository
import com.antibrainrot.app.domain.repository.FocusRepository
import com.antibrainrot.app.domain.repository.PlatformRepository
import com.antibrainrot.app.domain.repository.UsageRepository
import com.antibrainrot.app.filtering.FilterEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AntiBrainrotApp : Application() {

    lateinit var database: AntiBrainrotDatabase
        private set

    lateinit var platformRepository: PlatformRepository
        private set

    lateinit var filterRuleRepository: FilterRuleRepository
        private set

    lateinit var focusRepository: FocusRepository
        private set

    lateinit var usageRepository: UsageRepository
        private set

    lateinit var preferencesRepository: UserPreferencesDataStore
        private set

    lateinit var filterEngine: FilterEngine
        private set

    override fun onCreate() {
        super.onCreate()
        CookieManagerHelper.initCookieManager()

        database = AntiBrainrotDatabase.getInstance(this)
        platformRepository = PlatformRepositoryImpl(database)
        filterRuleRepository = FilterRuleRepositoryImpl(database)
        focusRepository = FocusRepositoryImpl(database)
        usageRepository = UsageRepositoryImpl(this, database)
        preferencesRepository = UserPreferencesDataStore(this)
        filterEngine = FilterEngine()

        // Prepopulate database defaults in background
        CoroutineScope(Dispatchers.IO).launch {
            AntiBrainrotDatabase.prepopulateDatabase(database)
        }
    }
}
