# 개발 지침 (common-backend)

전자정부 표준프레임워크(eGovFrame) 5.0.0 기반 Spring Boot 백엔드 저장소의 개발 지침이다.
모든 개발 작업은 아래 지침을 반드시 준수한다.

## 0. 이 저장소의 현재 상태

| 항목 | 값 |
| --- | --- |
| 프레임워크 | eGovFrame 5.0.0 (`egovframe-boot-starter-parent`) |
| Spring Boot | 3.5.6 (eGovFrame parent 가 고정 — 임의로 올리지 말 것) |
| Java | 17 |
| 빌드 | Maven (`mvnw.cmd`) |
| 데이터 접근 | MyBatis (`mybatis-spring-boot-starter` 3.0.5), XML Mapper |
| DB | PostgreSQL 17 (`local` 프로파일) / H2 (`h2` 프로파일, 테스트용) |
| 로깅 | Log4j2 (eGovFrame 표준, Logback 제외됨) |
| 기본 패키지 | `com.ldh.backend` |

## 1. 기본 개발 원칙

- 기존 프로젝트의 소스코드와 디렉터리 구조를 먼저 분석한 후 개발을 진행한다.
- 기존 기술 스택, 라이브러리 및 버전을 우선적으로 준수한다.
- 기존 기능과 중복되는 기능이 있는지 먼저 확인한다.
- 기존 소스코드를 임의로 삭제하거나 불필요하게 변경하지 않는다.
- 개발 목적에 맞는 최소한의 변경을 원칙으로 한다.
- 요구사항이 불명확하거나 중요한 설계 결정이 필요한 경우 임의로 판단하지 않고 사용자에게 확인한다.

## 2. 공통 요소 관리 (CMN)

공통 기능은 반드시 `cmn` 패키지 하위에서 관리한다.

```
backend/
└── src/main/java/
    └── com/ldh/backend/
        ├── cmn/
        │   ├── config/
        │   ├── controller/
        │   ├── service/
        │   ├── service/impl/
        │   ├── mapper/
        │   ├── vo/
        │   ├── util/
        │   ├── exception/
        │   └── interceptor/
        └── 업무별 패키지/
```

### 현재 cmn 구성

| 경로 | 내용 |
| --- | --- |
| `cmn/config/EgovConfig.java` | eGovFrame 공통 빈 (`messageSource`, `leaveaTrace`, traceHandler) |
| `cmn/config/CorsConfig.java` | `/api/**` CORS 설정 |
| `cmn/controller/HealthController.java` | `GET /api/health` |
| `cmn/service/EgovHealthService.java` | 상태 조회 서비스 인터페이스 |
| `cmn/service/impl/EgovHealthServiceImpl.java` | 상태 조회 비즈니스 로직 |
| `cmn/vo/HealthVO.java` | 상태 응답 VO |
| `cmn/exception/NotFoundException.java` | 404 로 변환되는 예외 |
| `cmn/exception/GlobalExceptionHandler.java` | 전역 예외 처리 (`@RestControllerAdvice`) |

`cmn/mapper`, `cmn/util`, `cmn/interceptor` 는 아직 없다. 필요해질 때 만든다.

### 세부 규칙

- 여러 업무에서 사용하는 기능은 공통 영역으로 분리한다.
- 동일한 기능을 업무별로 중복 구현하지 않는다.
- 기존 공통 기능이 있다면 우선적으로 재사용한다.
- 특정 업무에서만 사용하는 기능은 공통 영역에 무분별하게 포함하지 않는다.
- 공통 기능 변경 시 해당 기능을 사용하는 다른 업무에 미치는 영향을 검토한다.

## 3. 개발 프레임워크 및 기술 표준

- 백엔드는 전자정부프레임워크(eGovFrame)를 기반으로 개발한다.
- 전자정부프레임워크의 기본 구조와 개발 표준을 준수한다.
- 기본 제공 기능을 무분별하게 수정하지 않는다.
- 필요한 기능은 기존 프레임워크를 확장하거나 커스터마이징하는 방식으로 구현한다.
- Spring, MyBatis 등 기존 프로젝트에서 사용하는 기술과 버전을 준수한다.
- 새로운 라이브러리 도입이 필요한 경우 도입 목적과 필요성을 먼저 설명하고 확인받는다.
- 서비스 구현체는 `EgovAbstractServiceImpl` 을 상속하고, 예외 처리는 `leaveaTrace`/`messageSource`
  를 통해 eGovFrame 방식으로 처리한다. (관련 빈 등록: `cmn/config/EgovConfig.java`)

