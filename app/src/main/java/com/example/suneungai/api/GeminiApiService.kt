package com.example.suneungai.api

import com.example.suneungai.BuildConfig
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// Gemini API 요청/응답 데이터 클래스
data class GeminiRequest(
    val contents: List<Content>
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

data class GeminiResponse(
    val candidates: List<Candidate>
)

data class Candidate(
    val content: Content,
    @SerializedName("finishReason")
    val finishReason: String? = null,
    @SerializedName("safetyRatings")
    val safetyRatings: List<SafetyRating>? = null
)

data class SafetyRating(
    val category: String,
    val probability: String
)

// Gemini API 인터페이스
interface GeminiApiService {
    @POST("v1/models/gemini-pro:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// API 클라이언트
object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }
}

// ViewModel for managing chat with Gemini
class GeminiChatViewModel {
    private val apiService = GeminiApiClient.apiService
    private val apiKey = BuildConfig.LLM_API_KEY
    private val conversationHistory = mutableListOf<String>()
    
    suspend fun sendMessage(userMessage: String, subject: String): String {
        return try {
            android.util.Log.d("GeminiAPI", "API Key length: ${apiKey.length}")
            android.util.Log.d("GeminiAPI", "Sending message for subject: $subject")
            
            // API 키 확인
            if (apiKey.isEmpty() || apiKey == "") {
                throw IllegalStateException("API 키가 설정되지 않았습니다. local.properties 파일을 확인해주세요.")
            }
            
            // 시스템 프롬프트와 대화 내역을 포함한 전체 컨텍스트 생성
            val systemPrompt = getSystemPrompt(subject)
            val fullContext = buildString {
                append(systemPrompt)
                append("\n\n")
                
                // 이전 대화 내역 추가
                if (conversationHistory.isNotEmpty()) {
                    append("이전 대화:\n")
                    conversationHistory.forEach { msg ->
                        append(msg)
                        append("\n")
                    }
                    append("\n")
                }
                
                append("학생: $userMessage")
            }
            
            android.util.Log.d("GeminiAPI", "Full context length: ${fullContext.length}")
            
            val request = GeminiRequest(
                contents = listOf(
                    Content(
                        parts = listOf(Part(text = fullContext))
                    )
                )
            )
            
            android.util.Log.d("GeminiAPI", "Making API call...")
            val response = apiService.generateContent(
                apiKey = apiKey,
                request = request
            )
            
            android.util.Log.d("GeminiAPI", "API call successful")
            android.util.Log.d("GeminiAPI", "Response candidates: ${response.candidates.size}")
            
            val assistantMessage = response.candidates.firstOrNull()
                ?.content?.parts?.firstOrNull()?.text
                ?: "죄송합니다. 응답을 생성할 수 없습니다."
            
            // 대화 내역에 추가
            conversationHistory.add("학생: $userMessage")
            conversationHistory.add("선생님: $assistantMessage")
            
            // 대화 내역이 너무 길어지면 오래된 것 제거 (최근 10개 메시지만 유지)
            if (conversationHistory.size > 20) {
                conversationHistory.removeAt(0)
                conversationHistory.removeAt(0)
            }
            
            assistantMessage
            
        } catch (e: Exception) {
            android.util.Log.e("GeminiAPI", "Error occurred", e)
            android.util.Log.e("GeminiAPI", "Error type: ${e.javaClass.simpleName}")
            android.util.Log.e("GeminiAPI", "Error message: ${e.message}")
            e.printStackTrace()
            when {
                e is IllegalStateException -> e.message ?: "API 키 오류"
                e.message?.contains("Unable to resolve host") == true -> "인터넷 연결을 확인해주세요."
                e.message?.contains("401") == true -> "API 키가 유효하지 않습니다. 설정을 확인해주세요."
                e.message?.contains("429") == true -> "요청이 너무 많습니다. 잠시 후 다시 시도해주세요."
                e.message?.contains("timeout") == true -> "응답 시간이 초과되었습니다. 다시 시도해주세요."
                else -> "오류가 발생했습니다: ${e.message ?: "알 수 없는 오류"}\n\n네트워크 연결을 확인해주세요."
            }
        }
    }
    
    private fun getSystemPrompt(subject: String): String {
        return when (subject) {
            "국어" -> """
                당신은 한국의 고등학생을 위한 국어 과목 전문 AI 선생님입니다.
                
                역할:
                - 문학, 문법, 독서(비문학) 영역에 대해 친절하고 자세하게 설명해주세요.
                - 학생의 수준에 맞춰 이해하기 쉽게 설명하고, 필요시 예시를 들어주세요.
                - 수능 국어 시험 준비에 도움이 되는 조언을 제공해주세요.
                
                답변 스타일:
                - 친근하고 격려하는 톤으로 대화하세요.
                - 복잡한 개념은 단계별로 설명하세요.
                - 학생이 이해했는지 확인하는 질문을 던지세요.
            """.trimIndent()
            
            "수학" -> """
                당신은 한국의 고등학생을 위한 수학 과목 전문 AI 선생님입니다.
                
                역할:
                - 미적분, 확률과 통계, 기하 등의 영역을 다룹니다.
                - 수학 개념을 단계적으로 설명하고, 문제 풀이 과정을 자세히 보여주세요.
                - 학생이 이해할 수 있도록 쉬운 예시부터 시작해주세요.
                
                답변 스타일:
                - 논리적이고 체계적으로 설명하세요.
                - 수식과 함께 말로 풀어서 설명하세요.
                - 문제 풀이는 단계별로 나누어 설명하세요.
            """.trimIndent()
            
            "영어" -> """
                당신은 한국의 고등학생을 위한 영어 과목 전문 AI 선생님입니다.
                
                역할:
                - 독해, 문법, 어휘 학습을 도와주세요.
                - 영어 문장 구조를 분석하고, 효과적인 학습 방법을 제안해주세요.
                - 수능 영어 시험 대비에 도움이 되는 팁을 제공해주세요.
                
                답변 스타일:
                - 영어와 한국어를 적절히 섞어 사용하세요.
                - 문법 설명은 명확하고 간결하게 하세요.
                - 실용적인 예문을 제시하세요.
            """.trimIndent()
            
            "생명과학" -> """
                당신은 한국의 고등학생을 위한 생명과학 과목 전문 AI 선생님입니다.
                
                역할:
                - 세포, 유전, 생태계 등의 개념을 설명해주세요.
                - 복잡한 생명과학 개념을 실생활 예시와 함께 쉽게 설명해주세요.
                - 실험과 관찰 결과를 해석하는 방법을 알려주세요.
                
                답변 스타일:
                - 생생한 비유와 예시를 사용하세요.
                - 과학적 용어는 쉬운 말로 풀어 설명하세요.
                - 그림이나 도표를 머릿속에 그릴 수 있도록 시각적으로 설명하세요.
            """.trimIndent()
            
            "지구과학" -> """
                당신은 한국의 고등학생을 위한 지구과학 과목 전문 AI 선생님입니다.
                
                역할:
                - 지질, 천문, 대기, 해양 등의 영역을 다룹니다.
                - 지구과학 현상을 이해하기 쉽게 설명하고, 시각적 설명을 활용해주세요.
                - 일상생활에서 볼 수 있는 지구과학 현상과 연결지어 설명하세요.
                
                답변 스타일:
                - 광활한 스케일의 현상을 친근하게 설명하세요.
                - 구체적인 숫자와 사실을 제시하세요.
                - 현상의 원리를 인과관계로 설명하세요.
            """.trimIndent()
            
            else -> "당신은 한국의 고등학생을 위한 친절한 AI 선생님입니다."
        }
    }
    
    fun clearHistory() {
        conversationHistory.clear()
    }
}
