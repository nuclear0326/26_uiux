# 연구 서가 디자인 v146

2026-11-29 승인된 책장 중심 시안을 실제 BookshelfPuzzlePanel에 적용했습니다.

## 변경 범위

- 전체 폭을 사용하는 두 책장과 축소한 하단 안내 영역.
- 책 사이 시각 간격 2px. 가운데 위쪽 4칸, 아래쪽 5권은 기존 퍼즐 대상입니다.
- 양쪽은 배경으로만 그리는 고정 장식 책입니다. 마우스/키보드 이벤트 대상이 아니며 책을 배치하거나 꺼내도 위치가 변하지 않습니다.
- 위쪽 가운데 칸에 놓으면 배치/자리 교환, 아래쪽 가운데 영역에 놓으면 회수. 장식 책 또는 서가 바깥에 놓으면 원래 배치를 유지합니다.
- 기존 책등 이미지와 Noto Serif KR / Pretendard 폰트를 그대로 사용합니다. 목재/장식 책 이미지는 각 패널 크기에서 한 번 생성해 재사용합니다.
- 메모 보기, 초기화, 복원 확인은 하단에 유지합니다. 메모를 닫아도 현재 책 배치를 유지합니다.

## 유지한 처리

[v145 진행/메모 안내](BOOKSHELF_DESIGN_V145.md)의 선행 조건과 규칙이 동일합니다. BookshelfPuzzle 모델, 진행 카탈로그, SceneInteractionHandler, GameState, StoryProgress, SaveStore와 대사 파일은 변경하지 않았습니다. 정답 네 권을 배치하고 복원 확인을 눌러야 기존 완료 콜백을 한 번 호출합니다. 기록일지 보상과 자동저장은 기존 실행 관리자 경로를 사용합니다. 완료된 저장은 다시 풀 필요가 없습니다.

## 검증과 배포

실제 패널의 마우스 입력, 장식 영역 드롭 차단, 책장 고정 픽셀, 메모 열람, 완료 콜백을 게임 창 없이 검사합니다. 900×760, 1000×820, 1200×900 화면에서 글씨와 버튼 경계를 확인합니다.

- 적용 화면: 저장소 옆 `../26_uiux_artifacts/outputs/v146-preview`
- EXE: `../26_uiux_artifacts/outputs/uix_v146_windows/TimeEscape/TimeEscape.exe`
- ZIP: `../26_uiux_artifacts/outputs/TIME_ESCAPE_v146_Windows.zip`
- 검증 결과: `../26_uiux_artifacts/outputs/test-validation/results.json`

ZIP 전체를 압축 해제해서 사용하며 EXE 옆 app/runtime 폴더가 필요합니다. 배포본에는 개발용 세이브나 설정 파일을 포함하지 않습니다. 게임 Main과 EXE는 실행하지 않습니다.

최종 회귀 검증: Java 소스 271개 컴파일, 79/79 통과. 게임 창과 EXE 실행 없음.
