# TIME ESCAPE

Java 21, Swing, Java2D로 제작 중인 시간 테마 방탈출 게임입니다.
현재 최종 배포는 TIME_ESCAPE(v176)입니다. [문구 편집 파일](src/assets/text/README.md)에서 아이템, 목표, 연구 기록과 대사를 직접 수정할 수 있습니다.

v175에서는 오브젝트가 잘리지 않는 범위까지 확대해 여백을 줄입니다. 시연 저장소 4개를 유지했습니다. [표시 규칙과 검증](docs/SAFE_SCENE_ZOOM.md).

v174에서는 마지막 파동 동기화의 주기와 위상 허용 오차를 ±1.0%에서 ±1.5%로 넓혔습니다. 연동 조절, 650ms 안정화, 완료와 저장은 유지합니다. [검증](docs/ENDING_TOLERANCE_V174.md).

v173에서는 Esc 반복, Shift 해제, 버튼 키보드 실행과 창 비율에 따른 오브젝트 잘림을 수정했습니다. 연구실 전체를 표시하며 비율이 다르면 어두운 여백을 사용합니다. [수정과 검증](docs/INPUT_VIEWPORT_V173.md).

v171에서 [문구 정리와 안내 통합](docs/TEXT_GUIDANCE_V171.md)을 적용했습니다. 별도 음악은 사용하지 않으며 기존 환경음과 효과음을 유지합니다.

v168부터 과거에서는 진행 가능한 오브젝트만 강조하며 연구 메모의 클릭과 강조 영역을 실제 책 윤곽에 맞췄습니다. [과거 강조 및 메모 수정](docs/PAST_HINTS_V168.md).

v164에서는 미사용 배포 자산과 테스트 전용 코드를 분리하고, 공통 안내창과 이미지/폰트 재사용을 정리했습니다. [정리 보고서](docs/CLEANUP_OPTIMIZATION_V164.md).

v163의 전력 복구 연출은 유지합니다. 배선 퍼즐의 최종 완료 후 원본 4초 형광등 효과음에 맞춰 전력이 복구됩니다. 소리의 속도/음색/PCM은 그대로이며, 화면 깜빡임만 승인 시안에 맞췄습니다. 기존 완료 처리와 자동저장, 불러오기 상태를 유지합니다. [전력 복구](docs/POWER_RESTORATION_V163.md).

v162의 공통 시간 이동 연출은 유지합니다. 첫 방문과 재방문 모두 같은 소리와 2.85초 연출을 사용합니다. [공통 시간 이동](docs/COMMON_TRAVEL_V162.md).

v161의 이어하기 0.2초 페이드 아웃과 저장된 화면 0.4초 페이드 인은 유지합니다. 정전과 시간대도 그대로 복원하며 긴 시작 연출은 재생하지 않습니다. [이어하기 전환](docs/CONTINUE_FADE_V161.md).

v160의 엔딩 배경 구도 유지, 엔딩 페이드 인, X 제거와 확인 후 메인 화면 복귀도 유지합니다. [엔딩 전환과 검증](docs/ENDING_TRANSITION_V160.md).

v158의 승인된 책장 B4, 메뉴 E2/E3, 일반 부품 장착 I3+V1 및 세 시간대 배경 연출도 포함합니다. [선택 통합 기록](docs/AV_INTEGRATION_V158.md).

v151~v157에서는 과거 고해상도 배경, 누출 수리, 아이템 드래그 장착, 코어 위로 분리, 5×5 부품 결합, 최종 동기화 판정 ±1.0%와 엔딩 화면을 적용했습니다. [최신 진행상황](docs/PROJECT_STATUS.md).

v150에서는 벽시계 단서와 퍼즐 내부 연구 일지를 적용했습니다. [상세](docs/CLOCK_EVIDENCE_V150.md).

v149에서는 보관함의 중앙 고정선은 유지하고 각 걸쇠의 홈 위치를 달리해 고정된 몸체 높이가 서로 달라지도록 했습니다. [홈 구조와 검증](docs/ARCHIVE_NOTCHES_V149.md).

v148에서는 잠긴 보관함의 클릭과 Shift 강조 영역을 작업대 왼쪽 맨 위 서랍에 맞췄습니다. [영역 변경 및 검증](docs/ARCHIVE_LOCATION_V148.md).

v147에서는 보관함의 USB와 기록 자료를 마지막 사용 이후 접을 수 있는 사용 완료 자료 목록으로 표시하도록 했습니다. 다시 열람할 수 있으며 재료 소모, 기존 저장과 미확인 빨간 점 상태는 유지합니다. [상세](docs/INVENTORY_ARCHIVE_V147.md).

v144에서는 [직접 플레이 수정 목록](docs/PLAYTEST_REVISION_20261129.md)의 1~9번을 적용했습니다. 이후 10번과 12~21번, 11번의 자료 분류까지 적용했습니다. 11번 부품 아이콘 개선은 후속 검토 항목입니다.

