# SEAM Backend (Spring Boot)

사용자 조건, 안내 콘텐츠, 타임라인, 현장 체험 등의 핵심 비즈니스 로직을 제공하는 Spring Boot 백엔드 애플리케이션입니다.

## 기술 스펙
- **Java**: 21
- **Framework**: Spring Boot 3.2.0
- **Database**: H2 (In-Memory)
- **API Documentation**: SpringDoc OpenAPI (Swagger 3)

## 프로젝트 개요
이 프로젝트는 프론트엔드에서 화면을 구성할 때 필요한 API와 데이터 흐름을 다룹니다. 각 기능은 `Controller` → `Service` → `Entity` / `Repository` 계층 구조로 명확히 분리되어 있습니다.

## 기획/화면 문서와 코드 매핑
기획 문신의 요구사항 항목들은 백엔드의 각 API 엔드포인트와 1:1로 매핑되며, 프론트엔드는 아래 구조를 참고하여 화면을 연동합니다.

### 핵심 도메인별 연결 구조
- **사용자 조건 관리 (`UserConditionController` / `/api/conditions`)**
  - **기능**: 비자 상태, 거주지, 근무지, ARC 만료일 등 사용자 상태 관리
  - **연동 화면**: 프론트엔드 사용자 프로필 및 조건 설정 화면

- **안내 콘텐츠 (`GuideContentController` / `/api/guides/sync`)**
  - **기능**: 가이드/안내 문구, 카테고리별 콘텐츠 동기화 및 오프라인 플래그 제공
  - **연동 화면**: 프론트엔드 가이드/안내 화면

- **타임라인 (`TimelineController` / `/api/timelines/{userId}`)**
  - **기능**: 사용자별 작업 목록, 상태 변경, 우선순위 및 선행 과제 연산 처리
  - **연동 화면**: 프론트엔드 마이페이지 및 진행 상황 타임라인 화면

- **현장 체험 (`FieldExperienceController` / `/api/experiences`)**
  - **기능**: 현장 체험 신청, 개인정보(PII) 검증, 중복 신청 방지, 승인/반려 관리
  - **연동 화면**: 프론트엔드 체험 신청 및 관리자 심사 화면

### 데이터 처리 흐름
1. 프론트엔드 요청 발생 (`Controller`)
2. 입력값 검증(`DTO` Validation) 및 커스텀 예외(`ApiException`) 핸들링
3. 비즈니스 로직 처리 (`Service`)
4. 데이터베이스 연동 및 영속화 (`Entity` & `Repository`)

## 실행 및 테스트 방법

### 1. 애플리케이션 실행
Maven Wrapper를 사용하여 애플리케이션을 구동합니다.
```bash
# macOS / Linux
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
