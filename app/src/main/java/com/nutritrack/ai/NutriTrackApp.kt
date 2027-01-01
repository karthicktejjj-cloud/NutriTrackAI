package com.nutritrack.ai

import android.app.Application
import android.content.Context
import com.nutritrack.ai.data.NutriRepository
import com.nutritrack.ai.data.local.NutriTrackDatabase
import com.nutritrack.ai.data.remote.ExternalFoodSearchService
import com.nutritrack.ai.data.remote.OpenFoodFactsClient
import com.nutritrack.ai.data.remote.UrlConnectionJsonClient
import com.nutritrack.ai.data.remote.UsdaFoodClient
import com.nutritrack.ai.ml.FoodClassifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Manual dependency container; keeps setup small and explicit for the MVP. */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appContext = context.applicationContext

    val database: NutriTrackDatabase = NutriTrackDatabase.create(appContext)
    val repository: NutriRepository = NutriRepository(database)

    /** Bundled on-device TFLite classifier; the interpreter is loaded lazily on first use. */
    val foodClassifier: FoodClassifier = FoodClassifier(appContext)

    /** Free online nutrition lookups: USDA FoodData Central (DEMO_KEY by default) + Open Food Facts. */
    val externalSearch: ExternalFoodSearchService = ExternalFoodSearchService(
        usda = UsdaFoodClient(
            http = UrlConnectionJsonClient(),
            apiKey = BuildConfig.USDA_API_KEY.ifBlank { UsdaFoodClient.DEFAULT_API_KEY },
        ),
        openFoodFacts = OpenFoodFactsClient(UrlConnectionJsonClient()),
    )

    init {
        appScope.launch { repository.seedIfNeeded() }
    }
}

class NutriTrackApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
