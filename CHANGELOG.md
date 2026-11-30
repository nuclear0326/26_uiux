## v176 최종 배포 (2026-11-30)

- 과거 벽시계 전체를 제한 확대 보호 범위에 추가. 기존 클릭 영역과 현재/미래 구도 유지. [검증](docs/SAFE_SCENE_ZOOM.md).

- 실행 파일, 제품명, 창 제목을 TIME_ESCAPE로 설정. 기존 시연 저장소 4개와 백업 유지. 게임 실행 없이 컴파일, 확대 보호 28755개, 저장소 불러오기 135개와 진행/저장 428개 검증 통과.

## v175 (2026-11-30)

- 화면을 채우되 전체 오브젝트가 잘리기 전에 멈추는 제한 확대 적용. 필요할 때 중심을 조정하고 최소 여백 유지.
- 배경, 클릭, 강조, 비/조명, 첫 장치 고장 연출에 동일 좌표 적용. [설계와 검증](docs/SAFE_SCENE_ZOOM.md).

- 시연용 저장소 4개와 백업을 그대로 포함한 Windows EXE/ZIP 제작. 저장 파일 동일성, 이동 경로 불러오기 135개 및 진행/저장 428개 비실행 검사 통과.

## v174 (2026-11-30)

- 마지막 파동 동기화의 주기와 위상 허용 오차를 ±1.0%에서 ±1.5%로 확대.
- 연동 조절, 650ms 안정화, 배경과 소리, 완료 처리와 자동저장 유지.
- 322개 Java 소스 컴파일 및 관련 비실행 검증 5/5 통과. [검증](docs/ENDING_TOLERANCE_V174.md).

## v173 (2026-11-30)

- Esc 반복 입력의 메뉴 깜빡임과 Ctrl 조합에서 Shift 해제 누락 수정.
- 연구실 전체가 보이도록 비율 유지 fit 배치 적용. 클릭/강조/첫 고장 연출의 좌표계 일치.
- 일반 Tab 버튼 이동과 버튼 Space 실행 차단. 명시적인 대화와 퍼즐 조작은 유지.
- 322개 Java 소스 컴파일 및 관련 비실행 검증 15/15 통과. [수정과 검증](docs/INPUT_VIEWPORT_V173.md).

## v172 (2026-11-30)

- 아이템, 목표, 연구 자료와 안내 321개 항목을 `src/assets/text/messages.txt`로 외부화.
- 대사를 같은 폴더의 `dialogue.txt`로 이동. 배포본 `app/text`를 수정한 뒤 재시작하면 재컴파일 없이 반영.
- 누락과 형식 오류는 번들 문구로 복구. 진행 ID, 조건, 보상, 소비, 저장과 일회 대사 플래그 유지.
- [편집 안내](src/assets/text/README.md), [구현과 검증](docs/TEXT_EDITING_V172.md).

## v171 (2026-11-30)

- 왼쪽 아래 설명창과 숨김 타이머 제거. 조사 결과는 연구 기록, 자료와 조건 안내는 대화창에 통합.
- 장문 자료 페이지 분할, 연구 기록의 너비 추적과 긴 문장 높이 조정. 기존 대화와 전환 중 안내 중복 표시 방지.
- 현재 목표를 다음 행동 하나로 통일. 응급 수리, USB 재사용, 재료 소모와 실제 서랍 위치 설명을 수정.
- 기존 진행 조건, 보상, 저장, 일회 대사 ID와 음악 미사용 정책 유지.
- [변경 범위와 비실행 검증](docs/TEXT_GUIDANCE_V171.md)

## v170 (2026-11-30)

- 파동 소리 식별을 방해하는 F1 배경음악 연결과 음원 제거. 별도 음악 미사용 결정.
- 기존 환경음, 주파수 조절음, END1과 엔딩/저장 경로 유지.

## v169 (2026-11-30)

- F1 Floating Cities를 마지막 동기화와 엔딩에만 연결. 기본 진폭 50%, 기존 효과음과 저장 유지.
- 취소/메인 복귀 음악 정리, 배포 크레딧 포함, 가상 오디오 검증 추가.

## v168 (2026-11-30)

- 과거에서는 선행 조건을 충족한 오브젝트만 Shift 강조. 아직 사용할 수 없는 대상의 밝기 유지 제거. 현재와 미래의 기존 정책 유지.
- 과거 연구 메모의 클릭/강조 영역을 기울어진 책 표지와 책등 윤곽으로 변경.
- [원인과 검증](docs/PAST_HINTS_V168.md)

## v167 (2026-11-30)

- 연구 기록과 보관함 전체 재생성 제거. 같은 행은 유지하고 표시 내용과 구성 변경만 반영.
- 아이템 확인 점만 별도 갱신. 저장 불러오기 시 최신 상태 사용, 같은 크기에서 반복 폰트/크기/테두리 설정 방지.
- 기존 디자인, 페이지 넘김, 아이템 획득/소모와 확인 상태 저장 유지.
- [구현 범위와 검증](docs/NOTEBOOK_REFRESH_V167.md)

## v166 (2026-11-29)

- 네 배경 효과의 화면 갱신 요청을 실제 그리기 전까지 하나로 통합. 각 타이머, 시간 계산, 음원 시점과 입력 즉시 갱신은 유지.
- 화면 숨김과 분리 시 대기 상태를 초기화하고 마지막 페이드 프레임을 유지.
- [구현 범위와 비실행 검증](docs/REPAINT_COALESCING_V166.md)

## v165 (2026-11-29)

- 미사용 BACK, 옛 lightStarted, 표시하지 않는 progress 라벨과 stageText 정리.
- 세 시간대 고정 조명과 링 데이터는 첫 창 이후 전용 스레드에서 한 번 준비하고 재방문 시 공유.
- 기존 효과 계산식, 타이머, 오디오와 저장 및 진행 경로 유지.
- Java 309개 컴파일, 비실행 검사 97/97와 별도 조명 검사 441개 통과. 46개 프레임 픽셀 동일, 게임 및 실제 오디오 실행 없음.
- [구현 범위와 검증](docs/BACKGROUND_PREPARATION_V165.md)

## v164 (2026-11-29)

- 미사용 이미지 2개와 옛 수리음 1개를 design/archive로 이동하여 배포에서 제외.
- 테스트 전용 호환 모델과 옛 엔딩 창을 test로 분리. 미호출 private 함수 2개 제거.
- 안내창 3종의 공통 처리 상속, 모듈 이미지 공유, 역할별 크기 제한 폰트 캐시 적용.
- 게임 기능, 디자인, 진행 및 저장, 승인된 전력 복구/이동/엔딩 소리는 유지.
- Java 306개 컴파일, 비실행 검증 96/96 통과. 화면 10장 전후 픽셀 동일. 배포 JAR 약 5.05MB 감소. 게임/실제 오디오 실행 없음.
- [분석과 검증 기록](docs/CLEANUP_OPTIMIZATION_V164.md)

## v163 (2026-11-29)

- 전력 복구에 기존 형광등 원본 4초 음원을 그대로 연결. 속도/음색/볼륨 편집 없이 원본 PCM 유지, 사용자 전체/효과음 설정은 적용.
- 승인 시안 02의 밝기 곡선을 미리 저장하고 실제 오디오 시계에 맞춰 깜빡임과 점등 진행. 장치 오류/준비 지연에는 화면 시간 계산으로 완료.
- 기존 퍼즐 완료/보상/자동저장 경로 유지. 저장 복원/재방문에는 연출 재생 안 함. 숨김/종료 시 소리 취소.
- Java 303개 컴파일, 전체 비실행 검증 95/95와 별도 밝기 검사 441개 통과. 원본 PCM/승인 곡선 동일성 및 EXE/ZIP 무결성 확인. 게임과 실제 오디오 실행 없음.
- [적용 범위와 비실행 검증](docs/POWER_RESTORATION_V163.md)

## v162 (2026-11-29)

- 실제 시간 이동에 승인된 T1 + 기존 이동음 근접 혼합 및 동일한 2.85초 공통 연출 적용. 첫 방문/재방문 구분 없음.
- 0.9초 암전 전환, 1.65초 도착 선명화. 화면 크기와 구도 유지, 중복 입력 차단과 취소 정리.
- 기존 이동 조건/보상/소비/저장 형식 유지. 자동저장과 일회 대사 기록은 연출 성공 여부와 독립적으로 처리.
- Java 300개 컴파일, 전체 비실행 회귀 93/93 통과. 승인 시안과 실제 Java 렌더링/PCM 비교 통과. 게임과 실제 오디오는 실행하지 않음.
- [구현, 음원 크레딧과 비실행 검증](docs/COMMON_TRAVEL_V162.md)

## v161 (2026-11-29)

