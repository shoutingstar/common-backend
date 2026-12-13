# common-backend

전자정부 표준프레임워크(eGovFrame) 5.0.0 기반 백엔드.
Spring Boot 3.5.6 / Java 17 / Maven / MyBatis / PostgreSQL 17.

프론트엔드는 별도 저장소: https://github.com/shoutingstar/common-frontend

```
common-backend
├─ src/main/java/com/ldh/backend
│  ├─ api/HealthController.java       연결 확인용 엔드포인트
│  ├─ common/                         공통 예외·예외 처리
│  ├─ config/                         CORS, eGov 공통 빈(EgovConfig)
│  └─ todo/                           업무 샘플 (표준프레임워크 구조)
├─ src/main/resources
│  ├─ application.yml                 공통 설정
│  ├─ application-local.yml           PostgreSQL 프로파일 (기본)
│  ├─ application-h2.yml              DB 없이 띄우는 인메모리 프로파일
│  ├─ mapper/TodoMapper.xml           SQL
│  ├─ db/schema.sql                   테이블 정의 (기동 시 자동 적용)
│  └─ messages/message-ldh.properties 프로젝트 메시지
└─ db/init.sql                        PostgreSQL DB·계정 생성 스크립트
```

## 요구 사항

| 항목 | 버전 |
| --- | --- |
| JDK | 17 |
| Maven | 설치 불필요 — `mvnw.cmd` 래퍼 사용 |
| PostgreSQL | 17 |

## 실행 (http://localhost:8080)

```powershell
.\mvnw.cmd spring-boot:run
```

PostgreSQL 없이 인메모리 H2 로 띄우기:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```

테스트:

```powershell
.\mvnw.cmd clean test
```

## 데이터베이스

1. 설치:

   ```powershell
   winget install --id PostgreSQL.PostgreSQL.17 --interactive --accept-package-agreements --accept-source-agreements
   ```

   설치 마법사에서 `postgres` 슈퍼유저 비밀번호를 정한다. 포트는 기본 5432.

2. DB·계정 생성 (저장소 루트에서):

   ```powershell
   & "C:\Program Files\PostgreSQL\17\bin\psql.exe" -U postgres -f .\db\init.sql
   ```

3. 그냥 실행하면 `local` 프로파일이 적용되고
   `jdbc:postgresql://localhost:5432/ldhproject` (계정/비밀번호 `ldhproject`)로 접속한다.
   값을 바꿀 땐 `src/main/resources/application-local.yml` 을 수정하거나 환경변수
   `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USERNAME` / `DB_PASSWORD` 를 지정한다.

> DBeaver·pgAdmin 으로 앱 데이터를 볼 때는 데이터베이스를 `postgres` 가 아니라 **`ldhproject`** 로 지정한다.
> `postgres` 슈퍼유저 계정은 설치·관리용이고, 애플리케이션은 `ldhproject` 계정만 쓴다.
> 슈퍼유저 비밀번호는 저장소에 남기지 않는다.

테이블은 `src/main/resources/db/schema.sql` 로 관리한다. `spring.sql.init` 설정 때문에
기동할 때마다 적용되며, `CREATE TABLE IF NOT EXISTS` 라 반복 실행해도 안전하다.
스키마가 커지면 Flyway/Liquibase 로 옮기는 것을 권한다.

## 전자정부 표준프레임워크 (eGovFrame 5.0.0)

- 부모 POM 이 `org.egovframe.boot:egovframe-boot-starter-parent:5.0.0` 이고, 이 POM 이
  `spring-boot-starter-parent:3.5.6` 을 상속한다. **Spring Boot/Spring 버전은 eGovFrame 이 정한 조합을 따른다**
  (Spring Framework 6.2.11, Java 17). Boot 버전을 임의로 올리지 말 것.
- eGov 산출물은 Maven Central 에 없으므로 `pom.xml` 의 `<repositories>` 에
  `https://maven.egovframe.go.kr/maven/` 가 선언돼 있다.
