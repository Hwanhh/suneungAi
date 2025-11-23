package com.example.suneungai.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

// Data classes for API requests and responses
data class ChatRequest(
    val model: String = "gpt-3.5-turbo", // or claude, gemini, etc.
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 1000
)

data class ChatMessage(
    val role: String, // "user", "assistant", or "system"
    val content: String
)

data class ChatResponse(
    val id: String,
    val choices: List<Choice>
)

data class Choice(
    val message: ChatMessage,
    val finish_reason: String
)

// Retrofit API Interface
interface LLMApiService {
    @Headers(
        "Content-Type: application/json",
        "Authorization: Bearer YOUR_API_KEY_HERE" // Replace with your actual API key
    )
    @POST("v1/chat/completions") // Adjust endpoint based on your LLM provider
    suspend fun sendMessage(@Body request: ChatRequest): ChatResponse
}

// API Client Singleton
object LLMApiClient {
    private const val BASE_URL = "https://api.openai.com/" // Replace with your LLM provider's URL
    // For Claude: https://api.anthropic.com/
    // For Gemini: https://generativelanguage.googleapis.com/
    
    val apiService: LLMApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LLMApiService::class.java)
    }
}

// ViewModel for managing chat with LLM
class ChatViewModel {
    private val apiService = LLMApiClient.apiService
    private val conversationHistory = mutableListOf<ChatMessage>()
    
    suspend fun sendMessage(userMessage: String, subject: String): String {
        try {
            // Add system prompt for subject-specific tutor
            if (conversationHistory.isEmpty()) {
                conversationHistory.add(
                    ChatMessage(
                        role = "system",
                        content = getSystemPrompt(subject)
                    )
                )
            }
            
            // Add user message
            conversationHistory.add(
                ChatMessage(
                    role = "user",
                    content = userMessage
                )
            )
            
            // Send request to LLM
            val request = ChatRequest(
                messages = conversationHistory
            )
            
            val response = apiService.sendMessage(request)
            val assistantMessage = response.choices.firstOrNull()?.message?.content ?: "죄송합니다. 응답을 생성할 수 없습니다."
            
            // Add assistant response to history
            conversationHistory.add(
                ChatMessage(
                    role = "assistant",
                    content = assistantMessage
                )
            )
            
            return assistantMessage
            
        } catch (e: Exception) {
            e.printStackTrace()
            return "네트워크 오류가 발생했습니다. 다시 시도해주세요."
        }
    }
    
    private fun getSystemPrompt(subject: String): String {
        return when (subject) {
            "국어" -> """
                당신은 한국의 고등학생을 위한 국어 과목 전문 AI 선생님입니다.
                문학, 문법, 독서(비문학) 영역에 대해 친절하고 자세하게 설명해주세요.
                학생의 수준에 맞춰 이해하기 쉽게 설명하고, 필요시 예시를 들어주세요.
                수능 국어 시험 준비에 도움이 되는 조언도 제공해주세요.
            """.trimIndent()
            
            "수학" -> """
                당신은 한국의 고등학생을 위한 수학 과목 전문 AI 선생님입니다.
                미적분, 확률과 통계, 기하 등의 영역을 다룹니다.
                수학 개념을 단계적으로 설명하고, 문제 풀이 과정을 자세히 보여주세요.
                학생이 이해할 수 있도록 쉬운 예시부터 시작해주세요.
            """.trimIndent()
            
            "영어" -> """
                당신은 한국의 고등학생을 위한 영어 과목 전문 AI 선생님입니다.
                독해, 문법, 어휘 학습을 도와주세요.
                영어 문장 구조를 분석하고, 효과적인 학습 방법을 제안해주세요.
                수능 영어 시험 대비에 도움이 되는 팁도 제공해주세요.
            """.trimIndent()
            
            "생명과학" -> """
                당신은 한국의 고등학생을 위한 생명과학 과목 전문 AI 선생님입니다.
                세포, 유전, 생태계 등의 개념을 설명해주세요.
                복잡한 생명과학 개념을 실생활 예시와 함께 쉽게 설명해주세요.
            """.trimIndent()
            
            "지구과학" -> """
                당신은 한국의 고등학생을 위한 지구과학 과목 전문 AI 선생님입니다.
                지질, 천문, 대기, 해양 등의 영역을 다룹니다.
                지구과학 현상을 이해하기 쉽게 설명하고, 시각적 설명을 활용해주세요.
            """.trimIndent()
            
            else -> "당신은 한국의 고등학생을 위한 친절한 AI 선생님입니다."
        }
    }
    
    fun clearHistory() {
        conversationHistory.clear()
    }
}