v143에서는 13개 장면의 대사를 서술형으로 정리하고 확인된 사실, 추정 상태와 예상 결과를 구분했습니다. 진단 화면의 출력 80/100 의미도 일치시켰습니다. 대사 재생 기록을 저장해 재방문과 불러오기에서 반복하지 않습니다. 진행 조건과 아이템, 기존 저장 형식은 유지합니다. v139의 [진행 호환 처리](docs/PROGRESS_COMPATIBILITY_V139.md)도 유지합니다. [현재 진행상황](docs/PROJECT_STATUS.md)을 참고하세요.

## 실행

Windows 배포 ZIP 전체를 압축 해제한 뒤 `TimeEscape/TimeEscape.exe`를 실행합니다.
EXE 옆 `app`과 `runtime` 폴더가 필요합니다. 배포본은 Java 실행 환경을 포함합니다.
최신 시연용 배포: `C:/Users/choiw/Documents/Codex/2026-11-30/time-escape-final/outputs/TIME_ESCAPE.zip`. 압축 해제 후 `TIME_ESCAPE/TIME_ESCAPE.exe`를 사용합니다. 개인 저장과 분리된 시연 저장소 4개를 포함합니다. 이전 일반 v174 배포는 저장소 옆 artifacts에 유지됩니다.

## 개발과 빌드

Eclipse에서 Java 프로젝트로 열고 JDK 21 이상을 사용합니다. 원본은 `src`, Eclipse 컴파일 결과는 `bin`입니다.
저장소 루트 PowerShell에서 다음 명령으로 빌드·패키징합니다. 게임은 자동 실행하지 않습니다.

```powershell
& ./tools/build.ps1 -JavaHome "JDK21경로" -Version 176
python tools/package_windows.py --version 176 --base 174 --zip
```

위 명령은 저장 파일을 제외하는 일반 배포용입니다. 시연용 ZIP은 별도 구성했으며 해당 ZIP을 사용해야 준비된 저장소가 포함됩니다.

패키징에는 `--base`에 해당하는 기존 배포본의 EXE와 runtime이 필요합니다.
새 환경에서는 기준 배포본을 먼저 외부 outputs에 준비해야 합니다.
`build`와 `outputs`는 저장소 밖 `<저장소명>_artifacts`에 생성합니다.
`build`는 성공한 최신 버전만 유지하고, 기존 배포본은 자동 삭제하지 않습니다.
`bin`, `build`, `outputs`는 Git에서 제외합니다. 상세 옵션은 [결과물 경로 안내](tools/ARTIFACTS.md)에 있습니다.

## 검증

```powershell
python test/run_tests.py --java-home "JDK21경로"
```

검증은 게임 창 없이 수행하고 사용자 저장소와 음량 설정을 격리합니다.
범위와 별도 제작 도구 검사는 [테스트 안내](test/README.md)를 참고하세요.

## 주요 조작과 기능

- 배경 오브젝트 클릭으로 조사하고, 연구 노트에서 목표와 아이템을 확인합니다.
- Shift를 누르면 진행 상태에 맞는 상호작용 위치를 강조합니다.
- ?는 도움말, 햄버거 버튼과 Esc는 게임 메뉴를 엽니다. 열린 노트·메뉴에서는 Esc가 닫기·뒤로 가기로 동작합니다.
- 게임 메뉴 순서: 저장, 불러오기, 설정, 메인 메뉴.
- 자동저장 1개와 수동 저장소 4개를 사용합니다. [저장 안내](docs/SAVE_GUIDE.md)
- 설정에서 배경음악, 환경음, 효과음을 각각 조절하고 종료 후에도 유지합니다.
- 개발용 퍼즐 스킵은 [임시 단축키 안내](docs/TEMPORARY_CHEAT.md)를 참고하세요.

## 문서

[현재 문서 목록](docs/README.md) / [진행 데이터](docs/PROGRESSION.md) / [미니게임 제작](docs/MINIGAME_TEAM_GUIDE.md)

[제작 도구](tools/README.md) / [디자인 원본](design/README.md) / [변경 이력](CHANGELOG.md) / [보관 기록](docs/archive/README.md)

[수정사항 실행 계획](docs/REVISION_PLAN_20261127.md)


[v126 미니게임 통합과 추가 개발 목록](docs/MINIGAME_INTEGRATION_V123.md)

[미래 사다리 디자인과 조작](docs/FUTURE_LADDER_V126.md)

[7x7 핵심 부품 결합](docs/FUTURE_ASSEMBLY_V127.md)

[최종 파동 동기화](docs/ENDING_WAVE_V130.md)

정밀 조정대: [v135 구현 안내](docs/PRECISION_BENCH_V135.md)