## 4. 데이터베이스 관리 및 객체 생성

**가장 중요한 필수 준수 사항이다.**
신규 DB 객체 생성 및 기존 DB 객체 변경은 반드시 사용자에게 사전 확인을 받은 후 진행한다.

### 적용 대상

- 테이블 생성 (CREATE TABLE)
- 테이블명 및 컬럼명 결정
- 컬럼 추가 및 수정 (ALTER TABLE)
- 테이블 삭제 (DROP TABLE)
- PK 및 FK 생성
- 인덱스 생성
- 시퀀스 생성
- 뷰 생성 및 변경
- 기타 데이터베이스 객체 생성 및 변경

### 필수 진행 절차

1. 요구사항을 분석하고 DB 구조의 필요성을 검토한다.
2. 기존 테이블 및 컬럼을 먼저 확인한다.
3. 신규 DB 객체가 필요한 이유를 설명한다.
4. 테이블명, 컬럼명, 데이터 타입, PK 및 FK 등을 제안한다.
5. 사용자에게 명칭과 구조에 대한 승인을 요청한다.
6. 사용자 승인 후 DDL 을 작성하고 실행한다.

### 절대 금지 사항

- 사용자 승인 없이 테이블명을 임의로 결정하지 않는다.
- 사용자 승인 없이 컬럼명을 임의로 결정하지 않는다.
- 사용자 승인 없이 DB 객체를 생성하거나 변경하지 않는다.
- 기존 테이블 구조를 임의로 변경하지 않는다.
- 기존 데이터를 삭제하거나 초기화하지 않는다.
- DB 구조에 대한 판단이 불명확하면 반드시 사용자에게 질문한다.

**DB 테이블 및 객체의 명칭 결정 권한은 사용자에게 있다.**

> 이 저장소에서 DDL 은 `src/main/resources/db/schema.sql` 과 `db/init.sql` 에 있다.
> 스키마 변경은 위 절차를 거친 뒤 해당 파일에 반영한다.

## 5. 소스코드 작성 및 수정 원칙

- 기존 코딩 스타일과 네이밍 규칙을 유지한다.
- 불필요한 중복 코드를 작성하지 않는다.
- 공통 기능은 반드시 `cmn` 영역을 활용한다.
- 함수, 클래스, 변수명은 역할과 목적이 명확하도록 작성한다.
- 예외 처리를 누락하지 않는다.
- 불필요한 하드코딩을 지양한다.
- 보안에 민감한 정보(API Key, 비밀번호, DB 접속 정보 등)를 소스코드에 직접 노출하지 않는다.
  - DB 접속 정보는 `application-local.yml` 의 환경변수(`DB_HOST`, `DB_PORT`, `DB_NAME`,
    `DB_USERNAME`, `DB_PASSWORD`)로 주입한다. 실제 비밀번호를 저장소에 커밋하지 않는다.
- 기존 API 규격 및 데이터 구조와의 호환성을 고려한다.

## 6. 작업 진행 방식

1. **현황 분석** — 기존 프로젝트 구조와 관련 소스 확인
2. **요구사항 분석** — 구현 목적과 필요한 기능 정리
3. **설계 제안** — 변경 대상, 디렉터리 구조, DB 구조 및 처리 방식 제안
4. **사용자 확인** — 중요한 설계 및 DB 명칭에 대한 승인
5. **개발 진행** — 승인된 설계를 기준으로 구현
6. **검증** — 컴파일, 실행 및 기능 테스트
7. **결과 보고** — 변경 파일, 주요 변경 내용, 테스트 결과 정리

## 7. AI 개발 도구의 행동 원칙

