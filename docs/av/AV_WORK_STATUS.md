# TIME ESCAPE 연출 및 사운드 조사

기준 ID: TIME_ESCAPE-v151-20261129-av-split
조사일: 2026-11-29 한국 시간
상태: 최종 승인 적용 완료 — B4 책장, E2 메뉴 열기, E3 메뉴 닫기, I3 1회+180ms 뒤 고음 완화 V1 부품 장착음, 세 시간대 배경 연출 두 번째 시안. F1/I3 단독/빠른 2회와 과거 승인 대기 문구는 이력이며 최신 상태가 아님. 원본 통합은 미실행. docs/AV_HANDOFF_20261129.md를 먼저 읽을 것.
목록은 가안이며 실제 추가 플레이와 다른 채팅의 게임 수정 이후 항목을 추가, 축소 또는 삭제할 수 있음. 목록 등록은 게임 적용 확정을 의미하지 않음.
확인한 원본 최신 버전: 이번 조사에서 원본은 읽거나 수정하지 않음. 인계된 v151만 기준. 16~21번 진행 상태는 기존 채팅의 인계 필요.

## 확인 결과
- 지정된 분리 문서, 불변 JSON, PLAYTEST_REVISION_20261129, PROJECT_STATUS, PROGRESSION, OPENING_TIMELINE 및 실제 진행 설정/한국어 대사를 확인.
- GameAudio, FirstTravelOverlay, TimeTravelController, ItemUseHandler, GameController와 퍼즐 성공 사운드 호출부 확인.
- 조사 전 기준 426개 중 425개 해시 일치. docs/README.md만 기준과 달랐음. 이 파일을 수정하거나 복구하지 않음. 원본과 현재 복사본이 모두 일치한다고 주장하지 않음.
- 시작 사고는 현재에 남는 7.6초 연출. FirstTravelOverlay의 옛 WARP 상수/이름을 실제 워프 구현으로 해석하지 않음. 현재 조명 깜빡임 0.6716초, 전원 차단음 기준 4.5716초, 소등 4.6716초를 유지.
- 일반 시대 이동은 ItemUseHandler에서 시대 변경 후 time_travel 효과음과 시대 배경음을 호출. 새 출발/도착 연출은 별도 승인 필요.
- RepairPuzzleDialog와 RushHourPanel에는 puzzle_success 호출이 있음. GameController는 PZ030 완료 시 core_pickup을 호출함. 완료 신호를 추가하면 이중 재생 여부를 확인해야 함.
- ending.wav 파일 및 옛 장치 종료 분기 호출은 존재하지만 현재 PZ026 완료 경로는 finishEnding으로 직접 연결됨. 파일 존재를 현재 엔딩 재생 증거로 취급하지 않음.
- OPENING_TIMELINE 하단의 PZ003 및 옛 수리 순서는 과거 기록. 현재 미래 코어는 PZ030, 연결 복구는 PZ031이며 최종은 PZ026.

## 연출 목록 제안
|ID|구분|대상과 제안|선행 조건 및 승인|
|---|---|---|---|
|AV00|유지|승인된 메뉴 조명, 시계 균열, 비, 번개 및 도입 가동 실패와 정전|재제작하지 않음|
|AV01|필수 보강 후보|실제 시간 이동의 출발, 전환, 도착 반응. 첫 과거/미래 도착과 재방문은 길이 차등 검토|T1/T2와 기존 time_travel 비교 후 결정. 최초 사고에는 적용 금지|
|AV02|필수 보강 후보|전력 복구 PZ004의 전원 연결음과 조명 복귀 반응|배선 최종 완료 이후. 조작 전체를 고정 길이에 묶지 않음|
|AV03|필수 보강 후보|보관함 PZ032와 시계 기록함 PZ023의 잠금 해제, 자료 확보|기계 잠금음과 공통 성공음 중복 방지|
|AV04|필수 보강 후보|응급 수리 PZ010과 좌표 보정 PZ011의 완료 상태를 구별하는 짧은 반응|완료 신호 P1/P2 및 기존 효과 비교|
|AV05|선택 후보|USB 복사, 진단 데이터 수신, 설계도 조각 맞물림, 서가/자료 열람의 미세 효과음|연구노트 책장 넘김은 AV15로 분리. 현재 file_select/move/blocked와 dialogue_key 유지 우선|
|AV06|선택 후보|현재/과거/미래 장치 환경음의 차등 보강|기존 BGM와 rain/reactor/terminal 유지 우선. M1은 비교만|
|AV07|기능 확정 대기|정밀 조정대 수리와 부품 정밀 조정의 기계 작동/정지|16번 확정 후 장면 길이 결정|
|AV08|기능 확정 대기|대체 부품 드래그 장착의 접촉, 고정, 가동 반응|17번 실제 장착 동작 확정 후|
|AV09|기능 확정 대기|코어 보호 잠금 해제, 안전 분리, 확보 반응|18번 모듈/도면/경로 확정 후. 기존 core_pickup 비교|
|AV10|기능 확정 대기|핵심 부품 결합과 시간 연결 복구 완료|19번 5x5 전환과 인접 진행 확정 후|
|AV11|사용자 요청 보강 / 기능 확정 대기|동기화 성공 후 바로 끝나는 느낌을 개선하는 독립적인 엔딩 연출. 안정화, 장치 완성 확인, 여운과 종료 화면의 전개 구상|기존 엔딩 항목에 통합. 20~21번 판정/화면 확정 후 길이 및 소리 결정|
|AV12|사용자 요청 / 구상 대상|현재, 과거, 미래 모두 조명 밝기가 미세하게 움직이는 배경 연출|현재의 승인된 비/번개 유지. 전력 차단 상태에는 켜진 조명 효과를 적용하지 않음. 전체 화면 반복 점멸보다 광원 주변의 완만한 변화 우선 검토|
|AV13|사용자 요청 / 구상 대상|과거와 미래 각각에만 쓰는 배경 움직임|과거는 빛 속의 미세 먼지나 황동 장치의 잔잔한 움직임, 미래는 코어 발광의 맥동이나 장치 에너지 흐름을 초기 후보로 검토. 아직 확정안 아님. 실제 장면/진행 상태와 맞춰 선택|
|AV14|필요성 검토 / 조건부 후보|이어하기 진입에도 짧은 연출이 필요한지 검토|현재 권고는 새 시작 사고 재연 없이 저장 장면으로 짧게 밝아지는 전환과 환경음 복귀. 로드 준비 완료 후 시작하며 즉시 조작/생략 가능성 검토. 사용자 플레이 결과에 따라 미적용 가능|
|AV15|사용자 요청 / 기존 시각 연출의 사운드 보강|연구노트 책장 넘기는 소리|AV05의 노트 효과를 독립 항목으로 구체화. 기존 TurningNotebook의 약 460ms 넘김 동작과 자연스러운 종이 소리의 사건 시점 비교. 시각 연출 재제작은 범위 아님|
|AV16|사용자 요청 / 기존 시각 연출의 사운드 보강|메뉴창 여는 소리와 닫는 소리|신규 독립 항목. 버튼 클릭음과 창 전환음의 역할을 구별하고 기존 ui_open/ui_click 호출과 중복 확인. 실제 열림/닫힘에 한 번만 재생|
|AV17|사용자 요청 / 기존 동작의 사운드 보강|아이템 사용하는 소리|획득/선택과 실제 사용을 구별. 자료 열람, 부품 장착, 장치 사용 등 유형별 후보 검토. 기존 device_repair 등 일부 효과는 보존하며 누락 동작을 보강. AV08의 17번 드래그 장착과 중복 구현하지 않음|

