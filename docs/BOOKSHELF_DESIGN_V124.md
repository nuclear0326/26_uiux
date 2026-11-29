# 책장 디자인 v124

확인일: 2026-11-28

## 적용

- `HotspotCatalog`: 원본 과거 배경의 x755~885, y216~314에 있는 책 한 묶음만 클릭 및 강조합니다. 개별 책 다각형을 합쳐 책 사이 틈과 선반을 제외합니다.
- `ObjectHighlightEffect`: 해당 책 묶음에 가는 금빛 윤곽을 더합니다. 준비된 오브젝트만 이펙트를 그리고, 기존 Shift/휠 해제 페이드를 공유합니다.
- `GameScenePanel`: 책 묶음의 밝기 보존 마스크 번짐 폭만 축소합니다. 배경 50% 어두움과 다른 오브젝트는 그대로입니다.
- `BookshelfPuzzlePanel`, `BookShelfStyle`: 목재 선반과 세로 책등 제목을 사용합니다. 배치된 책은 위 선반에서 확인하며 아래 선택 영역에는 배치됨으로 표시합니다. 아래 책을 다시 눌러 회수하는 기존 동작도 유지합니다.
- 퍼즐 모델, 완료 콜백, 보상, 선행 조건, 저장 형식은 변경하지 않습니다.

## 자산 및 폰트

[책등 텍스처](../src/assets/images/bookshelf_spines.png)는 내장 이미지 생성 도구로 만든 5열 원본 아틀라스입니다. 게임에서는 같은 이미지를 한 번만 읽고 다섯 영역으로 나누어 그립니다. 글자와 문양은 이미지에 넣지 않고 Java2D로 표시합니다. 게임 시작 시에는 이 이미지를 읽지 않습니다.

생성 프롬프트: Production game texture atlas, five antique leather BOOK SPINES, no typography, no symbols. EXACTLY FIVE equally wide vertical columns edge to edge, each narrow front-facing rounded book spine, 1:4 proportions. Worn brown, olive brown, burgundy, charcoal brown, moss green. Realistic antique laboratory leather grain and rubbed corners. Modest binding ribs only near top and bottom, central 65 percent plain dark leather for vertical Korean titles. No broad covers, background, gaps, text or icons. Orthographic opaque atlas.

제목과 세로 책 이름: Noto Serif KR SemiBold. 설명: Pretendard Regular. 버튼: Pretendard SemiBold.

## 검증 범위

게임 Main과 EXE를 실행하지 않고 headless 환경에서 컴파일, 실제 패널 렌더링과 테스트를 수행합니다. `VerifyBookshelf124`는 두 지원 크기에서 클릭 영역과 배치 칸이 화면에 표시되는지, 틀린 책 배치 후 회수/교체, 정상 완료 1회, 강조 범위 제외를 확인합니다. `VerifyExpanded123`은 보상, 자동저장, 재로드 및 구버전 저장 호환성을, `VerifyHighlight113`은 강조 조건 및 자연스러운 해제를 검증합니다.

배포: 저장소 밖 `26_uiux_artifacts/outputs/uix_v124_windows/TimeEscape`. ZIP은 `TIME_ESCAPE_v124_Windows.zip`이며 저장 파일을 포함하지 않습니다.

최종 결과: Java 소스 223개 컴파일, 회귀 검증 61개 통과. 마지막 글자 여백 수정 후 관련 2개 검증 재통과. 배포 JAR와 빌드 내용 일치, ZIP 전체 무결성 및 폴더 내용 일치, 저장 파일 미포함 확인. 기존 BookshelfPuzzle, GameState, PuzzleRunner, SaveStore, SaveQueue, SceneInteractionHandler 클래스는 v123과 바이트 단위로 동일합니다. 실제 게임은 실행하지 않았습니다.
