package com.example.mobile_dev_project.di

import android.content.Context
import androidx.room.Room
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.preferencesDataStore
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.example.mobile_dev_project.data.local.AppDatabase
import com.example.mobile_dev_project.data.local.dao.*
import com.example.mobile_dev_project.data.remote.WeatherApi
import com.example.mobile_dev_project.data.remote.PlacesApi
import com.example.mobile_dev_project.data.repo.*
import com.example.mobile_dev_project.data.source.InMemoryDataSource
import com.example.mobile_dev_project.data.source.PlanningDataSource
import com.example.mobile_dev_project.data.source.RoomPlanningDataSource
import com.example.mobile_dev_project.data.source.InMemoryItineraryDataSource
import com.example.mobile_dev_project.data.tts.SpeechEngine
import com.example.mobile_dev_project.data.tts.TtsController
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import java.util.prefs.Preferences
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object OkHttpClientModule {
    @Provides
    @Singleton
    fun getOkHttpClient(

    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(45, TimeUnit.SECONDS).build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object WeatherApiModule {
    private val json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun getWeatherApi(
        okHttpClient : OkHttpClient
    ) : WeatherApi {
        val weatherApi = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build().create(WeatherApi::class.java)
        return weatherApi
    }
}
@Module
@InstallIn(SingletonComponent::class)
object PlacesApiModule {
    @Provides
    @Singleton
    fun getPlacesApi(
        okHttpClient : OkHttpClient
    ) : PlacesApi {
        val placesApi = Retrofit.Builder()
            .baseUrl("https://api.opentripmap.com/0.1/")
            .client(okHttpClient)
            .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
            .build().create(PlacesApi::class.java)
        return placesApi
    }
}

@Module
@InstallIn(SingletonComponent::class)
object FavoritesRepositoryModule {
    @Provides
    fun getFavoritesRepository(
        database: PlanningDataSource,
        destinationRepository: DestinationRepository
    ) : FavoritesRepository {
        return DefaultFavoritesRepository(database, destinationRepository)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DestinationRepositoryModule {
    @Provides
    @Singleton
    fun getDestinationRepository(
        dataSource: InMemoryDataSource
    ) : DestinationRepository {
        return DefaultDestinationRepository(dataSource)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object ItineraryRepositoryModule {
    @Provides
    fun getItineraryRepository(
        database: PlanningDataSource,
        destinationRepository: DestinationRepository
    ) : ItineraryRepository {
        return DefaultItineraryRepository(database, destinationRepository)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DataSourceModel {
    @Provides
    @Singleton
    fun getInMemoryDataSource(

    ) : InMemoryDataSource {
        return InMemoryDataSource()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object ImageLoaderModel {
    @Provides
    @Singleton
    fun getImageLoader(
        @ApplicationContext context: Context,
        client: OkHttpClient
    ): ImageLoader
    {
        return ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(
                callFactory = { client })) }.build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.FILE_NAME).build()

    @Provides
    fun provideDestinationDao(database: AppDatabase): DestinationDao = database.destinationDao()

    @Provides
    fun provideAttractionDao(database: AppDatabase): AttractionDao = database.attractionDao()

    @Provides
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun provideItineraryDao(database: AppDatabase): ItineraryDao = database.itineraryDao()
}

@Module
@InstallIn(SingletonComponent::class)
object PlanningDataSourceModule {
    @Provides
    @Singleton
    fun providePlanningDataSource(
        database: AppDatabase
    ): PlanningDataSource {
        return RoomPlanningDataSource(database)
    }
}

@Module
@InstallIn(ViewModelComponent::class)
abstract class TtsModule {
    @Binds
    @ViewModelScoped
    abstract fun bindSpeechEngine(controller: TtsController): SpeechEngine
}


private val Context.settingsDataStore  by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    @Provides
    @Singleton
    fun store(@ApplicationContext context: Context)
        : DataStore<androidx.datastore.preferences.core.Preferences> =
        context.settingsDataStore
    }



