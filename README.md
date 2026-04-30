# 장기 (Janggi)

Jetpack Compose로 구현한 한국식 장기 안드로이드 앱. AI 대전과 로컬 2인 대전을 지원하며, 미니맥스(알파-베타) 기반 AI, 합성 사운드, 한국어 TTS 음성, 난이도별 전적 통계를 제공합니다.

## 주요 기능

- **두 가지 모드**: AI 대전(VS_AI) / 로컬 2인 대전(LOCAL_PVP)
- **AI 난이도 4단계**: EASY(depth 1) · MEDIUM(2) · HARD(3) · EXPERT(4)
- **정통 장기 규칙**: 궁성 내 이동, 궁성 대각선, 졸의 강 건너 진급, 빅장(將將), 외통수, 스테일메이트, 3회 동형 반복 무승부
- **무르기(Undo)** 및 이동 이력 추적
- **합성 사운드**: 샘플 없이 `WaveSynth`로 직접 합성한 효과음(이동/획득/장군/외통수)과 BGM 루프
- **한국어 TTS**: 장군/외통수/승리 음성 안내
- **난이도별 전적 통계**: 승/패/무승부, 승률 (SharedPreferences 영속화)

## 기술 스택

- **언어**: Kotlin (JVM 17)
- **UI**: Jetpack Compose, Material 3
- **아키텍처**: MVVM (StateFlow + AndroidViewModel)
- **비동기**: Kotlin Coroutines (AI 사고는 IO 디스패처에서 취소 가능)
- **빌드**: Gradle Kotlin DSL, AGP, Compose BOM `2024.12.01`
- **타깃**: minSdk 26 / targetSdk 35 / compileSdk 35

## 프로젝트 구조

```
app/src/main/java/com/janggi/game/
├── MainActivity.kt
├── model/         # 도메인 모델 (Board, Piece, GameState, MoveRules)
├── ai/            # JanggiAI — Negamax + α-β pruning
├── ui/            # Compose UI (GameScreen, BoardView, ControlPanel ...)
├── viewmodel/     # GameViewModel + 보조 코디네이터(AI/오디오/통계)
├── sound/         # WaveSynth, SoundManager, SoundMelodies, TtsManager
└── stats/         # StatsManager (SharedPreferences)
```

### 레이어 분리

| 계층 | 역할 |
|---|---|
| `model` | 보드 상태, 기물, 합법 이동 규칙 (불변 도메인) |
| `ai` | Negamax 탐색, 평가 함수, 반복 회피 |
| `viewmodel` | 게임 흐름 제어, AI/오디오/통계 코디네이션 |
| `ui` | Compose 기반 화면 구성 |
| `sound` | 절차적 사운드 합성 + 한국어 TTS |
| `stats` | 난이도별 전적 영속화 |

## AI 동작 원리

`JanggiAI.kt`는 **Negamax + 알파-베타 가지치기** 기반입니다.

- **탐색 깊이**: 난이도에 따라 1~4
- **기물 가치(휴리스틱)**: 차 130, 포 70, 마 50, 상/사 30, 졸 20, 왕 10000
- **이동 정렬**: 포획 가치를 우선해 가지치기 효율 향상
- **반복 회피**: 보드 해시로 동형국면을 추적해 2회차 −800, 3회차 −50000 페널티 부여
- **취소 가능**: `Job` 취소 시 사용자가 즉시 되돌리거나 다시 시작 가능

## 사운드 설계

`WaveSynth.kt`는 외부 음원 없이 **22050Hz 사인파를 직접 합성**합니다.

- **Pluck**: 지수 감쇠 + 배음으로 현악기 톤 표현
- **Wood Hit**: 서브베이스 + 클릭 아티팩트로 타격감
- **Bell**: 5개 배음 + 부드러운 어택/릴리즈 엔벨로프

BGM은 `res/raw/strategy_of_stone.mp3`를 `MediaPlayer`로 루프 재생합니다. TTS는 `TextToSpeech` API에 `Locale.KOREAN`을 적용하고 pitch/rate를 0.95로 조정해 자연스러운 발화를 냅니다.

## 빌드 & 실행

```bash
./gradlew assembleDebug          # 디버그 APK 빌드
./gradlew installDebug           # 연결된 기기에 설치
```

Android Studio에서 프로젝트를 연 뒤 `app` 모듈을 실행해도 됩니다.

## 라이선스

별도 명시 전까지 개인 학습/포트폴리오 용도.