## 사용자 추가 목록 반영 (2026-11-29)
- 배경의 시각적 움직임은 기존 AV06 환경음과 달라 AV12(전 시대 조명), AV13(과거/미래 고유 움직임)으로 추가.
- 엔딩은 기존 AV11과 중복되어 같은 항목을 확장. 바로 끝나는 인상을 개선하는 전개 구상이 필요하다는 요청을 기록.
- 이어하기는 AV14로 새로 추가하되 필요성 검토 후 채택 여부 결정. 저장 장면으로 돌아오는 짧은 전환을 우선안으로 두고 긴 강제 연출은 현재 제안하지 않음.
- 책장 넘김은 AV05에서 AV15로 분리, 메뉴 여닫기는 AV16 신설, 아이템 사용은 AV17로 정리하고 AV08의 부품 장착과 연결.
- 소리 누락은 사용자의 플레이 관찰로 등록. 코드에 일반 ui_open 또는 device_repair가 있다는 이유로 모든 동작에 소리가 있다고 판단하지 않음. TurningNotebook의 넘김과 GameController.loadSlot의 장면 복귀 경로를 확인했으며 실행/청취 검증은 하지 않음.
- 다음 후보 조사에는 종이 넘김, 메뉴 여닫기, 아이템 사용 소리를 포함. 이번 요청에서는 목록 문서만 수정하고 음원/화면을 적용하지 않음.
- 실제 추가 플레이 및 다른 채팅의 변경 인계 후 항목별 유지/통합/추가/삭제 여부를 다시 검토. 배경 고유 효과는 기존 채팅의 배경/장치 상태 변경과 충돌 여부 확인.

## 우선 청취 후보와 권리
모두 주관적 청취 승인 전 후보이다. 자동 재생과 음성 장치 접근을 하지 않았으며 음색 적합성을 청취 검증했다고 주장하지 않는다. 원속도 전체 구간을 추천 비교 범위로 두고 편집/음량/페이드는 선택 이후 결정한다.

- T1 시간 이동 A: T1_teleport_01.ogg, 0.447초, 제작자 rubberduck. https://opengameart.org/content/50-cc0-sci-fi-sfx
  - 라이선스 CC0 1.0 Universal. 상업 이용/수정 가능, 표기 의무 없음. 원본 전체 보존. 추천 구간 0~0.447초. M1은 루프 연결점을 아직 검증하지 않음.
- T2 시간 이동 B: T2_teleport_02.ogg, 1.744초, 제작자 rubberduck. https://opengameart.org/content/50-cc0-sci-fi-sfx
  - 라이선스 CC0 1.0 Universal. 상업 이용/수정 가능, 표기 의무 없음. 원본 전체 보존. 추천 구간 0~1.744초. M1은 루프 연결점을 아직 검증하지 않음.
- P1 완료 신호 A: P1_beep_01.ogg, 0.324초, 제작자 rubberduck. https://opengameart.org/content/50-cc0-sci-fi-sfx
  - 라이선스 CC0 1.0 Universal. 상업 이용/수정 가능, 표기 의무 없음. 원본 전체 보존. 추천 구간 0~0.324초. M1은 루프 연결점을 아직 검증하지 않음.
- P2 완료 신호 B: P2_terminal_01.ogg, 0.397초, 제작자 rubberduck. https://opengameart.org/content/50-cc0-sci-fi-sfx
  - 라이선스 CC0 1.0 Universal. 상업 이용/수정 가능, 표기 의무 없음. 원본 전체 보존. 추천 구간 0~0.397초. M1은 루프 연결점을 아직 검증하지 않음.
- M1 장치 작동 질감: M1_loop_machine_01.ogg, 3.114초, 제작자 rubberduck. https://opengameart.org/content/50-cc0-sci-fi-sfx
  - 라이선스 CC0 1.0 Universal. 상업 이용/수정 가능, 표기 의무 없음. 원본 전체 보존. 추천 구간 0~3.114초. M1은 루프 연결점을 아직 검증하지 않음.
- M2 장치 정지: M2_MachinePowerOff.ogg, 2.207초, 제작자 Cough-E. https://opengameart.org/content/machine-shutting-down
  - 라이선스 CC0 1.0 Universal. 상업 이용/수정 가능, 표기 의무 없음. 원본 전체 보존. 추천 구간 0~2.207초. M1은 루프 연결점을 아직 검증하지 않음.

- CC0 원문: https://creativecommons.org/publicdomain/zero/1.0/
- 별도 비교 W1: SoundReality, Whoosh Appearance, 약 8초. https://pixabay.com/sound-effects/film-special-effects-whoosh-appearance-246467/ . 페이지에서 청취 가능. 기존 취소된 워프 시안 출처와 동일하나 현재 사고에는 넣지 않음. 우선 전체 청취, 옛 1.7초 이후 구간은 재승인 대상.
- 별도 비교 L1: u_y3wk5ympz8, Metal Switch, 약 4초. https://pixabay.com/sound-effects/film-special-effects-metal-switch-264692/ . 잠금/전력 연결 후보. 전체를 먼저 듣고 단일 동작 구간 선택.
- W1/L1은 Pixabay Content License, 표기 의무 없음. 게임에 통합하는 이용을 전제로 하며 원음 단독 재배포 금지. 이번에는 원본 페이지 링크만 제공. https://pixabay.com/service/license-summary/
- Kenney Sci-fi/Interface/Impact Sounds는 공식 페이지 CC0 확인. sci-fi ZIP 요청이 HTML 페이지를 반환해 음원 확보로 계산하지 않음. 응답을 kenney-sci-fi-download-response.html로 보관. 이번 6개 후보는 실제 확보한 OpenGameArt 파일임.
- Cough-E는 원 녹음 링크를 밝힌 파생 음원. 배포 채택 시 연결된 원 녹음까지 추가 확인 권장. 현 단계는 게시된 CC0 및 상업 이용/표기 불필요 명시를 기록한 청취 후보.

## 변경 파일과 출력
- 게임 코드, 적용 음원, 진행 데이터, 불변 기준 JSON 변경 없음.
- 복사본 신규 문서: docs/AV_WORK_STATUS.md (이 파일).
- 전용 후보 보관: C:/kunsanu/262/git/26_uiux - 복사본_artifacts/av-research-20261129/sources. 원본 ZIP 및 추출 OGG, 출처 기록 candidate-manifest.json.
- 사용자 청취용 편의 사본: 현재 채팅 outputs의 사운드 후보 비교.html 및 연결 음원, 후보 기록 JSON, 이 보고서. 기준 자산 관리는 복사본 전용 artifacts에서 수행.
- 게임/Main/EXE/JFrame 실행 없음. 오디오 자동 재생 없음. 이번 문서/후보 작업에 컴파일 및 기존 84개 회귀 검증을 다시 실행하지 않음. 기존 84/84는 인계 기록임.

