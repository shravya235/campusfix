package com.campusfix.network

import com.campusfix.BuildConfig
import com.campusfix.models.Complaint
import com.campusfix.models.NotificationItem
import com.campusfix.models.User
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

internal data class LoginRequest(val email: String, val password: String)
internal data class RegistrationRequest(
    val name: String, val email: String, val studentNumber: String, val password: String
)
internal data class AuthResponse(val token: String, val user: User)
internal data class StatusRequest(val status: String)

data class ComplaintRequest(
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val imageBase64: String?
)

data class Page<T>(val items: List<T>, val page: Int, val hasNext: Boolean)
data class NotificationPage(
    val items: List<NotificationItem>, val page: Int, val hasNext: Boolean, val unreadCount: Int
)
data class Dashboard(
    val total: Int, val pending: Int, val inProgress: Int, val resolved: Int,
    val recent: List<Complaint>
)

internal interface CampusApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegistrationRequest): AuthResponse

    @GET("api/{scope}/complaints/dashboard")
    suspend fun dashboard(@Path("scope") scope: String): Dashboard

    @GET("api/{scope}/complaints")
    suspend fun complaints(
        @Path("scope") scope: String,
        @Query("page") page: Int,
        @Query("q") query: String?,
        @Query("status") status: String?,
        @Query("category") category: String?
    ): Page<Complaint>

    @GET("api/{scope}/complaints/{id}")
    suspend fun complaint(@Path("scope") scope: String, @Path("id") id: String): Complaint

    @GET("api/{scope}/complaints/{id}/image")
    suspend fun image(@Path("scope") scope: String, @Path("id") id: String): ResponseBody

    @POST("api/student/complaints")
    suspend fun submit(@Body request: ComplaintRequest): Complaint

    @GET("api/admin/complaints/categories")
    suspend fun categories(): List<String>

    @PATCH("api/admin/complaints/{id}/status")
    suspend fun changeStatus(@Path("id") id: String, @Body request: StatusRequest): Complaint

    @GET("api/notifications")
    suspend fun notifications(@Query("page") page: Int, @Query("limit") limit: Int?): NotificationPage

    @PATCH("api/notifications/{id}/read")
    suspend fun markRead(@Path("id") id: String): NotificationItem
}

internal object CampusNetwork {
    val api: CampusApi by lazy {
        val client = OkHttpClient.Builder()
            .followRedirects(false)
            .callTimeout(30, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request()
                val token = Session.current?.token
                val authorized = if (token != null && !request.url.encodedPath.startsWith("/api/auth/")) {
                    request.newBuilder().header("Authorization", "Bearer " + token).build()
                } else {
                    request
                }
                chain.proceed(authorized)
            }
            .build()
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CampusApi::class.java)
    }
}

/** The bearer token lives in this process only. */
internal object Session {
    @Volatile
    var current: AuthResponse? = null
}

fun Throwable.userMessage(): String = when (this) {
    is HttpException -> runCatching {
        JSONObject(response()?.errorBody()?.string().orEmpty()).getString("message")
    }.getOrDefault("The server could not complete your request.")
    is IOException -> "Could not reach Campus Fix. Please start the backend server (npm start in the backend folder)."
    is IllegalArgumentException -> message ?: "Check the information and try again."
    else -> "Something went wrong. Please try again."
}
