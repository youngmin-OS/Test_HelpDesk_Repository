# STARmed 헬프데스크

사내 직원이 업무 요청을 등록하면, 선택한 담당 팀의 **팀 업무함**으로 전달되어
담당자가 **접수 → 진행 중 → 완료** 순서로 처리하는 사내 헬프데스크 시스템입니다.

> 이 프로젝트는 개발 역량 향상을 위한 **로컬 학습용 프로젝트**입니다.
> 단계별로 요구사항 분석 · 설계 이유 · 에러 해결 과정을 함께 기록합니다.

<br>

## 주요 기능

| 구분 | 기능 | 상태 |
|---|---|---|
| 직원 | 새 요청 등록 (담당 팀 선택, 요청 내용 작성) | ✅ |
| 직원 | 내 요청 목록 · 처리 상태 조회 | ✅ |
| 팀 업무함 | 우리 팀으로 들어온 요청 목록 (상태별 탭, 검색) | ✅ |
| 팀 업무함 | 요청 접수 (담당자 배정, 동시 접수 방지) | ✅ API / 🚧 화면 연결 |
| 팀 업무함 | 처리 완료 (처리 내용 기록) | 🚧 |
| 공통 | 사용자별 로그인 (부서 → 팀 자동 매핑) | 🚧 |
| 공통 | 접수일 · 담당자 배정 시각 · 완료일 표시 | 🚧 |
| 직원 | 완료 알림 | 🚧 |

담당 팀: **PI/IT**, **인사총무팀**

<br>

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2 (Web MVC) |
| Security | Spring Security 7 (폼 로그인, CSRF) |
| DB 접근 | Spring JDBC (`JdbcTemplate`) |
| Database | MySQL 8.0 |
| Frontend | HTML, CSS, Vanilla JavaScript (`fetch` API) |
| Build | Gradle |
| IDE | IntelliJ IDEA |

**JPA 대신 JDBC를 선택한 이유:** SQL을 직접 작성하면서 쿼리·조인·트랜잭션 동작을 이해하는 것을 학습 목표로 삼았습니다.

<br>

## 처리 흐름

```
[직원]  새 항목 추가 ──▶ 요청 등록 (상태: 접수)
                              │  선택한 담당 팀으로 전달
                              ▼
[담당자] 팀 업무함 ──▶ 접수 받기 (상태: 진행 중, 담당자·배정 시각 기록)
                              │
                              ▼
                       처리 완료 (상태: 완료, 처리 내용·완료 시각 기록)
                              │
                              ▼
[직원]  내 요청에서 완료 확인
```

<br>

## 프로젝트 구조

```
helpdesk
├─ database/
│  └─ schema.sql                 # DB/테이블 생성 + 기본 팀 데이터
├─ docs/                         # 설계 이유 · 개발 기록 · 트러블슈팅
├─ src/main/java/com/test/helpdesk/
│  ├─ config/SecurityConfig.java # 로그인 · 접근 제어
│  ├─ controller/                # API 엔드포인트
│  │  ├─ RequestController.java  #  - 직원: 요청 등록/조회
│  │  ├─ TeamController.java     #  - 담당 팀 목록
│  │  └─ AdminController.java    #  - 팀 업무함
│  ├─ service/                   # 비즈니스 로직 · 검증 · 권한 체크
│  └─ repository/                # SQL (JdbcTemplate)
└─ src/main/resources/
   ├─ application.properties
   ├─ static/index.html          # 직원 화면 (누구나 접근)
   └─ private/admin.html         # 팀 업무함 화면 (컨트롤러를 통해서만 제공)
```

**계층 구조:** `Controller → Service → Repository → DB`
- Controller: 요청/응답 처리
- Service: 입력 검증, 권한 확인, 비즈니스 규칙
- Repository: SQL 실행

<br>

## DB 설계

```
teams (담당 팀)          users (사용자)                 help (요청)
─────────────           ─────────────────             ──────────────────────
id (PK)          ◀──┐   id (PK)               ◀──┬──  user_id    (요청자, FK)
name (UNIQUE)       ├── team_id (FK, NULL)       └──  manager_id (담당자, FK)
                    │   login_id (UNIQUE)             team_id    (담당 팀, FK) ──▶ teams
                    │   name                          user_dept  (요청 당시 부서)
                    │   dept                          request
                    │                                 status     (접수/진행 중/완료)
                    └──────────────────────────────── create_time / accept_time
                                                      complete_note / complete_time
                                                      delete_time (소프트 삭제)
```

| 설계 포인트 | 이유 |
|---|---|
| `status`에 CHECK 제약 (`접수`, `진행 중`, `완료`) | 잘못된 상태 값이 저장되는 것을 DB 단에서 차단 |
| `help.user_dept` 별도 저장 | 사용자가 부서를 옮겨도 **요청 당시 부서**가 기록으로 남도록 |
| `accept_time` | 요구사항: 담당자 배정 시각 표시 |
| `delete_time` (소프트 삭제) | 실제로 지우지 않고 삭제 시각만 기록 → 이력 보존, 앱 계정에 DELETE 권한 불필요 |
| `users.team_id` NULL 허용 | 팀 소속이 아닌 일반 직원은 팀이 없음 |