- 이어하기 저장소 선택 후 준비가 끝나면 0.2초 페이드 아웃, 저장된 화면 0.4초 페이드 인.
- 정전과 시간대 유지, 완전한 검은 화면에서만 복원, 전환 중 중복 요청/입력 차단과 취소 정리.
- 긴 시작 연출은 재사용하지 않으며 새 게임과 인게임 불러오기, 기존 저장/보상/대사/오디오 유지.
- Java 297개 컴파일 및 관련 headless 검증 9개 통과. 게임과 실제 오디오 장치는 실행하지 않음.

## v160 (2026-11-29)

- 동기화의 배경 스냅샷을 대사와 엔딩에서 공유해 상단 바/확대율 변경으로 인한 화면 흔들림 제거.
- 엔딩 1초 페이드 인. X/Esc 닫기 제거, 확인 후 0.7초 암전과 0.15초 유지, 메인 화면 0.9초 페이드 인.
- 같은 메인 창의 덮개에서 전환하며 기존 완료/소비/자동저장/일회 대사/주파수음/END1 유지.
- [비실행 검증과 동작](docs/ENDING_TRANSITION_V160.md)

## v159 (2026-11-29)

- 조절값에 따른 연속 주파수 동기화음, 120ms 뒤 END1 안정화음 적용. 기존 엔딩 끼릭 소리 제거.
- 오디오 준비/합성/출력은 별도 작업. 전체 음량과 효과음 설정 적용, 취소/포커스/종료 처리.
- 일반 장착음과 기존 완료, 부품 소비, 자동저장, 불러오기 및 일회 대사 유지.
- 게임/창/오디오 장치 실행 없이 Java 293개 컴파일, 전체 회귀 89/89 및 PCM 음원 25개 검증. EXE/ZIP 패키징과 무결성 검사 완료.
- [상세 및 검증](docs/ENDING_AUDIO_V159.md)

## v158 (2026-11-29)

- v151 불변 분리 기준, 최신 v157 원본, 연출 복사본을 비교해 승인된 변경만 통합. 복사본은 유지합니다.
- 연구노트 B4, 메뉴 E2/E3, 성공 장착 I3+V1, 세 시간대 조명/과거 불꽃과 먼지/미래 링과 모니터 스캔 적용.
- 최신 드래그 장착과 최종 핵심 부품 완료 경로에 성공음 1회 연결. 기존 진행/보상/소비/저장/대사/음량/Shift 유지.
- Java 289개 컴파일 및 JAR 빌드. 전체 86/87 후 승인 조명층을 반영한 기존 배경 검사를 수정/재검증하여 최종 87/87 통과. 실제 게임/창/오디오 장치 실행 없음.
- EXE/ZIP은 이번에 새로 배포하지 않음. [통합/크레딧/검증](docs/AV_INTEGRATION_V158.md), [후속 제안](docs/av/NEXT_EFFECTS_V158.md).

## v157 (2026-11-29)

- 승인된 엔딩 화면과 하단 문구 2번 적용. 세 기록 좌표와 확장된 시간선을 표시합니다.
- 확인/X는 안내만 닫으며 기존 완료/자동저장을 유지합니다.
- 게임 실행 없이 Java 286개 소스 컴파일, 전체 85/85 검증 통과.
- [상세](docs/ENDING_SCREEN_V157.md)

## v156 (2026-11-29)

- 최종 시간 동기화 상단 가림과 TIME ESCAPE/최종 장치 문구 제거.
- 주기와 위상 허용 오차 ±1.0%, 기존 연동 규칙과 완료/자동저장 유지.
- 게임 실행 없이 Java 286개 소스 컴파일, 전체 회귀 검증 85/85 통과.
- [상세](docs/ENDING_SYNC_V156.md)

## v155 (2026-11-29)

- 미래 핵심 부품 결합을 승인된 5×5 배치로 변경. 기존 금속/구리 디자인과 연결 규칙 유지.
- 완료 확인 후 재료 소비, 보상과 자동저장, 기존 저장 호환 유지.
- 게임 실행 없이 Java 286개 소스 컴파일, 전체 회귀 검증 85/85 통과.
- [상세](docs/FUTURE_ASSEMBLY_V155.md)

## v154 (2026-11-29)

- 코어 안전 분리의 안정화 모듈과 정비 도면 개선. 코어를 위로 끌어 들어 올리는 방식 적용.
- 기존 잠금 순서와 보상, 자동/수동 저장 및 이전 저장 호환 유지.
- 게임 실행 없이 286개 Java 소스 컴파일, 전체 회귀 검증 85/85 통과.
- [상세](docs/CORE_SEPARATION_V154.md)

## v153 (2026-11-29)

- 연구 노트에서 조정된 대체 부품을 드래그해 장치에 장착. 취소 시 소모하지 않음.
- 기존 클릭 사용, 진행 조건, 완료 대사와 자동저장 및 저장 형식 유지.
- 게임 실행 없이 284개 Java 소스 컴파일, 전체 85/85 회귀 검증 통과.
- [상세](docs/ITEM_DRAG_V153.md)

## v152 (2026-11-29)

- 정밀 조정대 수리를 누출 진단, 패킹 드래그 장착 및 재가압 검증으로 변경.
- 기존 보상/저장/진행 조건과 후속 정밀 조정의 규칙/디자인 유지.
- 게임 실행 없이 281개 Java 소스 컴파일, 전체 84/84 회귀 검증.
- [상세](docs/PRECISION_LEAK_V152.md)

# v151

- 과거 배경의 입자감과 재질 경계 정리. 보정본을 3840×2160으로 보간해 배포하며 네이티브 4K 생성본은 아닙니다.
- 정밀 조정대가 포함된 배경을 직접 읽도록 변경하고 이전 중복 합성을 제거했습니다.
- 기존 1920×1080 논리 좌표, 클릭/Shift 영역과 조명 처리, 진행/저장 데이터 유지.
- 이전 정밀 조정대 합성 원본은 design/backgrounds/v150에 보관하며 배포에 포함하지 않습니다.

- Java 소스 280개 컴파일 및 전체 검증 84/84 통과. 게임/EXE 실행 없음.

# v150

- 벽시계의 정상 실험 기록 보관 설정과 10시 시작/10분 후 정상 신호 단서 추가.
- 퍼즐 내부 연구 일지 보기, 입력 차단 및 바늘 위치 복원. 기존 목표 10시 10분 유지.
- 정상 수신 소요 시간 3.4초와 미래 수신부 단서 유지. PZ023 완료 일회 대사와 기존 저장 연계.

# v149

- 중앙 고정선 유지, 걸쇠별 홈 위치 차등 적용. 동일 길이 몸체가 서로 다른 높이에서 고정됩니다.
- 드래그 판정을 실제 몸체에 맞추고 레일 이동 한계 적용. 보상 및 저장 유지.
- Java 소스 276개 컴파일 및 관련 검증 7/7 통과. 게임 실행 없음.

# v148

- 잠긴 보관함 클릭/강조 영역을 작업대 왼쪽 최상단 서랍 앞면으로 재지정. 퍼즐, 진행 조건, 보상 및 저장 변경 없음.
- 실제 패널의 창 없는 입력/강조 검증과 적용 이미지 제공.

# v147 / 2026-11-29

- USB/기록 7종의 마지막 사용이 끝나면 보관함 하단 사용 완료 자료로 분류. 접기/펼치기와 기록/도면 다시 열람 지원.
- 자료는 실제 소모하지 않으며 기존 완료/아이템/미확인 상태로 분류를 계산. 저장 형식과 재료 소모 유지.
- 목록 펼치기는 확인 처리하지 않음. 자료를 가리키거나 열면 해당 빨간 점만 제거하고 기존 저장 경로 사용.
- 사용 완료 자료 열람은 퍼즐/보상/완료 처리를 호출하지 않으며 새 게임/다른 저장 로드 시 이전 열람 화면을 초기화.
- [분류 기준과 적용 범위](docs/INVENTORY_ARCHIVE_V147.md). 아이템 그림 자체의 교체는 후속 작업.

# v146 / 2026-11-29

- 확정한 책장 중심 시안 적용: 전체 폭의 두 책장, 촘촘한 책 배치, 하단 안내와 버튼.
- 양쪽 장식 책은 그리기 전용으로 고정. 가운데 4칸/5권만 상호작용하며 장식 영역에 놓으면 원래 배치 유지.
- 기존 책등 이미지/역할별 폰트 재사용. 장식 배경은 크기가 바뀔 때만 생성해 재사용.
- 메모 선행 조건, 책 이동/교환, 정답과 완료 확인, 기록일지 보상과 자동저장, 기존 저장 형식 유지.
- 게임 창 실행 없이 실제 패널 입력/이미지와 회귀 검증. [적용 범위](docs/BOOKSHELF_DESIGN_V146.md).

# v145 / 2026-11-29

- 연구 메모를 중앙 종이 화면으로 표시하고, 최초 열람 저장 후 연구 서가 개방. 방/퍼즐에서 같은 단서 문구 사용.
- 책을 드래그해 꽂기, 자리 교환, 작업대로 꺼내기, 바깥 놓기 취소. 클릭/키보드 보조 조작 유지.
- 기존 책등 질감 유지, 폭과 간격 정리, 하단 목표/조작/메모 보기/버튼 배치.
- 메모 재열람 시 배치 유지. 완성 후 복원 확인 시에만 기존 기록일지 보상/자동저장. 완료된 기존 저장은 재풀이 없음.

