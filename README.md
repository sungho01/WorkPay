# WorkPay

소규모 매장의 직원 참여, 근무 일정, 출퇴근 승인과 급여 조회를 관리하는 백엔드 API 프로젝트입니다.

사장이 매장을 생성하고 직원을 승인한 뒤 근무 일정을 등록하면, 직원은 출퇴근을 기록할 수 있습니다. 사장이 확정한 근무시간만 급여 계산에 반영됩니다.

## 주요 기능

### 회원과 인증

- 회원가입 및 로그인
- JWT Access Token 기반 인증
- BCrypt 기반 비밀번호 암호화 저장 및 검증
- 일관된 오류 응답을 위한 전역 예외 처리

`SecurityConfig`에 등록한 `PasswordEncoder` Bean을 사용해 회원가입 시 `passwordEncoder.encode()`로 비밀번호를 저장하고, 로그인 시 `passwordEncoder.matches()`로 입력값과 저장된 해시를 검증합니다.

### 매장과 직원

- 매장 생성 및 고유 초대 코드 발급
- 매장 생성 응답에서 후속 API 호출에 사용할 매장 ID 제공
- 초대 코드와 시급을 이용한 직원 참여 신청
- 참여 대기 직원 조회
- 참여 승인 및 반려
- 동일 회원의 동일 매장 중복 참여 방지

### 근무 일정

- 직원의 요일별 반복 근무 일정 등록
- 일정 수정 및 일괄 삭제
- 매장 전체, 직원별, 본인 일정 조회

### 출퇴근과 급여

- 근무 일정과 연결한 출근 및 퇴근 기록
- 예정 시간과 실제 시간 비교를 통한 NORMAL, NEED_REVIEW, UNSCHEDULED 판정
- 사장의 출퇴근 기록 승인 및 반려
- 승인된 기록을 기준으로 매장 전체 또는 본인 급여 조회
- 승인 근무시간에서 승인 휴게시간을 차감한 급여 계산
- 자정을 넘기는 승인 근무시간 계산

## 기술 스택

- Java 17
- Spring Boot 4.0.6
- Spring MVC
- Spring Data JPA
- Spring Security
- JJWT 0.12.6
- Bean Validation
- MySQL 8
- Gradle
- JUnit 5

## 도메인 설계

### StoreMember

회원의 역할을 회원 자체가 아니라 매장과 회원의 관계에 부여했습니다. 따라서 한 회원이 매장마다 다른 역할을 가질 수 있습니다.

- 역할: OWNER, WORKER
- 직원 상태: PENDING, ACTIVE, REJECTED, INACTIVE

주요 상태 전이는 다음과 같습니다.

```text
PENDING ── 승인 ──> ACTIVE
    └──── 반려 ──> REJECTED
```

INACTIVE는 직원이 더 이상 해당 매장에서 활동하지 않는 상태를 표현하기 위해 정의했습니다.

동일 회원이 같은 매장에 두 번 참여할 수 없도록 `member_id`와 `store_id`에 복합 유니크 제약을 적용했습니다. 직원 참여 신청 시 요청 시급이 최저시급 이상인지 검증하고, 검증을 통과한 시급을 StoreMember에 저장합니다.

### Attendance

출근 기록은 퇴근 후 바로 급여에 반영되지 않고 사장의 승인 절차를 거칩니다.

```text
CLOCKED_IN ── 퇴근 ──> PENDING_APPROVAL ── 승인 ──> APPROVED
                                        └─ 반려 ──> REJECTED
```

퇴근 시 연결된 일정과 실제 출퇴근 시각의 차이를 계산합니다.

- 일정이 없으면 UNSCHEDULED
- 일정 시작·종료 시각에서 15분을 초과하면 NEED_REVIEW
- 허용 범위 안이면 NORMAL

### Payroll

별도의 급여 명세를 저장하지 않고 조회 기간에 포함된 APPROVED 출퇴근 기록을 합산합니다.

```text
총 급여 = (승인 근무시간 - 승인 휴게시간) × StoreMember에 저장된 시급 ÷ 60
```