## 승인 이후 편집 및 원본 결합 조건
사운드 선택 → 구간/길이/음량/페이드 승인 → 실제 사건 시점을 기준으로 화면 시간표 → 소리 포함 영상 확인 → 복사본 구현 순서. 배속 없이 자연스러운 박자 우선. GIF로 소리 동기화를 검증하지 않음.
각 연출의 입력 차단/취소/스킵/음량 0/연출 비활성화 동작은 구현 전 명시하고, 완료/보상/저장 소유자는 기존 PuzzleRunner/GameState/GameSession에 유지한다. 효과음 채널은 SFX, 지속 장치음은 AMBIENCE 후보로 두며 기존 전체 음량 곱셈과 저장을 보존한다.
원본 최신 파일과 불변 기준 및 복사본 변경을 3자 비교해 연출 부분만 기존 채팅에서 선택 결합한다. 16~21번 기능과 11번 아이템 그림 후속 작업을 보존한다. 진행 조건, 아이템 소비, 보상, 자동저장, 일회 대사, Shift 조건을 변경하지 않는다. 원본 배포 번호/EXE/ZIP과 원본 artifacts는 관리하지 않는다.

## 책장 / 메뉴 / 아이템 청취 후보 1차 (2026-11-29)
- 사용자 요청: AV15, AV16, AV17의 사운드 후보 준비만 수행. 게임 미적용. 기존 원본/복사본 src 및 음원 변경 없음.
- 책장 3개, 메뉴 여닫기 3쌍, 아이템 사용 4개로 총 13개 원음 확보. HTML에 음원을 내장해 파일 하나로 직접 비교 가능. 자동 재생 없음. 메뉴 쌍 재생은 사용자가 버튼을 눌렀을 때만 진행.
- 모든 후보 CC0 1.0 Universal, 상업 이용 가능, 표기 의무 없음. 책장 Voltiment555, 메뉴/아이템 Kenney. 후보는 제작자 용도 분류와 파일 메타데이터에 따라 선정했으며 주관적 청취 검증/승인 미완료.
- 원본 ZIP, 개별 원음, Kenney License.txt, 출처 HTML, SHA-256 및 추천 구간 기록: C:/kunsanu/262/git/26_uiux - 복사본_artifacts/av-ui-candidates-20261129.
- Kenney 자체 사이트 다운로드는 403 응답. 제작자의 OpenGameArt 게시물에서 동일 팩을 정상 확보. qubodup Item Handling은 CC BY 3.0임을 확인했으나 이번 청취 후보에는 포함하지 않음.
- 모든 추천 구간은 원본 전체. 배속, 트림, 페이드, 정규화 없음. 메뉴 짝 사이 0.7초는 비교 페이지의 재생 간격이며 실제 게임 타이밍 아님.
- B1: BookFlip2.wav, 0.563초, 한 장 넘김 동작에 비교. 출처 https://opengameart.org/content/book-flip-sounds
- B2: BookFlip4.wav, 0.592초, 한 장 넘김 동작에 비교. 출처 https://opengameart.org/content/book-flip-sounds
- B3: BookFlip12.wav, 0.744초, 조금 더 긴 원음과 비교. 출처 https://opengameart.org/content/book-flip-sounds
- U1-O: open_001.ogg, 0.148초, U1-C와 한 쌍. 출처 https://opengameart.org/content/interface-sounds
- U1-C: close_001.ogg, 0.148초, U1-O와 한 쌍. 출처 https://opengameart.org/content/interface-sounds
- U2-O: open_002.ogg, 0.314초, U2-C와 한 쌍. 출처 https://opengameart.org/content/interface-sounds
- U2-C: close_002.ogg, 0.314초, U2-O와 한 쌍. 출처 https://opengameart.org/content/interface-sounds
- U3-O: maximize_001.ogg, 0.258초, 확대/축소 계열을 창 전환에 비교. 출처 https://opengameart.org/content/interface-sounds
- U3-C: minimize_001.ogg, 0.258초, U3-O와 한 쌍. 출처 https://opengameart.org/content/interface-sounds
- I1: confirmation_001.ogg, 0.290초, 아이템 사용이 실제 성공했을 때. 출처 https://opengameart.org/content/interface-sounds
- I2: confirmation_002.ogg, 0.539초, I1과 비교. 출처 https://opengameart.org/content/interface-sounds
- I3: switch_001.ogg, 0.618초, 부품 장착 성공 시 짧은 접점 반응 후보. 출처 https://opengameart.org/content/interface-sounds
- I4: drop_001.ogg, 0.110초, 부품 놓기/맞물림 반응 후보. 출처 https://opengameart.org/content/interface-sounds
- 책장 소리는 기존 약 460ms 페이지 동작과 청취 후 비교하여 구간 결정. 메뉴 클릭/열림의 이중 재생 방지, 아이템 선택/획득과 사용 성공 구분. 부품 장착은 17번 기능 확정 후 연결. 사용 실패/취소 시 성공음을 재생하지 않음.
- 게임/Main/EXE/JFrame 실행과 실제 오디오 장치 자동 재생 없음. 원본 결합과 게임 적용은 이후 승인 대상.

## 2차 후보 재선정 및 기존 메뉴 사운드 확인 (2026-11-29)
- 사용자 피드백: 1차 후보 대부분이 날카롭고 피로함. I3만 긍정 평가. I3 외 B1~B3/U1~U3/I1/I2/I4는 채택 후보에서 제외. 원본 조사 기록은 이력으로 보존. I3 긍정 평가는 게임 적용 승인으로 해석하지 않음.
- 책장 방향: 부드러운 종이 마찰음. 새 녹음 Koops Page Turn 18을 B4로 준비. Page Turn 17은 B5 원본 페이지 링크만 제공(403으로 미확보/분석 불가). Luckius paper 1~4는 확보했으나 고역 비중이 상대적으로 남아 우선 목록에서 제외. 기존 거절된 책장 음원을 EQ만 바꿔 새 후보라고 제시하지 않음.
- 메뉴 실제 확인: MainMenuPanel.java:243 ui_click은 시작 메뉴 4개 버튼 공통, ItemUseHandler.java:83 ui_open은 손목 장치 창 열기. GameHud.java:57~58 및 GameMenuOverlay의 열림/닫힘에는 별도 오디오 호출 없음. file_select는 일부 아이템 선택과 RushHourPanel에서 사용. E1 ui_open / E2 ui_click / E3 file_select 원본을 비교용으로 제공. E1+E2 메뉴 여닫기 재사용은 제안이며 아직 연결 안 함.
- 기존 도구 tools/authoring/generate_audio.py에서 ui_click은 180Hz 기반 impact, file_select는 235Hz 기반 impact, ui_open은 115Hz 기반 impact와 짧은 tick 결합으로 정의됨. 실제 배포 파일도 별도 분석. 생성 도구를 실행하거나 음원을 재생성하지 않음.
- 새 아이템 단일음 S1 Pop, S2 Toggle on; 연속음 D1 Warm 05, D2 Notify. 리듬 분류는 신호의 시작점과 주요 주파수 이동을 기반으로 한 후보 분류이며 청취 승인 대기. 긴 notify1(4.14초)은 반복 사용에 길어 우선 후보에서 제외.
- 3kHz 이상 에너지 비중(분석 지표, 체감 날카로움의 판정 기준 아님): 이전 메뉴 U1~U3 약 88~98%, 새 S1/S2/D1/D2 약 0~0.20%, B4 약 1.89%. 이전 I1은 고역 비중이 낮아도 RMS 약 -11.3dBFS로 높음. 새 후보는 음역만으로 편안함을 단정하지 않음. I3는 고역 비중이 높더라도 사용자 긍정 평가를 우선 보존.
- 새 음원은 원본 WAV가 아닌 Freesound 공개 HQ MP3 미리보기 확보. 출처와 라이선스 HTML 보존. 채택 시 원본 WAV 확보 또는 현재 파일 사용 여부를 별도 확정. 로그인 다운로드를 우회하지 않음.
- Koops/heyheytheree: CC BY 4.0, 제작자·출처·라이선스 표시 및 변경 시 변경 표시 필요. SignatureSoundsOrg 및 Kenney: CC0 1.0, 표기 의무 없음. 상업 이용 가능. 정확한 출처/표기 예시는 candidate-manifest.json과 비교 페이지에 포함.
- 원속도, 트림/EQ/페이드 없음. 비교 페이지 공통 볼륨 기본 60%, 사용자 조절 가능. 기존 게임의 SFX 기본 게인 0.60과 개인 MASTER/SFX 값을 혼동하지 않도록 명시.
- 출력: 복사본_artifacts/av-ui-round2-20261129 아래 원본·분석·내장형 청취 페이지·후보 기록. 현재 채팅 outputs에는 사용자 편의 사본. 게임 코드/음원/불변 JSON 변경 및 게임 실행/자동 재생 없음. 사용자 청취 선택 후 편집과 화면 타이밍을 결정.