- 적용된 실행환경 모듈
  - `egovframe-rte-fdl-cmmn` : 공통 기반(EgovAbstractServiceImpl, leaveaTrace, 예외/메시지 처리)
  - `egovframe-rte-psl-dataaccess` : MyBatis 기반 데이터 접근
- **로깅은 Log4j2**. fdl-logging 이 `log4j-slf4j2-impl` 을 가져오므로 Boot 기본 Logback
  (`spring-boot-starter-logging`)을 모든 스타터에서 제외하고 `spring-boot-starter-log4j2` 를 쓴다.
  둘이 같이 있으면 `log4j-slf4j2-impl cannot be present with log4j-to-slf4j` 로 기동이 실패한다.
- `EgovAbstractServiceImpl` 은 `@Resource` 로 `messageSource` 와 `leaveaTrace` 빈을 주입받는다.
  기존 eGov 프로젝트의 `context-common.xml` 에 해당하는 설정을
  `com.ldh.backend.config.EgovConfig` 에 자바 설정으로 두었다.
- 업무 코드 구조(표준프레임워크 관례)
  ```
  com.ldh.backend.todo
  ├─ service
  │  ├─ EgovTodoService.java         서비스 인터페이스
  │  ├─ TodoVO.java                  VO
  │  └─ impl
  │     ├─ EgovTodoServiceImpl.java  extends EgovAbstractServiceImpl
  │     └─ TodoMapper.java           @Mapper 인터페이스
  ├─ dto                             API 요청/응답 record
  └─ web/TodoController.java         REST 컨트롤러
  ```
- `leaveaTrace("...")` 출력은 `logging.level.org.egovframe.rte.fdl.cmmn.trace: debug` 일 때 보인다.

## MyBatis

- SQL 은 `src/main/resources/mapper/*.xml` 에 모은다.
- 매퍼 인터페이스는 `@Mapper` 를 붙이면 자동 등록된다 (`com.ldh.backend.todo.service.impl.TodoMapper` 참고).
- `map-underscore-to-camel-case: true` 라서 `created_at` → `createdAt` 로 자동 매핑된다.
- `type-aliases-package: com.ldh.backend` 라서 XML 에서 `type="TodoVO"` 처럼 짧게 쓸 수 있다.
- 새 기능을 추가할 때: VO → `XxxMapper` 인터페이스 → `mapper/XxxMapper.xml` → 서비스(인터페이스+Impl) → 컨트롤러 순서.
- 실행되는 SQL 을 보려면 `application.yml` 의 `logging.level.com.ldh.backend: debug` 를 유지한다.

## API

| 메서드 | 경로 | 설명 |
| --- | --- | --- |
| GET | `/api/health` | 앱 상태·시간 (연결 확인용) |
| GET | `/api/todos` | 목록 |
| GET | `/api/todos/{id}` | 단건 조회 |
| POST | `/api/todos` | 생성 `{ "title": "...", "done": false }` |
| PUT | `/api/todos/{id}` | 수정 |
| DELETE | `/api/todos/{id}` | 삭제 |
| GET | `/actuator/health` | Actuator 헬스체크 |

`Todo` 는 MyBatis ↔ PostgreSQL 연결을 확인하기 위한 샘플이다.
실제 도메인 작업을 시작할 때 `src/main/java/com/ldh/backend/todo` 를 교체하면 된다.

CORS 는 `config/CorsConfig.java` 에서 `app.cors.allowed-origins` (기본 `http://localhost:5173`)로 제어한다.

## IntelliJ 설정

1. `File > Open` 에서 이 저장소 폴더를 연다.
2. `pom.xml` 이 자동 인식되지 않으면 우클릭 → `Add as Maven Project`.
3. `File > Project Structure > SDK` 를 Java 17 로 지정.
4. `BackendApplication` 실행. `Edit Configurations` 에서 Active profiles 에 `h2` 를 넣으면 DB 없이 실행된다.
5. Lombok 애노테이션 처리가 꺼져 있으면
   `Settings > Build, Execution, Deployment > Compiler > Annotation Processors` 에서 활성화한다.
