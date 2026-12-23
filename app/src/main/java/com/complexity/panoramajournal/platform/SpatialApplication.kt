package com.complexity.panoramajournal.platform

import android.app.Application
import com.complexity.panoramajournal.mainApp
import com.pico.spatial.ui.foundation.dsl.launch

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