- B4: Page Turn 18, 1.324초, https://freesound.org/people/Koops/sounds/20252/, CC BY 4.0.
- E1: 기존 ui_open, 0.360초, 기존 게임 자산, 기존 게임 자산, 외부 음원 신규 도입 아님.
- E2: 기존 ui_click, 0.130초, 기존 게임 자산, 기존 게임 자산, 외부 음원 신규 도입 아님.
- E3: 기존 file_select, 0.110초, 기존 게임 자산, 기존 게임 자산, 외부 음원 신규 도입 아님.
- S1: 짧은 Pop, 0.400초, https://freesound.org/people/heyheytheree/sounds/871926/, CC BY 4.0.
- S2: Toggle on, 0.755초, https://freesound.org/people/heyheytheree/sounds/871929/, CC BY 4.0.
- D1: Warm 05, 0.520초, https://freesound.org/people/SignatureSoundsOrg/sounds/882970/, CC0 1.0.
- D2: Notify, 2.240초, https://freesound.org/people/heyheytheree/sounds/871924/, CC BY 4.0.
- I3: 기존 I3 그대로, 0.618초, https://opengameart.org/content/interface-sounds, CC0 1.0.

## 선택 음원 적용 및 아이템 전면 보류 (2026-11-29)
- 사용자 지시: B4 사용, 메뉴 열기 E2 그대로 사용, 메뉴 닫기 E3 사용. 아이템 사용음은 전부 보류. I3의 이전 긍정 평가보다 이번 보류 지시 우선.
- AV15: TurningNotebook에서 실제 페이지 전환 스냅샷이 만들어질 때 notebook_turn을 1회 호출. 최초 노트 열기/같은 탭/레이아웃 갱신에는 추가 호출 안 함. 기존 약 460ms 화면 동작 유지. B4 1.324초 원속도 전체 유지, 소리 시작만 넘김 시작에 연결.
- AV16: GameHud.openGameMenu에서 숨김→열림일 때 기존 ui_click(E2), closeGameMenu에서 실제 표시된 메뉴를 닫을 때 기존 file_select(E3). 이미 열려있거나 닫힌 상태의 중복 호출은 소리 없음. busy 중 닫기 차단 유지. 도움말도 같은 메뉴 진입 경로 사용.
- B4는 승인받은 HQ MP3 비교 파일을 PCM16 44.1kHz WAV로 변환. 트림/EQ/배속/음량 편집 없음. 원본 WAV로 가장하지 않음. NOTEBOOK_MENU_CREDITS.txt에 Koops, 원본 URL, CC BY 4.0, 변환 내역 기재. E2/E3 기존 파일은 분리 기준 SHA-256과 동일함을 확인.
- 실제 변경 파일: src/timeescape/ui/TurningNotebook.java, src/timeescape/ui/GameHud.java, src/assets/audio/sfx/notebook_turn.wav(신규), src/assets/audio/NOTEBOOK_MENU_CREDITS.txt(신규), docs/AV_WORK_STATUS.md. 수정 전 소스와 해시 기록은 C:/kunsanu/262/git/26_uiux - 복사본_artifacts/av-approved-ui/before 및 change-manifest.json.
- GameAudio의 기존 SFX 기본 게인 0.60, MASTER/SFX 개인 설정, headless 무음 처리 그대로 사용. 진행/보상/저장/아이템 소모/대사/Shift 및 원본 폴더 변경 없음.
- 검증: 현재 Java 280개 전체 컴파일. VerifyNotebook91, VerifyVolume92, VerifySettings92, VerifyAsyncAudio, VerifyAudioRecovery82, VerifyUsability144 6/6 통과. 전체 84개 검증을 이번에 다시 했다고 주장하지 않음.
- 실제 패널 116프레임을 headless로 생성하고 선택 효과음을 정해진 호출 시점에 합성한 4.83초 MP4 제작 및 전체 디코딩 확인. 게임 실행 녹화 아님. 실제 오디오 장치 재생 없음. 개인 음량 100%, SFX 기본 게인 0.60 기준의 오프라인 예시이며 실시간 출력 지연을 검증한 영상 아님. 시점: 책장 0.5초, 메뉴 열기 2.4167초, 닫기 3.5초.
- 이번 통합은 두 UI 클래스의 연출 호출부만 3자 비교하여 기존 채팅에서 선택 결합. B4 음원과 크레딧 함께 전달. 게임 패키징/배포 없음.

## 아이템 3차 비교와 추천 근거
- 모든 이전 아이템 후보 S1/S2/D1/D2/I1~I4는 보류이며 게임에 새로 넣지 않음. 기존 게임의 원래 효과음 호출도 임의로 삭제하지 않음.
- The Room 개발 인터뷰: 갑작스럽게 큰 소리를 내기보다 게임/화면에 맞는 절제된 분위기를 지향. 이를 바탕으로 짧은 물리적 접촉 피드백을 제안(아이템 개별 음원의 직접 청취 분석 아님). https://gamerhorizon.com/2014/08/19/room-interview-fireproof-studios-barry-meade/
- Machinarium 리뷰: 자연스러운 효과음과 잔잔한 분위기, 아이템/퍼즐 중심 게임플레이. 이를 바탕으로 재질이 느껴지는 소리를 제안(실제 아이템 소리의 파형 비교 아님). https://arstechnica.com/gaming/2009/10/when-robots-fall-in-love-ars-reviews-machinarium/
- Lips of Suna: qubodup이 해당 게임의 audio tasks를 위해 공개했다고 명시한 Item Handling 원음 확보. 출시 게임에서 최종 사용됐는지는 미확인. 게임 내 특정 아이템에 사용된 소리라고 단정하지 않음. https://opengameart.org/content/item-handling
- 직접 타 게임을 실행/청취한 A/B 검증은 수행하지 않음. 비교는 공개 자료와 해당 게임용으로 공개된 원음에 근거.
- F1: qubodupItemHandling5.wav (0.245초) 단일 접촉 우선 추천. F2: qubodupItemHandling2.wav (0.714초) 취급 후 고정. F3: qubodupItemHandling1.wav (0.348초) 두 접촉 후보. 새 후보 모두 보류/청취 대기.
- 새 후보 원본 고역/큰 피크를 고려해 70Hz high-pass, 1.8kHz low-pass, peak 최대 -15dBFS 및 RMS 목표 -29dBFS 이하로 감쇠, 4ms 가장자리 페이드. 배속/동작 분할/순서 재배치 없음. 고역 에너지 0.02~0.18%는 측정 결과일 뿐 편안함의 보증 아님. 원음 보존, 편집본 명시.
- 제작자 Iwan 'qubodup' Gabovitch, CC BY 3.0: 상업적 사용 및 편집 가능, 제작자/제목/출처/라이선스 및 수정 내역 표시. 포함 notes.txt 확인. LFA Equipment Clicks II도 조사했으나 고역 약 81%로 이번 목록 제외.
- 후보/편집본/출처: 복사본_artifacts/av-item-round3. 사용자 outputs: 아이템 사용음 3차 비교.html, 선택 효과음 적용 미리보기.mp4.


