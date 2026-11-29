# 시계 맞추기 v125

확인일: 2026-11-28

## 조작과 디자인

- 진입 위치와 조건은 현재 연구실 벽시계, 과거 연구 기록일지 읽기 이후로 동일합니다.
- 초기 시각은 12:00입니다. 시침/분침을 직접 잡아 회전하고 놓으면 각각 1시간/5분 단위로 확정됩니다.
- 겹친 바늘은 중심에 가까운 구간에서 시침, 바깥 구간에서 분침을 선택합니다. 실제 입력 판정 폭은 바늘보다 넓어 잡기 쉽습니다. 중심 축 자체를 누르면 선택되지 않습니다.
- 누르는 동안 바늘은 포인터를 따라가며 설정 시각은 가장 가까운 눈금을 표시합니다. 바늘을 놓기 전에는 모델을 바꾸지 않습니다.
- 범위 밖 놓기, 포커스 상실, 크기 변경 및 드래그 중 Esc는 이전 시각으로 복귀합니다. 드래그하지 않을 때 Esc는 기존 공통 창의 종료 동작을 유지합니다.
- 정답을 맞추어도 시각 확인을 누르기 전에는 완료되지 않습니다. 초기화는 12:00으로 돌아갑니다. 기존 개발 스킵과 완료/취소의 단일 처리도 유지합니다.
- 시계 숫자/눈금과 바늘은 코드로 그립니다. 제목은 Noto Serif KR SemiBold, 본문과 버튼은 기존 Pretendard 역할별 폰트를 사용합니다.

## 수정 범위

`ClockFocusPanel`은 마우스 입력과 하단 안내를, `ClockDialRenderer`는 시계 질감과 숫자/바늘을 담당합니다. 정적 시계 화면은 크기별 마지막 이미지 한 장을 캐시하고, 움직이는 바늘만 별도로 그립니다. 질감은 해당 퍼즐이 처음 표시될 때 한 번 읽습니다.

ClockFocusPuzzle의 규칙과 목표 시각, 진행 카탈로그, PuzzleRunner, 보상/저장 코드와 저장 형식은 변경하지 않습니다. PZ023 완료로 CLOCK_RECORD가 미확인 아이템으로 지급되고 기존 자동저장 및 PZ024 개방이 이어집니다.

## 자산

[시계 본체 질감](../src/assets/images/clock_focus_body.png)은 승인된 시안을 기준으로 내장 이미지 생성 도구에서 제작한 투명 PNG입니다. 바늘, 숫자, 눈금과 문자는 포함하지 않습니다.

프롬프트: Extract and recreate only the antique round wall clock body from approved TIME ESCAPE UI. Front-facing orthographic circle, centered square canvas, 3 percent transparent margin. Worn dark brown rim and thin tarnished brass inner rim, warm beige aged paper face, faint glass reflection near upper-left edge. Blank face with no numbers, ticks, hands, hub, letters or symbols. Preserve opaque face and genuine transparency outside. Restrained realistic antique laboratory texture.

## 검증

`VerifyClock125`는 실제 마우스 이벤트로 모든 시간/5분 눈금, 12시 경계, 반올림, 바늘 겹침, 범위 밖 놓기, 포커스/크기 변경 취소, Esc, 우클릭 무시, 초기화 후 늦은 입력, 완료 1회와 개발 스킵을 검사합니다. 1000x820과 900x760에서 안내 및 버튼 경계를 확인합니다.

실제 패널을 PuzzleRunner 및 임시 SaveQueue에 연결해 정답 배치만으로는 보상 없음, 확인 후 원래 완료 효과와 동일, 자동저장 한 번, 재로드 후 기록과 미래 퍼즐 개방 유지도 검사합니다. 기존 VerifyExpanded123의 버튼 입력 검증은 동일 결과를 만드는 드래그 이벤트로 교체했습니다.

게임 Main과 EXE를 실행하지 않습니다. 배포 ZIP에는 사용자 저장 데이터를 넣지 않습니다.

최종 검증: Java 소스 225개 컴파일 및 회귀 검증 62개 통과. 배포 JAR와 빌드 파일, ZIP과 배포 폴더의 내용 일치 및 저장 파일 미포함을 확인했습니다. ClockFocusPuzzle, GameState, PuzzleRunner, SaveStore, SaveQueue, SceneInteractionHandler 클래스는 v124와 바이트 단위로 동일합니다. 실제 게임 창은 실행하지 않았습니다.