# v144 / 2026-11-29

- 직접 플레이 수정 1~9: 즉시 드래그, 전체 음량 및 기존 설정 호환, 시작 연출 체크 문구.
- 설정/도움말/공통 메뉴 크기 대응, 노트 본문 통일, 하단 알림 확대.
- 배선 창/칸 확대, 선 중간 더블클릭 시 해당 칸까지 유지하고 이후만 제거. 쉬움/어려움 보상 시점 유지.
- 기록 자료는 정상 작동 6단계만 표시. 사고 로그 대조 퍼즐과 완료/보상/저장 유지.
- 10~21번은 후속 작업. [작업 목록](docs/PLAYTEST_REVISION_20261129.md). 게임을 실행하지 않고 검증.

# v143 / 2026-11-29

- 사용자가 직접 수정한 대사를 기준으로 13개 장면을 서술형으로 정리. 완료된 사실, 관측에 따른 추정, 아직 수행하지 않은 행동의 예상 결과를 구분.
- 현재 안전 출력 80과 전 시간대 안정 운용 요구 출력 100을 구별. 좌표/부품 보정 후 특정 좌표로 제한 이동할 수 있을 것이라는 설명을 진단 화면과 보정 기록에 반영.
- 모듈 교체만으로 장치가 완전히 정상화된다고 단정하던 문구 수정. 관련 보고서와 완료 알림의 표현도 일치시킴.
- 장면 ID/29페이지/표시 시점, 일회 재생 저장, 퍼즐 규칙/보상/소비/이동 조건 유지. 게임 창 없이 검증.

# v142 / 2026-11-29

- 검토 승인한 13개 장면 29페이지를 외부 대사 파일에 적용. 최초 시대 도착, 연구 기록 열람, 설계도/진단/좌표 복원, 실제 부품 장착, 시간 연결과 엔딩에 연결.
- StoryProgress는 기존 schema 2 flags에 대사 표시 기록만 추가합니다. 완료/보상/아이템 소비/방 조건은 변경하지 않습니다.
- 표시 기록을 기존 완료 또는 이동 자동저장에 함께 저장하며, 불러오기와 반복 방문은 재생하지 않습니다. 새 게임에서 기록 초기화.
- 기록 없는 이전 저장은 이미 완료한 사건과 이미 열린 시대의 도착 대사를 소급 재생하지 않습니다. 기존 아이템/미확인/방/완료 기록은 유지합니다.
- 엔딩 완료 저장 → 기존 장면 고정 → 마지막 대사 → 기존 엔딩 안내창 순서. 중간 불러오기/종료 시 이전 화면의 예약 대사와 후속 안내 취소.
- 미래 이동의 출력 근거 보강은 별도 검토이며, 승인된 대사 외의 수치/기믹/규칙은 변경하지 않습니다.

# v141 / 2026-11-29

- 사고 분석과 모듈 조립 안내를 승인한 응급 수리 시나리오에 맞춤.
- 두 퍼즐 최종 완료 후 기존 대사창으로 결과와 독백 표시. 대사는 assets/dialogue/ko.txt의 repair.analysis, repair.module에서 관리.
- 연구 노트 목표, 사고 분석 보고서와 응급 수리된 장치 설명 갱신. 미래 개방 이후 장치는 기존 설명 유지.
- 기존 선행 조건, 보상/소비, 저장 형식 유지. 완료 후 한 번 갱신/자동저장하며 불러오기에는 대사 재생 없음.
- 관련 headless 검증 10/10 통과. 두 화면 크기의 대사/연구 노트/보관함 렌더링 확인. 게임 창 실행 없음.

# v140 / 2026-11-29

- 승인된 연구 노트 목표 문구 적용: 현재 복귀 후 전력 복구와 장치 수리, 과거 서류 보관함의 코어 설계도 조각 확보를 간결하게 안내.
- 연구 기록의 자동 줄바꿈을 공백 기준으로 보완해 한글 단어 중간 끊김을 방지. 폰트, 종이 질감, 크기와 페이지 넘김 유지.
- 진행 조건, 아이템 지급/소비, 저장 형식과 v139 호환 처리 유지. 게임 창 없이 검증 후 Windows EXE/ZIP 배포.

# v139 / 2026-11-29

- 옛 과거 오이동 저장의 실패 상태를 현재 흐름에 연결. 기존 완료 ID, 아이템, 위치와 열린 방을 유지하며 현재 복귀와 정상 수리 허용.
- 시계 완료 여부만으로 코어 설계도 연구를 건너뛰던 목표 안내 수정. 진단과 안전 분리에 필요한 자료를 먼저 안내.
- 실제 장치 이동, 전체 진행, 아이템 소비, 반복 복원과 디스크 저장 검증 추가. 게임 창 실행 없이 검증 및 Windows EXE/ZIP 배포.
- [변경 및 검증 안내](docs/PROGRESS_COMPATIBILITY_V139.md)

# v138 / 2026-11-29

- 시간 연결 복구 PZ031 추가: 주소칩 드래그, 점유 슬롯 교환, 설계도 열람, 전체 연결 검사.
- 핵심 부품 결합 다음, 최종 파동 동기화 이전에 연결. 아이템 추가 지급이나 소비 없이 완료 상태 자동저장.
- 기존 최종 완료 저장은 새 퍼즐을 다시 요구하지 않으며, 결합까지 완료한 저장은 새 퍼즐부터 이어갑니다.
- 게임 창 실행 없이 실제 패널 입력과 저장 재로드 검증 및 GIF 생성.

# v137 / 2026-11-29

- 안정화 부품 이름표 제거, 낡은 금속 질감과 장착 홈 음영 적용. 연결/완료/저장 동작 유지.

- 가로형 정비 트레이 코어 안전 분리 PZ030 추가. 부품 연결, 잠금쇠 드래그, 최종 추출까지 완료해야 보상과 자동저장.
- 새 진행의 임시 출력 퍼즐을 교체하고 기존 코어 획득 저장은 그대로 이어가기.
- 게임 실행 없이 실제 패널 입력으로 동작 GIF 생성.

# v136 / 2026-11-29

- 승인한 치수선 및 다중 파형 드래그 장치 진단을 현재 재방문 PC와 USB에 연결.
- 같은 보정 수치에 같은 거리 적용, 초록색 일치 표시와 결과 안내 유지.
- 보정 기록 획득, 좌표 보정 개방, 공통 자동저장 및 기존 저장 호환.
- 게임 실행 없이 입력/저장 검증과 실제 패널 화면 생성. EXE 재배포는 이번 요청 범위에서 제외.

# v135 / 2026-11-29

- 과거 정밀 조정대 오브젝트와 수리 퍼즐 추가.
- 수리 후 같은 오브젝트에서 부품 정밀 조정 개방, 완료 시에만 부품 변환.
- 공통 완료/자동저장, 미확인 상태, 기존 수리 완료 저장 호환 유지.
- 조정대 뒤 판 제거, 황동/철제 질감과 기존 역할별 폰트 유지.

# v134 과거 에너지 코어 설계도 복원 (2026-11-29)

- 승인한 낡은 종이 도면을 기존 공통 드래그 패널에 적용했습니다. 9개 조각의 이동, 재배치와 교환을 지원합니다.
- PZ032 다음 PZ027을 추가했습니다. 복원 확인 성공 시에만 조각 묶음을 소비하고 완성 설계도를 지급합니다. 공통 완료 및 자동저장을 사용합니다.
- 취소와 오배치는 재료를 유지합니다. 기존 현재 설계도 퍼즐과 저장 형식은 유지합니다. [상세](docs/CORE_BLUEPRINT_V134.md).
- 과거 코어 도면과 현재 장치 도면의 글자 깨짐을 수정했습니다. 도면을 3배 해상도로 그리고 고품질 축소를 적용했으며, 작은 문구를 키우고 조각 경계와 겹치는 위치를 조정했습니다.

# v133 과거 연구 보관함 (2026-11-29)

- 연구 기록일지를 읽은 뒤 작업대 아래 보관함에서 걸쇠 5개를 드래그해 고정합니다. 모두 고정한 뒤 보관함 열기를 눌러 완료합니다.
- 코어 설계도 조각 묶음, 완료 상태와 아이템 미확인 표시를 공통 보상 및 자동저장 경로로 저장합니다. 취소와 중복 완료는 보상을 지급하지 않습니다.
- 기존 재방문 진행 변경을 함께 배포합니다. 다음 코어 설계도 복원은 후속 구현이며 조각은 유지됩니다. [구현 및 검증](docs/ARCHIVE_LOCK_V133.md).

## v133에 포함된 재방문 진행 순서 (2026-11-29)

