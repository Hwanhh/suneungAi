# LLM 통합 가이드

## 개요
이 앱은 다양한 LLM 제공자(OpenAI, Anthropic Claude, Google Gemini 등)와 통합할 수 있도록 설계되었습니다.

## 지원되는 LLM 제공자

### 1. OpenAI (ChatGPT)
- **API 문서**: https://platform.openai.com/docs/api-reference
- **Base URL**: `https://api.openai.com/`
- **모델**: gpt-4, gpt-3.5-turbo 등

### 2. Anthropic (Claude)
- **API 문서**: https://docs.anthropic.com/
- **Base URL**: `https://api.anthropic.com/`
- **모델**: claude-3-opus, claude-3-sonnet 등

### 3. Google (Gemini)
- **API 문서**: https://ai.google.dev/docs
- **Base URL**: `https://generativelanguage.googleapis.com/`
- **모델**: gemini-pro 등

## 통합 방법

### 1단계: API 키 발급
각 LLM 제공자의 웹사이트에서 API 키를 발급받습니다.

- OpenAI: https://platform.openai.com/api-keys
- Anthropic: https://console.anthropic.com/
- Google: https://makersuite.google.com/app/apikey

### 2단계: API 키 설정

#### 방법 A: 환경 변수 사용 (권장)
`local.properties` 파일에 API 키를 추가:
```
LLM_API_KEY=your_api_key_here
```

그리고 `build.gradle`에서 읽어오기:
```gradle
android {
    defaultConfig {
        buildConfigField("String", "LLM_API_KEY", "\"${project.findProperty('LLM_API_KEY') ?: ''}\"")
    }
}
```

#### 방법 B: 직접 설정 (테스트용)
`LLMApiService.kt` 파일에서 API 키를 직접 입력:
```kotlin
@Headers(
    "Content-Type: application/json",
    "Authorization: Bearer YOUR_API_KEY_HERE"
)
```

### 3단계: ChatScreen.kt 수정

`generateAIResponse` 함수를 실제 LLM 호출로 대체:

```kotlin
// Before (Mock response)
private fun generateAIResponse(subject: String, question: String): String {
    return "Mock response..."
}

// After (Real LLM integration)
private suspend fun generateAIResponse(
    viewModel: ChatViewModel,
    subject: String, 
    question: String
): String {
    return viewModel.sendMessage(question, subject)
}
```

그리고 ChatScreen에서 사용:
```kotlin
@Composable
fun ChatScreen(...) {
    val viewModel = remember { ChatViewModel() }
    
    // In the coroutine where AI response is generated:
    coroutineScope.launch {
        val aiResponse = generateAIResponse(viewModel, subject?.name ?: "", userQuestion)
        messages = messages + Message(text = aiResponse, isUser = false)
    }
}
```

## LLM별 특별 설정

### OpenAI 사용 시
```kotlin
data class ChatRequest(
    val model: String = "gpt-3.5-turbo",
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 1000
)
```

### Anthropic Claude 사용 시
헤더에 `x-api-key` 추가:
```kotlin
@Headers(
    "Content-Type: application/json",
    "x-api-key: YOUR_API_KEY",
    "anthropic-version: 2023-06-01"
)
```

요청 형식:
```kotlin
data class ClaudeRequest(
    val model: String = "claude-3-sonnet-20240229",
    val max_tokens: Int = 1024,
    val messages: List<ChatMessage>
)
```

### Google Gemini 사용 시
URL에 API 키를 포함:
```kotlin
@POST("v1/models/gemini-pro:generateContent?key=YOUR_API_KEY")
```

## 과목별 프롬프트 커스터마이징

각 과목에 특화된 프롬프트는 `LLMApiService.kt`의 `getSystemPrompt()` 함수에서 수정할 수 있습니다:

```kotlin
private fun getSystemPrompt(subject: String): String {
    return when (subject) {
        "국어" -> "당신은 국어 전문 선생님입니다..."
        "수학" -> "당신은 수학 전문 선생님입니다..."
        // 더 자세한 프롬프트 추가 가능
    }
}
```

## 보안 주의사항

⚠️ **중요**: API 키는 절대 코드에 직접 포함하지 마세요!

1. `local.properties` 사용 (Git에 커밋되지 않음)
2. 환경 변수 사용
3. 백엔드 서버를 통한 프록시 사용 (프로덕션 권장)

## 테스트

API 통합 후 다음을 확인하세요:
1. 네트워크 권한이 AndroidManifest.xml에 있는지 확인
2. 인터넷 연결 상태 확인
3. API 응답 시간 고려 (로딩 인디케이터 추가 권장)
4. 에러 핸들링 구현

## 문제 해결

### 401 Unauthorized
- API 키가 올바른지 확인
- 헤더 형식이 맞는지 확인

### 429 Too Many Requests
- API 호출 제한 확인
- Rate limiting 구현

### Network Error
- 인터넷 연결 확인
- BASE_URL이 올바른지 확인
- Retrofit 설정 확인

## 추가 개선 사항

1. **로딩 상태 표시**: 사용자가 AI 응답을 기다리는 동안 로딩 인디케이터 표시
2. **에러 재시도**: 네트워크 에러 시 자동 재시도 로직
3. **대화 저장**: Room Database를 사용하여 대화 내역 저장
4. **스트리밍**: 긴 응답의 경우 스트리밍 방식으로 표시
5. **음성 입력**: 음성 인식 기능 추가
6. **이미지 업로드**: 문제 사진을 업로드하여 질문
