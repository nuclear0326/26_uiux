[최신 v174 마지막 동기화 판정 확대](ENDING_TOLERANCE_V174.md)

[v173 입력과 화면 비율 수정](INPUT_VIEWPORT_V173.md)

- [취소된 v169 엔딩 음악 실험](ENDING_BGM_V169.md)

[최신 v168 과거 강조와 메모 클릭 영역](PAST_HINTS_V168.md)

[이전 v167 연구 노트 갱신 최적화](NOTEBOOK_REFRESH_V167.md)

[이전 v166 화면 갱신 요청 최적화](REPAINT_COALESCING_V166.md)

[이전 v165 배경 고정 계산 최적화](BACKGROUND_PREPARATION_V165.md)

[v164 코드와 리소스 정리](CLEANUP_OPTIMIZATION_V164.md)

[v163 원본 소리에 맞춘 전력 복구](POWER_RESTORATION_V163.md)

[v162 공통 시간 이동 연출](COMMON_TRAVEL_V162.md)

[v161 이어하기 페이드 전환](CONTINUE_FADE_V161.md)

[v160 엔딩 전환과 메인 복귀](ENDING_TRANSITION_V160.md)

[v159 엔딩 동기화 소리](ENDING_AUDIO_V159.md)

> v151 분리 기록: [진행상황 세이브 및 결합 조건](<진행상황 세이브 및 결합 조건.md>) — 원본의 기능 수정과 복사본의 연출/사운드 작업을 병행합니다.

> 2026-11-29 v138: 시간 연결 복구 PZ031 적용. 주소칩 배치와 설계도 규약 비교, 최종 파동 동기화 개방 및 자동저장. [상세](TIME_LINK_V138.md). 게임 창 실행 없이 검증하며 배포 EXE는 기존 v135입니다.

> 2026-11-29 v137: 미래 코어 안전 분리 PZ030 적용. 임시 출력 퍼즐은 새 진행에서 제외하며 이전 코어 획득 저장은 유지합니다. [적용 내용](CORE_SEPARATION_V137.md). 게임은 실행하지 않았습니다.

# 개발 문서 안내

기준: 2026-11-29 작업 트리 / v158. [승인된 연출/사운드 통합](AV_INTEGRATION_V158.md)을 완료했습니다. [직접 플레이 수정 목록](PLAYTEST_REVISION_20261129.md)의 16~21번은 v152~v157에서 적용했고, [후속 연출 목록](av/NEXT_EFFECTS_V158.md)의 상단 최신 결정을 확인합니다. 엔딩, 이어하기, 시간 이동, 전력 복구는 v159~v163에서 적용 완료했습니다. 현재 가이드는 아래 목록을 사용합니다.
소스와 문서가 다르면 현재 소스를 확인하고 가이드를 함께 갱신합니다.

## 현재 사용하는 문서

[현재 진행상황](PROJECT_STATUS.md) / [진행 데이터 관리](PROGRESSION.md) / [저장 안내](SAVE_GUIDE.md) / [메뉴 자산 출처](assets/MENU_ASSETS.md)

| 문서 | 용도 |
|---|---|
| [엔딩 화면](ENDING_SCREEN_V157.md) | 세 좌표와 확장 시간선, 확정 문구, 닫기와 저장 검증 |
| [최종 시간 동기화](ENDING_SYNC_V156.md) | 상단 표시 정리, ±1.0% 판정과 완료/저장 검증 |
| [핵심 부품 결합 5×5](FUTURE_ASSEMBLY_V155.md) | 기존 규칙/디자인 유지, 보상과 저장 검증 |
| [코어 안전 분리 개선](CORE_SEPARATION_V154.md) | 모듈과 정비 도면, 위쪽 드래그, 보상/저장 검증 |
| [아이템 드래그 장착](ITEM_DRAG_V153.md) | 조정된 대체 부품 장착, 취소/조건/저장 검증 |
| [정밀 조정대 누출 수리](PRECISION_LEAK_V152.md) | 누출 진단, 패킹 장착과 재가압 확인, 저장/진행 연결 |
| [과거 배경 정리](PAST_BACKGROUND_V151.md) | 보정 자산의 실제 해상도와 한계, 기존 좌표 유지, 배포 검증 |
| [사용 완료 자료 보관](INVENTORY_ARCHIVE_V147.md) | 자료별 마지막 사용, 접기와 열람, 빨간 점/저장 보존 |
| [연구 서가 디자인](BOOKSHELF_DESIGN_V146.md) | 넓은 책장, 고정 장식 책과 가운데 책 드래그 |
| [장치 진단](DEVICE_DIAGNOSTIC_V136.md) | 치수선과 다중 파형 직접 드래그, 보정 기록, 저장 호환 |
| [초반 진행](OPENING_TIMELINE.md) | 현재 시작, 작동 실패, 로그 분석, 수리와 재방문 |
| [과거 연구 보관함](ARCHIVE_LOCK_V133.md) | 걸쇠 5개 잠금 해제, 보상과 저장 연결 |
| [코어 설계도 복원](CORE_BLUEPRINT_V134.md) | 조각 드래그, 성공 시 재료 소비와 설계도 보상 |
| [미니게임 제작](MINIGAME_TEAM_GUIDE.md) | 모델·패널·창, 완료 처리, 등록과 저장 호환 |
| [대사 편집](DIALOGUE_GUIDE.md) | 시작 및 실패 대사, 외부 파일, 타이핑과 조작 |
| [임시 스킵 키](TEMPORARY_CHEAT.md) | Shift+8+9+0, 단계별 스킵과 제거 방법 |
| [디자인 규칙](ui-design-guidelines.md) | 공통 창, 지정 폰트, 메뉴와 입력 |
| [주파수 예제](examples/frequency/verify.ps1) | 게임에 등록하지 않은 팀원 학습용 예제 검증 |
| [빌드·배포 경로](../tools/ARTIFACTS.md) | 외부 결과물 폴더와 자동 정리 |

## 보관 문서

[보관 문서 목록](archive/README.md)은 취소된 기획과 버전별 분석·검증 기록입니다.
현재 구현을 설명하는 지침으로 사용하지 않습니다. 파일은 삭제하지 않았습니다.
이번 정리는 문서와 문서 참조만 변경했으며 게임을 실행하지 않았습니다.

- [v130 최종 파동 동기화](ENDING_WAVE_V130.md)

- [정밀 조정대 수리와 부품 조정 v135](PRECISION_BENCH_V135.md)

- [v148 잠긴 보관함 위치 적용](ARCHIVE_LOCATION_V148.md)

- [v149 보관함 걸쇠 홈 구조](ARCHIVE_NOTCHES_V149.md)

- [v150 벽시계 단서와 연구 일지](CLOCK_EVIDENCE_V150.md)