## F1 승인 및 적용 (2026-11-29)
- 기준 TIME_ESCAPE-v151-20261129-av-split 유지. 사용자 최신 승인: 아이템 사용음 F1 적용. F2/F3와 이전 후보는 보류.
- src/assets/audio/sfx/item_use.wav: 승인 F1.wav와 바이트 단위 동일. 추가 음량/EQ/길이 변경 없음. Iwan 'qubodup' Gabovitch, Item Handling 5, CC BY 3.0, https://opengameart.org/content/item-handling 및 https://creativecommons.org/licenses/by/3.0/ . 기존 편집 내역과 표기를 src/assets/audio/ITEM_USE_CREDITS.txt에 수록.
- src/timeescape/ui/ItemUseHandler.java: 대체 부품 장착 및 미래 핵심 부품 장착 성공 분기의 기존 device_repair 호출을 item_use로 교체. 아이템 선택/취소/설명 열람/시간 이동/초기 사고/퍼즐 전용 성공음은 유지. 일반 사용음을 별도로 겹쳐 재생하지 않음. 기존 GameAudio 음량 설정과 0.60 기본 SFX 게인 사용.
- 변경 파일: 위 소스 1개, WAV 1개, 크레딧 1개, 본 문서. 수정 전 소스/음원 SHA-256 기록은 복사본_artifacts/av-approved-f1. 원본/불변 JSON/배포 파일 변경 없음.
- 검증: Java 280개 컴파일, VerifyInteractions97 / VerifySpareRepair90 / VerifyVolume92 / VerifyAsyncAudio 4/4 통과. 실제 TimeTravelPanel 버튼과 DeviceActions 및 ItemUseHandler를 headless로 호출해 1회 사용음, 부품 소모, 미래 개방, 중복 activate 무시를 추가 확인. 선택 시 F1 없음 확인.
- 미리보기: 1280x770 24fps 6초 MP4. 2.5초 실제 장착 버튼 성공 호출 시점에 동일 F1 음원을 오프라인 합성(기본 SFX 게인 0.60, 개인 설정 100%). 실제 패널 렌더링이며 실행 녹화/실시간 오디오 지연 검증 아님. 영상 상단 설명과 버튼 원 표시는 미리보기 주석. 게임 Main/EXE/JFrame/JDialog 및 소리 장치 실행 없음. 전체 영상 디코딩 통과, 장착 전/미래 개방 후 프레임 육안 확인.
- 원본 통합 의존: 기존 채팅 17번 드래그 장착 기능 확정 시 동일 사용 성공 경로에 F1 연결. 현재 복사본의 버튼 장착 방식 자체를 원본에 덮어쓰지 말 것. 미래 핵심 부품 최종 동작 역시 기능 확정 후 해당 성공 호출만 결합. 진행 조건/소모/저장/보상/일회 대사/Shift 로직 수정 없음.


## 부품 장착음 I3로 변경 (2026-11-29)
- 최신 사용자 지시로 대체 부품 및 핵심 부품 장착 성공음을 F1에서 I3로 교체. 앞선 F1 장착 승인/통합 지시는 이 항목이 대체한다. 다른 용도의 F1 신규 적용은 하지 않음.
- I3는 Kenney Interface Sounds의 switch_001.ogg, 0.618초, CC0 1.0 (표기 의무 없음). 출처 https://opengameart.org/content/interface-sounds , 라이선스 https://creativecommons.org/publicdomain/zero/1.0/ . 기존 승인 후보 SHA-256 확인 후 PCM16 WAV로만 변환. EQ/트림/배속/음량/페이드 변경 없음.
- src/assets/audio/sfx/item_use.wav 및 src/assets/audio/ITEM_USE_CREDITS.txt 변경. ItemUseHandler의 장착 성공 연결과 GameAudio 기본 게인/개인 음량 설정 그대로 유지. 선택/취소/진행/소모/저장 조건 변경 없음. 원본과 불변 분리 기준 JSON 변경 없음.
- 변환 전후 길이/채널/샘플레이트 동일, PCM16 양자화 오차 범위 검증. 이전 F1과 크레딧 및 변경 해시는 복사본_artifacts/av-approved-i3 보관. 통합 시 다른 채팅의 최종 장착 동작 성공 시점에 I3 연결.
- I3 교체 후 실제 패널의 장착 버튼 headless 검증 재통과: 사용음 1회, 소모 및 미래 개방, 중복 호출 무시. 6초 영상 2.5초에 I3 합성, 전체 MP4 디코딩 통과. 게임/창/소리 장치 실행 없음. Java 변경 없이 음원만 교체했으므로 이전 전체 컴파일/4개 회귀 검증은 재실행하지 않음.

## I3 빠른 2회 시안 (2026-11-29)
- 사용자 요청으로 비교 시안만 제작. 게임은 I3 1회 적용 그대로 유지(음원 해시 불변 확인).
- 두 소리 시작 간격 160ms, 영상 2.50초/2.66초 재생. 원속도/전체 길이 유지, 잔향 겹침 허용, 기본 게인 0.60. 클리핑 없음 및 MP4 전체 디코딩 확인.
- 기존 실제 패널 headless 프레임 재사용과 오프라인 음원 합성. 게임 및 실제 소리 장치 실행 없음. 후보 보관: 복사본_artifacts/av-i3-double-preview. 2회 적용은 선택 대기.


## 부품 마찰음 재탐색 (2026-11-29)
- 사용자 피드백: I3 빠른 2회는 마우스 클릭처럼 들림. 두 번 시안 보류, 기계 부품 끼릭 소리로 재탐색. 현재 게임 적용 I3 1회는 후보 선택 전까지 유지.
- M1 mechanical1.wav / M2 mechanical2.wav / M3 squeakyclick2.wav: Mechanical Sounds, BMacZero (Brian MacIntosh), CC0 1.0, 상업 사용 가능·표기 의무 없음. https://opengameart.org/content/mechanical-sounds . 원본 페이지와 파일 보존.
- 제작자 mechanical/ratchet/scrape/squeak 분류에 기반한 청취 후보. 직접 청취 검증했다고 주장하지 않음. 고역 완화본(70Hz HP, 2.4kHz LP, peak -16dBFS/RMS -28dBFS 이하 감쇠)과 원본 제공. 전체 길이/속도 유지, 반복/분할/재배열 없음.
- 복사본_artifacts/av-mechanical-round4에 원본/편집본/출처 기록. 후보는 모두 승인 대기, 코드/게임 음원 변경 및 게임 실행 없음.