설계도 복원과 시간 좌표 보정을 현재 재방문으로 이동했습니다. 초기 모듈 조립 후 과거를 개방하고, 과거 기록과 연구 보관함 → 현재 시계와 설계도/좌표 → 과거 부품 장착 후 미래로 이어집니다. 기존 디자인과 저장 ID를 유지합니다. [현재 적용 범위](docs/PROGRESSION.md).

# v132 주기와 위상 연동 (2026-11-29)

- 승인한 시안대로 주기 변화의 -40%를 위상에, 위상 변화의 +55%를 주기에 반영합니다.
- 연동되는 조절기를 파란 테두리와 연동 표시로 안내합니다.
- 두 값의 오차가 각각 0.006 이내이며 조절기를 놓은 상태가 0.65초 유지되면 완료합니다. 완료 순간 정확한 값으로 고정합니다.
- 기존 미래 배경 흐림과 선명도 계산, 엔딩 전환, 아이템 소비와 자동저장 및 저장 형식을 유지합니다.
- [적용 내용](docs/ENDING_WAVE_V130.md)

# v131 미래 배경 선명도 조정 (2026-11-29)

- 초반 미래 배경 비중을 12%로 낮추고 흐림을 추가했습니다.
- 주기와 위상의 일치도를 함께 반영해 선명도를 높이며, 한 조절기만 일치하면 초기 흐림을 유지합니다.
- 흐린 배경은 화면 크기에 맞춰 한 번 생성한 뒤 재사용합니다.
- 기존 완료 판정, 아이템 소비, 엔딩과 자동저장 경로 및 저장 형식을 유지합니다.
- [적용 내용](docs/ENDING_WAVE_V130.md)

# v130 파동 동기화 엔딩 (2026-11-29)

- 마지막 퍼즐을 주기와 위상 슬라이더를 조절하는 전체 화면 방식으로 변경했습니다.
- 시작 배경은 과거, 현재, 미래를 각각 1/3 비중으로 합성합니다. 동기화할수록 잔상과 움직임이 줄고 미래 연구실 하나로 안정됩니다.
- 두 조절기를 맞춘 후 놓고 0.65초 유지하면 완료됩니다. 완료 후 3초에 기존 엔딩 안내가 나옵니다.
- PZ026과 기존 완료, 아이템 소비, 자동저장, 저장 호환 경로를 유지합니다. 효과음과 추가 이펙트는 없습니다.
- [적용 내용과 검증](docs/ENDING_WAVE_V130.md)

# v129 실제 세 시간대 잔상 (2026-11-29)

- 마지막 퍼즐의 고정 배경 위에 실제 과거, 현재, 미래 이미지를 각각 움직이고 투명도를 바꾸어 겹칩니다.
- 정렬과 클릭 후에도 세 이미지를 유지하며, 위치와 투명도를 함께 고정합니다. 기존 엔딩 및 저장 처리를 유지합니다.
- 신규 효과음과 추가 이펙트는 없습니다. [적용 및 검증](docs/ENDING_ECHO_V129.md)

# v128 전체 화면 엔딩 퍼즐 (2026-11-29)

- PZ026을 기존 게임 창의 전체 영역에서 진행하도록 변경했습니다. 승인된 세 시간대 합성 배경의 잔상을 움직이고, 겹치는 순간 클릭하면 고정합니다.
- 고정 즉시 PZ026, ACT_INSTALL, ACT_ESCAPE를 함께 완료하고 기존 자동저장 경로를 한 번 호출합니다. 3초 정지 후 기존 엔딩 안내를 표시합니다.
- 별도 퍼즐 창, 삽입 버튼과 기존 잔상 보드는 제거했습니다. 효과음과 추가 이펙트는 추가하지 않았습니다.
- 이전 저장 파일의 최종 연결 경로는 유지합니다. [구현 및 검증](docs/ENDING_ECHO_V128.md)

# v127 7x7 핵심 부품 결합 (2026-11-28)

- 두 화살표를 돌리던 PZ025를 49개 기계 모듈의 클릭 회전 퍼즐로 확장했습니다. 금속 하우징과 구리 접점, 하단 안내와 버튼을 적용했습니다.
- 이웃 접점의 일치, 외곽 접점 닫힘, 전체 모듈의 연결을 검사합니다. 완성 연결망을 회전시켜 풀 수 있는 배치를 구성합니다.
- 기존 부품 소비, CORE_ASSEMBLY 보상, 다음 단계 개방과 자동저장 및 저장 형식은 유지합니다. [구현과 검증](docs/FUTURE_ASSEMBLY_V127.md)

# v126 미래 사다리 (2026-11-28)

- 파란 상시 발광선을 금속 레일로 바꾸고, 코어 낙하를 누르면 짧은 파란 에너지가 연결 경로를 따라 이동합니다.
- 제거할 수 없는 볼트형 고정 사다리 8개와 4개의 편집 가능한 줄을 적용했습니다. 아래 + 버튼 대신 빈 줄을 직접 클릭해 배치합니다.
- 설명과 버튼을 하단에 모으고 낙하 도중 편집, 중복 낙하와 늦은 완료 처리를 방지합니다.
- 기존 보상, 다음 단계 개방, 자동저장과 저장 형식은 유지합니다. [적용 및 검증](docs/FUTURE_LADDER_V126.md)

# v125 시계 드래그와 벽시계 디자인 (2026-11-28)

- 현재 벽시계 미니게임을 낡은 원형 시계 질감, 숫자와 눈금, 가늘고 짧아진 바늘로 변경했습니다. 설명과 조작 안내, 초기화/시각 확인/조사 종료는 하단에 배치했습니다.
- 바늘을 드래그한 뒤 놓으면 시침은 1시간, 분침은 5분 단위로 확정합니다. 겹친 바늘은 안쪽 시침/바깥쪽 분침으로 선택합니다.
- 창 밖 놓기, 포커스 상실, 크기 변경, 드래그 중 Esc는 이전 시각을 유지합니다. 초기화 및 종료 후 늦은 마우스 입력은 무시합니다.
- 정답 확인 전에는 보상이 없으며 기존 PZ023 보상과 자동저장, 재로드 후 미래 퍼즐 개방을 유지합니다. [적용 및 검증](docs/CLOCK_DESIGN_V125.md)

# v124 책장 디자인 (2026-11-28)

- 과거 책장 강조와 클릭 영역을 지구본 오른쪽의 세워진 책 한 묶음으로 축소했습니다. 책별 윤곽과 틈을 반영하고 Shift/휠 밝기 복원과 완료 조건은 유지합니다.
- 책장 퍼즐을 낡은 가죽 책등, 세로 제목과 목재 선반으로 변경했습니다. 제목은 Noto Serif KR SemiBold, 안내와 버튼은 기존 Pretendard를 사용합니다.
- 선택, 배치, 꺼내기, 교체, 초기화, 단서, 정답, 스킵 및 취소 로직과 저장 형식은 유지합니다.
- 게임 실행 없이 실제 패널 렌더링과 회귀 검증을 수행합니다. [검증 및 자산](docs/BOOKSHELF_DESIGN_V124.md)

# v123 미니게임 통합

책장, 시계, 미래 사다리와 부품 결합 및 잔상 삽입을 연결했습니다. 시간대 재방문과 기존 저장의 최종 부품을 유지합니다. [상세 목록](docs/MINIGAME_INTEGRATION_V123.md)

# 변경 이력

## v121 (2026-11-28)
- 저장 복구 안내창을 승인된 메뉴형 디자인으로 변경했습니다. 확인/X/Esc는 안내창만 닫습니다.
- 기존 백업 불러오기, 복구 상태 반영과 화면 갱신, 자동저장 및 확인 후 계속 진행은 유지합니다.

## v120 (2026-11-28)
- 게임 리소스와 시작 연출 준비 실패 안내창을 공통 메뉴형 디자인으로 통일했습니다. 상황에 따라 본문만 바뀝니다.
- 확인/X/Esc는 안내창만 닫으며 준비 실패 시 기존 대기 상태 해제와 새 게임/연출 미진행 동작을 유지합니다. 저장과 연출 타이밍은 변경하지 않았습니다.

## v119 (2026-11-28)
- 저장 실패 안내창을 승인된 메뉴형 디자인으로 교체했습니다. 실제 실패 경로를 표시하며 긴 경로는 줄바꿈/스크롤로 확인합니다.
- 확인/X/Esc는 안내창만 닫습니다. 자동저장/종료 저장 실패 후 진행 상태와 게임을 유지하는 기존 처리는 변경하지 않았습니다.

## v118 (2026-11-28)
- 사고 로그 분석의 기록 보기에 승인된 6단계 정상 작동 절차를 순서대로 표시합니다. 번호/단계명과 설명을 나누어 한 화면에서 읽도록 배치했습니다.
- 사고 기록, 순서 정답과 최초 이상 판정, 완료 보상 및 자동저장은 유지합니다.

