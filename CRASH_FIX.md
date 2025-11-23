# 🔧 앱 크래시 해결 가이드

## 증상
채팅에서 메시지를 입력하면 앱이 종료됨

## 🔍 원인 확인 방법

### 1. Logcat에서 에러 확인 (가장 중요!)

**Android Studio에서:**
```
1. 하단의 "Logcat" 탭 클릭
2. 필터를 "Error"로 설정
3. 앱 실행 후 채팅 입력
4. 빨간색 에러 메시지 확인
```

**주요 에러 태그:**
- `GeminiAPI` - API 호출 관련
- `ChatScreen` - 채팅 화면 관련
- `AndroidRuntime` - 앱 크래시 정보

## 🐛 흔한 원인과 해결 방법

### 1️⃣ BuildConfig 에러
```
에러: Unresolved reference: BuildConfig
또는: Cannot access class 'BuildConfig'
```

**해결:**
```
1. File → Sync Project with Gradle Files
2. Build → Clean Project
3. Build → Rebuild Project
```

만약 여전히 안 되면:
```
File → Invalidate Caches → Invalidate and Restart
```

### 2️⃣ API 키 문제
```
에러: API 키가 설정되지 않았습니다
또는: API key not valid
```

**해결:**
1. `local.properties` 파일 확인:
```properties
sdk.dir=C\:\\Users\\sea34\\AppData\\Local\\Android\\Sdk
LLM_API_KEY=AIzaSyBIiHR1D1lbt9DnWB88nvsBe4Kf5PyO3DY
```

2. API 키가 정확한지 확인:
   - Google AI Studio: https://makersuite.google.com/app/apikey
   - 새 키 생성 후 다시 시도

3. Gradle Sync 다시 실행

### 3️⃣ 네트워크 에러
```
에러: Unable to resolve host
또는: Network error
```

**해결:**
1. 인터넷 연결 확인
2. 에뮬레이터의 경우:
   ```
   - 에뮬레이터 재시작
   - Settings → Network & Internet 확인
   ```
3. 실제 기기의 경우:
   - Wi-Fi 또는 모바일 데이터 켜기
   - 방화벽 확인

### 4️⃣ Coroutine 에러
```
에러: Job was cancelled
또는: CoroutineScope error
```

**해결:**
- 이미 코드에 처리되어 있음
- 앱 재시작 후 다시 시도

### 5️⃣ JSON 파싱 에러
```
에러: JsonSyntaxException
또는: Expected BEGIN_OBJECT
```

**해결:**
- API 응답 형식 문제
- Logcat에서 실제 응답 확인
- API 키가 올바른지 재확인

## 📊 Logcat 읽는 법

### 정상적인 로그 (API 호출 성공)
```
D/GeminiAPI: API Key length: 39
D/GeminiAPI: Sending message for subject: 수학
D/GeminiAPI: Full context length: 523
D/GeminiAPI: Making API call...
D/GeminiAPI: API call successful
D/GeminiAPI: Response candidates: 1
D/ChatScreen: Received response: [AI 응답 내용]
```

### 에러 로그 (문제 발생)
```
E/GeminiAPI: Error occurred
E/GeminiAPI: Error type: UnknownHostException
E/GeminiAPI: Error message: Unable to resolve host
```

## 🔨 단계별 디버깅

### Step 1: BuildConfig 확인
```kotlin
// ChatScreen.kt에서 임시로 추가 (테스트용)
LaunchedEffect(Unit) {
    android.util.Log.d("ChatScreen", "BuildConfig available: ${BuildConfig.LLM_API_KEY.isNotEmpty()}")
}
```

### Step 2: API 키 출력 (테스트용 - 완료 후 제거!)
```kotlin
// GeminiChatViewModel의 sendMessage 함수에서
android.util.Log.d("GeminiAPI", "API Key: ${apiKey.take(10)}...")
```

### Step 3: 간단한 테스트 메시지
```
앱 실행 → 과목 선택 → "안녕하세요" 입력
```

Logcat에서 확인:
- `D/ChatScreen: Sending message: 안녕하세요`가 보이면 → 메시지 전송 성공
- `D/GeminiAPI: Making API call...`이 보이면 → API 호출 시작
- `E/GeminiAPI: Error occurred`가 보이면 → 에러 발생 (상세 내용 확인)

## 🚨 긴급 해결 (임시로 작동 확인)

API가 작동하지 않을 때 임시로 모의 응답을 사용:

**ChatScreen.kt 수정 (임시):**
```kotlin
// 127번째 줄 근처의 API 호출 부분을
coroutineScope.launch {
    try {
        // 임시로 주석 처리
        // val aiResponse = viewModel.sendMessage(userQuestion, subject?.name ?: "")
        
        // 임시 응답
        kotlinx.coroutines.delay(1000)
        val aiResponse = "네, 좋은 질문입니다! (테스트 응답)"
        
        messages = messages + Message(text = aiResponse, isUser = false)
        listState.animateScrollToItem(messages.size)
    } catch (e: Exception) {
        // ...
    }
}
```

이렇게 하면 API 없이도 앱이 작동하는지 확인 가능합니다.
정상 작동하면 → API 설정 문제
여전히 크래시 → 다른 문제

## 🎯 구체적인 에러별 해결

### "CLEARTEXT communication not permitted"
**AndroidManifest.xml에 추가:**
```xml
<application
    android:usesCleartextTraffic="true"
    ...>
```

### "java.lang.IllegalStateException: BuildConfig"
**app/build.gradle 확인:**
```gradle
buildFeatures {
    compose true
    buildConfig true  // 이 줄이 있는지 확인
}
```

### "Caused by: java.net.UnknownServiceException"
**Retrofit 설정 확인:**
- 이미 코드에 올바르게 설정되어 있음
- 인터넷 연결 재확인

## 📱 에뮬레이터 vs 실제 기기

### 에뮬레이터에서만 크래시
- 에뮬레이터 네트워크 설정 확인
- Google Play Services 업데이트
- 에뮬레이터 재생성

### 실제 기기에서만 크래시
- 기기 인터넷 연결 확인
- 앱 권한 확인 (Settings → Apps → 수능 AI 공부방)
- 기기 재시작

## 🔄 완전 초기화 (최후의 수단)

```
1. Android Studio에서 프로젝트 닫기
2. 프로젝트 폴더에서 삭제:
   - .gradle 폴더
   - .idea 폴더
   - app/build 폴더
   - build 폴더
3. Android Studio 재시작
4. 프로젝트 다시 열기
5. File → Sync Project with Gradle Files
6. Build → Clean Project
7. Build → Rebuild Project
```

## 📝 에러 리포트 하기

문제가 계속되면 다음 정보를 포함하여 질문:

1. **Logcat 전체 에러 메시지** (빨간색 부분)
2. **발생 시점**: 어떤 동작 후 크래시?
3. **기기 정보**: 에뮬레이터/실제 기기, Android 버전
4. **시도한 해결 방법**: 위의 어떤 방법들을 시도했는지

## 💡 예방 팁

1. **항상 Logcat 켜놓기**
2. **에러 발생 시 즉시 확인**
3. **API 키 정기적으로 확인**
4. **네트워크 연결 먼저 테스트**

---

**대부분의 크래시는 BuildConfig나 API 키 문제입니다!**
**Logcat을 확인하면 95% 해결됩니다!**