## 두 번 끼릭 원음 재검색 (2026-11-29)
- 사용자 조건: 끼릭끼릭 동작이 2번 들리는 효과음. 반복 합성 대신 원래 두 동작인 녹음 우선. 기존 M1~M3는 이 조건의 최종 후보로 확정하지 않음.
- 우선 R1: charcrone, Winding Noise - Music Box.mp3, 4.507초. 제작자가 태엽 감는 동작 두 번이라고 명시. https://freesound.org/people/charcrone/sounds/347035/ . CC0 1.0, 상업 이용/편집 가능, 표기 의무 없음. 추천 구간 전체(원래 두 동작 간격 유지). 부품 회전 장착용 우선 청취 후보.
- 비교 R2: tim.kahn, squeak_3.aif, 0.846초. 제작자가 두 번 삐걱임으로 명시. 실제 재질은 목재 바닥이며 금속 부품 녹음 아님. https://freesound.org/people/tim.kahn/sounds/18066/ . CC BY 4.0, 상업 이용 가능, 제목/제작자/출처/라이선스/수정 표기 필요. 추천 구간 전체.
- Ratchet Wrench Fast Multiple (Rudmer_Rotteveel, 591529, CC0)도 조사했으나 여러 동작 녹음으로 정확한 두 동작 구간 미확인, 최종 후보에서 제외.
- 공개 페이지 정보로 조건과 라이선스 확인. 파일 확보 요청은 HTTP 403으로 실패하여 청취/파형 검증/편집본 제작 미완료. 원본 페이지 청취 링크 제공. 두 번 동작 및 길이는 제작자 설명 기준이며 고음 강도는 미검증. 게임/음원/원본 폴더 변경 없음.

## R1 채팅 내 청취 파일 확보 시도 (2026-11-29)
- 사용자 요청: R1을 채팅에서 재생할 파일로 준비, 게임 미적용.
- 원본 페이지/공개 임베드/동일 CC0 배포 페이지(SFX Free fs-347035) 및 브라우저 접근 확인. 모두 HTTP 403 또는 HTTP 응답 실패로 음원 바이트를 확보하지 못함. 웹 검색으로 제목/제작자/라이선스만 재확인. 가짜 청취 파일이나 대체 음원 생성하지 않음.
- 상태: 파일 확보 대기. 게임 코드/음원은 변경 없음.


## 접근 가능한 R1 대체 후보 (2026-11-29)
- 사용자도 R1 원본 접근 불가하여 다른 소리 요청. R1 제외, 실제 파일 확보한 R3/R4를 제시. 모두 게임 미적용이며 기존 I3 1회 유지.
- Small ratchet by Joseph SARDIN / BigSoundBank, CC0 1.0, 상업 이용 및 편집 가능, 표기 의무 없음. https://bigsoundbank.com/small-ratchet-s0794.html . 공개 BWF WAV https://bigsoundbank.com/UPLOAD/bwf-en/0794.wav 확보 및 디코딩 확인.
- R3: 원본 2.15–3.65초(1.50초), 두 주요 래칫 동작. R4: 원본 13.10–14.20초(1.10초), 간격이 짧은 두 동작. 각각 하나의 연속 구간만 발췌. 복제/반복/배속/사이 간격 변경 없음. 파형 구간 확인이며 직접 청취했다고 주장하지 않음.
- 날카로운 고역 완화: 75Hz high-pass / 2.3kHz low-pass / 감쇠만 하는 gain / 가장자리 4ms fade. 가공 전 동일 구간도 비교 페이지에 포함. 편집본/원본/출처/변경 내역은 복사본_artifacts/av-mechanism-round6.
- JC Sounds Mechanical Pack Vol 1 (CC BY 4.0)도 다운로드해 조사했으나 짧은 태엽 단발음 위주라 이번 두 동작 후보에 채택하지 않음. 원본 보관만 함.
- 코드/적용 음원/불변 기준 JSON/원본 폴더 변경 및 게임 실행 없음.


## 파이프 회전 같은 끼릭 마찰음과 음량 수정 (2026-11-29)
- 사용자: R3/R4 모두 너무 작고 질감 불일치. 파이프를 돌리는 듯한 끼릭끼릭, 짧게 사용할 것이므로 극단적 고음만 피하고 적정 음량 허용. 앞선 강한 고역/음량 감쇠를 기본값으로 유지하지 않음.
- 실제 밸브 회전 원음 FreqMan squeaky valve.wav(CC BY 4.0), Gfx Sounds Turn valve(유료 Standard License) 조사했으나 공개 파일 접근 403. SFXMint faucet-10은 AI 생성 CC0이며 다운로드 429로 미확보. 세 소리는 채택/적용하지 않음.
- 실제 확보한 대체 질감 비교: Creaking metallic door, Joseph SARDIN, CC0 1.0 https://bigsoundbank.com/creaking-metallic-door-s0616.html . 실제 재질은 금속 문이며 파이프 녹음 아님을 명시.
- P1 원음 15.00–16.40초, P2 30.40–31.75초. 연속 마찰 두 구간을 파형으로 확인. 속도/음높이/사이 간격 변경 및 반복 합성 없음. 직접 청취 확인했다고 주장하지 않음.
- 가공: 원음 50%+4kHz 2차 low-pass 50% 혼합으로 완만한 고역 감쇠, RMS -18dBFS 목표/피크 -3dBFS 이내 게인 조절, 양끝4ms 페이드. 원음 발췌도 제공. 플레이어 기본 100%(이전60%와 구분). 게임 내 음량은 미확정.
- 복사본_artifacts/av-pipe-round7에 출처/원음/편집본/수치 기록. 모든 후보 승인 대기. 기존 I3 적용음과 코드/원본 폴더 변경 없음. 게임/소리 장치 실행 없음.


## 실제 밸브 원음 확보 (2026-11-29)
- 사용자: 문/힌지 대체 불가, 실제 파이프·밸브를 돌릴 때 끼릭끼릭 두 번 필요. 여기서 청취, 게임 미적용.
- 실제 샤워 밸브 녹음 squeaky valve 2.wav / FreqMan (Richard Frohlich), CC BY 4.0. https://freesound.org/people/FreqMan/sounds/31379/ . 제작자 설명은 물을 차단한 샤워 밸브 회전, SonyMD MZ-N707. 원본 페이지/미리보기 파일 접근 403으로 직접 다운로드 불가.
- 원음과 제작자/링크를 명시해 공개 배포한 https://dr-umbrus.itch.io/mechanical-wonders 의 배포 사본에서 valve 1, valve 2, valve 3 오디오를 확보. EXE/DLL은 추출/실행하지 않음. UnityPy는 데이터 읽기만, FMOD 출력 NOSOUND_NRT로 지정하여 무음 디코딩. 게임 및 실제 소리 장치 재생 없음.
- 출처 연결은 배포 페이지의 명시적 크레딧과 내부 clip 이름에 기반. Freesound 원본과 직접 바이트/파형 대조하지 못함. 배포자가 편집·압축한 발췌로 기록하며 원본 WAV인 것처럼 표시하지 않음. 원본 내 정확한 발췌 시각 미확인.
- V1=서로 다른 valve 1+2, V2=valve 1+3. 각 전체 발췌 원속도 유지, 사이 160ms 무음. RMS -18dBFS 목표/피크 -3dBFS 이내 게인, 가장자리4ms 페이드. EQ/피치/배속 변경 없음. 원래 연속 두 번 녹음이 아니라 두 실제 회전 발췌를 연결한 편집본임을 명시.
- 사용자 outputs에 WAV 두 개/내장형 청취 페이지/출처.txt. 원음·편집본·출처·검증 수치는 복사본_artifacts/av-real-valve-round8. 디코딩 및 클리핑 없음 확인, 직접 청취했다고 주장하지 않음. 게임 음원/코드/원본/불변 JSON 변경 없음. CC BY 4.0 상업 이용 가능, 채택 시 제목/제작자/원출처/라이선스/변경 표시 필수.


