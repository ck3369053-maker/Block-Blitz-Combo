package com.ck3369053.blockblitzcombo

import android.content.Context
import com.ck3369053.blockblitzcombo.ads.AdManager
import com.ck3369053.blockblitzcombo.audio.FeedbackManager
import com.ck3369053.blockblitzcombo.data.PreferencesRepository

/**
 * Manual dependency container for Block Blitz (clean MVVM, offline DataStore persistence).
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val preferencesRepository = PreferencesRepository(appContext)
    val feedbackManager = FeedbackManager(appContext)
    val adManager = AdManager(appContext, isTestMode = false)
}