자세한 내용: [docs/01-db-design.md](docs/01-db-design.md)

<br>

## API

| Method | URL | 설명 | 권한 |
|---|---|---|---|
| GET | `/api/teams` | 담당 팀 목록 | - |
| POST | `/api/tickets` | 요청 등록 | - |
| GET | `/api/tickets/mine` | 내 요청 목록 | - |
| GET | `/admin` | 내 팀 업무함으로 이동 | 로그인 |
| GET | `/admin/{teamId}` | 팀 업무함 화면 | 로그인 + 해당 팀 |
| GET | `/admin/tickets` | 우리 팀 요청 목록 | 로그인 + 팀 소속 |
| PATCH | `/admin/tickets/{id}/accept` | 요청 접수 | 로그인 + 팀 소속, CSRF |
| GET | `/admin/csrf` | CSRF 토큰 발급 | 로그인 |

**접수 API 응답**
- `204 No Content` 접수 성공
- `409 Conflict` 이미 접수됨 / 다른 팀 요청 / 없는 요청

**동시 접수 방지:** 별도 조회 없이 `UPDATE ... WHERE status = '접수' AND manager_id IS NULL`로 조건부 수정하고,
영향받은 행 수가 0이면 409를 반환합니다. 두 담당자가 동시에 눌러도 한 명만 성공합니다.

> 3단계(로그인) 이후 `/api/**`도 로그인이 필요하도록 변경 예정

자세한 내용: [docs/02-api-design.md](docs/02-api-design.md)

<br>

## 로컬 실행 방법

### 1. 사전 준비
- JDK 21
- MySQL 8.0
- IntelliJ IDEA (권장)

### 2. DB 생성
```bash
mysql -u root -p < database/schema.sql
```

### 3. 앱 전용 DB 계정 생성
앱은 root가 아닌 **필요한 권한만 가진 전용 계정**으로 접속합니다.
```sql
CREATE USER 'helpdesk_app'@'localhost' IDENTIFIED BY '비밀번호';
GRANT SELECT, INSERT, UPDATE ON helpdesk.* TO 'helpdesk_app'@'localhost';
```

### 4. 테스트 데이터
```sql
INSERT INTO users (login_id, name, dept, team_id) VALUES
 ('users1', '홍길동',     '품질팀',     NULL),
 ('it01',   'IT담당자',   'PI/IT',     (SELECT id FROM teams WHERE name = 'PI/IT')),
 ('hr01',   '인사담당자', '인사총무팀', (SELECT id FROM teams WHERE name = '인사총무팀'));
```

### 5. 환경 변수 설정
비밀번호는 코드에 넣지 않고 환경 변수로 주입합니다.
IntelliJ: `Run > Edit Configurations > Environment variables`

| 변수 | 설명 |
|---|---|
| `HELPDESK_DB_USERNAME` | DB 계정 |
| `HELPDESK_DB_PASSWORD` | DB 비밀번호 |
| `ADMIN_TEST_USER_ID` | (임시) 업무함 로그인 ID = `users.id` 숫자 |
| `ADMIN_TEST_PASSWORD` | (임시) 업무함 로그인 비밀번호 — DB 비밀번호와 다르게 |

> 3단계 이후 `ADMIN_TEST_*` → `HELPDESK_TEMP_PASSWORD`로 변경 예정

### 6. 실행
`HelpdeskApplication` 실행 후
- 직원 화면: http://localhost:8080/
- 팀 업무함: http://localhost:8080/admin

<br>

## 개발 진행 단계

| 단계 | 내용 | 상태 |
|---|---|---|
| 1 | DB 정비 (상태 값 통일, 배정 시각, 로그인 ID, 팀 정리) | ✅ |
| 2 | 기존 버그 수정, 업무함 조회 · 접수 API | ✅ |
| 3 | 사용자별 임시 로그인, 부서 → 팀 자동 매핑 | 🚧 |
| 4 | 요청 등록 시 로그인 사용자 정보 자동 적용 | ⏳ |
| 5 | 업무함 접수 · 완료 화면 연결, 완료 API | ⏳ |
| 6 | 처리 시각 표시, 완료 알림 | ⏳ |

<br>

## 문서

| 문서 | 내용 |
|---|---|
| [00-requirements.md](docs/00-requirements.md) | 요구사항 분석 |
| [01-db-design.md](docs/01-db-design.md) | DB 설계와 이유 |
| [02-api-design.md](docs/02-api-design.md) | API 설계와 이유 |
| [03-dev-log.md](docs/03-dev-log.md) | 단계별 개발 기록 |
| [04-troubleshooting.md](docs/04-troubleshooting.md) | 에러와 해결 과정 |

### 주요 트러블슈팅
- **접수 API 500 에러:** 예외 이름은 `BadSqlGrammarException`이었지만 실제 원인은
  DB 계정의 UPDATE 권한 부족 → 최소 권한(`SELECT, INSERT, UPDATE`) 부여로 해결.
  *교훈: 예외 이름이 아니라 로그의 root cause를 확인할 것*
- **접수 성공 시 409 반환:** 영향받은 행 수 조건이 반대(`rows > 0`) → `rows == 0`으로 수정
- **내 요청 상태가 null:** `CASE`에 `ELSE` 누락 → `ELSE h.status` 추가