## v117 (2026-11-28)
- 엔딩 안내창을 승인된 메뉴형 디자인으로 변경했습니다. 미래 연구실 배경 위에 반투명 검은 창과 확인/X를 표시합니다.
- 확인/X/Esc는 안내창만 닫고 게임 종료나 추가 저장을 호출하지 않습니다. 기존 엔딩 완료와 안내창 전 자동저장 요청 순서를 유지합니다.

## v116 (2026-11-28)
- 게임 종료 확인창을 승인된 메뉴 디자인으로 적용했습니다. 취소/X/Esc는 복귀하고 종료 확인은 기존 저장 후 닫기 흐름을 사용합니다.
- 설정의 시작 연출 항목을 황동색 체크박스로 변경했습니다. 마우스, Space/Enter 조작과 기존 연출 플래그를 연결합니다. 음량 슬라이더와 저장은 유지합니다.
- USB와 종료 확인은 공통 MenuConfirmPanel을 사용합니다.

## v115 (2026-11-28)
- USB 데이터 복사 확인창을 승인된 작은 반투명 검은 메뉴 디자인으로 변경했습니다. 취소는 왼쪽, 복사는 오른쪽에 배치합니다.
- 기존 PZ007 완료/자동저장 경로와 조건을 유지합니다. 취소/X/Esc/창 종료는 취소 결과를 반환하며 중복 입력을 차단합니다.

## v114 (2026-11-28)
- 시간여행 장치 창을 승인된 메뉴 디자인으로 변경했습니다. 흰 제목 표시줄 대신 중앙의 반투명 검은 창, 흐린 연구실 배경, 확정 폰트와 글자 버튼을 사용합니다.
- 사용/부품 장착/시간 이동 조건과 기존 콜백 및 저장 경로를 유지하고, 중복 클릭이나 닫은 뒤 늦은 동작을 차단합니다.

## v113 (2026-11-28)
- 지금 가능한 오브젝트에 승인된 2안의 부드러운 가장자리 빛과 반짝임 보강을 적용했습니다.
- 기존 강조 조건, 배경 50% 어둡게, Shift/휠 버튼 병행 입력과 해제 시 밝기 복원을 유지합니다. 일반 마우스 호버 효과와 저장 형식은 변경하지 않았습니다.

## v112 (2026-11-28)
- 시간 좌표 보정 PZ011에 현재 바늘/고정 목표 표시, 선택 및 다음 링 강조와 하단 설명/버튼을 적용했습니다.
- 기존 연동 회전 모델, 완료 ID, 과거 개방과 저장 형식을 유지하며 공통 퍼즐 창을 사용합니다.

## v111 (2026-11-28)
- 모듈 조립 PZ010에 청록색 회전 접점, 황동색 고정 소켓, 방향/정렬 표시와 하단 설명/버튼을 적용했습니다.
- 기존 ModuleAssemblyPuzzle 회전 규칙과 완료 ID, 보상/소비, 저장 형식을 유지하며 공통 퍼즐 창을 사용합니다.

## v110 (2026-11-27)
- 설계도 PZ008을 3×3 드래그 조립으로 변경했습니다. 조각 재이동, 교환, 범위 밖 취소와 하단 목표/조작/버튼을 적용했습니다.
- 완료 ID, 선행 조건, 보상 및 저장 형식은 유지합니다. 회전 모델은 별도 조립 모델로 교체했습니다.

## v109 (2026-11-27)
사고 로그 분석에 기록 보기와 정상 작동/사고 계측 자료를 추가했습니다. 카드 설명은 관측 사실 중심으로 바꾸며 열람 중 퍼즐 입력을 차단합니다. 자료를 닫으면 순서, 단계, 선택과 피드백을 유지합니다. 최종 대조 후에만 완료/보상/저장을 처리하는 규칙은 유지합니다.

## v108 (2026-11-27)
사고 로그 분석에 기록 카드 드래그 정렬과 하단 목표/조작/버튼 배치를 적용했습니다. 범위 밖 드롭과 Esc는 드래그를 취소합니다. 로그 대조까지 완료해야 최종 보상과 저장을 처리하는 기존 규칙을 유지합니다.

## v107 (2026-11-27)
배선 단자의 숫자를 제거했습니다. 하단 선 지우기 대신 왼쪽 색 점을 더블클릭하면 해당 선만 초기화합니다. 단일 클릭 선택과 이어 그리기, 다른 선의 진행은 유지합니다.

## v106 (2026-11-27)
배선 복구와 PC 로그인을 퍼즐 상단, 목표/조작/버튼 하단 구성으로 통일했습니다. 배선의 중복 종료/한 칸 취소 버튼을 정리하고 선택한 선 지우기를 보조 기능으로 유지합니다. 기존 진행 조건과 저장 데이터는 그대로입니다.

## v99 (2026-11-26)

- GameController로 게임 시작/종료, 상호작용 연결, 완료 후 처리와 저장 요청 흐름 분리.
- GameFrame은 GameView를 구현하여 창 구성, UI 동작과 화면 전환 담당.
- 기존 퍼즐/연출/저장 형식을 유지하고 창 없이 컨트롤러 수명과 실패 경로 검증.

## v98 (2026-11-26)

- GameSession으로 현재 진행과 저장/불러오기 수명 관리 분리.
- UI 준비 후 저장 적용, 세션 교체 이후 오래된 로드 적용 차단.
- 기존 저장 형식, 새 게임 자동저장 초기화와 수동 슬롯 유지.

## v97 (2026-11-26)

- ItemUseHandler와 SceneInteractionHandler로 아이템 사용 및 배경 클릭 처리 분리.
- InteractionHost를 통해 현재 상태와 기존 UI/오디오/저장 연결 재사용.
- 장치 지연 콜백의 종료/세션 교체 방어, 기존 문구와 보상 및 자동저장 순서 유지.

## v96 (2026-11-26)

- GameFrame의 화면 갱신과 진행 표시 문구를 GameViewUpdater로 분리.
- 자동저장 호출 순서, 퍼즐 완료 처리와 저장 형식 유지.
- 현재 목표를 USB 분석 전후 및 후속 진행 단계의 행동으로 표시.

## v95 (2026-11-26)

- 연구 기록의 구분선과 여백도 왼쪽 정렬하여 BoxLayout 공통 정렬 축으로 인한 본문 밀림 수정.
- PZ021 완료 후 USB 보관함 설명을 분석 완료와 보관 안내로 변경.
- 종이 질감, 폰트, 페이지 넘김, 저장 형식 유지.

## v94 (2026-11-26)

- USB 사고 분석 PZ021: 기록 순서 복원과 정상/실패 대조, PC 및 USB 사용 연결.
- 분석 보고서 획득, 미확인 표시 및 저장, 분석 완료 후 장치 수리 개방.
- 두 단계 치트, 취소, 중복 완료 및 기존 수리 중 저장 호환 검증.
- 게임 창 없이 실제 패널을 렌더링하여 적용 화면 생성.

## v92 및 이후 개발 환경 정리 (2026-11-26)

- 배경음악·환경음·효과음 슬라이더와 종료 후 음량 저장 추가.
- 시작 화면과 인게임 설정을 공통 메뉴 디자인으로 통일, 일반 게임 화면에서 Esc 메뉴 연결.
- build·outputs를 저장소 외부로 이동하고 성공한 최신 build만 자동 유지.
- 테스트를 현재 검증·preview·archive로 분리하고 중복 검증 통합.
- 음원 제작 도구를 authoring으로 분리하고 현재 음원 덮어쓰기 차단.
- Effekseer 제작 원본을 design으로 이동.
- 현재 가이드와 과거 기록을 docs에서 구분하고 루트 README를 간소화.

문서·도구 정리는 v92 기반 작업이며 새 게임 기능 버전을 따로 올리지 않았습니다.

## v83~v91 주요 흐름 (요약)

- 첫 장치 사용 연출 도입 후 현재에서 실패·정전되는 흐름으로 수정. 과거 직행 시나리오 취소.
- 외부 대사 파일, 타이핑 출력, 첫 도움말과 사고 안내 연결.
- 현재 배전함에 배선 퍼즐 배치, 미래에는 임시 전력 합계 퍼즐 배치.
- 배경 전환 좌표 통일, 대체 부품 장착 조건 수정, 연구 노트 DPI·크기·닫기 디자인 개선.
- 버전별 세이브 폴더 분리.

[현재 진행상황](docs/PROJECT_STATUS.md) / [상세 과거 기록](docs/archive/README.md).
아래는 당시 버전의 기록이며 현재 사용 안내와 구분합니다.

## v82

- Request audio lines using each original WAV format. Add bounded asynchronous recovery for startup clips and scene loops, without duplicate playback or delayed one-shot effects.
- Preserve audio assets and UI timelines byte-for-byte. Improve device-error diagnostics.
- Passed 15 actual EXE runs (10 normal, 3 injected recovery, 2 audio-synchronized intros) and regression checks. Historical hardware exception root cause remains unconfirmed; see docs/archive/history/AUDIO_RECOVERY_V82.md.

## v81