출퇴근 승인 시 `approvedBreakMinutes`를 함께 저장합니다. 요청값이 없으면 연결된 근무 일정의 휴게시간을 사용하고, 일정에도 값이 없으면 0분을 적용합니다. 승인 종료 시각이 시작 시각보다 이르면 익일 퇴근으로 계산합니다.

### 예외 응답

`GlobalExceptionHandler`가 주요 애플리케이션 예외를 `ErrorResponseDto` 형태로 변환합니다.

```json
{
  "status": 400,
  "message": "이미 참여한 매장입니다."
}
```

- 중복 아이디: HTTP 409
- 잘못된 요청, 상태 오류, 입력값 검증 실패: HTTP 400

## 프로젝트 구조

```text
src/main/java/com/seongho/workpay
├── controller   # HTTP 요청과 응답
├── dto          # 요청 및 응답 모델
├── entity       # JPA 엔티티와 상태 변경 로직
├── repository   # Spring Data JPA 저장소
├── security     # JWT 생성·검증 및 인증 필터
├── service      # 비즈니스 로직과 트랜잭션
└── type         # 역할 및 상태 enum
```

## API

인증이 필요한 API는 다음 헤더를 사용합니다.

```http
Authorization: Bearer {accessToken}
```

### 인증

| Method | URL | 인증 | 설명 |
| --- | --- | --- | --- |
| POST | /auth/signup | 불필요 | 회원가입 |
| POST | /auth/login | 불필요 | 로그인 및 JWT 발급 |

### 매장 및 직원

| Method | URL | 권한 | 설명 |
| --- | --- | --- | --- |
| POST | /stores/create | 회원 | 매장 생성 및 초대 코드 발급 |
| POST | /stores/workers/join | 회원 | 초대 코드와 시급으로 직원 참여 신청 |
| GET | /stores/{storeId}/workers/pending | 사장 | 참여 대기 직원 조회 |
| PATCH | /stores/{storeId}/workers/{storeMemberId}/approve | 사장 | 직원 참여 승인 |
| PATCH | /stores/{storeId}/workers/{storeMemberId}/reject | 사장 | 직원 참여 반려 |

### 근무 일정

| Method | URL | 권한 | 설명 |
| --- | --- | --- | --- |
| POST | /stores/{storeId}/workers/{storeMemberId}/schedules | 사장 | 직원 일정 등록 |
| PUT | /stores/{storeId}/schedules/{workScheduleId} | 사장 | 일정 수정 |
| DELETE | /stores/{storeId}/schedules | 사장 | ID 목록으로 일정 일괄 삭제 |
| GET | /stores/{storeId}/schedules | 사장 | 매장 전체 직원 일정 조회 |
| GET | /stores/{storeId}/workers/{storeMemberId}/schedules | 사장 | 특정 직원 일정 조회 |
| GET | /stores/{storeId}/schedules/me | 직원 | 본인 일정 조회 |
| GET | /stores/{storeId}/schedules/{scheduleId} | 매장 관계자 | 일정 상세 조회 |

### 출퇴근

| Method | URL | 권한 | 설명 |
| --- | --- | --- | --- |
| POST | /stores/{storeId}/attendances/clock-in?workScheduleId={id} | 활성 직원 | 출근 처리. 일정 ID는 선택 사항 |
| PATCH | /stores/{storeId}/attendances/{attendanceId}/clock-out | 활성 직원 | 퇴근 처리 |
| PATCH | /stores/{storeId}/attendances/{attendanceId}/approve | 사장 | 승인 시간과 휴게시간으로 출퇴근 기록 확정 |
| PATCH | /stores/{storeId}/attendances/{attendanceId}/reject | 사장 | 출퇴근 기록 반려 |
| GET | /stores/{storeId}/attendances?startDate={date}&endDate={date} | 사장 | 기간별 매장 출퇴근 기록 조회 |
| GET | /stores/{storeId}/attendances/me?startDate={date}&endDate={date} | 활성 직원 | 기간별 본인 출퇴근 기록 조회 |

