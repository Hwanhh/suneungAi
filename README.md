# 수능 AI 공부방 앱 🎓

고등학생을 위한 과목별 AI 튜터 안드로이드 앱입니다.

## ✨ 주요 기능

- 📚 **5개 과목 지원**: 국어, 수학, 영어, 생명과학, 지구과학
- 🤖 **과목별 AI 튜터**: 각 과목에 특화된 AI 선생님과 1:1 대화
- 💬 **실시간 채팅**: 질문하고 즉시 답변 받기
- 📊 **성적 관리**: 모의고사 성적 추적 (추가 개발 예정)
- 🎨 **과목별 색상 테마**: 시각적으로 구분되는 UI

## 🛠 기술 스택

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM
- **Navigation**: Navigation Compose
- **Design**: Material Design 3
- **API**: Retrofit2 (LLM 통합용)

## 📱 화면 구성

### 0. 로그인 화면
- 카카오톡 스타일의 노란색 배경
- 앱 소개 및 로그인 버튼
- 하단에 주요 기능 아이콘

### 1. 메인 화면
- 상단 배너: 학습 독려 메시지
- 모의고사 성적 관리 카드
- 과목별 카드 리스트 (각 과목 이모지와 설명 포함)

### 2-6. 과목별 채팅 화면
- 국어, 수학, 영어, 생명과학, 지구과학
- 각 과목별 색상 테마
- 실시간 메시지 주고받기
- 하단 입력창 및 전송 버튼

## 🚀 시작하기

### 필수 요구사항
- Android Studio Arctic Fox 이상
- Minimum SDK 24 (Android 7.0)
- Target SDK 34 (Android 14)
- JDK 8 이상

### 설치 방법
1. 프로젝트 클론 또는 다운로드
2. Android Studio에서 프로젝트 열기
3. Gradle 동기화 완료 대기
4. 에뮬레이터 또는 실제 기기에서 실행

자세한 설치 방법은 [INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md)를 참조하세요.

## 🔌 LLM 통합

이 앱은 다양한 LLM 제공자와 통합할 수 있습니다:
- OpenAI (GPT-3.5, GPT-4)
- Anthropic (Claude)
- Google (Gemini)

LLM 통합 방법은 [LLM_INTEGRATION_GUIDE.md](LLM_INTEGRATION_GUIDE.md)를 참조하세요.

## 📂 프로젝트 구조

```
app/src/main/java/com/example/suneungai/
├── MainActivity.kt              # 앱 진입점
├── navigation/
│   └── Navigation.kt            # 네비게이션 설정
├── ui/
│   ├── screens/
│   │   ├── LoginScreen.kt       # 로그인 화면
│   │   ├── MainScreen.kt        # 메인 화면
│   │   └── ChatScreen.kt        # 채팅 화면
│   └── theme/
│       ├── Color.kt             # 색상 정의
│       ├── Theme.kt             # 테마 설정
│       └── Type.kt              # 타이포그래피
├── data/
│   └── Subject.kt               # 데이터 모델
└── api/
    └── LLMApiService.kt         # LLM API 서비스
```

## 🎨 디자인 컨셉

### 색상 팔레트
- **메인 색상**: Yellow (#FDD835) - 활기차고 긍정적인 학습 분위기
- **과목별 색상**:
  - 국어: Red (#E91E63) - 문학의 열정
  - 수학: Blue (#2196F3) - 논리와 이성
  - 영어: Teal (#009688) - 글로벌 커뮤니케이션
  - 생명과학: Green (#4CAF50) - 자연과 생명
  - 지구과학: Orange (#FF9800) - 지구와 우주

### UI/UX 원칙
1. **직관성**: 한눈에 이해할 수 있는 인터페이스
2. **일관성**: 모든 화면에서 통일된 디자인 언어
3. **접근성**: 큰 터치 영역과 명확한 시각적 피드백
4. **반응성**: 빠른 로딩과 부드러운 애니메이션

## 🔮 향후 개발 계획

- [ ] 실제 LLM API 통합 (OpenAI, Claude, Gemini)
- [ ] 대화 내역 저장 (Room Database)
- [ ] 사용자 인증 시스템 (Firebase Auth)
- [ ] 모의고사 성적 입력 및 분석
- [ ] 과목별 학습 진도 추적
- [ ] 문제 풀이 기능 (사진 업로드)
- [ ] 음성 입력 지원
- [ ] 학습 리마인더 알림
- [ ] 다크 모드 지원
- [ ] 친구와 학습 진도 공유

## 🤝 기여하기

이 프로젝트는 오픈소스이며, 기여를 환영합니다!
1. Fork the Project
2. Create your Feature Branch
3. Commit your Changes
4. Push to the Branch
5. Open a Pull Request

## 📝 라이선스

이 프로젝트는 교육 목적으로 제공됩니다.

## 📧 문의

프로젝트에 대한 질문이나 제안이 있으시면 Issues를 통해 연락주세요.

---

**Made with ❤️ for Korean students preparing for 수능**
