# 원본 소리에 맞춘 전력 복구 v163

2026-11-29 승인 시안 02 적용. 화면은 소리를 따르며 소리는 편집하지 않습니다.

## 적용 내용

- 기존 형광등 녹음의 1~5초 연속 구간을 그대로 사용합니다. 기존 menu_start.wav 첫 4초와 동일한 PCM입니다. 유리 파손음은 포함하지 않습니다.
- 48kHz stereo PCM16 / 4초. 속도, 피치, EQ, 내부 자르기, 반복, 페이드, 추가 레이어 없음. 기본 재생 이득은 1.0이며 전체 음량/효과음 설정만 곱합니다.
- 10ms 단위의 승인된 밝기 곡선으로 소리의 접점 순간에 깜빡입니다. 3.41~4.00초에 안정된 밝기로 전환합니다. 음원 분석은 제작 시 완료했으므로 게임 시작/화면 갱신 중 분석하지 않습니다.
- 음원은 별도 오디오 작업에서 준비하며 실제 재생 위치에 화면을 맞춥니다. 오디오 없음/장치 오류/시계 정지/준비 지연에는 화면 시간으로 진행합니다. 취소 이후 늦게 소리가 나지 않습니다.

## 진행 처리

배선 최종 완료 → 기존 GameState 완료 → GameController의 기존 화면 갱신/자동저장 → GameScenePanel의 전원 상태 변경 시 연출 시작입니다. 완료 처리나 저장을 소리 종료에 묶지 않습니다. 기존 난이도 단계, 보상, 소비, 저장 형식과 일회 대사는 변경하지 않았습니다.

저장 복원은 restorePowered로 즉시 밝기를 복원하며 재생하지 않습니다. 시간대 재방문/반복 갱신도 재생하지 않습니다. 정전 전환/다른 시간대 이동/화면 숨김/제거에서는 진행 중 효과음을 정지합니다. Shift, 날씨, 다른 배경 연출과 v162 공통 이동 연출은 유지합니다.

## 파일

- `src/assets/audio/sfx/power_restore.wav`: 승인 원본 PCM
- `src/assets/audio/power_restore_curve.txt`: 승인 밝기 곡선
- [음원 크레딧](../src/assets/audio/POWER_RESTORATION_CREDITS.txt)
- PowerRestoration: 밝기 데이터 조회
- PowerRestorationPlayback: 실제 소리 시계 및 오류 시 대체 진행
- GameScenePanel / GameAudio: 기존 화면과 오디오 서비스 연결

## 검증

VerifyPowerRestoration163과 VerifyPowerAudio163은 실제 게임 창이나 오디오 장치를 만들지 않습니다. 실제 완료 경로와 임시 저장소, 음원 시계 대역으로 완료/취소/오류/중복/재로드를 검사합니다.

- Java 303개 컴파일, 전체 비실행 회귀 95/95 통과.
- 별도 VerifyLighting 441개 밝기/장면 검사 통과.
- 승인 시안의 원본 PCM과 밝기 데이터가 배포 JAR에 그대로 포함됨을 바이트 비교로 확인.
- v162와 비교하여 기존 자산 전체 및 진행/완료/저장/컨트롤러 클래스가 동일함을 확인. 변경은 오디오 서비스와 전력 복구 표시 연결 범위입니다.
- EXE 연결 설정, ZIP CRC, 내장 JAR/EXE 일치, 개인 저장 파일 미포함 검증 통과.
- Game Main, EXE, JFrame/JDialog, 실제 오디오 장치를 실행하지 않았습니다.

원본 PCM SHA256: `cc9ce1ae2d10899f64cbff99be403898560ec120e9aeae8d01d32a95a7531493`

배포: 저장소 옆 `../26_uiux_artifacts/outputs/uix_v163_windows/TimeEscape` 및 `../26_uiux_artifacts/outputs/TIME_ESCAPE_v163_Windows.zip`.