- Precomputed clock fracture layers, deferred menu effects and overlays, bulk rain decoding, original external fonts.
- Final paired EXE startup median: 1076 ms to 759 ms (29.5% reduction). 18 frames identical. Actual start/save/load/close verified with isolated saves.
- Full results and transient audio limitation: docs/archive/history/STARTUP_OPTIMIZATION_V81.md.

## v80


확실히 사용하지 않는 파일 16개(자산 14개, Java 클래스 2개)를 제거했습니다. 삭제 파일은 별도 ZIP과 SHA-256 목록으로 보관했습니다. 이전 배포본, 저장 파일, 라이선스 파일은 삭제하지 않았습니다.

첫 창 표시 전에 연구실 화면과 모든 자산을 준비하던 구조를 변경했습니다. 첫 창이 열린 뒤 배경 작업에서 연구실 이미지, 날씨, 아이템 이미지를 준비하며, Swing 화면 생성과 상태 반영은 EDT에서 수행합니다. 준비 완료 전에 시작하거나 불러오면 완료를 비동기로 기다립니다. 중복 준비, 실패, 종료 중 완료를 처리합니다. 로딩 화면은 추가하지 않았습니다.

시작 화면과 연구실은 읽기 전용 빗방울 데이터를 공유합니다. 연구실에서 불필요한 메뉴 전용 출력 버퍼를 없애고 같은 시각과 전력 상태의 재그리기는 결과를 재사용합니다. 큰 배열과 버퍼 기준 약 10.24 MB의 중복 할당을 줄였습니다. 전체 프로세스 메모리 실측값은 아닙니다.

## 초기 준비 시간

각 버전 별도 JVM에서 headless 구성 요소 준비 시간을 3회 측정했습니다. 게임과 EXE를 실행하지 않았습니다.

|항목|v79|v80|
|---|---:|---:|
|1회|1012.0 ms|658.6 ms|
|2회|994.7 ms|647.7 ms|
|3회|986.3 ms|650.1 ms|
|중앙값|994.7 ms|650.1 ms|

중앙값 약 344.6 ms, 34.6% 감소. EXE 클릭부터 실제 창 표시까지의 시간이 아니며 JVM 시작, OS 디스크 캐시, 보안 검사 등의 시간은 포함하지 않습니다. 준비가 끝나기 전 게임에 진입하면 짧게 기다릴 수 있습니다.

## 기능 및 화면 검증

- Java 21 전체 컴파일과 빌드 시 날씨 데이터 생성 성공.
- 주요 화면 8장(메뉴 3장, 연구실 점등/소등, 연구 기록, 보관함, 메뉴 오버레이) 픽셀 동일.
- 비동기 자산 준비 14개, 비동기 오디오 26개 검증 통과. 실제 오디오 장치 미사용.
- 저장/복구 45개, 저장 큐 16개, 슬롯 20개, 비동기 슬롯 15개, 아이템 확인 상태 21개 검증 통과.
- 단계별 치트 및 일반 완료 210개, 공통 퍼즐 실행 63개, 진행 구조 51개, 새 게임 확인 30개 검증 통과.
- 현재 퍼즐 모델 260121회 비교 통과. 오디오 디코더 18개 및 WAV 20개 검사 통과.
- 시작 화면 빗방울 픽셀 비교, 연구실 창문 하단 적용 범위 검사 통과.
- 삭제된 파일의 소스 및 JAR 부재 확인. ZIP CRC, 배포 JAR 일치와 EXE MZ 서명 확인.

네이티브 게임 창이나 EXE의 실제 실행은 요청에 따라 수행하지 않았습니다. 따라서 실제 환경에서의 클릭, 사운드 장치, 전체 화면 동작까지 무오류를 보장하는 검증은 아닙니다. 저장 형식과 진행 데이터 모델은 변경하지 않았습니다.


## v79

- Narrowed and tapered droplet heads with 1.35x vertical elongation, sharpened tapered tails and increased frequency from four to five streams. Preserved gathering, 1.5x terminal speed, window masking and lightning.

## v78

- Integrated approved visibility tuning: head brightness 80%, tail contribution 0.12 with 38-56px length. Retained 55% head size, four streams, gathering/acceleration, lower-window coverage and 1.5x terminal speed.

## v77

- Reduced head brightness to 58%, separated 28-42px tapered tails from 55% head size, added gathering/acceleration, and reduced density to four streams. Retained lower-window coverage and 1.5x terminal speed.

## v76

- Set laboratory rain to seven staggered event streams (7x baseline frequency). Retained 55% size, 1.5x speed and lower-window coverage.

## v75

- Set lab droplets to 55% linear size and 1.5x original speed. Four event streams and lower-window coverage retained.

## v74

- Set lab droplets to 40% linear size, four staggered event streams and 2x original travel speed.
- Distributed starting heights and removed the menu-specific destination mask; the laboratory mask alone clips frames and foreground objects.
- Original menu effect and laboratory lightning unchanged.

## v73

- Laboratory droplets use 65% linear size and travel distance, with two staggered event streams (17.3-second offset). Original menu rain is unchanged.
- Both streams share the existing per-pane compositing pass; frames and room objects remain masked.

## v72

- Laboratory rain now reuses the actual TextureRain menu engine and precomputed menu data in three individually scaled bays, with 0/1.7/3.4 second phase offsets.
- Uniform XY scaling preserves droplet proportions; source-photo removal is excluded so unrelated laboratory pixels are not darkened.
- Preserved laboratory lightning, power state and object masks.

## v71

- Replaced procedural lab rain lines with original-photo highlight sprites and 284 build-time generated, single-pane paths.
- Added acceleration, staggered timing and fade before pane boundaries.
- Generated textured lightning assets for powered and unpowered backgrounds; menu visuals and thunder timing unchanged.
- Runtime loads prepared assets and draws small sprites; no background analysis or full-frame rain pixel loop.

## v70

- Added rain and window-only lightning to the present laboratory. Pane masks follow the photograph and exclude frames and foreground objects.
- Reuses the menu lightning envelope and 1.2-second thunder delay. Weather stops when the scene is hidden or another era is selected.
- Verified headlessly without starting the game.

# v69
- Remove Ctrl+Shift+F10 binding. Shift+8+9+0 now uses stage skip: easy to hard, then complete.
- Preserve normal completion and prevent held-key multi-stage skipping.

# v68
- Add temporary focused-puzzle Shift+8+9+0 completion chord, including whole wire puzzle.

# v67
- Persist unread item IDs in schema 2, with legacy schema 1 loading.
- Autosave after hover acknowledgement; restore per-slot read states without replaying pickup effects.

# v66
- Fix repair puzzle button contrast with theme-independent rendering.
- Add queued 1.8-second item pickup notices and hover-to-read inventory dots.

# v62
- Derive Shift spotlight/particle hints from current interaction progress.
- Invalidate masks after completion, pickup and restore; preserve fade and save format.

# v61
- Split five present puzzle models behind PresentPuzzle and PresentPuzzles registry.
- Share cyclic controls and target comparison; preserve rules, artwork and stable IDs.

# v60
- Split gears and wires into independent panels with shared layout/lifecycle and dialog host.
- Preserve input, staged completion, developer skip, artwork and save compatibility.

# v59
- Unify puzzle outcomes and dispatch through PuzzleRunner/PuzzleDialogs.
- Remove Rush Hour progress writes; preserve delayed completion and cancellation.

# v58
- Serialize save/load/list IO off the EDT; preserve existing file format and backups.
- Guard repeated input, stale list results, failed saves and final save before exit.

# v57
- Serialize audio IO and playback on a dedicated worker; keep Swing responsive.
- Prewarm intro/thunder, retain audio-clock sync, cancel stale starts and close late loads.

# v56
- Precompute menu rain data and storm mask during build; retain exact approved frames.
- UI initialization probe mean: 4734.51 ms to 862.27 ms; no game launched.

# v54
- Replace reset with in-game load; order Save, Load, Settings, Main Menu.
- Restore existing save slots with the existing design and save format.

# v53
- Replace OS new-game confirmation with compact themed overlay.
- Preserve confirmation, cancel and start-animation timing.

# v52
- Increase era/location captions to 16pt and values to 22pt.
- Increase separation between era and location to 50px; preserve TIME ESCAPE styling and left placement.

# v51
- Apply selected two-line era/location header; preserve title and controls.

# v50
- Replace native help dialog with themed overlay and centered guidance.
- Preserve TIME ESCAPE and display explicit era/place fields in HUD.

# v49
- Apply selected option 1: horizontal return arrow with rounded tip and semicircular bend.

# v48
- Add separator between auto and manual save slots.
- Replace back labels with custom curved return arrows matching menu colors.

# v47
- Expand manual slots to 1–4; preserve automatic and existing slot files.
- Adjust save/load layout to fit five slots with metadata at minimum window size.

# v46
- Add independent manual slots 1/2 below the existing automatic save.
- Continue now opens a slot chooser; manual overwrite requires confirmation.
- Preserve manual checkpoints across new game/reset.
- Reuse translucent menu styling; show location, puzzle count and timestamp.

