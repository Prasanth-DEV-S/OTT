package com.dealshot.app.data.remote

import android.content.Context
import android.util.Log
import com.dealshot.app.BuildConfig
import com.dealshot.app.DealShotApplication
import com.dealshot.app.data.preferences.UserPreferences
import com.dealshot.app.data.remote.api.AuthApiService
import com.dealshot.app.data.remote.api.LikedVideosApiService
import com.dealshot.app.data.remote.api.ProfileApiService
import com.dealshot.app.data.remote.api.SavedVideosApiService
import com.dealshot.app.data.remote.api.SubscriptionApiService
import com.dealshot.app.data.remote.api.VideoApiService
import com.dealshot.app.data.remote.api.VideoDetailsApiService
import com.dealshot.app.data.remote.api.WatchNextApiService
import com.dealshot.app.data.remote.api.WatchProgressApiService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object ApiClient {

    @Volatile
    private var applicationContext: Context? = null

    fun initialize(context: Context) {
        applicationContext = context.applicationContext
    }

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Public endpoints must not attach Bearer token (Specifically: GET /videos/share/resolve/{videoId})
        val isPublicEndpoint = path.contains("videos/share/resolve") ||
                originalRequest.header("No-Authentication") != null

        if (isPublicEndpoint) {
            val cleanRequest = originalRequest.newBuilder()
                .removeHeader("No-Authentication")
                .removeHeader("Authorization")
                .build()
            return@Interceptor chain.proceed(cleanRequest)
        }

        val context = DealShotApplication.instance.applicationContext
        val preferences = UserPreferences(context)

        val rawToken = runBlocking {
            preferences.authToken.first()
        }?.trim()

        val token = rawToken?.replace("\"", "")?.trim().orEmpty()

        val activeProfileId = runBlocking {
            preferences.activeProfileId.first()
        }?.trim()

        val isGetProfilesEndpoint = originalRequest.method == "GET" &&
                (path.endsWith("profiles") || path.endsWith("profiles/"))

        val requestBuilder = originalRequest.newBuilder()
        if (token.isNotBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        if (!activeProfileId.isNullOrBlank() && originalRequest.header("X-Profile-Id") == null && !isGetProfilesEndpoint) {
            requestBuilder.header("X-Profile-Id", activeProfileId)
        }

        val response = chain.proceed(requestBuilder.build())

        if (response.code == 401) {
            Log.w("ApiClient", "Unauthorized 401 received for endpoint: ${originalRequest.url}")
        }

        response
    }

    private val loggingInterceptor = Interceptor { chain ->
        val request = chain.request()
        val requestBody = request.body

        val requestBodyString = if (requestBody != null) {
            try {
                val buffer = okio.Buffer()
                requestBody.writeTo(buffer)
                val charset = requestBody.contentType()?.charset(Charsets.UTF_8) ?: Charsets.UTF_8
                buffer.readString(charset)
            } catch (e: Exception) {
                "[Error reading request body: ${e.message}]"
            }
        } else {
            "NONE"
        }

        Log.i(
            "ApiClient",
            "--> API REQ [${request.method}] ${request.url}\nHeaders:\n${request.headers}Body: $requestBodyString"
        )

        val startTime = System.currentTimeMillis()
        val response: okhttp3.Response
        try {
            response = chain.proceed(request)
        } catch (e: Exception) {
            Log.i("ApiClient", "<-- API REQ FAILED [${request.method}] ${request.url}: ${e.message}", e)
            throw e
        }
        val duration = System.currentTimeMillis() - startTime

        val responseBody = response.body
        val responseBodyString = if (responseBody != null) {
            try {
                val source = responseBody.source()
                source.request(Long.MAX_VALUE)
                val buffer = source.buffer
                val charset = responseBody.contentType()?.charset(Charsets.UTF_8) ?: Charsets.UTF_8
                buffer.clone().readString(charset)
            } catch (e: Exception) {
                "[Error reading response body: ${e.message}]"
            }
        } else {
            "NONE"
        }

        Log.i(
            "ApiClient",
            "<-- API RESP [${response.code}] (${duration}ms) ${request.url}\nBody: $responseBodyString"
        )

        response
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
        isLenient = true
    }

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(
            json.asConverterFactory(
                "application/json".toMediaType()
            )
        )
        .build()

    val videoApi: VideoApiService =
        retrofit.create(VideoApiService::class.java)

    val authApi: AuthApiService =
        retrofit.create(AuthApiService::class.java)

    val subscriptionApi: SubscriptionApiService =
        retrofit.create(SubscriptionApiService::class.java)

    val videoDetailsApiService: VideoDetailsApiService =
        retrofit.create(VideoDetailsApiService::class.java)

    val savedVideosApiService: SavedVideosApiService =
        retrofit.create(SavedVideosApiService::class.java)

    val watchProgressApiService: WatchProgressApiService =
        retrofit.create(WatchProgressApiService::class.java)

    val profileApiService: ProfileApiService =
        retrofit.create(ProfileApiService::class.java)

    val likedVideosApiService: LikedVideosApiService =
        retrofit.create(LikedVideosApiService::class.java)

    val watchNextApiService: WatchNextApiService =
        retrofit.create(WatchNextApiService::class.java)

    val userApi: com.dealshot.app.data.remote.api.UserApiService =
        retrofit.create(com.dealshot.app.data.remote.api.UserApiService::class.java)

    val reportApiService: com.dealshot.app.data.remote.repository.report.ReportApiService =
        retrofit.create(com.dealshot.app.data.remote.repository.report.ReportApiService::class.java)

    val seriesApiService: com.dealshot.app.data.remote.api.SeriesApiService =
        retrofit.create(com.dealshot.app.data.remote.api.SeriesApiService::class.java)
}
