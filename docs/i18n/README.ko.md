# LaneDeck — 가이드 및 개요

LaneDeck은 경쟁 수영 선수, 마스터즈 팀 및 수영 코치를 위해 설계된 오프라인 우선(offline-first) 전문 수영 컴패니언 앱입니다. 풀사이드 4색 스윕핸드 페이스 시계, CSS(Critical Swim Speed) 계산, SWOLF 영법 효율 추적, 물에 젖은 손으로도 다룰 수 있는 셋 덱 관리를 결합했습니다.

## 주요 기능

- **풀사이드 페이스 시계**: 밝은 풀사이드와 방수 환경에 최적화된 아날로그/디지털 4색 스윕핸드 타이머.
- **CSS(Critical Swim Speed) 계산기**: 400m 및 200m 타임 트라이얼을 통해 100m 기준 임계 페이스를 즉시 계산합니다.
- **SWOLF 트래커**: 수영 골프 최적화를 위한 실시간 스트로크 카운팅 및 인터벌 타이밍.
- **젖은 손 세트 덱 관리**: 물방울 걱정 없이 맞춤형 수영 워크아웃과 반복 세트를 원활하게 관리합니다.
- **빠른 설정 타일 및 위젯**: 알림창이나 홈 화면에서 페이스 시계를 즉시 실행합니다.
- **제미나이 화이트ボード OCR**: 오프라인에서 코치의 화이트보드를 스캔하여 손글씨를 구조화된 디지털 세트로 변환합니다.
- **이중 티어 구조**: 클라우드 동기화 및 고급 분석을 위한 선택적 Pro 업그레이드가 포함된 완전한 기능의 무료 오프라인 티어.

## 기능 비교표

| 기능 | 무료 티어 (Free) | Pro 티어 |
| :--- | :---: | :---: |
| 풀사이드 페이스 시계 및 타일 | 예 | 예 |
| CSS & SWOLF 계산기 | 예 | 예 |
| 젖은 손 세트 덱 | 예 | 예 |
| 화이트보드 OCR 스캔 | 로컬 전용 | 클라우드 확장 |
| 고급 인터벌 분석 | 기본 | 전체 |
| 클라우드 동기화 및 백업 | 아니요 | 예 |

## 빌드 지침

1. JDK 17 및 Android SDK 35 (`ANDROID_HOME`)가 구성되어 있는지 확인하세요.
2. 디버그 빌드 실행:
   ```bash
   ./gradlew assembleFossDebug
   ```
3. 전체 QA 및 검증 실행:
   ```bash
   powershell -ExecutionPolicy Bypass -File ../../scripts/verify-app.ps1 -AppSlug lane-deck
   ```

## 개인정보 처리방침

LaneDeck은 텔레메트리나 추적이 전혀 없는 100% 오프라인 우선 앱입니다. 전체 정책은 [Northfield Software LTD 개인정보 처리방침](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck)에서 확인하세요.

## 라이선스

Copyright 2026 Northfield Software LTD. Apache-2.0 라이선스에 따라 라이선스가 부여됩니다.