### 급여

| Method | URL | 권한 | 설명 |
| --- | --- | --- | --- |
| GET | /stores/{storeId}/payrolls?startDate={date}&endDate={date} | 사장 | 기간별 전체 직원 급여 조회 |
| GET | /stores/{storeId}/payrolls/me?startDate={date}&endDate={date} | 활성 직원 | 기간별 본인 급여 조회 |

날짜 쿼리 파라미터는 yyyy-MM-dd 형식을 사용합니다.

## 핵심 API 시나리오

```text
사장·직원 회원가입
        ↓
JWT 로그인
        ↓
사장의 매장 생성 및 초대 코드 발급
        ↓
직원의 참여 신청 → 사장의 승인
        ↓
사장의 근무 일정 등록
        ↓
직원의 출근 → 퇴근
        ↓
사장의 출퇴근 기록 승인
        ↓
사장 및 직원의 급여 조회
```

MySQL 8 환경에서 위 시나리오를 실제 HTTP 요청으로 실행했으며 모든 정상 흐름에서 HTTP 200 응답을 확인했습니다. 이 과정에서 다음 항목도 함께 검증했습니다.

- 회원 비밀번호가 원문이 아닌 BCrypt 해시로 DB에 저장됨
- 환경변수 기반 설정으로 서버가 정상 실행됨
- 매장 생성 응답에 `storeId`, `name`, `inviteCode`, `message`가 반환됨
- 직원 참여 신청 시 요청 시급 12,000원이 저장되고 급여 계산에 반영됨
- 승인 휴게시간이 저장되고 사장 및 직원 급여 조회에서 차감됨
- 중복 아이디, 잘못된 초대 코드, 최저시급 미만 시급, 중복 매장 참여가 `ErrorResponseDto`로 반환됨

## 실행 방법

### 1. 요구 환경

- Java 17
- MySQL 8
- workpay 데이터베이스
- `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` 환경변수

### 2. 데이터베이스 생성

```sql
CREATE DATABASE workpay
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

데이터베이스 계정과 JWT 비밀키는 소스에 저장하지 않고 환경변수로 주입합니다.

```properties
jwt.secret=${JWT_SECRET}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

### 3. 애플리케이션 실행

Windows:

```shell
.\gradlew.bat bootRun
```

macOS/Linux:

```shell
./gradlew bootRun
```

### 4. 테스트 실행

Windows:

```shell
.\gradlew.bat test
```

macOS/Linux:

```shell
./gradlew test
```

### 테스트 결과

서비스 단위 테스트 6개를 작성하고 전체 통과를 확인했습니다.

- `AuthServiceTest` 4개
  - 회원가입 성공
  - 중복 아이디 회원가입 실패
  - 로그인 성공
  - 비밀번호 불일치 로그인 실패
- `PayrollServiceTest` 2개
  - 사장 급여 조회 시 승인 휴게시간 차감
  - 직원 본인 급여 조회 시 승인 휴게시간 차감

Windows에서 `.\gradlew.bat test` 실행 결과 `BUILD SUCCESSFUL`을 확인했습니다.

## 트러블슈팅 경험

AttendanceJudgment에 NEED_REVIEW를 추가한 뒤 기존 MySQL enum 컬럼에는 값이 반영되지 않아 퇴근 시 다음 오류가 발생했습니다.

```text
Data truncated for column 'judgment'
```

DB 스키마를 초기화한 뒤 전체 API 시나리오가 정상 동작하는 것을 확인했습니다. 이 경험을 통해 ddl-auto=update만으로 스키마 변경을 관리할 때 애플리케이션과 DB 정의가 달라질 수 있음을 확인했습니다.

## 향후 개선사항

1. Flyway 기반 스키마 마이그레이션 도입
2. 도메인별 커스텀 예외 세분화
3. 동시 요청에서 중복 출근을 방지하는 제약과 동시성 처리
4. 기간별 급여를 확정하고 이력을 보관하는 정산 확정 기능