## V1 빠른 끼릭끼릭 편집 시안 (2026-11-29)
- 사용자 요청: V1을 잘라 빠른 두 동작으로 편집. V1 내 첫 회전 0.150–0.430초, 두 번째 회전의 상대 0.135–0.345초 중심 마찰 구간을 발췌. 사이 무음 160ms→50ms, 가장자리 5ms 페이드. 전체 약 1.158초→0.540초.
- 기존 V1 음량 유지, 배속/피치/EQ/추가 게인 변경 없음. 원본 V1 보존. 디코딩/길이/클리핑 없음 확인, 자동 청취 및 게임 실행 없음.
- FreqMan (Richard Frohlich), squeaky valve 2.wav, CC BY 4.0 및 공개 배포 사본 출처 유지. 파일/변경 구간/해시/크레딧은 복사본_artifacts/av-v1-fast. 사용자 outputs에 WAV 청취본과 출처.txt.
- 시안만 제작. 게임 코드 및 현재 적용 I3 음원 변경 없음. 승인 대기.


## V1 고음 완화 및 장착 화면 시안 (2026-11-29)
- 사용자 요청: 빠른 V1의 높은 음을 줄이고 음량 살짝 감소, 게임에 적용된 모습의 시안 먼저 확인. 실제 적용 파일은 유지하고 headless 실제 장착 패널+후보음 오프라인 영상으로 제공.
- 편집: 2.5kHz high shelf -5dB, 전체 gain -2dB. 길이 약0.540초/동작 간격/피치/속도 유지. 원본 빠른 V1 보존. 크레딧 FreqMan, squeaky valve 2.wav, CC BY 4.0 및 배포 사본 출처 유지.
- 실제 TimeTravelPanel 장착 버튼/DeviceActions/ItemUseHandler 성공 처리 재검증: 1회 사용음 이벤트, 부품 소모/미래 개방/중복 실행 무시 확인. 창/게임 Main/EXE 실행 없음. 6초 MP4 2.5초에 조정 후보를 합성. GameAudio 기본 SFX 0.60/개인음량100% 예시. 실시간 실행 녹화 아님.
- MP4 전체 디코딩/클리핑 없음 확인, 현재 item_use.wav SHA-256 불변 확인. 게임 소스/적용 음원/원본 폴더 변경 없음. 복사본_artifacts/av-v1-soft-preview에 편집본/영상/manifest/출처 기록, 승인 대기.


## 클릭 I3 1회 + 고음 완화 V1 시안 (2026-11-29)
- 사용자 요청: 처음 클릭 시 I3 한 번 + 직전 효과음으로 시안. 6초 영상의 실제 장착 버튼 클릭 2.50초에 I3 1회, 180ms 뒤 2.68초에 고음 완화 V1(약0.540초) 재생.
- I3 원속도 전체 유지, V1은 직전 승인 대기 편집본 그대로. 두 소리 잔향은 겹치며 강제 절단/배속/추가 EQ 없음. 두 음원에 GameAudio SFX 기본 게인0.60 적용, 개인음량100% 예시. 클리핑 없음 및 영상 전체 디코딩 확인.
- 직전 실제 패널 headless 영상 프레임 재사용, 오디오만 새 조합으로 합성. 게임 실행/오디오 장치 자동재생 없음. 실제 적용 item_use.wav SHA-256 불변 확인. 게임 코드/음원/원본 폴더 변경 없음.
- 복사본_artifacts/av-i3-v1-preview에 음원/영상/manifest/출처 기록. I3 Kenney CC0, V1 FreqMan CC BY4.0 출처 및 편집 내역 유지. 시안 승인 대기.


## 승인된 I3 + 고음 완화 V1 부품 장착음 적용 (2026-11-29)
- 사용자 최종 승인: 직전 영상의 I3 1회 → 180ms 뒤 고음 완화 빠른 V1 조합을 부품 장착음으로 적용. 이전 I3 단독 장착 적용 지시는 이 항목으로 대체.
- src/assets/audio/sfx/item_use.wav를 약0.720초 44.1kHz stereo PCM16 조합으로 교체. I3 전체 잔향과 V1 약0.540초 유지, 추가 편집/배속 없음. 영상용 0.60 게인을 파일에 중복 적용하지 않고 기존 GameAudio의 SFX0.60/개인 음량으로 처리하여 승인 시안 음량 유지.
- 기존 ItemUseHandler의 대체 부품/미래 핵심 부품 장착 성공 분기 item_use 호출 2곳 그대로 사용. 선택/취소/실패/시간 이동/초기 사고/퍼즐 성공/아이템 소모/저장/보상/일회 대사/Shift 로직 변경 없음. 소스 SHA-256 불변 확인.
- src/assets/audio/ITEM_USE_CREDITS.txt에 Kenney I3(CC0), FreqMan 밸브 녹음(CC BY4.0), 공개 배포 사본, 전체 편집 내역 및 표기 의무 갱신. 통합/배포 때 해당 크레딧 동반 필요.
- 파일 검증: WAV 디코딩/44100Hz/stereo/PCM16/클리핑 없음 확인. 적용 음원×기본게인0.60과 승인 WAV가 PCM16 양자화 오차 내 일치. 게임 실행/창/오디오 장치 재생 없음. 소스 변경이 없어 Java 회귀검증은 이번에 재실행하지 않음.
- 실제 변경 파일: 위 WAV, 크레딧, 본 문서. 이전 파일과 해시/검증 기록은 복사본_artifacts/av-approved-i3-v1. 불변 기준 JSON/원본 폴더/원본 artifacts/배포 파일 변경 없음.
- 원본 통합 의존: 기존 채팅의 17번 드래그 장착과 최종 핵심 부품 기능이 확정되면 성공 경로만 선택 결합. 복사본 버튼 장착 구현을 통째로 덮어쓰지 않음. 조합 파일 내부에 I3가 포함되므로 해당 장착 순간 I3 별도 중복 호출 금지.


