# 수능 AI 공부방 - 빠른 시작 가이드 ⚡

## 프로젝트 개요

제공하신 디자인을 참고하여 고등학생을 위한 수능 학습 앱을 만들었습니다.
Kotlin과 Jetpack Compose를 사용한 네이티브 Android 앱입니다.

## 📱 구현된 화면

### ✅ 로그인 화면
- 노란색 배경 (카카오톡 스타일)
- 앱 로고 및 소개
- "카카오톡으로 시작하기" 버튼
- 하단 기능 아이콘 (5개 과목, AI 튜터, 성적 관리)

### ✅ 메인 화면
- 상단 "오늘도 화이팅!" 배너
- 모의고사 성적 관리 카드 (보라색)
- 과목별 카드:
  - 📚 국어 (빨간색) - 문학·문법·독서
  - 🧮 수학 (파란색) - 미적분·확률·기하
  - 🌍 영어 (청록색) - 독해·문법·어휘
  - 🧬 생명과학 (초록색) - 세포·유전·생태
  - 🌏 지구과학 (주황색) - 지질·천문·대기

### ✅ 채팅 화면 (각 과목별)
- 상단 과목 정보 표시
- AI 선생님 아이콘 및 인사말
- 메시지 주고받기 UI
- 과목별 색상 테마 적용
- 하단 입력창 및 전송 버튼

## 🚀 30초 만에 시작하기

### 1단계: Android Studio 열기
```
File → Open → suneung-ai-app 폴더 선택
```

### 2단계: 실행
- 상단 초록색 실행 버튼(▶) 클릭
- 에뮬레이터 또는 실제 기기에서 확인

### 3단계 (선택사항): LLM 연동
- `LLM_INTEGRATION_GUIDE.md` 참조
- OpenAI, Claude, Gemini 등 연동 가능

## 📁 주요 파일 위치

```
suneung-ai-app/
├── README.md                           ⭐ 프로젝트 전체 설명
├── INSTALLATION_GUIDE.md               ⭐ 상세 설치 가이드
├── LLM_INTEGRATION_GUIDE.md            ⭐ LLM 통합 가이드
├── app/
│   ├── build.gradle                    # 앱 설정
│   └── src/main/
│       ├── AndroidManifest.xml         # 앱 매니페스트
│       └── java/com/example/suneungai/
│           ├── MainActivity.kt         # 시작점
│           ├── ui/screens/
│           │   ├── LoginScreen.kt      # 로그인 화면
│           │   ├── MainScreen.kt       # 메인 화면
│           │   └── ChatScreen.kt       # 채팅 화면
│           ├── ui/theme/
│           │   ├── Color.kt            # 색상 정의
│           │   ├── Theme.kt            # 테마
│           │   └── Type.kt             # 폰트
│           ├── data/Subject.kt         # 과목 데이터
│           └── api/LLMApiService.kt    # LLM API
```

## 🎨 커스터마이징

### 색상 변경
📍 `app/src/main/java/com/example/suneungai/ui/theme/Color.kt`
```kotlin
val Yellow500 = Color(0xFFFDD835)  // 원하는 색상 코드로 변경
```

### 과목 추가/수정
📍 `app/src/main/java/com/example/suneungai/data/Subject.kt`
```kotlin
Subject(
    id = "physics",
    name = "물리학",
    description = "힘·운동·에너지",
    color = IndigoSubject,
    emoji = "⚛️"
)
```

### 앱 이름 변경
📍 `app/src/main/res/values/strings.xml`
```xml
<string name="app_name">나만의 AI 튜터</string>
```

## 🔧 현재 구현 상태

### ✅ 완료
- [x] 로그인 화면 UI
- [x] 메인 화면 UI (과목 카드)
- [x] 채팅 화면 UI
- [x] 네비게이션 시스템
- [x] 과목별 색상 테마
- [x] 모의 채팅 시스템
- [x] LLM API 템플릿

### 🔄 추가 개발 필요
- [ ] 실제 LLM API 연동
- [ ] 로그인 인증 (Firebase 등)
- [ ] 대화 내역 저장 (Room DB)
- [ ] 모의고사 성적 관리
- [ ] 문제 사진 업로드

## 💡 빠른 테스트 방법

1. **로그인 화면**: 
   - "카카오톡으로 시작하기" 클릭
   - → 메인 화면으로 이동

2. **메인 화면**:
   - 아무 과목 카드 클릭
   - → 해당 과목 채팅 화면으로 이동

3. **채팅 화면**:
   - 메시지 입력 후 전송 버튼 클릭
   - → AI 응답 확인 (현재는 모의 응답)

## 🐛 문제 해결

### Gradle 동기화 실패
```bash
./gradlew clean
./gradlew build
```

### 에뮬레이터 느림
- AVD Manager에서 RAM 2GB 이상 할당
- Graphics: Hardware - GLES 2.0 사용

### SDK 오류
- Tools → SDK Manager
- Android 14.0 (API 34) 설치

## 📚 다음 단계

1. ⭐ **먼저 읽기**
   - `README.md`: 전체 프로젝트 개요
   - `INSTALLATION_GUIDE.md`: 상세 설치 방법

2. 🔌 **LLM 연동하기**
   - `LLM_INTEGRATION_GUIDE.md` 읽기
   - API 키 발급 (OpenAI/Claude/Gemini)
   - `LLMApiService.kt`에서 API 설정

3. 🎨 **디자인 커스터마이징**
   - 색상 테마 변경
   - 과목 추가/수정
   - UI 컴포넌트 조정

4. 🚀 **기능 추가**
   - Firebase 인증
   - Room 데이터베이스
   - 이미지 업로드
   - 푸시 알림

## 🎯 핵심 디자인 특징

### 제공하신 이미지 반영 사항

**로그인 화면 (2.png 참조)**
✅ 노란색(#FDD835) 배경
✅ 중앙 정렬된 로고와 타이틀
✅ "카카오톡으로 시작하기" 버튼
✅ 하단 기능 아이콘 (5개 과목, AI 튜터, 성적 관리)

**메인 화면 (1.png 참조)**
✅ "수능 AI 공부방" 타이틀
✅ "오늘도 화이팅!" 상단 배너 (초록색)
✅ 모의고사 성적 카드 (보라색)
✅ 과목별 카드 레이아웃
✅ 각 과목 이모지 및 설명
✅ "AI 선생님" 링크

## 📞 지원

문제가 있으시면:
1. `INSTALLATION_GUIDE.md`의 문제 해결 섹션 확인
2. GitHub Issues 등록
3. 프로젝트 문서 재검토

---

**즐거운 개발 되세요! 🚀**

Made with ❤️ for Korean students
