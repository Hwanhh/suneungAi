# 수능 AI 공부방 - 설치 및 실행 가이드

## 시스템 요구사항

- **Android Studio**: Arctic Fox (2020.3.1) 이상
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Kotlin**: 1.9.10
- **Java**: JDK 8 이상

## 설치 방법

### 1. Android Studio 설치
1. https://developer.android.com/studio 에서 Android Studio 다운로드
2. 설치 프로그램 실행 및 기본 설정으로 설치
3. Android SDK 설치 확인

### 2. 프로젝트 열기
1. Android Studio 실행
2. "Open an Existing Project" 선택
3. `suneung-ai-app` 폴더 선택
4. Gradle 동기화 대기

### 3. 의존성 설치
프로젝트를 처음 열면 Gradle이 자동으로 의존성을 다운로드합니다.
수동으로 동기화하려면:
- 상단 메뉴: `File` → `Sync Project with Gradle Files`

## 실행 방법

### 에뮬레이터에서 실행

1. **AVD 생성** (Android Virtual Device)
   - Android Studio 상단의 AVD Manager 아이콘 클릭
   - "Create Virtual Device" 클릭
   - 기기 선택 (예: Pixel 6)
   - 시스템 이미지 선택 (API 34 권장)
   - "Finish" 클릭

2. **앱 실행**
   - 상단 툴바에서 생성한 AVD 선택
   - 초록색 실행 버튼(▶) 클릭
   - 또는 `Shift + F10` (Windows/Linux) / `Control + R` (Mac)

### 실제 기기에서 실행

1. **개발자 옵션 활성화**
   - 설정 → 휴대전화 정보
   - "빌드 번호"를 7번 연속 탭
   - "개발자 옵션"이 활성화됨

2. **USB 디버깅 활성화**
   - 설정 → 개발자 옵션
   - "USB 디버깅" 켜기

3. **기기 연결 및 실행**
   - USB 케이블로 기기 연결
   - Android Studio에서 연결된 기기 선택
   - 실행 버튼 클릭

## 프로젝트 구조

```
suneung-ai-app/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/suneungai/
│   │       │   ├── MainActivity.kt              # 앱 진입점
│   │       │   ├── navigation/
│   │       │   │   └── Navigation.kt            # 화면 네비게이션
│   │       │   ├── ui/
│   │       │   │   ├── screens/
│   │       │   │   │   ├── LoginScreen.kt       # 로그인 화면
│   │       │   │   │   ├── MainScreen.kt        # 메인 화면
│   │       │   │   │   └── ChatScreen.kt        # 채팅 화면
│   │       │   │   └── theme/
│   │       │   │       ├── Color.kt             # 색상 정의
│   │       │   │       ├── Theme.kt             # 테마 설정
│   │       │   │       └── Type.kt              # 타이포그래피
│   │       │   ├── data/
│   │       │   │   └── Subject.kt               # 데이터 모델
│   │       │   └── api/
│   │       │       └── LLMApiService.kt         # LLM API 서비스
│   │       ├── res/
│   │       │   ├── values/
│   │       │   │   ├── strings.xml              # 문자열 리소스
│   │       │   │   └── themes.xml               # XML 테마
│   │       │   └── ...
│   │       └── AndroidManifest.xml              # 앱 매니페스트
│   └── build.gradle                              # 앱 레벨 빌드 설정
├── build.gradle                                  # 프로젝트 레벨 빌드 설정
├── settings.gradle                               # Gradle 설정
├── README.md                                     # 프로젝트 개요
└── LLM_INTEGRATION_GUIDE.md                     # LLM 통합 가이드
```

## 주요 기능

### 1. 로그인 화면 (LoginScreen.kt)
- 카카오톡 스타일의 노란색 배경
- 앱 로고 및 소개
- 로그인 버튼 (현재는 바로 메인 화면으로 이동)

### 2. 메인 화면 (MainScreen.kt)
- 상단 배너 (학습 독려 메시지)
- 모의고사 성적 관리 카드
- 5개 과목 카드:
  - 국어 (문학·문법·독서)
  - 수학 (미적분·확률·기하)
  - 영어 (독해·문법·어휘)
  - 생명과학 (세포·유전·생태)
  - 지구과학 (지질·천문·대기)

### 3. 채팅 화면 (ChatScreen.kt)
- 과목별 AI 선생님과 대화
- 메시지 입력 및 전송
- 대화 내역 표시
- 과목별 색상 테마

## 커스터마이징

### 색상 변경
`app/src/main/java/com/example/suneungai/ui/theme/Color.kt` 파일에서 색상 수정:
```kotlin
val Yellow500 = Color(0xFFFDD835)  // 메인 노란색
val PurpleSubject = Color(0xFF7C4DFF)  // 보라색 (모의고사)
// 등등...
```

### 과목 추가/수정
`app/src/main/java/com/example/suneungai/data/Subject.kt` 파일에서 과목 리스트 수정:
```kotlin
val subjects = listOf(
    Subject(
        id = "physics",
        name = "물리학",
        description = "힘·운동·에너지",
        color = IndigoSubject,
        emoji = "⚛️"
    ),
    // 새로운 과목 추가...
)
```

### 텍스트 변경
`app/src/main/res/values/strings.xml` 파일에서 앱 이름 등 수정:
```xml
<resources>
    <string name="app_name">나만의 AI 튜터</string>
</resources>
```

## 문제 해결

### Gradle 동기화 실패
```bash
# Android Studio 터미널에서 실행
./gradlew clean
./gradlew build
```

### SDK 버전 오류
1. Android Studio: `Tools` → `SDK Manager`
2. SDK Platforms 탭에서 Android 14.0 (API 34) 설치
3. SDK Tools 탭에서 필요한 도구 설치

### 에뮬레이터가 느린 경우
1. AVD Manager에서 에뮬레이터 설정
2. "Graphics" 옵션을 "Hardware - GLES 2.0"으로 변경
3. RAM을 최소 2GB 이상 할당

### 빌드 오류
```bash
# Gradle 캐시 삭제
./gradlew clean
rm -rf ~/.gradle/caches/
```

## 다음 단계

1. **LLM 통합**: `LLM_INTEGRATION_GUIDE.md` 참조하여 실제 AI 모델 연결
2. **데이터베이스 추가**: Room을 사용하여 대화 내역 저장
3. **사용자 인증**: Firebase Authentication 통합
4. **푸시 알림**: 학습 리마인더 기능 추가
5. **성적 관리**: 모의고사 성적 입력 및 분석 기능
6. **문제 풀이**: 과목별 연습 문제 제공

## 참고 자료

- [Jetpack Compose 공식 문서](https://developer.android.com/jetpack/compose)
- [Material Design 3](https://m3.material.io/)
- [Kotlin 공식 문서](https://kotlinlang.org/docs/home.html)
- [Android 개발자 가이드](https://developer.android.com/guide)

## 라이선스

이 프로젝트는 교육 목적으로 제공됩니다.

## 지원

문제가 발생하면 GitHub Issues에 등록해주세요.
