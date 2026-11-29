# 코드와 리소스 정리 v164

기준: 2026-11-29 최신 v163 작업 트리. Git HEAD가 아닌 변경 전 파일 전체를 외부 작업 폴더에 ZIP과 SHA-256 목록으로 보존한 뒤 원본을 수정했다. 연출 작업 복사본은 수정하지 않았다.

## 상속과 책임 분리 검토

- 14개 퍼즐 패널이 `RepairPuzzlePanel`의 한 번만 완료/취소하는 수명 관리를 공유한다. `RepairPuzzleDialog`가 공통 창을 제공한다.
- `PuzzleRunner`는 모든 등록 퍼즐의 선행 조건, 중복 실행, 세션 변경, 최종 완료를 공통 관리한다. 저장과 아이템 처리를 개별 패널에 복제하지 않는다.
- 현재 퍼즐 모델은 `PresentPuzzle` 인터페이스와 `CyclicValuesPuzzle` 기반을 사용한다. 배선, 드래그 설계도 등 규칙이 다른 모델까지 억지로 상속시키지 않았다.
- `GameController`, `GameSession`, `GameViewUpdater`, `ItemUseHandler`, `SceneInteractionHandler`의 기존 책임 분리를 유지했다.
- 저장 실패, 준비 실패, 백업 복구 안내창의 버튼, Esc/Enter, 한 번만 닫기, 배경 흐림 및 프레임 그리기는 새 `MenuNoticePanel`로 통합했다. 각 화면의 문구와 배치는 기존 클래스에 남겼다.
- 미니게임별로 서로 다른 입력/완료 규칙은 중복처럼 보여도 이번에 통합하지 않았다. 현재 규칙과 저장 호환성이 우선이다.

## 배포에서 제외한 파일

| 이전 경로 | 새 위치 | 근거 |
|---|---|---|
| src/assets/images/core_stabilizer.png | design/archive/runtime-v164/core_stabilizer.png | 현재 안정화 모듈은 CoreTrayArt가 승인된 트레이 이미지에서 잘라 사용한다. 옛 별도 이미지는 호출되지 않는다. |
| src/assets/images/ending_echo.png | design/archive/runtime-v164/ending_echo.png | 최종 퍼즐은 세 시간대 실제 배경을 사용한다. 옛 합성 배경은 더 이상 읽지 않는다. |
| src/assets/audio/sfx/device_repair.wav | design/archive/runtime-v164/device_repair.wav | 실제 장착은 승인된 item_use.wav를 사용한다. 원본 src에서 이 효과 ID를 호출하는 곳이 없다. |
| src/timeescape/puzzle/PresentPuzzleModel.java | test/testutil/PresentPuzzleModel.java | 실행 코드 호출이 없고 모델 호환성 검증에서만 사용한다. 패키지와 동작을 유지한다. |
| src/timeescape/ui/EndingDialog.java | test/archive/EndingDialog.java | 실제 엔딩은 EndingSequencePanel을 사용한다. 이전 배경 선택 회귀 검사에서만 사용한다. |

보관 파일은 지우지 않았으며 일반 JAR/EXE 배포에 포함되지 않는다. 자산 3개 합계 **5,156,008바이트(약 4.92MiB)**를 런타임에서 제외했다. 자산 수는 73개에서 70개로 줄었다.

`GameScenePanel.glowShape`, `PresentPuzzlePanel.serial`은 실행/검증/제작 도구에 호출이 없는 private 보조 함수여서 제거했다.

## 유지한 파일과 이유

