> v127의 7×7 구현 이력입니다. 현재는 [v155 5×5](FUTURE_ASSEMBLY_V155.md)를 사용합니다. 현재 PZ025 완료 후에는 PZ031을 진행합니다.

# 핵심 부품 결합 v127

확인일: 2026-11-28

## 규칙과 화면

- 미래 중앙 시간 장치의 PZ025를 7x7, 총 49개 모듈의 접점 연결 퍼즐로 변경했습니다.
- 각 모듈을 클릭하면 접점이 시계 방향으로 90도 회전합니다. 모듈 위치는 바뀌지 않습니다. 별도의 회전 버튼은 제거했습니다.
- 작동 확인 시 모든 이웃 접점이 서로 맞고, 외곽으로 열린 접점이 없으며, 49개 모듈이 하나로 연결되어 있어야 완료됩니다. 서로 분리된 연결망은 통과하지 않습니다.
- 완성된 연결망을 먼저 만든 다음 각 모듈을 회전시켜 시작 배치를 구성합니다. 재진입과 초기화는 같은 시작 배치로 돌아갑니다. 실제 해결 가능한 배치이며 생성 시 완성 연결망도 검증합니다.
- 사전 시안은 디자인 참고용이었습니다. 실제 타일 배치는 해결 가능한 연결망을 기준으로 달라집니다.
- 낡은 금속 하우징과 구리 접점을 적용하고, 목표와 조작 안내 및 초기화/작동 확인/조사 종료 버튼은 하단에 배치했습니다. 기존 Noto Serif KR SemiBold와 Pretendard 역할별 폰트를 사용합니다.

## 유지한 진행 처리

PZ024 및 PZ003 완료 후 진입합니다. 확인 전이나 미완료 종료 시에는 부품 소비, 보상 지급 또는 저장을 하지 않습니다. 성공 시 기존 PuzzleRunner가 CORE와 STABILIZER를 소비하고 CORE_ASSEMBLY를 미확인 아이템으로 지급하며 PZ026을 개방합니다. 자동저장과 저장 형식, 완료한 퍼즐의 불러오기 처리는 유지합니다. 기존 개발 스킵도 유지합니다.

## 파일 역할

- `FutureAssemblyPuzzle`: 연결망 생성, 회전과 완료 판정. 화면 코드와 분리했습니다.
- `FutureAssemblyBoard`: 49개 버튼의 클릭 처리와 금속/접점 렌더링. 그림과 판정이 동일한 접점 데이터를 사용합니다. 크기별 접점 이미지를 캐시하고 하우징 이미지는 최초 사용 시 한 번 읽습니다.
- `FuturePuzzlePanel`: 미래 퍼즐 진입점과 공통 완료 콜백 유지. 이전 두 화살표 및 회전 버튼 코드는 제거했습니다. 초기화 후 제거된 버튼에서 늦게 발생한 입력도 무시합니다.

## 디자인 자산

[모듈 하우징](../src/assets/images/assembly_module_body.png)은 승인된 시안을 참고해 내장 이미지 생성 도구로 제작한 투명 PNG입니다. 실제 접점은 Java2D로 그려 방향 판정과 일치시킵니다.

생성 프롬프트: One blank square gunmetal module tile from approved TIME ESCAPE mockup, orthographic front view, centered with small transparent margin. Clipped corners, dark steel rim with silver bevel, worn brushed gray metal face, one recessed slotted screw at upper left. Remove all copper paths, ports, text, digits, cursor and background. Opaque blank face for code-drawn copper contacts, transparent outside, mild upper-left lighting, readable at small size.

## 검증 범위

`VerifyAssembly127`은 정답 연결망, 전체 타일의 4회 회전 복원, 해결 가능한 초기 배치, 외곽과 이웃 접점 오류, 분리된 연결망 거부를 검증합니다. 실제 마우스로 49개 모듈을 조작하고 초기화 후 늦은 입력과 종료 후 조작, 완료 1회, 1000x820 및 900x760 레이아웃을 확인합니다.

실제 PuzzleRunner와 임시 SaveQueue를 연결해 미완료 및 오답 시 보상 없음, 정답 확인 후 기존 완료 효과와 동일, 자동저장 1회, 불러오기 후 보상과 다음 단계 개방을 검증합니다. 게임 Main이나 EXE는 실행하지 않으며 적용 화면은 실제 패널을 오프스크린으로 렌더링합니다.

최종 검증: Java 소스 231개 컴파일 및 회귀 검증 64개 통과. 배포 JAR와 빌드 파일, ZIP과 배포 폴더의 내용 일치, 저장 파일 미포함을 확인했습니다. GameState, PuzzleRunner, SaveStore, SaveQueue, SceneInteractionHandler와 미래 사다리 모델 및 렌더러는 v126과 바이트 단위로 동일합니다. 게임 Main과 EXE는 실행하지 않았습니다.
