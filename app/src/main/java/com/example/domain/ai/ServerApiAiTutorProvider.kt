package com.example.domain.ai

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RemoteTutorApiRequest(
    val query: String,
    val gradeBand: String,
    val board: String,
    val preferredLanguage: String,
    val learningLevel: String,
    val depth: String,
    val intent: String
)

@JsonClass(generateAdapter = true)
data class RemoteTutorApiResponse(
    val replyText: String,
    val spokenText: String? = null,
    val detectedLanguageTag: String? = null,
    val realWorldExample: String? = null,
    val followUpQuestion: String? = null,
    val verifiedSourceNote: String? = null
)

interface AiBackendApiService {
    @POST("v1/tutor/respond")
    suspend fun requestTutorReply(@Body body: RemoteTutorApiRequest): RemoteTutorApiResponse
}

class ServerApiAiTutorProvider(
    private val baseUrl: String,
    private val fallbackDemoProvider: CurriculumDemoAiProvider = CurriculumDemoAiProvider()
) : AiTutorProvider {

    override val providerId: String = "secure_server_proxy"
    override val providerDisplayName: String = "Verified Server AI Backend"
    override val isLiveServerBackend: Boolean = baseUrl.startsWith("https://")

    private val apiService: AiBackendApiService? by lazy {
        if (!isLiveServerBackend) null
        else {
            val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .build()
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            Retrofit.Builder()
                .baseUrl(normalized)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(AiBackendApiService::class.java)
        }
    }

    override suspend fun generateReply(request: TutorRequest): TutorResponse {
        val service = apiService
        if (service == null) {
            return fallbackDemoProvider.generateReply(request)
        }
        return try {
            val remote = service.requestTutorReply(
                RemoteTutorApiRequest(
                    query = request.query,
                    gradeBand = request.student.gradeBand,
                    board = request.student.board,
                    preferredLanguage = request.activeLanguage.bcp47Tag,
                    learningLevel = request.student.learningLevel,
                    depth = request.depth.name,
                    intent = request.intent.name
                )
            )
            TutorResponse(
                replyText = remote.replyText,
                spokenText = remote.spokenText ?: remote.replyText,
                detectedLanguage = com.example.model.AppLanguage.fromTag(remote.detectedLanguageTag),
                isCodeSwitched = false,
                realWorldExample = remote.realWorldExample,
                followUpQuestion = remote.followUpQuestion,
                providerBadge = providerDisplayName,
                isDemoMode = false,
                verifiedSourceNote = remote.verifiedSourceNote ?: "Secure Server-Side AI Response"
            )
        } catch (e: Exception) {
            val fallback = fallbackDemoProvider.generateReply(request)
            fallback.copy(
                verifiedSourceNote = "Server unreachable (${e.javaClass.simpleName}) • Safely switched to Demo Mode"
            )
        }
    }
}

class PluggableAiTutorRouter(
    private val demoProvider: CurriculumDemoAiProvider = CurriculumDemoAiProvider()
) {
    fun resolveProvider(configuredServerUrl: String, isOnline: Boolean): AiTutorProvider {
        return if (isOnline && configuredServerUrl.startsWith("https://")) {
            ServerApiAiTutorProvider(configuredServerUrl, demoProvider)
        } else {
            demoProvider
        }
    }
}