- BGM 4개와 rain/reactor/terminal 환경음은 장면 이름을 조합해 읽으므로 파일명 전체 검색만으로 미사용 판정하지 않는다.
- 기존 time_travel.wav는 기본 이동 인터페이스의 참조 및 승인 혼합 음원의 원본이다. ui_open과 ending은 호환 장치 사용 경로에 실제 호출이 있어 유지한다.
- wires_easy/hard.txt와 커서 이미지는 동적 경로로 읽는다.
- 음원 크레딧과 폰트 라이선스는 실행 코드에서 열지 않아도 배포에 필요한 파일이다.
- tools/weather의 Legacy 생성기는 빌드 시 실제 사용한다. test의 이전 모델과 화면 검증 코드도 사용처가 확인된 것은 유지한다.
- 고유 ID, 진행 조건, 퍼즐 규칙, 보상/소비, 저장 형식, 대사, 클릭 영역, 승인된 음원과 연출 타이밍은 변경하지 않았다.
- 분리 기준 AV_SPLIT_V151_BASELINE.json과 과거 인계서의 경로는 당시 스냅샷 정보이므로 수정하지 않았다.

## 최적화

1. **공유 이미지**: FutureAssemblyBoard와 TimeLinkPanel의 동일 모듈 이미지를 ModuleHousing에서 한 번만 해독한다. 두 퍼즐을 모두 연 경우 1254×1254 RGBA 이미지 한 장, 픽셀 버퍼 기준 약 6.0MiB의 중복을 없앤다. 이미지 픽셀은 변경하지 않는다.
2. **폰트 재사용**: 역할별 원본 폰트와 정확한 소수점 크기를 유지한다. 정수 크기 0~256은 고정 크기 캐시, 그 외 크기는 역할당 최대 128개의 캐시로 제한한다. 화면 크기를 계속 바꿔도 캐시가 무한히 커지지 않는다.
3. **중복 안내창 처리 제거**: 같은 닫기 처리와 그리기를 한 곳에서 관리하여 후속 수정 누락을 줄인다. 별도 연출이나 저장 호출을 추가하지 않는다.

폰트 요청 50만 회의 동일한 비실행 측정에서 스레드 객체 할당량은 36,000,096바이트에서 96바이트로 감소했다. 이 값은 해당 반복 측정의 결과이며 EXE 시작 시간이나 게임 전체 FPS 개선율이 아니다. 실제 게임/오디오 장치 실행 측정은 하지 않았다.

## 재점검 도구

`python tools/audit_resources.py --output <보고서.json>`은 직접 경로, 파일명/ID 참조, 알려진 동적 경로, 크레딧을 대조하고 내용이 같은 자산을 찾는다. 현재 직접 경로 누락과 중복 내용 자산은 없다. 자동 삭제 도구가 아니며 정적 검색 후보는 반드시 실제 호출과 제작 도구를 확인해야 한다.

## 검증

- 변경 전 전체 비실행 검증 95/95 통과.
- 변경 범위 안내창 3개와 부품 결합/연결 복구 검증 5/5 통과.
- 안내창 3종, 핵심 부품 결합, 시간 연결 복구를 900×650 및 1440×810으로 오프라인 렌더링한 총 10장의 변경 전후 픽셀이 모두 동일하다.
- 새 VerifyCleanup164는 정확한 폰트/크기 보존, 소수 크기 캐시 상한, 여러 스레드의 같은 폰트 공유, 퍼즐들이 공유 이미지에 덧그리지 않는지 검사한다.
- 변경 후 Java 306개(src/test/날씨 제작 도구) 컴파일 및 전체 비실행 검증 **96/96 통과**.
- 배포 JAR 78,127,872 → 73,080,428바이트. **5,047,444바이트(약 4.81MiB, 6.46%) 감소**.
- 배포에 남은 자산 65개(외부로 추출하는 폰트/라이선스 제외)를 v163 JAR과 바이트 비교하여 모두 동일함을 확인했다. src의 유지 자산도 모두 동일하다.
- 기존 EXE 런처 유지, ZIP CRC 검사 통과, ZIP 내부 JAR/EXE와 배포 폴더 일치, 세이브 파일 미포함 확인.
- 전체 검증 결과와 자산/패키지/화면 비교 JSON: 저장소 옆 `26_uiux_artifacts/outputs/v164-validation/`.
- 외부 원본 백업과 변경 전후 오프라인 화면: `Documents/Codex/2026-11-29/cleanup-v164/`.

게임 Main, EXE, JFrame/JDialog, 실제 오디오 장치는 실행하지 않는다.
