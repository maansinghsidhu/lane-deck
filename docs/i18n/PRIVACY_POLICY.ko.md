# 개인정보 처리방침 — LaneDeck

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (마아니 싱 / Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**패키지 ID:** `com.northfield.lanedeck`

## 1. 로컬 우선 및 오프라인 아키텍처
LaneDeck은 계정 없이 풀사이드에서 완전히 오프라인으로 작동하도록 설계되었습니다. 워크운동 덱, CSS(Critical Swim Speed) 테스트 기록, SWOLF 영법 로그 및 디스플레이 기본 설정은 기기의 암호화된 Room SQLite 데이터베이스와 Jetpack DataStore에 로컬로 저장됩니다. 당사는 분석, 행동 텔레메트리 또는 제3자 광고 식별자를 수집하지 않습니다.

## 2. 선택적 Google 로그인 및 클라우드 스쿼드 동기화
Pro 및 동기화 화면 내에서 Google Credential Manager를 통해 로그인을 선택하는 경우:
- 인증에는 Google Identity Platform 테넌트 격리(`lane-deck-fw42h`)가 사용됩니다.
- 로그인한 UID와 이메일은 테넌트 잠금 보안 규칙으로 보호되는 명명된 Cloud Firestore 데이터베이스(`lane-deck`) 내에서 개인 문서의 범위를 지정하는 데만 사용됩니다.
- 언제든지 로그아웃할 수 있으며, 로컬 덱은 오프라인에서도 계속 액세스할 수 있습니다.

## 3. 선택적 코치 화이트보드 OCR (Firebase AI Logic)
Pro 사용자가 화이트보드 메모나 첨부된 훈련 사진에서 **덱으로 가져오기**를 탭하면 선택한 이미지와 코치 속기 프롬프트가 TLS를 통해 Firebase AI Logic(`gemini-2.5-flash`)으로 전송되어 덱의 구조화된 워크아웃 블록을 구문 분석하는 데만 엄격하게 사용됩니다. 이미지는 절대 판매되거나 광고에 사용되거나 백그라운드에서 스캔되지 않습니다. 오프라인이거나 구성되지 않은 경우 LaneDeck은 기기 내 결정론적 파서로 대체됩니다.

## 4. Google Play 결제
구독(`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) 및 평생 잠금 해제(`lanedeck_pro_lifetime`)는 Google Play Billing Library v8에 의해서만 독점적으로 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수신하거나 저장하지 않습니다.

## 5. 내보내기 및 권한
- `POST_NOTIFICATIONS` 및 `FOREGROUND_SERVICE_SPECIAL_USE`: 활성 풀사이드 출발 타이머 알림을 시작할 때만 사용됩니다.
- CSV, JSON 및 코팅된 킥보드 PDF 내보내기는 앱 범위 파일에 기록되거나 명시적인 사용자 공유를 위해 표시됩니다. 내보낸 스프레드시트는 CSV 수식 접두사를 중립화합니다.

## 6. 데이터 삭제 및 지원
클라우드 동기화된 덱 삭제를 요청하거나 개인정보 관련 질문이 있는 경우 `maanindersinghsidhu@gmail.com`으로 문의하거나 Northfield Software LTD, 89 Queens Head Road, Birmingham, UK로 우편을 보내주세요.