- 사용자가 요청하지 않은 추가 기능을 임의로 구현하지 않는다.
- 기존 구조를 충분히 확인하지 않고 새로운 구조를 만들지 않는다.
- DB 테이블 및 컬럼 명칭을 임의로 확정하지 않는다.
- 중요한 설계 선택이 필요한 경우 먼저 사용자에게 질문한다.
- 오류 발생 시 원인을 먼저 분석하고 최소한의 수정으로 해결한다.
- 코드 수정 시 수정한 파일과 변경 이유를 명확히 설명한다.
- 실제로 실행하거나 검증하지 않은 사항을 완료했다고 보고하지 않는다.

## 8. 백엔드 계층별 역할 및 책임 분리

Controller, Service, ServiceImpl 계층을 명확하게 분리하여 개발한다.

### 8-1. Controller 계층

- Controller 는 API 요청 및 응답 처리만 담당한다.
- HTTP 요청 파라미터, PathVariable, RequestBody 등을 전달받는다.
- 입력값에 대한 기본적인 유효성 검증을 수행한다.
- 비즈니스 로직을 Controller 에 작성하지 않는다.
- DB 접근 및 Mapper 를 직접 호출하지 않는다.
- 실제 업무 처리는 반드시 Service 계층으로 전달한다.
- Service 실행 결과를 받아 API 응답 형태로 반환한다.

### 8-2. Service 계층

- Service 는 업무 기능에 대한 인터페이스를 정의한다.
- Controller 에서 호출할 업무별 메서드를 선언한다.
- 구현 로직을 직접 작성하지 않는다.
- 구현체는 반드시 ServiceImpl 에서 관리한다.

### 8-3. ServiceImpl 계층

- 실제 비즈니스 로직은 ServiceImpl 에서 구현한다.
- DB 조회, 등록, 수정, 삭제 등의 처리는 ServiceImpl 에서 Mapper 를 호출하여 수행한다.
- 업무 규칙 및 데이터 처리 로직을 ServiceImpl 에서 관리한다.
- 필요한 경우 여러 Mapper 및 공통 서비스를 조합하여 처리한다.
- 트랜잭션 처리가 필요한 경우 적절한 트랜잭션 관리를 적용한다.

### 8-4. Mapper 계층

- Mapper 는 데이터베이스 접근 및 SQL 실행을 담당한다.
- SQL 은 MyBatis Mapper XML(`src/main/resources/mapper/**/*.xml`) 에 작성한다.
- Mapper 에 비즈니스 로직을 작성하지 않는다.

### 8-5. 표준 호출 구조

```
Client
  │
  ▼
Controller      API 요청 수신 및 응답 처리
  │
  ▼
Service         업무 메서드 정의
  │
  ▼
ServiceImpl     비즈니스 로직 구현
  │
  ▼
Mapper          SQL 실행
  │
  ▼
Database
```

### 8-6. 필수 준수 사항

- Controller 에 비즈니스 로직을 작성하지 않는다.
- Controller 에서 Mapper 를 직접 호출하지 않는다.
- Service 인터페이스와 ServiceImpl 구현체를 분리한다.
- 비즈니스 로직은 ServiceImpl 에서 구현한다.
- 데이터베이스 접근은 Mapper 를 통해 수행한다.
- 기존 전자정부프레임워크의 계층 구조 및 네이밍 규칙을 우선적으로 준수한다.

### 8-7. 업무 패키지 표준 구성

새 업무는 `com.ldh.backend.<업무명>` 아래에 다음 구성으로 만든다.

```
com/ldh/backend/<업무명>/
├── web/<업무>Controller.java                     # Controller
├── dto/<업무>Request.java, <업무>Response.java   # 요청/응답 DTO
├── service/Egov<업무>Service.java                # Service 인터페이스
├── service/<업무>VO.java                         # VO
└── service/impl/Egov<업무>ServiceImpl.java       # 비즈니스 로직
    service/impl/<업무>Mapper.java                # Mapper 인터페이스
```

SQL 은 `src/main/resources/mapper/<업무>Mapper.xml` 에 둔다.
현재 업무 패키지는 없다. `cmn` 만 있는 상태에서 시작한다.

## 최종 원칙

기존 프로젝트 구조를 존중하고, 공통 기능은 `cmn` 에서 통합 관리하며,
전자정부프레임워크 기반으로 커스터마이징한다.
특히 DB 테이블 및 객체의 명칭과 구조는 사용자의 사전 승인 없이 임의로 생성하거나 변경하지 않는다.