## AV12/AV13 배경 움직임 영상 시안 (2026-11-29)
- 상태: 사용자 요청에 따른 추천 조합 영상 제작, 적용 승인 대기. 기준 TIME_ESCAPE-v151-20261129-av-split. 실제 추가 플레이 및 원본 기능 수정 후 증감 가능.
- 복사본의 현재 배경 PNG를 사용한 오프라인 합성 영상 각12초, 960x604(설명 영역 포함), 24fps. 실제 게임 실행 녹화나 최종 게임 렌더러 구현이 아님. 영상은 무음이며 사운드 동기화 검증 대상 아님.
- 공통: 광원 주변의 국소 밝기 변화. 과거: 서로 다른 램프 주기, 불꽃 중심의 작은 흔들림, 책상 위 빛 속 먼지. 미래: 청록색 조명/바닥 빛 변화, 기존 링 발광선을 따라 흐르는 빛, 일부 모니터 스캔. 현재: 실내 조명 변화만 비교, 기존 승인된 비/번개는 재제작하거나 합성하지 않음.
- 코어 중앙 구체의 추가 맥동/제거, 시계 추, 황동 장치 회전은 이번 시안 제외. 원본 코어 분리/시간 연결 복구와 장치 상태 확정 후 별도 연결. 정전 상태 조명 금지와 퍼즐/자료 열람 시 움직임 완화는 향후 구현 조건이며 이번 독립 영상에서 검증한 기능이 아님.
- 게임 Main/EXE/JFrame/오디오 장치 실행 없음. src 전체 파일 해시 전후 일치. 세 MP4 전체 디코딩 확인. 변경: 본 상태 문서와 별도 artifacts 시안만. 원본/분리 기준 JSON/게임 코드 및 적용 자산 변경 없음.
- 보관: 복사본_artifacts/av-background-motion-preview에 영상/생성 스크립트/manifest. 기존 채팅 최신 배경과 상태 처리 확인 후 연출 부분만 선택 결합, 자동 병합 없음.


## AV12/AV13 배경 움직임 가시성 강화 시안 2 (2026-11-29)
- 사용자 요청: 첫 시안의 움직임이 잘 보이지 않아 조명, 과거 먼지, 미래 링 빛을 더 눈에 띄게 조정. 적용 승인 대기, 기준 TIME_ESCAPE-v151-20261129-av-split.
- 세 시간대 광원 주변 밝기 변화 진폭 9→23(영상 합성 RGB 값 기준, 화면 밝기 퍼센트 아님). 광원별 완만한 주기 유지.
- 과거 먼지 반경 0.55~0.95→1.0~1.65px, 밝기 계수42→100, 이동3.5~6px/s, 개수24→28. 국소 입자만 강화, 불꽃 기존 시안 유지.
- 미래 링 이동 광점의 범위를 넓히고 밝기48→112, 한 바퀴8→6초. 기존 링의 포화된 청록색 위에서도 이동이 구분되도록 발광선의 기본 밝기를 국소적으로 소폭 낮추고 밝은 선두와 잔광을 합성. 중앙 구체/진행 상태 변화 없음. 모니터 스캔 기존 시안 유지.
- 현재는 조명 변화만 비교, 기존 비/번개 재현 제외. 각12초24fps 무음 오프라인 합성 영상. 실제 게임 실행/적용/오디오 재생 없음. src 전체 해시 전후 일치, MP4 전체 디코딩 통과. 첫 시안 보존.
- 변경 파일: 본 기록 및 별도 artifacts/av-background-motion-preview-v2의 영상/manifest/생성 스크립트만. 원본 폴더/기준 JSON/게임 적용 자산 불변. 원본 최신 배경, 정전, 코어 분리/연결 복구와 열람 상태 처리 확인 후 승인된 연출만 선택 결합.


## AV12/AV13 두 번째 배경 시안 승인 적용 (2026-11-29)
- 사용자 승인: 과거/미래/현재 두 번째 배경 연출을 복사본에 적용, 게임 실행 금지. 기준 TIME_ESCAPE-v151-20261129-av-split.
- BackgroundMotion.java 추가: 시안2의 국소 조명 진폭23, 램프별 주기, 과거 불꽃/먼지28개와 동일 난수 배치·속도·크기·밝기, 미래 링6초 회전/넓은 광점/잔광 및 모니터 스캔을 Java2D로 연결. 중앙 구체/시계 추/장치 회전은 추가하지 않음. 새 오디오 없음.
- GameScenePanel.java: 기존 배경 위, 날씨와 Shift 강조 아래에 효과 합성. 기존 날씨 타이머와 독립된 약24fps 타이머. 실제 표시 중이며 입력 차단되지 않은 경우만 시간 진행. 숨김/입력 차단/패널 제거 시 정지, 제거 시 캐시 해제. 현재의 lightLevel을 효과에 적용하여 정전0에서는 완전히 끄고 복구 밝기를 따름. 기존 LabWindowWeather, 전력 복구 함수, Shift/클릭 좌표/진행/저장/보상/소모/사운드 파일 불변.
- 합성 해상도960x540의 투명 변화층만 확대하며 원본 고해상도 배경 자체는 유지. Python 시안과 같은 효과 파라미터, Java/Python 이미지 보간 및 알파 양자화 차이가 있어 픽셀 단위 완전 동일 영상이라고 주장하지 않음. 별도 메뉴/노트 열람이 inputBlocked를 사용하지 않는 경우에는 이 차단 조건만으로 자동 정지되지 않으며, 원본 UI 통합 때 필요 시 시각 전용 일시정지 연결 검토.
- 검증: Java 소스148개 컴파일 성공. VerifyBackgroundMotion19, VerifyLabWeather72 12, VerifySceneStability45, VerifyLighting441, VerifyShiftContrast14 = 총531개 검사 통과. headless 이미지로 정전, 시간대 변화, 캐시, 표시되지 않는 패널과 입력 차단 정지, 기존 날씨, 전력 복구,5개 화면 비율,Shift 유지 확인. 과거 오프스크린 평균 렌더17.38ms 측정은 참고값이며 실제 실행 성능 검증은 아님.
- Game Main/EXE/JFrame/오디오 장치 실행 없음. 게임 src 변경은 위 두 Java만 해시 비교 확인, 기존 모든 자산 불변. test/VerifyBackgroundMotion.java와 본 기록 추가. 별도 artifacts/av-background-applied-v2에 원본 GameScenePanel 백업, 적용 코드, 검증 이미지와 changes.json 보관. 분리 기준 JSON/원본 폴더/원본 artifacts/배포물 미변경.
- 원본 통합: 최신 GameScenePanel의 타이머/장면 수명/입력 차단 변경을 보존하고 효과 호출과 보조 클래스를 선택 결합. 최신 배경 위치, 코어 분리/시간 연결 복구 상태는 기존 채팅의 확정 구현과 대조. 복사본 전체 덮어쓰기/자동 병합/푸시/패키징 금지 유지.


## 기존 채팅 재개용 인계 자료 준비 (2026-11-29)
- 사용자 요청에 따라 AV_HANDOFF_20261129.md 작성 및 승인 파일10개, 기준과 일치하는 이전 소스4개, 선택 결합용 diff/해시, 최종 시안5개를 묶음.
- 최종 승인 상태를 이 문서 머리말에 반영. 나머지 과거 기록은 이력으로 유지. 후보/폐기/기능 대기와 적용 완료를 인계서에서 분리.
- 분리 기준426개 중 차이는 기존 Java4개와 기존 docs/README.md 차이. 후자는 이 채팅 수정 대상이 아니므로 통합 대상 제외. 원본 최신 상태는 조회/비교하지 않았고 자동 결합/푸시/배포/게임 실행 없음.
- 후속: 원본 최신16~21/아이템 그림 상태 확인, 승인 AV 선택 결합, 회귀 검증 후 엔딩/이어하기 연출 필요성 구상. 최종 통합 조건과 라이선스는 인계서 참조.
