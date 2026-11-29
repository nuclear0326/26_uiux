# v133 과거 연구 보관함 잠금 해제

적용일: 2026-11-29. 게임 창이나 EXE를 실행하지 않고 실제 패널을 이미지로 렌더링합니다.

## 진행과 조작

책장 PZ022 → 연구 기록일지 ARCHIVE_LOG 획득 → 과거에서 일지 읽기 ACT_READ_ARCHIVE → 작업대 아래 서류 보관함 PAST_ARCHIVE → PZ032 완료입니다. 일지를 소유하기만 해서는 열리지 않습니다.

걸쇠 5개를 위아래로 드래그하여 홈을 기준선에 맞추고 놓으면 고정됩니다. 잘못 놓은 걸쇠만 원위치로 돌아옵니다. 고정된 걸쇠는 움직이지 않습니다. 5개를 고정하면 보관함 열기가 활성화되고 이 버튼을 눌러야 완료합니다. 초기화는 전체 걸쇠를 되돌리며, 닫으면 부분 진행은 버립니다. 기존 개발용 Shift+8+9+0은 한 번만 완료 처리합니다.

## 보상과 저장

- CORE_BLUEPRINT_PIECES: 코어 설계도 조각 묶음. 연구 노트 아이템 그림, 획득 알림과 미확인 표시를 공통 시스템으로 사용합니다.
- 연구 기록일지는 소비하지 않습니다. 새 방은 열리지 않습니다.
- 공통 PuzzleRunner → GameState.complete → GameController → GameSession.saveAuto 경로를 사용합니다. 패널은 아이템이나 저장을 직접 처리하지 않습니다.
- PZ032 완료 상태와 조각, 미확인 상태는 기존 스키마 2로 자동/수동 저장합니다. 기존 저장의 완료 기록과 보상은 소급 취소하거나 재지급하지 않습니다.
- 새 진행에서는 PZ032 완료 후 현재 시계 PZ023이 열립니다. 기존 저장에서 이미 PZ023 이후라면 기존 경로를 계속할 수 있습니다.
- 관리표의 다음 PZ027 에너지 코어 설계도 복원은 아직 미구현입니다. 조각을 유지하고, 현재는 기존 현재 재방문 경로로 이어집니다.

## 파일 역할

| 파일 | 역할 |
|---|---|
| src/timeescape/puzzle/ArchiveLockPuzzle.java | 독립된 걸쇠 위치, 허용 오차와 고정 규칙 |
| src/timeescape/ui/ArchiveLockPanel.java | 드래그, 초기화, 완료 및 취소 입력 |
| src/timeescape/ui/ArchiveLockArt.java | 승인한 황동 걸쇠와 공통 창 디자인 |
| src/timeescape/ui/BlueprintPiecesIcon.java | 조각 묶음 아이템 그림 |
| src/assets/progression/game.properties | PZ032 선행 조건과 보상, 다음 단계 조건 |
| test/VerifyArchiveLock133.java | 실제 드래그와 공통 완료/저장 검증, 화면 이미지 |

## 검증

Java 소스 243개 컴파일 성공, 전체 headless 검증 68/68 통과. 마지막 안내 문구와 화면 크기 조정 후 관련 검증 2/2도 다시 통과했습니다. 실제 게임 실행 및 수동 플레이 검증은 수행하지 않았습니다.

신규 검증 58개 조건: 오차 경계, 잘못된 위치, 고정 후 보호, 초기화, 세 화면 크기, 실제 마우스 드래그, 영역 밖 해제, 취소, 중복 완료 차단, 개발 스킵, 일지 읽기 조건, 완료 전 보상 차단, 자동저장 재로드, 수동저장 읽음 상태, 기존 시계 완료 저장 호환을 확인합니다.

전체 검증 결과는 저장소 밖 `26_uiux_artifacts/outputs/test-validation/results.json`에 저장합니다. 적용 화면은 `outputs/v133-preview`, 배포 파일은 `outputs/uix_v133_windows/TimeEscape`와 `outputs/TIME_ESCAPE_v133_Windows.zip`입니다. 배포에는 세이브 파일을 포함하지 않습니다.