# v45
- Add UTF-8 file saves, validated restore, automatic checkpoints and backup recovery.
- Enable existing Continue button from saved progress across process exits.
- Restore powered backgrounds without replaying their activation animation.
- Confirm replacement of an existing save before new game.

# v44
- Fix Rush Hour delayed completion after reset/close.
- Separate immutable progression definitions from runtime state.
- Normalize puzzle, item, flag and room IDs; data-driven conditions/rewards/object routing and mission counts.
- Preserve v43 visuals and existing play order.

# v43
- 중앙 반투명 검정 게임 메뉴, 배경 blur 캐시, 글씨형 항목.
- 메인 메뉴/기존 시작 연출 설정/초기화 확인 연결. Esc·포커스·배경 입력 차단.

# v42
- 낡은 종이와 그림 아이템 적용. 전체 노트 양방향 페이지 넘김(460ms), 오입력 및 타이머 정리.

# v40
- 통합 연구 노트, 기록/보관함 탭, 1열 아이템 목록, 도움말/메뉴 아이콘.
- 하단 상시 안내 및 고정 사이드바 제거. 배경 cover 배율과 클릭 좌표 일치.

# v39
역할별 폰트 통일 및 작은 설명 가독성 조정. 폰트/라이선스 내장, OS 설치 불필요.

# v38
장비 연결부 및 황동 장치 부분 수정 배경 적용, 소등 상태 대응. 기존 연출 코드 및 음원 유지.

# v37
시계 바늘과 중심축의 황금색 외곽선을 어두운 금속색으로 변경.

# v36
소등 시 시계 바늘 알파가 35%로 떨어지던 결함 수정. 항상 불투명하게 렌더링.

# v35
승인된 질감 기반 빗방울/번개 통합. 비 음량 유지, 번개 후 1.2초 천둥 및 미리 읽기. 장시간 물방울 재생.

# v34
시제품 메뉴 막대 제거, 창 제목 통일, 메인 배경 cover 및 독립 메뉴 배치.

# v33
창틀/실내 오브젝트를 피하는 유리 물방울, 약한 국소 번개, 실내처럼 둔화한 비와 천둥.

# v32
메인 메뉴/현재/과거의 반복 clockwork 배경음 재생 제거.

# v31
Original-speed lamp audio; sound-driven visuals; glass at 5 seconds; synchronized soundtrack.

# TIME ESCAPE v29

확정한 시계 유리 균열 연출을 실제 게임에 적용했습니다.
가운데의 촘촘한 잔금, 바깥으로 뻗는 불규칙한 균열, 어두운 틈과 일부 가장자리의 약한 반사광을 사용합니다. 파편은 없습니다.

## 시작 연출 시간 (게임 시작 버튼 기준)
- 전등 깜빡임과 완전 소등: 기존 그대로, 1.45초에 소등
- 큰 균열 및 기존 유리 효과음 시작: 2.45초
- 중심부 잔금 포함 보조 균열: 큰 균열 후 0.06초
- 화면 암전 시작: 7.20초 / 게임 전환 완료: 8.10초

## Windows 실행
TIME_ESCAPE_v29_Windows.zip 전체를 압축 해제하고 TimeEscape/TimeEscape.exe를 실행하세요.
TimeEscape.exe 옆의 app 및 runtime 폴더를 함께 유지해야 합니다. 별도 Java 설치는 필요 없습니다.
단독 제공 EXE는 같은 배포본 폴더 안에서 사용하는 실행 파일이며 단일 파일 설치 프로그램은 아닙니다.

## 개발
Java 21 이상 JDK로 tools/build.ps1 -JavaHome <JDK경로> -Version <버전>를 실행하면 ../26_uiux_artifacts/build/uix_v<버전>.jar가 생성됩니다.
균열은 Java2D 코드로 그리며 GIF를 게임에서 재생하지 않습니다. 이전 균열 PNG는 더 이상 사용하지 않아 새 배포본에서 제외했습니다.
게임 창과 EXE를 실행하지 않고 컴파일, headless 메뉴 검증 및 배포 파일 무결성 검사로 확인했습니다.

---
# TIME ESCAPE v28
시작 연출의 시계 파손 표현을 교체했습니다.
시계판/숫자/바늘은 움직이거나 분해되지 않습니다.
첫 깜빡임은 0.95초에서 0.68초로 줄이고, 후반 점멸 간격은 대체로 0.06초에서 0.11~0.12초로 늘렸습니다. 완전 소등은 기존과 동일한 1.45초입니다. 소등 후 정확히 1.5초를 기다린 2.95초 시점에 균열과 유리 효과음이 시작됩니다. 코드로 그린 균열 대신 불규칙한 미세 분기와 유리 반사 질감이 있는 투명 에셋으로 교체했습니다. 균열 외 영역은 투명하며 시계판과 바늘은 그대로 보입니다. 파편은 없습니다. 전등 타이밍 파일은 v27과 바이트 단위로 동일합니다.
4.7초 시작 전환, 메뉴 기능, 비/천둥/카메라/시계/전등 연출 및 Shift 50% 감광을 유지합니다.
게임 창 및 EXE는 실행하지 않았습니다. 실제 메뉴 렌더러를 headless 모드로 실행해 PNG/GIF를 출력했습니다.
GIF에는 소리가 없습니다. 기존 유리 효과음은 유지합니다.
ZIP 전체를 풀고 TimeEscape/TimeEscape.exe를 실행하세요. app/runtime 폴더가 필요합니다.

# TIME ESCAPE v27
시작 연출의 시계 파손 표현을 교체했습니다.
시계판/숫자/바늘은 움직이거나 분해되지 않습니다.
첫 깜빡임은 0.95초에서 0.68초로 줄이고, 후반 점멸 간격은 대체로 0.06초에서 0.11~0.12초로 늘렸습니다. 완전 소등은 기존과 동일한 1.45초입니다. 소등 후 정확히 1.5초를 기다린 2.95초 시점에 균열과 유리 효과음이 시작됩니다. 균열의 동심원 격자와 균등한 방사 패턴을 제거하고 길이·각도·굵기가 다른 가는 분기 균열로 변경했습니다. 유리 파편 생성 및 낙하 렌더링은 제거했습니다.
4.7초 시작 전환, 메뉴 기능, 비/천둥/카메라/시계/전등 연출 및 Shift 50% 감광을 유지합니다.
게임 창 및 EXE는 실행하지 않았습니다. 실제 메뉴 렌더러를 headless 모드로 실행해 PNG/GIF를 출력했습니다.
GIF에는 소리가 없습니다. 기존 유리 효과음은 유지합니다.
ZIP 전체를 풀고 TimeEscape/TimeEscape.exe를 실행하세요. app/runtime 폴더가 필요합니다.

# TIME ESCAPE v26
시작 연출의 시계 파손 표현을 교체했습니다.
시계판/숫자/바늘은 움직이거나 분해되지 않습니다.
전등은 약 1초 동안 천천히 한 번 깜빡인 뒤, 빠르게 타타탁 점멸하며 1.45초에 완전히 꺼집니다. 소등 후 정확히 1.5초를 기다린 2.95초 시점에 균열과 유리 효과음이 시작됩니다. 가늘고 촘촘한 거미줄 균열이 약 0.1초 안에 번지고, 0.02~0.09초의 짧은 지연으로 작은 파편들이 빠르게 낙하합니다.
4.7초 시작 전환, 메뉴 기능, 비/천둥/카메라/시계/전등 연출 및 Shift 50% 감광을 유지합니다.
게임 창 및 EXE는 실행하지 않았습니다. 실제 메뉴 렌더러를 headless 모드로 실행해 PNG/GIF를 출력했습니다.
GIF에는 소리가 없습니다. 기존 유리 효과음은 유지합니다.
ZIP 전체를 풀고 TimeEscape/TimeEscape.exe를 실행하세요. app/runtime 폴더가 필요합니다.

# TIME ESCAPE v25
시작 연출의 시계 파손 표현을 교체했습니다.
시계판/숫자/바늘은 움직이거나 분해되지 않습니다.
전등은 0.44초 동안 세 차례 빠르게 점멸한 뒤 꺼집니다. 0.48초 시점에 유리가 깨집니다. 가늘고 촘촘한 거미줄 균열이 약 0.1초 안에 번지고, 0.02~0.09초의 짧은 지연으로 작은 파편들이 빠르게 낙하합니다.
기존 2.4초 시작 전환, 메뉴 기능, 비/천둥/카메라/시계/전등 연출 및 Shift 50% 감광을 유지합니다.
게임 창 및 EXE는 실행하지 않았습니다. 실제 메뉴 렌더러를 headless 모드로 실행해 PNG/GIF를 출력했습니다.
GIF에는 소리가 없습니다. 기존 유리 효과음은 유지합니다.
ZIP 전체를 풀고 TimeEscape/TimeEscape.exe를 실행하세요. app/runtime 폴더가 필요합니다.

# TIME ESCAPE v24
시작 연출의 시계 파손 표현을 교체했습니다.
시계판/숫자/바늘은 움직이거나 분해되지 않습니다.
소등 후 유리 표면에 가느다란 불규칙 균열이 순차적으로 번지고, 작은 반투명 파편 18개만 시간차를 두고 중력 방향으로 떨어집니다.
기존 2.4초 시작 전환, 메뉴 기능, 비/천둥/카메라/시계/전등 연출 및 Shift 50% 감광을 유지합니다.
게임 창 및 EXE는 실행하지 않았습니다. 실제 메뉴 렌더러를 headless 모드로 실행해 PNG/GIF를 출력했습니다.
GIF에는 소리가 없습니다. 기존 유리 효과음은 유지합니다.
ZIP 전체를 풀고 TimeEscape/TimeEscape.exe를 실행하세요. app/runtime 폴더가 필요합니다.

# TIME ESCAPE v23
메인화면을 승인된 2안(낡은 연구실의 시계 장치)으로 변경했습니다.
게임 시작/이어하기/설정/종료 기능 및 세션 내 이어하기 조건을 유지합니다.

- 창문 영역의 비 애니메이션, 기존 rain.wav를 낮은 음량으로 추가.
- 첫 번개는 메뉴 표시 후 약 12초, 이후 18~30초 간격. 낮은 밝기의 번개 뒤 0.45초 후 천둥.
- 배경만 좌우 5px/상하 3px로 천천히 움직이며 UI/클릭 영역은 고정.
- 소등 전용 이미지로 약하게 빛이 낮아지는 전등 변화.
- OS 현재 지역 시각에 맞는 시침/분침. 시계 원근에 맞춰 그립니다.
- 게임 시작: 0.32초 소등 → 0.48초부터 시계 파손/조각 낙하와 효과음 → 2.4초 후 게임 진입.
- 설정에서 시작 전환 연출을 끄면 즉시 시작. 이어하기/설정/종료에는 파손 연출을 넣지 않습니다.
- 숨겨진 메인화면은 타이머와 대기 콜백을 정리하고 복귀 시 정상 시계로 돌아옵니다.

ZIP 전체를 풀고 TimeEscape/TimeEscape.exe를 실행하세요. app/runtime 폴더가 필요합니다.
게임 창 및 EXE는 실행하지 않았습니다. headless 렌더링/동작 검사를 수행했습니다.
미리보기 GIF에는 소리가 없습니다. 신규 천둥/유리 소리는 직접 합성했으며 실제 장치 청취는 미검증입니다.
기존 Shift 50% 배경 감광과 수평 미션 구조 유지. 영구 저장/추가 방/시대 재방문/미래 USB 활용 미구현.

# TIME ESCAPE v22
Shift를 누르면 상호작용 오브젝트의 원래 밝기를 유지하면서 주변 배경을 약 50% 어둡게 합니다.
오브젝트 주변 경계는 부드럽게 처리하며 기존 Effekseer 반짝임을 유지합니다.
Shift를 떼면 약 0.2초에 걸쳐 원래 밝기로 돌아옵니다. 미션창/UI는 감광하지 않습니다.
전력 복구 전에는 소등 배경 자체를 사용하므로 Shift로 전등이나 컴퓨터가 켜지지 않습니다.
창 포커스 상실, 화면 숨김, 시대 전환 시 강조 상태를 정리합니다.
감광 마스크는 시대별 배경 좌표를 기준으로 생성 후 재사용합니다.

실행: ZIP 전체를 풀고 TimeEscape/TimeEscape.exe를 실행하세요. app/runtime 폴더가 필요합니다.
게임 창 및 EXE는 자동 실행하지 않았습니다. Java headless 검사로 검증했습니다.
기존 수평 미션/전력 복구/퍼즐 규칙은 유지합니다.
영구 저장, 추가 방, 시대 재방문 및 미래 USB 활용은 아직 미구현입니다.

# TIME ESCAPE v21
Shift 광점의 표시 크기를 32~38에서 54~64로 확대했습니다(원본 배경 좌표 기준).
불투명도 배율은 0.88에서 1.0으로, 오브젝트당 최대 광점은 5개에서 6개로 조정했습니다.
개별 광점의 휴지 시간은 1초에서 0.2초로 줄였습니다. 위치는 고정이며 서로 다른 시점에 반짝입니다.
Effekseer 원본 스프라이트의 부드러운 가장자리와 3초 페이드 애니메이션은 유지합니다.
게임 창 및 EXE는 실행하지 않았습니다. 전체 연구실 GIF는 실제 GameScenePanel headless 렌더링입니다.
실행 시 ZIP을 모두 풀고 TimeEscape.exe와 app/runtime 폴더를 함께 유지하세요.

# v20
Shift: 떠다니는 원형 입자 → Effekseer 고정 광점 애니메이션.

# v19
소등 전용 배경, 2회 점멸 후 4.2초에 안정되는 전환 추가. Shift 오픈소스 조사.

# v18
승인된 철제 배전함 배경 적용. PZ004 클릭 영역·명칭 갱신. 코드 스위치/표시등 제거.

# v17
벽면 전원 스위치 배치 및 기존 탁상 영역 제거. Shift 이름표/테두리를 부유 파티클로 교체.

# v16
새 미니게임의 연구실/시계 테마 디자인, 미션 카드, 배경 직접 조사, 배전반 비상 표시등. 하단 개발 버튼 제거.

# v15
수평 미션, 전력 복구, 4종 신규 퍼즐, 아이템 탐색/복사, 우측 목표 안내, 과거 이동 AND 조건 추가.

# CHANGELOG v14
미래 통로 85/124칸으로 단축, 장애물 증가. 개발 세션 전용 Ctrl+Shift+F10 단계 스킵 추가.
기본 비활성, 상단 메뉴에서 켜기, 퍼즐 제목에 개발 모드 표시. 과거 디자인 및 미래 재선택 유지.


# v55
- Swap new-game prompt buttons: Cancel on the left, Start on the right.




## v100 (2026-11-26)

- 장치 콜백의 중복 저장 요청 제거. 엔딩 안내 전 갱신과 자동저장을 한 번 요청합니다.
- 연구 기록 메시지 갱신을 합치고 전체 갱신이 처리한 예약 작업은 취소합니다.
- 저장 형식, 퍼즐 보상, 리소스와 디자인은 유지합니다.


## v101 (2026-11-27)

- 제작 부품 수집을 로그 분석 완료 이후로 제한하고 잠긴 오브젝트 클릭 안내를 추가했습니다.
- 마우스 휠 버튼을 누르는 동안 Shift와 같은 강조 효과를 표시합니다. 복합 입력과 포커스 해제를 처리합니다.
- 기존 저장 호환 유지. 회귀 검증 41/41 통과. 미니게임 문구는 개별 시안 승인 후 적용 예정입니다.


## v102 (2026-11-27)

- PC 숫자 키패드, 한 자리 지우기와 전체 삭제 추가. 키보드와 동일한 검증 및 완료 경로 사용.
- 해독표 원본에서 문양을 표시하고 로그인 내부에서 해독표를 열람합니다. 입력값과 선택 범위 유지.
- 퍼즐 규칙과 저장 형식 유지. 설명 문구 시안은 미적용.


## v103 (2026-11-27)

- 승인된 PC 설명 문구 적용.
- Rush Hour 보드의 화면 배율과 드래그 좌표 통일. 조작 안내와 버튼 영역 확보, 기존 긴 설명의 스크롤 접근 지원.
- RushHourPanel을 분리해 실제 콘텐츠를 headless로 검증. 완료 지연, 취소, 개발 스킵과 오디오 창 수명 유지.
- Rush Hour 문구 축약 시안은 아직 미적용.


## v104 (2026-11-27)

- 사용자 지정 Rush Hour 문구 삭제 및 빈 공간 재배치. 터미널과 조작 기능 유지.
- Java 172개 컴파일 성공, 관련 검증 3/3 통과. 실제 게임은 실행하지 않음.

- v104 정정: 사용자 의도에 맞게 하단 터미널의 초기 목표 설명을 복구했습니다. 상단 중복 설명과 지정된 나머지 항목은 삭제 상태를 유지합니다.


## v105 확정 디자인 배포 (2026-11-27)

Rush Hour 설명 카드 중앙 정렬, 목표와 조작 안내 간격, 초기화/힌트만 남기는 구성을 확정했습니다. 하단 터미널 초기 설명과 플레이 중 피드백은 유지합니다. EXE와 ZIP에 적용하며 기존 배포본과 저장 파일은 변경하지 않습니다.


## v122 시간대 선택과 재방문
- 장치 선택창에서 열린 과거/현재/미래를 선택해 이동. 미개방 카드는 97% 검정 처리.
- 복귀를 포함한 모든 시간 이동에 배경음, 목표, 강조 상태와 자동저장 갱신 연결.
- 기존 장착/엔딩/초반 사고 조건과 저장 스키마 유지. 조원 브랜치 미병합.
