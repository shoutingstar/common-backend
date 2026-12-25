# common-backend

전자정부 표준프레임워크(eGovFrame) 5.0.0 기반 백엔드.
Spring Boot 3.5.6 / Java 17 / Maven / MyBatis / PostgreSQL 17.

프론트엔드는 별도 저장소: https://github.com/shoutingstar/common-frontend

지금까지 무엇을 언제 왜 만들었는지는 [docs/개발내역.md](docs/개발내역.md) 에 있다.
메뉴마다 SQL·백엔드·화면 코드를 복사해 붙일 수 있게 정리한 것은 [메뉴별 개발 가이드](docs/메뉴별_개발가이드/README.md)다.

```
common-backend
├─ src/main/java/com/ldh/backend
│  └─ cmn/                            공통 영역 (CLAUDE.md 2항)
│     ├─ config/                      CORS, 인터셉터 등록, eGov 공통 빈(EgovConfig)
│     ├─ interceptor/                 토큰 검증(Auth), 관리자 확인(Admin)
│     ├─ exception/                   공통 예외·전역 예외 처리
│     ├─ util/                        JwtProvider, CookieUtil
│     ├─ health/                      상태 확인
│     ├─ login/                       회원가입·로그인·토큰
│     ├─ user/                        사용자 조회·권한 부여
│     ├─ menu/                        메뉴 트리
│     ├─ program/                     화면(프로그램) URL
│     ├─ authority/                   권한, 권한-메뉴 매핑
│     ├─ workauth/                    업무권한 목록 (기록·표시용)
│     ├─ authhist/                    이용 신청 승인, 이용신청·권한변경 이력
│     ├─ administcode/                행정코드(법정동·행정동), 법정동 동기화
│     ├─ banner/                      메인화면 하단 배너
│     ├─ inquiry/                     1:1 문의와 관리자 답변
│     ├─ code/                        공통코드·상세코드, 코드 이름 조회
│     ├─ bbs/                         게시판(공지사항·자유게시판)과 첨부파일
│     ├─ stplat/                      약관 버전 관리, 동의 받기와 동의 이력
│     ├─ ntcn/                        알림
│     ├─ map/                         지도 (연속지적도, 브이월드 연동)
│     ├─ schedule/                    일정관리 (개인·전사공용)
│     └─ holiday/                     공휴일관리, 공공데이터 동기화
├─ src/main/resources
│  ├─ application.yml                 공통 설정
│  ├─ application-local.yml           PostgreSQL 프로파일 (기본)
│  ├─ application-h2.yml              DB 없이 띄우는 인메모리 프로파일
│  ├─ mapper/*DAO.xml                 MyBatis SQL
│  ├─ db/schema.sql                   테이블 정의 (기동 시 자동 적용)
│  └─ messages/message-ldh.properties 프로젝트 메시지
├─ db/init.sql                        PostgreSQL DB·계정 생성 스크립트
├─ db/migration/                      돌아가는 DB 에 적용하는 변경 스크립트
├─ docs/개발내역.md                   무엇을 언제 왜 만들었는지
└─ docs/메뉴별_개발가이드/            메뉴마다 복사해 붙일 SQL·코드와 순서
```

기능 폴더(`health` `login` `user` `menu` `program` `authority` `schedule` `holiday`)는
모두 같은 구성을 따른다.

```
<기능명>/
├─ controller/      API 요청·응답
├─ service/         인터페이스
├─ service/impl/    비즈니스 로직
├─ dao/             DB 접근 (<이름>DAO)
├─ dto/             요청·응답 record
└─ vo/              테이블 1:1 VO
```

업무 패키지는 `com.ldh.backend.<업무명>` 으로 추가하고 같은 구성을 쓴다. 자세한 규칙은 `CLAUDE.md` 2항·8항 참고.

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
  `com.ldh.backend.cmn.config.EgovConfig` 에 자바 설정으로 두었다.
- 업무 코드 구조는 `CLAUDE.md` 8-7 의 기능 폴더 구성을 따른다.
  ```
  com.ldh.backend.<업무명>
  ├─ controller/Egov<업무>Controller.java    REST 컨트롤러
  ├─ service/Egov<업무>Service.java          서비스 인터페이스
  ├─ service/impl/Egov<업무>ServiceImpl.java extends EgovAbstractServiceImpl
  ├─ dao/<업무>DAO.java                      @Mapper 붙인 DB 접근 인터페이스
  ├─ dto/                                    API 요청·응답 record
  └─ vo/<업무>VO.java                        VO
  ```
- `leaveaTrace("...")` 출력은 `logging.level.org.egovframe.rte.fdl.cmmn.trace: debug` 일 때 보인다.

## MyBatis

- SQL 은 `src/main/resources/mapper/<이름>DAO.xml` 에 모은다.
- DAO 인터페이스는 기능 폴더의 `dao` 패키지에 두고 `@Mapper` 를 붙이면 자동 등록된다.
  (MyBatis 의 애노테이션 이름이 `@Mapper` 일 뿐, 클래스명은 `DAO` 로 통일한다.)
- XML 의 `namespace` 는 DAO 인터페이스의 전체 경로와 똑같이 맞춘다.
  (예: `com.ldh.backend.cmn.user.dao.UserDAO`)
- `map-underscore-to-camel-case: true` 라서 `created_at` → `createdAt` 로 자동 매핑된다.
- `type-aliases-package: com.ldh.backend` 라서 XML 에서 `type="XxxVO"` 처럼 클래스명만 쓸 수 있다.
- 새 기능을 추가할 때: VO → `XxxDAO` 인터페이스 → `mapper/XxxDAO.xml` → 서비스(인터페이스+Impl) → 컨트롤러 순서.
- 실행되는 SQL 을 보려면 `application.yml` 의 `logging.level.com.ldh.backend: debug` 를 유지한다.

## 로그인 인증

- 토큰 방식은 **Access + Refresh JWT** 이고, 둘 다 **httpOnly 쿠키**로 내려간다.
  자바스크립트가 토큰을 읽지 못해 XSS 로 탈취되지 않는다.
- Access 30분, Refresh 14일. Refresh 를 쓰면 기존 토큰은 폐기되고 새로 발급된다(회전).
  폐기된 토큰을 다시 쓰면 401 이다.
- 비밀번호는 BCrypt 해시로 저장한다. Spring Security 본체는 쓰지 않고
  `spring-security-crypto` 모듈만 가져다 쓴다.
- **서명 키는 저장소에 두지 않는다.** 환경변수로 주입한다.

  ```powershell
  $env:JWT_SECRET = "32바이트 이상의 임의 문자열"
  ```

  지정하지 않으면 기동할 때마다 임의 키를 만들어 쓰므로, 재기동하면 기존 토큰이 전부 무효가 된다.
  (경고 로그가 찍힌다.) https 로 서비스할 때는 `AUTH_COOKIE_SECURE=true` 도 함께 준다.
- 인증이 필요한 경로는 `cmn/interceptor/AuthInterceptor` 가 막는다.
  쿠키를 우선 보고, 없으면 `Authorization: Bearer` 헤더도 받는다(API 도구 테스트용).

## 회원가입

로그인 화면의 `회원가입` 으로 들어간다. 시행 중인 필수 [약관](#약관관리)에 모두 동의해야 입력 화면이 열린다.

| 단계 | 하는 일 |
| --- | --- |
| 아이디 | `GET /api/auth/check-id` 로 중복확인을 해야 신청이 된다 |
| 비밀번호 | 아래 규칙을 지켜야 하고, 확인란과 같아야 한다 |
| 이메일 | 인증코드를 받아 확인까지 끝내야 신청이 된다 |
| 주소 | 카카오 우편번호 검색으로 채우고 상세주소를 직접 적는다 |
| 부서·업무권한 | 등록된 목록에서 고른다. 고르지 않아도 된다 |
| 담당 업무 | 직접 적는다 (필수, 200자까지) |
| 신청 계정권한 | 받고 싶은 권한을 고른다. 처음에는 일반사용자다 |

### 관리자 승인

**신청해도 바로 로그인되지 않는다.** 계정은 승인대기(`04`)로 만들어지고,
관리자가 **시스템관리 > 접근권한이력조회 > 이용신청이력** 에서 승인해야 쓸 수 있다.

- 신청한 계정권한은 승인할 때 비로소 붙는다. 관리자 권한을 신청해도 그 전까지는 아무 권한이 없다.
- 반려하려면 처리 사유를 적어야 한다. 승인할 때는 적지 않아도 된다.
- 반려된 사람은 **같은 이메일로** 다시 신청할 수 있다. 계정은 하나로 이어지고 신청 이력은 한 줄씩 따로 남는다.
- 승인대기·반려 여부는 비밀번호가 맞을 때만 알려 준다.
- 고를 목록(`GET /api/auth/signup-options`)은 로그인 전에 열려 있어 사용 중인 부서·업무권한·계정권한의 **이름**이 공개된다.

### 비밀번호 규칙

KISA `패스워드 선택 및 이용 안내서` 기준이다. 영문·숫자·특수문자를 문자 종류로 센다.

- 3종을 모두 섞으면 **8자 이상**
- 2종만 섞으면 **10자 이상**
- 최대 20자, 공백 불가, 아이디를 넣을 수 없음

규칙은 `cmn/login/util/PasswordPolicy.java` 한 곳에 있다.
프론트에도 같은 내용이 `cmn/login/utils/password.ts` 에 있으니 바꿀 때 둘 다 고친다.

### 이메일 인증

`cmn_email_auth` 에 6자리 코드를 담고 10분간 유효하다. 5번 틀리면 (인증을 마친 뒤에 틀린 것까지 합쳐서) 다시 받아야 하고,
재발송하면 이전 코드는 그 자리에서 만료된다. 이미 가입에 쓴 이메일로는 코드를 받을 수 없다.

발송은 `EmailSender` 를 거치고, `app.mail.enabled` 로 구현이 갈린다.

| 설정 | 뜨는 구현 | 동작 |
| --- | --- | --- |
| `false` (기본) | `LogEmailSender` | 메일을 보내지 않고 인증코드를 로그에 남긴다 |
| `true` | `SmtpEmailSender` | SMTP 로 실제 발송한다 |

기본값은 `false` 라 아무 설정 없이 띄우면 코드가 로그에만 찍힌다.

```
WARN ... LogEmailSender : [개발용] 메일을 보내지 않고 인증코드를 로그에만 남긴다. email=..., code=123456
```

#### 실제로 메일 보내기 (Gmail)

계정 정보는 저장소에 두지 않는다. 환경변수로만 준다.

1. 구글 계정에서 **2단계 인증**을 켠다.
2. [앱 비밀번호](https://myaccount.google.com/apppasswords)를 발급받는다 (16자리).
   평소 쓰는 구글 비밀번호가 아니다.
3. 아래를 넣고 백엔드를 띄운다.

```powershell
$env:MAIL_ENABLED = "true"; $env:MAIL_USERNAME = "보내는계정@gmail.com"; $env:MAIL_PASSWORD = "발급받은앱비밀번호"; .\mvnw.cmd spring-boot:run
```

| 환경변수 | 기본값 | 설명 |
| --- | --- | --- |
| `MAIL_ENABLED` | `false` | `true` 면 실제로 보낸다 |
| `MAIL_HOST` | `smtp.gmail.com` | SMTP 서버 |
| `MAIL_PORT` | `587` | STARTTLS 포트 |
| `MAIL_USERNAME` | (없음) | SMTP 계정 |
| `MAIL_PASSWORD` | (없음) | 앱 비밀번호 |
| `MAIL_FROM` | `MAIL_USERNAME` | 보내는 사람. Gmail 은 계정과 달라지면 반송된다 |
| `MAIL_FROM_NAME` | `공통 기반` | 보내는 사람 표시 이름 |

다른 SMTP(네이버, 사내 메일 등)를 쓰려면 `MAIL_HOST` / `MAIL_PORT` 만 바꾸면 된다.
발송에 실패하면 400 으로 돌려주고, 인증코드는 로그에 남기지 않는다.

## 아이디 찾기 · 비밀번호 재설정

로그인 화면 아래 `아이디 찾기` / `비밀번호 찾기` 로 들어간다. 둘 다 이메일 인증을 거친다.

| 흐름 | 절차 |
| --- | --- |
| 아이디 찾기 | 이메일 인증 → `POST /api/auth/find-id` → 아이디를 보여 준다 |
| 비밀번호 재설정 | 이메일 인증 → 새 비밀번호 입력 → `POST /api/auth/password/reset` |

### 인증 목적 (purpose)

`cmn_email_auth.purpose` 가 인증코드의 용도를 가른다. 값은 `EmailAuthPurpose` 에 있다.

| 값 | 쓰는 곳 | 이메일 조건 |
| --- | --- | --- |
| `SIGNUP` | 회원가입 | 아직 **가입하지 않은** 이메일이어야 한다 |
| `FIND_ID` | 아이디 찾기 | 이미 **가입한** 이메일이어야 한다 |
| `RESET_PW` | 비밀번호 재설정 | 이미 **가입한** 이메일이어야 한다 |

목적을 나눠 둔 건 가입하려고 받은 코드로 남의 비밀번호를 재설정하는 식의
다른 용도 재사용을 막기 위해서다. 코드를 확인할 때 이메일과 목적이 **둘 다** 맞아야 통과한다.

화면이 목적을 정해서 보내지만 그 값으로 권한이 생기지는 않는다.
목적마다 이메일 조건이 서로 반대라서, 바꿔 보내면 서버에서 막힌다.

### 지켜야 할 것

- **찾기·재설정 API 는 화면을 믿지 않는다.** 화면이 "인증을 마쳤다"고 말해도
  인증코드를 같이 받아 서버에서 다시 확인한다. 화면을 거치지 않고 API 만 때려도 막힌다.
- 비밀번호를 바꾸면 그 계정의 Refresh 토큰을 **모두 폐기한다.** 다른 기기의 로그인이 끊긴다.
- 쓴 인증코드는 바로 만료시킨다. 같은 코드로 두 번 재설정하거나 아이디를 두 번 찾을 수 없다.
- 새 비밀번호에도 `PasswordPolicy` 를 그대로 적용하고, 지금 쓰는 비밀번호와 같으면 막는다.

## 마이페이지

로그인한 뒤 머리말의 자기 이름을 누르면 `/mypage` 로 간다.
프로필 사진, 기본 정보, 비밀번호 변경 세 가지를 다룬다.

대상은 **언제나 토큰에서 꺼낸 본인**이다. 경로나 본문으로 사용자 번호를 받지 않으므로
남의 정보에는 닿을 수 없다. `/api/users/**` 는 관리자 전용이지만 `/api/users/me**` 만
`WebMvcConfig` 에서 열어 두었다.

### 고칠 수 있는 것

| 항목 | 수정 |
| --- | --- |
| 이름, 휴대전화, 집전화, 주소, 상세주소 | O |
| 프로필 사진 | O |
| 비밀번호 | O (기존 비밀번호 확인) |
| 아이디, 이메일, 권한, 사용여부 | X |

수정 요청(`ProfileUpdateRequest`)에는 고칠 수 있는 항목만 들어 있다.
본문에 `userId` 나 `authCd` 를 끼워 넣어도 그대로 버려진다.
검증 규칙은 회원가입(`SignupRequest`)과 같게 맞춰 두었다.

### 비밀번호 변경

본인 확인은 이메일 인증이 아니라 **기존 비밀번호**로 한다. 이미 로그인한 사람이기 때문이다.
새 비밀번호에 적용하는 규칙은 가입·재설정과 같다 (`PasswordPolicy` 한 곳).
바꾸고 나면 그 계정의 Refresh 토큰을 **모두** 폐기하므로 쓰던 기기까지 다시 로그인해야 한다.

### 프로필 사진

파일은 `app.upload.root` (기본 `./upload`) 아래 `profile/` 에 두고, DB 에는 상대경로만 넣는다.
운영에서는 `UPLOAD_ROOT` 로 영구 디스크 경로를 준다. 업로드 폴더는 `.gitignore` 에 있다.

업로드는 사용자가 서버에 파일을 남기는 일이라 `ImageStore` 가 다음을 지킨다.

- **보내온 파일명과 Content-Type 을 믿지 않는다.** 둘 다 지어낼 수 있다.
  실제 바이트 앞부분(시그니처)으로 형식을 판정하고, 저장할 이름은 서버가 UUID 로 짓는다.
  그래서 `../../` 같은 경로 조작이 성립하지 않는다.
- **JPG, PNG, GIF, WEBP 만 받는다.** SVG 는 일부러 뺐다.
  SVG 안에는 스크립트를 넣을 수 있어 같은 출처로 내려주면 XSS 가 된다.
- 내려줄 때 판정한 Content-Type 을 직접 달고 `X-Content-Type-Options: nosniff` 를 붙인다.
- 2MB 까지. 넘으면 400 으로 돌려준다. 요청 자체의 한도(`spring.servlet.multipart`)는 게시판 첨부파일에 맞춰 더 크다.
- 사진을 바꾸면 쓰던 파일을 지운다. 저장에 성공한 뒤에 지우므로 실패해도 사진이 사라지지 않는다.

## 일정관리와 공휴일

전자정부 표준프레임워크 **공통컴포넌트**의 일정관리·공휴일관리를 토대로 만들었다.
공통컴포넌트 자체는 부트 스타터와 별개로 배포되는 Spring MVC + JSP 소스(`egovframework.com.*`)라
이 저장소에 그대로 넣을 수 없다. 그래서 설계만 가져오고 구현은 이 저장소 구조로 했다.

| 공통컴포넌트 | 이 저장소 |
| --- | --- |
| `COMTNRESTDE` (휴일관리) | `cmn_holiday` |
| `RESTDE` / `RESTDE_NM` / `RESTDE_DC` | `hldy_de` / `hldy_nm` / `hldy_dc` |
| `RESTDE_SE_CODE` (공통코드 COM017) | `hldy_se_cd` + `cmn/holiday/util/HolidayCode.java` |
| `COMTNSCHDULINFO` (일정정보) | `cmn_schedule` |
| `egovframework.com.sym.cal` | `cmn/holiday/` |
| `egovframework.com.cop.smt` | `cmn/schedule/` |

### 일정

| 구분 | 코드 | 보는 사람 | 고치는 사람 |
| --- | --- | --- | --- |
| 개인일정 | `01` | 올린 사람만 | 올린 사람만 |
| 전사공용일정 | `02` | 모든 로그인 사용자 | 관리자만 |

- **대상은 언제나 토큰에서 꺼낸 본인이다.** 사용자 번호를 경로나 본문으로 받지 않는다.
  요청 DTO(`ScheduleRequest`)에 `userId` 가 아예 없어서 본문에 끼워 넣어도 버려진다.
- 남의 개인일정은 **SQL 에서부터 빠진다.** 화면에서 거르지 않는다.
  번호를 직접 찍어 불러도 403 이 아니라 **404** 를 준다.
  403 을 주면 그 번호의 일정이 있다는 사실까지 알려 주는 셈이기 때문이다.
  관리자도 남의 개인일정은 보지 못한다.
- 응답의 `editable` 은 서버가 판정해 내려 준다. 화면이 권한을 따로 계산하지 않는다.
- 기간 조회는 "걸쳐 있는" 일정을 찾는다 (`bgn_de <= to AND end_de >= from`).
  시작일만 보면 지난달에 시작해 이달까지 이어지는 일정이 달력에서 사라진다.
- 종일 일정이면 시각을 `NULL` 로 둔다. 종일인데 시간이 보이는 꼴을 막는다.
- 반복일정·첨부파일·중요도는 넣지 않았다. 공통컴포넌트에는 있지만 이번 범위가 아니다.

### 공휴일

| 구분 | 코드 | 어디서 오는가 |
| --- | --- | --- |
| 법정공휴일 | `01` | 공공데이터 동기화 |
| 임시공휴일 | `02` | 공공데이터 동기화 (휴일명으로 갈라 담는다) |
| 회사지정휴일 | `03` | 관리자가 화면에서 직접 등록 |

출처는 `src_se_cd` 로 따로 둔다 (`01` 공공데이터 / `02` 직접등록).

- 조회(`GET`)는 로그인한 사용자 누구나 한다. 달력에 쉬는 날을 칠해야 하기 때문이다.
  등록·수정·삭제·동기화는 관리자만 한다.
- **이 권한 확인은 인터셉터가 아니라 `EgovHolidayServiceImpl` 에서 한다.**
  같은 `/api/holidays` 경로를 GET 은 모두가, 쓰기는 관리자만 쓰는데
  `AdminInterceptor` 는 HTTP 메서드를 가려내지 못하기 때문이다.
- 같은 날짜에 같은 이름은 한 번만 들어간다(`uk_cmn_holiday_de_nm`).
  날짜만으로 막지 않은 것은 2025-05-05 처럼 어린이날과 부처님오신날이 겹치는 해가 있어서다.
- `use_yn = 'N'` 으로 두면 달력에서는 빠지고 관리 화면에는 남는다.
  "올해는 쉬지 않기로 한 날"을 지우지 않고 꺼 둘 수 있다.

#### 공공데이터 동기화

설·추석은 음력이라 해마다 날짜가 달라진다. 코드에 박아 둘 수 없어 밖에서 받아 온다.
[공공데이터포털](https://www.data.go.kr/)의 **한국천문연구원 특일 정보** 를 쓴다.

1. 공공데이터포털에 로그인해 "특일 정보" 활용신청을 하고 서비스키를 발급받는다.
2. 키를 넣는다. **서비스키는 저장소에 넣지 않는다.** 두 가지 방법이 있다.

   **(권장) `backend/config/application.yml`** — Spring Boot 가 실행 폴더의 `config/` 를
   자동으로 읽는다. `.gitignore` 에 들어 있어 저장소에 올라가지 않고,
   IntelliJ 실행 버튼으로 띄워도 환경변수를 따로 넣지 않아도 된다.

   ```yaml
   app:
     holiday:
       service-key: 발급받은서비스키
   ```

   **환경변수** — CI 나 서버처럼 파일을 두기 어려운 곳에서 쓴다.

   ```powershell
   $env:HOLIDAY_SERVICE_KEY = "발급받은서비스키"; .\mvnw.cmd spring-boot:run
   ```

3. 공휴일관리 화면에서 연도를 고르고 `공공데이터 동기화` 를 누른다.

| 환경변수 | 기본값 | 설명 |
| --- | --- | --- |
| `HOLIDAY_SERVICE_KEY` | (빈 값) | 공공데이터 서비스키. 비우면 동기화 버튼이 닫힌다 |
| `HOLIDAY_BASE_URL` | 특일 정보 `getRestDeInfo` | 바꿀 일은 거의 없다 |

- 포털이 주는 "인코딩"/"디코딩" 키 아무 쪽이나 넣어도 된다.
  `%` 가 있으면 이미 인코딩된 것으로 보고 그대로 쓰고, 없으면 서버가 인코딩한다.
- **동기화는 이미 있는 날을 건드리지 않는다.** 관리자가 손으로 고쳐 둔 것이 되돌아가지 않고,
  회사지정휴일도 그대로 남는다. 여러 번 눌러도 같은 휴일이 겹쳐 쌓이지 않는다.
- 서비스키가 없으면 `400` 과 함께 환경변수 이름을 알려 준다.
  키가 거절되면 공공데이터가 준 사유("등록되지 않은 서비스키" 등)를 그대로 전한다.
- 특일 정보에는 기념일·절기도 섞여 오므로 `isHoliday = Y` 인 것만 담는다.

## 부서관리

사용자의 소속 부서를 `cmn_dept` 에 두고 `cmn_user.dept_id` 로 잇는다.
접속 이력 그리드의 부서명이 여기서 온다.

- 화면은 **시스템관리 > 부서관리** (`/system/dept`, 관리자 전용).
  부서코드·부서명·설명·정렬순서·사용여부를 등록한다. 부서코드는 겹칠 수 없다.
- 사용자에게 부서를 붙이는 것은 **시스템관리 > 사용자계정관리** 또는 **메뉴관리 > 사용자 권한** 탭이다.
  사용자 권한 탭에서는 권한 옆의 부서 선택란에서 고르면 바로 저장된다. "지정 안 함" 으로 되돌릴 수 있다.
- **소속이 남아 있는 부서는 지워지지 않는다.** 지우면 사용자의 부서가 말없이 사라지기 때문이다.
  쓰지 않게 된 부서는 사용여부를 `N` 으로 둔다. 그러면 새로 고를 수는 없지만
  이미 그 부서에 있는 사용자의 줄에는 그대로 보인다.

## 접속이력조회

화면은 **시스템관리 > 접속이력조회** (`/system/access-hist`, 관리자 전용)이고 탭이 셋이다.

| 탭 | 테이블 | 언제 남는가 |
| --- | --- | --- |
| 로그인 이력 | `cmn_access_hist` | 로그인 성공·실패, 로그아웃 |
| 페이지 접속이력 | `cmn_page_access_hist` | 로그인한 사용자가 화면을 열 때마다 |
| 개인정보 접속이력 | `cmn_prvc_access_hist` | **다른 사람의** 개인정보를 조회·수정·다운로드할 때 |

세 탭 모두 기간·계정권한·결과로 검색하고 엑셀로 내려받는다.
기간은 시작일 00:00:00 부터 종료일 23:59:59 까지로 넓혀 본다.

### 로그인 이력

| 그리드 항목 | 내용 |
| --- | --- |
| 로그인 일시 | 로그인한 시각 (성공·실패 모두) |
| 로그아웃 일시 | 로그아웃한 시각. 아직 안 했으면 비어 있다 |
| 계정권한 | 접속 당시 권한 |
| 아이디 | 로그인에 쓴 아이디 (입력값 그대로) |
| 이름 | 접속 당시 사용자명 |
| 부서명 | 접속 당시 부서명 |
| 접속지 IP | 요청을 보낸 쪽의 IP |
| 로그인 결과 | 성공 / 실패 |
| 인증 단계 | 1차 인증 / 2차 인증. 아직 2차 인증이 없어 모두 1차다 |
| 실패 사유 | 존재하지 않는 아이디 / 비밀번호 불일치 / 잠긴 계정 / 사용할 수 없는 계정 |

### 페이지 접속이력

- 화면이 열리면 프론트가 `POST /api/page-access` 로 **경로만** 알린다.
  누가 열었는지, 권한이 있는지, 메뉴·페이지 이름이 무엇인지는 서버가 정한다.
- 접속 메뉴와 페이지명은 메뉴관리에 등록된 이름이다. 메뉴에 없는 화면(마이페이지 등)은 접속 메뉴가 빈다.
- 일반사용자가 관리자 화면(`/system/…`)을 열면 접속 결과가 실패, 사유가 "접근 권한 없음" 이다.
- **화면이 알려 줘야 남는 기록이다.** 브라우저에서 이 호출을 막으면 남지 않는다.
  데이터에 손댄 기록은 서버가 직접 남기는 개인정보 접속이력으로 본다.
- 로그인하지 않은 접근은 누구인지 알 수 없어 남기지 않는다.

### 개인정보 접속이력

| 남는 일 | 접속 메뉴 | 처리 유형 | 처리건수 |
| --- | --- | --- | --- |
| 사용자 계정 목록 | 사용자계정관리 | 조회 | 그 쪽에 내려간 줄 수 |
| 사용자 계정 수정 | 사용자계정관리 | 수정 | 1 |
| 사용자 목록 (사용자 권한 탭) | 메뉴관리 | 조회 | 전체 사용자 수 |
| 사용자 권한·부서 바꾸기 | 메뉴관리 | 수정 | 1 |
| 접속이력 세 탭 조회 | 접속이력조회 | 조회 | 그 쪽에 내려간 줄 수 |
| 접속이력 엑셀 | 접속이력조회 | 다운로드 | 엑셀에 담긴 줄 수 |
| 활동이력 두 탭 조회·엑셀 | 사용자활동이력 | 조회·다운로드 | 내려간 줄 수 |
| 이용신청·권한변경 이력 조회·엑셀 | 접근권한이력조회 | 조회·다운로드 | 내려간 줄 수 |
| 이용 신청 승인·반려 | 접근권한이력조회 | 수정 | 1 |

- 본인 마이페이지는 남기지 않는다.
- **접속 결과**는 그 기능에 들어갈 권한이 있었는지, **처리 결과**는 들어가서 일이 끝났는지다.
  권한이 없어 막히면 둘 다 실패, 저장하다 거절되면 접속은 성공이고 처리만 실패다. 실패하면 처리건수는 0 이다.
- 메뉴관리 화면은 열 때 사용자 목록을 함께 받으므로, 사용자 권한 탭을 누르지 않아도 조회로 남는다.
- **처리 대상자**는 누구의 정보를 다뤘는지다. `이름(아이디)` 로 전원을 남기고, 겹치는 사람은 한 번만 적는다.
  이름은 처리 당시의 값이다. 수정은 실패하거나 막혀도 누구를 고치려 했는지 남긴다.
- 없는 아이디로 로그인한 기록은 실제 사용자가 아니므로 대상자에 넣지 않는다. 그래서 건수와 사람 수는 다를 수 있다.
- 엑셀 한 칸은 32,767자까지라, 대상자가 아주 많으면 뒤를 "외 N명" 으로 줄인다. DB 에는 전원이 남아 있다.

### 알아 둘 것

- **이름·권한·부서명은 접속 당시의 값이다.** 나중에 이름이나 부서가 바뀌어도
  과거 기록은 그대로 남는다. 이력은 그래야 쓸모가 있다.
- **실패도 남는다.** 없는 아이디로 시도한 건은 사용자 정보 없이 아이디만 남는다.
  로그인이 실패하면 그 처리는 되돌아가지만, 실패 이력은 따로 떼어 낸 트랜잭션에 적혀서 남는다.
- 로그아웃 일시는 아직 닫히지 않은 **가장 최근 성공 기록**에 찍힌다.
  여러 자리에서 로그인해 있으면 최근 것부터 닫힌다.
- 접속지 IP 는 프록시가 붙여 주는 헤더(`X-Forwarded-For` 등)를 먼저 보고,
  없을 때만 소켓 주소를 쓴다. 로컬에서는 IPv6 루프백(`0:0:0:0:0:0:0:1`)으로 찍힌다.
  **헤더는 꾸며낼 수 있으므로 기록용으로만 쓴다.** 접근 제어에 쓰지 않는다.

### 엑셀 다운로드

- Apache POI 로 진짜 `.xlsx` 를 만든다. 파일명은 `로그인이력_yyyyMMdd.xlsx`, `페이지접속이력_…`, `개인정보접속이력_…` 이다.
- **화면에 보이는 쪽이 아니라 검색조건에 맞는 전부**가 담긴다.
- 건수가 많으면 스트리밍(`SXSSFWorkbook`)으로 쓰므로 메모리를 크게 먹지 않는다.
  그래도 10만 건을 넘으면 받지 않고 기간을 좁혀 달라고 알린다. 조용히 자르지 않는다.

## 사용자활동이력

화면은 **시스템관리 > 사용자활동이력** (`/system/work-hist`, 관리자 전용)이고 탭이 둘이다.

| 탭 | 테이블 | 남는 것 | 검색조건 |
| --- | --- | --- | --- |
| 사용자 업무이력 | `cmn_user_work_hist` | 일정관리·마이페이지에서 한 일 (성공한 것만) | 기간, 계정권한 |
| 관리자 업무이력 | `cmn_admin_work_hist` | 시스템관리 화면에서 한 일 (실패와 막힌 시도까지) | 기간, 처리 결과 |

- **누가 했는지가 아니라 어느 화면에서 한 일인지로 가른다.** 관리자가 자기 일정을 등록하면 사용자 업무다.
  일반사용자가 관리자 API 를 부르다 막히면 관리자 업무에 실패("접근 권한 없음")로 남는다.
- 등록·수정·삭제·다운로드만 남긴다. 조회는 남기지 않는다.
- 활동 정보 구분은 다룬 정보의 종류다: 일정, 회원정보, 사용자계정, 권한, 메뉴, 프로그램, 부서, 직위, 공휴일, 이력, 업무권한, 이용신청, 행정코드, 배너, 문의, 공통코드, 게시판, 약관.
- 업무 내용에는 무엇을 어떻게 바꿨는지 적는다. (`부서 수정: 개발팀(DEV) → 개발1팀(DEV)`)
- **적지 않는 것:** 개인일정의 제목과 날짜(관리자에게도 보이지 않는 값이다), 비밀번호,
  바뀐 연락처·주소의 값(`내 정보 수정: 휴대전화번호, 주소` 처럼 항목 이름만 남는다).
- 회원가입, 로그인 전 비밀번호 재설정, 로그인·로그아웃은 여기 남지 않는다. 로그인·로그아웃은 접속이력조회에 있다.
- 엑셀은 접속이력과 같은 방식이다. 내려받은 일도 관리자 업무이력에 남는다.

## 접근권한이력조회와 업무권한관리

**시스템관리 > 접근권한이력조회** (`/system/auth-hist`, 관리자 전용)는 탭이 둘이다. 이용 신청의 승인·반려도 여기서 한다.

| 탭 | 테이블 | 남는 것 | 검색조건 |
| --- | --- | --- | --- |
| 이용신청이력 | `cmn_use_aply_hist` | 신청 한 번에 한 줄. 승인·반려하면 그 줄이 채워진다 | 기간(신청일), 신청 계정권한, 승인 결과 |
| 권한변경이력 | `cmn_auth_chg_hist` | 승인된 뒤에 계정권한이나 업무권한을 바꾼 일 | 기간, 계정권한(바뀌기 전이나 후) |

- 승인하면서 처음 붙은 권한은 이용신청이력에만 남는다. 권한변경이력에는 그 뒤에 바꾼 것만 남는다.
- 사용자계정관리나 메뉴관리에서 권한을 바꿀 때는 **처리 사유가 필수**다. 권한이 그대로면 묻지 않는다.
- 이름·부서명·담당 업무·업무권한명은 그 당시의 값이다. 이 기능이 생기기 전의 가입과 권한 변경은 기록이 없다.
- 이미 처리한 신청은 다시 처리하지 못한다(409). 승인한 계정을 막으려면 사용자계정관리에서 정지한다.
- 처음 열면 최근 한 달이 보인다. 그보다 오래된 대기 신청은 기간을 넓혀야 나온다.
- 엑셀은 접속이력과 같은 방식이고 머리글이 두 줄이다.

**시스템관리 > 업무권한관리** (`/system/work-auth`)에서 고를 수 있는 업무권한을 등록한다. 처음에는 비어 있다.
업무권한은 **기록과 표시용**이다. 어떤 메뉴를 볼 수 있는지는 지금처럼 계정권한만 정한다.
쓰는 사용자가 남은 업무권한은 지워지지 않는다.

## 사용자계정관리와 직위관리

- **시스템관리 > 사용자계정관리** (`/system/user`): 사용자의 권한·직위·부서·계정상태를 조회하고, 업무권한·담당 업무까지 고친다.
  검색조건은 계정권한, 계정상태, 아이디(부분일치, 대소문자 무시)다.
- **시스템관리 > 직위관리** (`/system/jbps`): 고를 수 있는 직위를 등록한다. 처음에는 비어 있다.
  쓰는 사용자가 남은 직위는 지워지지 않는다.

| 계정상태 | 코드 | 뜻 |
| --- | --- | --- |
| 정상 | `01` | 로그인할 수 있다 |
| 잠금 | `02` | 비밀번호를 **5번 잇달아** 틀려 자동으로 잠겼다. 관리자가 정상으로 바꿔야 풀린다 |
| 정지 | `03` | 관리자가 직접 막았다 |
| 승인대기 | `04` | 이용 신청을 하고 승인을 기다린다. 접근권한이력조회에서만 바뀐다 |
| 승인반려 | `05` | 이용 신청이 반려됐다. 같은 이메일로 다시 신청할 수 있다 |

- 로그인에 성공하거나 관리자가 풀어 주면 실패 횟수는 0 으로 돌아간다.
  비밀번호를 재설정해도 잠금은 풀리지 않는다.
- 상태변경일은 상태가 실제로 바뀔 때만 찍힌다. 바뀐 적이 없으면 비어 있다.
- 잠그거나 정지하면 새 로그인과 토큰 재발급이 막힌다. 이미 받은 Access 토큰은 만료(30분)까지 남는다.
  관리자 전용 API 는 상태를 매번 확인하므로 바로 막힌다.
- 본인의 권한과 계정상태는 바꿀 수 없다. 관리자가 스스로를 잠그는 실수를 막는다.

### 하나뿐인 관리자가 잠겼을 때

풀어 줄 관리자가 없으므로 DB 에서 직접 푼다. 이런 일을 피하려면 관리자를 두 명 이상 둔다.

```sql
UPDATE cmn_user
   SET acnt_stts_cd = '01', use_yn = 'Y', login_fail_cnt = 0, stts_chg_dt = CURRENT_TIMESTAMP
 WHERE login_id = 'ldhadmin';
```

## 행정코드관리

화면은 **시스템관리 > 행정코드관리** (`/system/administ-code`, 관리자 전용)다.
전자정부 공통컴포넌트의 행정코드관리를 토대로 했고, 테이블 하나(`cmn_administ_code`)에 구분으로 나눠 담는다.

| 구분 | 코드 | 어떻게 채우나 |
| --- | --- | --- |
| 법정동 | `01` | `법정동 동기화` 버튼. 2만 건이 넘는다 |
| 행정동 | `02` | `직접 등록`. 상위코드는 법정동의 시·도, 시·군·구를 그대로 쓸 수 있다 |

코드는 10자리다 (시·도 2, 시·군·구 3, 읍·면·동 3, 리 2).

### 법정동 동기화

[행정안전부_행정표준코드_법정동코드](https://www.data.go.kr/data/15077871/openapi.do) API 를 쓴다.

1. 공공데이터포털에서 위 API 의 **활용신청**을 한다. 무료이고 자동으로 승인된다.
   서비스키는 공휴일과 같은 것을 쓰지만, 활용신청은 API 마다 따로 해야 한다.
2. 서비스키는 위 [공공데이터 동기화](#공공데이터-동기화)에서 넣은 것을 그대로 쓴다. 따로 넣을 것이 없다.
3. 행정코드관리 화면에서 `법정동 동기화` 를 누른다.

- 새 코드는 넣고, 이름·상위코드·생성일이 달라진 코드는 고친다.
- 전에 받았는데 이번에 내려오지 않은 코드는 **지우지 않고 폐지로 둔다** (사용여부 `N`, 폐지일은 동기화한 날).
  API 는 실제 폐지일을 알려 주지 않는다. 다시 내려오면 되살아난다.
- 관리자가 사용여부를 `N` 으로 꺼 둔 코드는 동기화해도 켜지지 않는다. 직접 등록한 코드는 폐지하지 않는다.
- 한 건이라도 덜 받으면 아무것도 반영하지 않는다. 덜 받은 만큼 폐지로 처리되기 때문이다.
- "등록되지 않은 서비스키" 로 거절되면 활용신청을 했는지 먼저 본다.

### 고치고 지우기

- 공공데이터에서 받은 코드는 **사용여부만** 바꿀 수 있고 지울 수 없다. 고쳐도 다음 동기화에 되돌아간다.
- 직접 등록한 코드는 고치고 지울 수 있다. 구분과 코드값은 바꿀 수 없고, 하위 코드가 있으면 지울 수 없다.

## 배너관리

화면은 **시스템관리 > 배너관리** (`/system/banner`, 관리자 전용)다. 등록한 배너는 로그인 후 홈 화면 하단에 나온다.
전자정부 공통컴포넌트의 배너관리(`COMTNBANNER`)를 토대로 하고 게시기간을 더했다. 테이블은 `cmn_banner` 다.

- **게시 조건**: 사용여부가 `Y` 이고 오늘이 게시기간 안이면 나온다. 시작일과 종료일은 그날을 포함하고, 비워 두면 제한이 없다.
- **이미지**: JPG / PNG / GIF / WEBP, 2MB 까지. 업로드 폴더의 `banner/` 에 두고 프로필 사진과 같은 검사를 거친다.
  이미지를 바꾸거나 배너를 지우면 옛 파일도 지운다.
- **링크 주소**: `http://`, `https://` 또는 사이트 안 경로(`/schedule`)만 받는다. 비우면 눌리지 않는 배너가 된다.
- 게시 중이 아닌 배너의 이미지는 관리자만 볼 수 있다.

## 문의

사용자는 **문의하기** (`/inquiry`)에서 글을 올리고, 관리자는 **시스템관리 > 문의관리** (`/system/inquiry`)에서 답변한다.
전자정부 공통컴포넌트의 Q&A(`COMTNQAINFO`)를 토대로 했다. 테이블은 `cmn_inquiry` 다.

- **공개 범위**: 쓴 사람과 관리자만 본다. 다른 사용자가 번호를 넣어 불러도 404 다.
- **답변**: 문의 한 건에 답변 하나다. 관리자는 답변을 고칠 수 있고, 더 물을 것이 있으면 새로 문의한다.
- **수정·삭제**: 쓴 사람이 답변이 달리기 전에만 할 수 있다. 답변이 달린 뒤에는 409 다.
- **이미지**: JPG / PNG / GIF / WEBP, 2MB 까지 한 장. 업로드 폴더의 `inquiry/` 에 둔다.
- 두 관리자가 함께 답변하면 먼저 저장한 것만 남고 나중 사람은 409 를 받는다.
  이미 달린 답변을 고칠 때는 나중에 저장한 것이 남는다.
- 관리자가 문의를 보거나 답변하면 개인정보 접속이력에, 등록·수정·삭제·답변은 업무 이력에 남는다.

## 알림

화면 상단의 종 아이콘에 뜬다. `cmn_ntcn` 에 받는 사람마다 한 줄씩 쌓는다.

| 알릴 일 | 받는 사람 | 누르면 가는 화면 |
| --- | --- | --- |
| 새 문의 등록 | 관리자 모두 | 문의관리 |
| 문의 답변, 답변 수정 | 문의한 사람 | 문의하기 |
| 이용 신청(회원가입) | 관리자 모두 | 접근권한이력조회 |

- 관리자는 계정상태가 정상인 관리자다. 자기가 한 일은 자기에게 알리지 않는다.
- 알림은 그 일과 같은 트랜잭션에서 넣는다. 문의 등록이 취소되면 알림도 남지 않는다.
- 최근 20건만 내려 주고, 안 읽은 수는 전부 센다. 오래된 알림을 지우는 기능은 없다.
- 관리자 권한을 내리면 관리자 화면으로 가는 알림은 그때까지 받은 것도 보이지 않는다.
- 신청한 사람이나 문의한 사람의 이름은 알림에 적지 않는다.

## 지도

연속지적도를 2D 와 3D 로 보여 준다. 데이터는 브이월드(국토교통부) 오픈API 에서 그때그때 받고, 우리 DB 에는 두지 않는다.
**인증키가 없으면 지도 대신 안내문이 뜬다.**

1. [브이월드](https://www.vworld.kr) 에 로그인해 `오픈API` → `인증키 발급` 에서 키를 신청한다.
   서비스 URL 은 `http://localhost:5173` 으로 적는다. 다른 주소로 서비스하면 그 주소로 적는다.
2. 받은 키를 `config/application.yml` 에 넣고 백엔드를 다시 켠다.

   ```yaml
   app:
     map:
       api-key: "발급받은인증키"
       domain: "http://localhost:5173"
   ```

| 환경변수 | 기본값 | 설명 |
| --- | --- | --- |
| `VWORLD_API_KEY` | (빈 값) | 브이월드 인증키 |
| `VWORLD_DOMAIN` | `http://localhost:5173` | 키를 발급받을 때 적은 서비스 URL. 다르면 브이월드가 거절한다 |
| `VWORLD_BASE_URL` | `https://api.vworld.kr` | 바꿀 일은 거의 없다 |

- 인증키는 로그인한 사용자의 브라우저에도 보인다. 배경지도와 3D 지도를 브라우저가 직접 부르기 때문이다.
- 지적도 그림, 필지 정보, 주소 검색은 서버가 대신 부른다. 본 지적도 그림은 브라우저가 하루 동안 다시 쓴다.
- 브이월드가 거절하면 그 사유를 화면에 그대로 보여 준다 (등록되지 않은 키, 서비스 URL 이 다름, 하루 한도를 넘김).
- 개발키에는 만료일이 있다. 지나면 지도가 뜨지 않으니 브이월드에서 새로 받거나 늘린다.
- 연속지적도는 참고용이다. 측량이나 법적 증빙에는 쓸 수 없다.

## 약관관리

경로는 `/system/stplat`, 관리자 전용이다. 회원가입과 로그인할 때 동의받을 약관을 관리한다.
전자정부 공통컴포넌트의 약관관리(`COMTNSTPLATINFO`)를 토대로 했다. 약관은 `cmn_stplat`, 동의 기록은 `cmn_stplat_agre` 에 둔다.

- **버전**: 시행일이 된 약관은 고치거나 지울 수 없다. 바꾸려면 새 버전을 등록한다. 그래야 누가 어떤 글에 동의했는지 남는다.
  시행을 기다리는 버전은 약관마다 하나만 둔다.
- **동의 받기**: 회원가입할 때와, 동의하지 않은 필수 약관이 있을 때 로그인한 뒤에 받는다.
  새 버전이 시행되면 모든 사용자가 다음에 로그인하거나 새로고침할 때 다시 동의한다.
- 선택 약관은 동의하지 않아도 이용할 수 있다. 동의하지 않은 것도 기록하고 같은 버전은 다시 묻지 않는다.
- **사용 중지**는 약관 단위다. 모든 버전이 함께 멈추고 동의를 받지 않는다. 기록은 남는다.
- **동의 이력** 탭에서 기간, 약관, 이름·아이디로 찾는다. 조회하면 개인정보 접속이력에 남는다.
- 약관이 하나도 없으면 서버가 켜질 때 회원가입 화면에 있던 `필수정보 수집·이용 동의` 를 첫 약관으로 넣는다.
- **재동의는 화면에서만 막는다.** 동의하지 않은 사람이 API 를 직접 부르는 것까지는 막지 않는다.
- 이미 동의한 선택 약관을 거두는 화면은 없다.

## 접속통계

경로는 `/system/access-stats`, 관리자 전용이다. [접속이력](#접속이력조회)을 세어 보여 준다. 통계용 테이블은 따로 없다.

| 탭 | 세는 테이블 | 나오는 숫자 |
| --- | --- | --- |
| 기간별 접속 | `cmn_access_hist` | 일별·월별·시간대별 로그인 성공·실패 횟수, 접속자 수 |
| 화면별 이용 | `cmn_page_access_hist` | 화면마다 연 횟수, 이용자 수, 접근 거부 횟수 |

- **접속자 수**는 로그인에 성공한 서로 다른 사람의 수다. 이틀 접속한 사람은 전체에서 한 명으로 세므로 날짜별 수를 더한 값과 다르다.
- 기록이 없는 날·달·시간도 0 으로 나온다. 화면별 이용에는 한 번도 열지 않은 화면이 나오지 않는다.
- 시간대별은 기간 안의 모든 날을 합친 값이다.
- 접근 거부는 권한이 없어 막힌 횟수이고 이용 횟수에 들어가지 않는다.
- 기간은 꼭 있어야 한다. 일별은 1년(366일), 월별은 10년(120달)까지다.
- 누구인지는 내려 주지 않아 개인정보 접속이력에 남지 않는다. 엑셀을 내려받은 일은 관리자 업무이력에 남는다.

## 게시판

**공지사항** (`/notice`)과 **자유게시판** (`/board`) 둘이다. 전자정부 공통컴포넌트의 게시판(`COMTNBBS`)을 토대로 했다.
글은 `cmn_bbs`, 첨부파일은 `cmn_bbs_file` 에 두고 `bbs_se_cd` 로 게시판을 가른다.

| | 읽기 | 쓰기 | 고치기 | 지우기 |
| --- | --- | --- | --- | --- |
| 공지사항 | 로그인한 모두 | 관리자 | 관리자 | 관리자 |
| 자유게시판 | 로그인한 모두 | 로그인한 모두 | 쓴 사람 | 쓴 사람, 관리자 |

- 자유게시판의 남의 글은 관리자도 고치지 못한다. 쓴 사람이 하지 않은 말이 그 이름으로 남기 때문이다.
- 공지사항은 목록 맨 위에 고정할 수 있다. 자유게시판에는 고정이 없다.
- 공지사항은 **일반**(`01`)과 **긴급**(`02`)으로 나뉜다. 이름은 공통코드 `NTC_TY` 에 있다.
- 공지사항은 기간을 정해 메인화면 팝업으로 띄울 수 있다. 시작일과 종료일을 포함하고, 긴급이 먼저 나온다.
- 검색은 제목·내용·작성자 이름에서 찾는다. 조회수는 글을 열 때마다 오른다. 같은 사람이 다시 열어도 오른다.
- 목록과 글에는 작성자 이름만 나온다. 아이디는 내려주지 않는다.
- **첨부파일**: 글 하나에 5개, 파일 하나에 10MB 까지. PDF, 한글(HWP·HWPX), 워드·엑셀·파워포인트, ZIP, JPG / PNG / GIF / WEBP 를 받는다.
  - **확장자와 실제 내용이 모두 맞아야 받는다.** 실행 파일의 이름만 바꾼 것을 막는다. HTML 과 SVG 는 받지 않는다.
  - ZIP 과 문서 **안에 든** 내용(악성코드, 매크로)은 검사하지 않는다.
  - 업로드 폴더의 `bbs/` 에 서버가 지은 이름으로 두고, 늘 내려받기로만 준다. 브라우저가 열어 보지 않는다.
  - 글을 지우거나 파일을 떼면 저장된 파일도 지운다.

## 공통코드관리

관리자가 **시스템관리 > 공통코드관리** (`/system/code`)에서 공통코드와 그 밑의 상세코드를 한 화면에서 관리한다.
전자정부 공통컴포넌트의 공통코드(`COMTCCMMNCODE`, `COMTCCMMNDETAILCODE`)를 토대로 했다. 분류코드 단계는 두지 않았다.

| 테이블 | 담는 것 | 예 |
| --- | --- | --- |
| `cmn_code` | 공통코드 | `INQRY_STTS` 문의상태 |
| `cmn_code_detail` | 상세코드 | `01` 답변대기, `02` 답변완료 |

- **시스템 코드** (`sys_yn = 'Y'`, 13개): 프로그램이 판단에 쓰는 코드다. 이름·설명·정렬순서만 고칠 수 있다.
  상세코드를 더하거나 지우고 미사용으로 바꾸는 것은 서버가 막는다. 표시 자체도 화면이나 API 로 바꾸지 못한다.
- **일반 코드**: 화면에서 등록한 코드다. 자유롭게 고치고 지운다. 코드값은 등록한 뒤 바꿀 수 없고, 상세코드가 남은 공통코드는 지울 수 없다.
- 시스템 코드의 이름을 바꾸면 그 코드를 쓰는 목록·조회 조건·엑셀에 바로 나온다. 서버를 다시 켜도 되돌아가지 않는다.
  문장 속에 쓴 말("답변이 달린 문의는…")과 이미 적힌 업무 이력의 내용은 바뀌지 않는다.
- 이름은 서버 메모리(`CodeNames`)에 올려 두고 쓴다. **DB 를 직접 고치면 서버를 다시 켜야 반영된다.**
  서버를 여러 대 띄우면 고친 서버에만 바로 반영된다. 지금은 한 대라서 따로 맞추지 않는다.

## 메뉴와 권한

메뉴 구조와 접근 권한을 코드가 아니라 데이터로 정한다.

| 테이블 | 역할 |
| --- | --- |
| `cmn_program` | 화면 목록. 프론트 라우터 경로(`/system/menu` 등)를 담는다 |
| `cmn_menu` | 메뉴 계층. 상위 메뉴를 가리키고 `cmn_program` 을 참조한다 |
| `cmn_authority` | 권한 (`ADMIN`, `USER`) |
| `cmn_menu_authority` | 권한별로 보이는 메뉴 |
| `cmn_user.auth_cd` | 사용자에게 부여한 권한 |

- 사용자 한 명에게 권한 하나를 준다. 이용 신청이 승인되면 신청한 권한이 붙는다.
- 사이드바는 `GET /api/menus/my` 가 내려주는 트리를 그대로 그린다.
  서버가 권한에 맞춰 걸러 주므로 화면에서 다시 거르지 않는다.
- 메뉴에 프로그램을 연결하지 않으면 클릭되지 않는 묶음(폴더) 메뉴가 된다.
- 관리자 전용 API 는 `cmn/interceptor/AdminInterceptor` 가 막는다.
  권한은 토큰이 아니라 요청마다 DB 에서 읽으므로, 권한을 내리면 바로 막힌다.

### 첫 관리자 만들기

관리자가 한 명도 없으면 이용 신청을 승인할 사람도 없다. 가입 신청을 한 뒤 최초 한 번만 DB 로 승인한다.

```sql
UPDATE cmn_user
   SET auth_cd = 'ADMIN', acnt_stts_cd = '01', use_yn = 'Y', stts_chg_dt = CURRENT_TIMESTAMP
 WHERE login_id = '<로그인ID>';

UPDATE cmn_use_aply_hist
   SET aprv_rslt_cd = 'A', aprv_dt = CURRENT_TIMESTAMP, prcs_rsn = '최초 관리자 DB 지정'
 WHERE login_id = '<로그인ID>' AND aprv_rslt_cd = 'W';
```

이후 권한 부여는 사용자계정관리 화면이나 메뉴관리 화면의 `사용자 권한` 탭에서 한다.

## API

| 메서드 | 경로 | 권한 | 설명 |
| --- | --- | --- | --- |
| GET | `/api/health` | 없음 | 앱 상태·시간 (연결 확인용) |
| GET | `/api/auth/check-id?loginId=` | 없음 | 아이디 중복확인 |
| POST | `/api/auth/email/send` | 없음 | 이메일 인증코드 발송 (목적별) |
| POST | `/api/auth/email/verify` | 없음 | 이메일 인증코드 확인 (목적별) |
| POST | `/api/auth/find-id` | 없음 | 아이디 찾기. 이메일 인증을 마쳐야 한다 |
| POST | `/api/auth/password/reset` | 없음 | 비밀번호 재설정. 이메일 인증을 마쳐야 한다 |
| GET | `/api/auth/signup-options` | 없음 | 회원가입 화면에서 고를 계정권한·부서·업무권한 이름 |
| POST | `/api/auth/signup` | 없음 | 회원가입(이용 신청). 이메일 인증을 마쳐야 되고, 관리자가 승인해야 로그인된다 |
| POST | `/api/auth/login` | 없음 | 로그인. 토큰 2종을 httpOnly 쿠키로 내려준다 |
| POST | `/api/auth/refresh` | Refresh 쿠키 | Access 토큰 재발급 (Refresh 토큰 회전) |
| POST | `/api/auth/logout` | 없음 | Refresh 토큰 폐기 + 쿠키 삭제 |
| GET | `/api/auth/me` | 로그인 | 현재 로그인한 사용자 |
| GET | `/api/menus/my` | 로그인 | 내 권한으로 볼 수 있는 메뉴 트리 (사이드바용) |
| GET | `/api/menus` | 관리자 | 전체 메뉴 트리 (미사용 메뉴 포함) |
| POST | `/api/menus` | 관리자 | 메뉴 등록 |
| PUT | `/api/menus/{menuId}` | 관리자 | 메뉴 수정 |
| DELETE | `/api/menus/{menuId}` | 관리자 | 메뉴 삭제 (하위 메뉴가 있으면 409) |
| GET | `/api/programs` | 관리자 | 프로그램 목록 |
| POST | `/api/programs` | 관리자 | 프로그램 등록 |
| PUT | `/api/programs/{programId}` | 관리자 | 프로그램 수정 |
| DELETE | `/api/programs/{programId}` | 관리자 | 프로그램 삭제 (쓰는 메뉴가 있으면 409) |
| GET | `/api/authorities` | 관리자 | 권한 목록 |
| GET | `/api/authorities/{authCd}/menus` | 관리자 | 권한에 매핑된 메뉴 일련번호 |
| PUT | `/api/authorities/{authCd}/menus` | 관리자 | 권한-메뉴 매핑 통째 교체 |
| GET | `/api/users/me` | 로그인 | 마이페이지: 내 정보 조회 |
| PUT | `/api/users/me` | 로그인 | 마이페이지: 내 정보 수정 |
| PUT | `/api/users/me/password` | 로그인 | 마이페이지: 비밀번호 변경 (기존 비밀번호 확인) |
| POST | `/api/users/me/profile-image` | 로그인 | 마이페이지: 프로필 사진 업로드 (multipart) |
| GET | `/api/users/me/profile-image` | 로그인 | 마이페이지: 프로필 사진 조회 |
| GET | `/api/schedules?from=&to=` | 로그인 | 기간에 걸쳐 있는 내 개인일정 + 전사공용일정 |
| GET | `/api/schedules/codes` | 로그인 | 일정구분 코드 목록 |
| GET | `/api/schedules/{schdlId}` | 로그인 | 일정 한 건. 볼 수 없는 일정은 404 |
| POST | `/api/schedules` | 로그인 | 일정 등록. 전사공용은 관리자만 |
| PUT | `/api/schedules/{schdlId}` | 로그인 | 일정 수정. 개인일정은 본인만, 전사공용은 관리자만 |
| DELETE | `/api/schedules/{schdlId}` | 로그인 | 일정 삭제. 수정과 같은 규칙 |
| GET | `/api/holidays?from=&to=` | 로그인 | 달력용. 기간 안의 쉬는 날 |
| GET | `/api/holidays/codes` | 로그인 | 휴일구분 코드 목록 + 동기화 가능 여부 |
| GET | `/api/holidays/manage?from=&to=` | 관리자 | 관리 화면용. 꺼 둔 휴일까지 포함 |
| POST | `/api/holidays` | 관리자 | 휴일 등록 (회사지정휴일 등) |
| PUT | `/api/holidays/{hldyId}` | 관리자 | 휴일 수정 |
| DELETE | `/api/holidays/{hldyId}` | 관리자 | 휴일 삭제 |
| POST | `/api/holidays/sync?year=` | 관리자 | 공공데이터에서 그 해 법정공휴일을 받아 와 없는 것만 넣는다 |
| GET | `/api/users` | 관리자 | 사용자 목록 |
| PUT | `/api/users/{userId}/authority` | 관리자 | 사용자에게 권한 부여. 권한이 바뀌면 처리 사유(`prcsRsn`) 필수, 본인은 400 |
| PUT | `/api/users/{userId}/dept` | 관리자 | 사용자의 소속 부서 지정 (`deptId: null` 이면 미지정) |
| GET | `/api/depts` | 관리자 | 부서 목록 (소속 인원수 포함) |
| GET | `/api/depts/{deptId}` | 관리자 | 부서 한 건 |
| POST | `/api/depts` | 관리자 | 부서 등록 (부서코드가 겹치면 409) |
| PUT | `/api/depts/{deptId}` | 관리자 | 부서 수정 |
| DELETE | `/api/depts/{deptId}` | 관리자 | 부서 삭제 (소속된 사용자가 있으면 400) |
| GET | `/api/jbps` | 관리자 | 직위 목록 (사용 인원수 포함) |
| GET | `/api/jbps/{jbpsId}` | 관리자 | 직위 한 건 |
| POST | `/api/jbps` | 관리자 | 직위 등록 (직위코드가 겹치면 409) |
| PUT | `/api/jbps/{jbpsId}` | 관리자 | 직위 수정 |
| DELETE | `/api/jbps/{jbpsId}` | 관리자 | 직위 삭제 (쓰는 사용자가 있으면 400) |
| GET | `/api/work-auths`, `/api/work-auths/{workAuthId}` | 관리자 | 업무권한 목록(사용 인원수 포함), 한 건 |
| POST | `/api/work-auths` | 관리자 | 업무권한 등록 (코드가 겹치면 409) |
| PUT | `/api/work-auths/{workAuthId}` | 관리자 | 업무권한 수정 |
| DELETE | `/api/work-auths/{workAuthId}` | 관리자 | 업무권한 삭제 (쓰는 사용자가 있으면 400) |
| GET | `/api/users/accounts?authCd=&acntSttsCd=&loginId=&page=&size=` | 관리자 | 사용자 계정 목록 (한 쪽씩) |
| GET | `/api/users/accounts/status-codes` | 관리자 | 계정상태 코드 목록 |
| PUT | `/api/users/{userId}/account` | 관리자 | 권한·직위·부서·계정상태·업무권한·담당 업무 수정. 권한이 바뀌면 처리 사유 필수. 본인의 권한·상태는 400 |
| GET | `/api/access-hist?fromDe=&toDe=&authCd=&rslt=&page=&size=` | 관리자 | 로그인 이력 조회 (한 쪽씩) |
| GET | `/api/access-hist/excel?fromDe=&toDe=&authCd=&rslt=` | 관리자 | 로그인 이력 엑셀(.xlsx) 다운로드 |
| GET | `/api/access-hist/page`, `/api/access-hist/page/excel` | 관리자 | 페이지 접속이력 조회·엑셀 (조건은 위와 같다) |
| GET | `/api/access-hist/prvc`, `/api/access-hist/prvc/excel` | 관리자 | 개인정보 접속이력 조회·엑셀 (조건은 위와 같다) |
| GET | `/api/access-stats/login?unit=DAY\|MONTH\|HOUR&fromDe=&toDe=`, `/api/access-stats/login/excel` | 관리자 | 기간별 접속통계 조회·엑셀 |
| GET | `/api/access-stats/page?fromDe=&toDe=`, `/api/access-stats/page/excel` | 관리자 | 화면별 이용통계 조회·엑셀 |
| GET | `/api/work-hist/user?fromDe=&toDe=&authCd=&page=&size=`, `/api/work-hist/user/excel` | 관리자 | 사용자 업무이력 조회·엑셀 |
| GET | `/api/work-hist/admin?fromDe=&toDe=&rslt=&page=&size=`, `/api/work-hist/admin/excel` | 관리자 | 관리자 업무이력 조회·엑셀 |
| GET | `/api/auth-hist/use-aply?fromDe=&toDe=&authCd=&rslt=&page=&size=`, `/api/auth-hist/use-aply/excel` | 관리자 | 이용신청이력 조회·엑셀 (`rslt`: W 대기, A 승인, R 반려) |
| PUT | `/api/auth-hist/use-aply/{useAplyHistId}` | 관리자 | 이용 신청 승인(A)·반려(R). 이미 처리했으면 409 |
| GET | `/api/auth-hist/auth-chg?fromDe=&toDe=&authCd=&page=&size=`, `/api/auth-hist/auth-chg/excel` | 관리자 | 권한변경이력 조회·엑셀 |
| GET | `/api/administ-codes?zoneSeCd=&keyword=&useYn=&page=&size=` | 관리자 | 행정코드 목록 (한 쪽씩). `keyword` 는 지역명 일부나 코드 앞자리 |
| GET | `/api/administ-codes/codes` | 관리자 | 구분 목록 + 동기화 가능 여부 |
| GET | `/api/administ-codes/{administCodeId}` | 관리자 | 행정코드 한 건 |
| POST | `/api/administ-codes` | 관리자 | 행정코드 직접 등록 (구분과 코드가 겹치면 409) |
| PUT | `/api/administ-codes/{administCodeId}` | 관리자 | 행정코드 수정. 공공데이터에서 받은 것은 사용여부만 |
| DELETE | `/api/administ-codes/{administCodeId}` | 관리자 | 행정코드 삭제. 직접 등록한 것만, 하위 코드가 있으면 400 |
| POST | `/api/administ-codes/sync` | 관리자 | 공공데이터의 법정동 전체와 맞춘다 |
| GET | `/api/banners/main` | 로그인 | 메인화면에 지금 보여 줄 배너 |
| GET | `/api/banners/{bannerId}/image` | 로그인 | 배너 이미지. 게시 중이 아니면 관리자만 (그 밖에는 404) |
| GET | `/api/banners` | 관리자 | 배너 전체 목록 (게시 상태 포함) |
| GET | `/api/banners/{bannerId}` | 관리자 | 배너 한 건 |
| POST | `/api/banners` | 관리자 | 배너 등록 (multipart: `banner` JSON + `file` 이미지) |
| PUT | `/api/banners/{bannerId}` | 관리자 | 배너 수정. `file` 을 빼면 쓰던 이미지를 그대로 둔다 |
| DELETE | `/api/banners/{bannerId}` | 관리자 | 배너와 이미지 삭제 |
| GET | `/api/inquiries` | 로그인 | 내 문의 목록 (`page`, `size`) |
| GET | `/api/inquiries/{inqryId}` | 로그인 | 내 문의와 답변. 남의 것이면 404 |
| GET | `/api/inquiries/{inqryId}/image` | 로그인 | 내 문의의 첨부 이미지 |
| POST | `/api/inquiries` | 로그인 | 문의 등록 (multipart: `inquiry` JSON + `file` 이미지, 이미지는 없어도 된다) |
| PUT | `/api/inquiries/{inqryId}` | 로그인 | 내 문의 수정. 답변이 달렸으면 409 |
| DELETE | `/api/inquiries/{inqryId}` | 로그인 | 내 문의 삭제. 답변이 달렸으면 409 |
| GET | `/api/inquiries/manage` | 관리자 | 전체 문의 목록 (`prcsSttsCd`, `keyword`, `page`, `size`) |
| GET | `/api/inquiries/manage/{inqryId}` | 관리자 | 문의 한 건 |
| GET | `/api/inquiries/manage/{inqryId}/image` | 관리자 | 첨부 이미지 |
| PUT | `/api/inquiries/manage/{inqryId}/answer` | 관리자 | 답변 등록·수정 |
| GET | `/api/codes/{codeId}/names` | 로그인 | 선택란에 쓸 상세코드 이름 (사용하는 것만) |
| GET | `/api/codes` | 관리자 | 공통코드 목록 |
| POST | `/api/codes` | 관리자 | 공통코드 등록. 코드ID가 겹치면 409 |
| PUT | `/api/codes/{codeId}` | 관리자 | 공통코드 수정 |
| DELETE | `/api/codes/{codeId}` | 관리자 | 공통코드 삭제. 상세코드가 있으면 400 |
| GET | `/api/codes/{codeId}/details` | 관리자 | 상세코드 목록 |
| POST | `/api/codes/{codeId}/details` | 관리자 | 상세코드 등록. 코드가 겹치면 409, 시스템 코드면 400 |
| PUT | `/api/codes/{codeId}/details/{dtlCd}` | 관리자 | 상세코드 수정 |
| DELETE | `/api/codes/{codeId}/details/{dtlCd}` | 관리자 | 상세코드 삭제. 시스템 코드면 400 |
| GET | `/api/notices` | 로그인 | 공지사항 목록 (`keyword`, `ntcTyCd`, `page`, `size`) |
| GET | `/api/notices/popups` | 로그인 | 오늘 메인화면에 띄울 공지. 조회수는 오르지 않는다 |
| GET | `/api/notices/{bbsId}` | 로그인 | 공지사항 글 읽기. 조회수가 오른다 |
| GET | `/api/notices/{bbsId}/files/{fileId}` | 로그인 | 공지사항 첨부파일 다운로드 |
| POST | `/api/notices` | 관리자 | 공지사항 등록 (multipart: `bbs` JSON + `files` 여러 개, 파일은 없어도 된다) |
| PUT | `/api/notices/{bbsId}` | 관리자 | 공지사항 수정. `removeFileIds` 에 든 첨부파일을 뗀다 |
| DELETE | `/api/notices/{bbsId}` | 관리자 | 공지사항 삭제 |
| GET | `/api/boards` | 로그인 | 자유게시판 목록 (`keyword`, `page`, `size`) |
| GET | `/api/boards/{bbsId}` | 로그인 | 자유게시판 글 읽기. 조회수가 오른다 |
| GET | `/api/boards/{bbsId}/files/{fileId}` | 로그인 | 자유게시판 첨부파일 다운로드 |
| POST | `/api/boards` | 로그인 | 자유게시판 등록 (multipart: `bbs` JSON + `files` 여러 개, 파일은 없어도 된다) |
| PUT | `/api/boards/{bbsId}` | 쓴 사람 | 자유게시판 수정. `removeFileIds` 에 든 첨부파일을 뗀다 |
| DELETE | `/api/boards/{bbsId}` | 쓴 사람, 관리자 | 자유게시판 삭제 |
| GET | `/api/stplats/current` | 없음 | 회원가입할 때 동의받을 약관 |
| GET | `/api/stplats/pending` | 로그인 | 내가 지금 동의해야 할 약관. 없으면 빈 목록 |
| POST | `/api/stplats/agree` | 로그인 | 약관 동의 (`agreedStplatIds`). 필수 약관이 빠지면 400 |
| GET | `/api/stplats` | 관리자 | 모든 약관의 모든 버전. 내용은 담지 않는다 |
| GET | `/api/stplats/{stplatId}` | 관리자 | 약관 버전 하나의 내용 |
| POST | `/api/stplats` | 관리자 | 약관 등록. `frstStplatId` 를 주면 그 약관의 새 버전 |
| PUT | `/api/stplats/{stplatId}` | 관리자 | 약관 수정. 시행했으면 400 |
| PUT | `/api/stplats/{stplatId}/use` | 관리자 | 사용여부 변경. 그 약관의 모든 버전에 적용한다 |
| DELETE | `/api/stplats/{stplatId}` | 관리자 | 약관 삭제. 시행했으면 400 |
| GET | `/api/ntcns` | 로그인 | 내 최근 알림 20건과 안 읽은 수 |
| PUT | `/api/ntcns/{ntcnId}/read` | 로그인 | 알림 하나를 읽음으로. 내 것이 아니면 404 |
| PUT | `/api/ntcns/read-all?lastNtcnId=` | 로그인 | 그 알림까지 모두 읽음으로 |
| GET | `/api/map/config` | 로그인 | 지도 설정 (인증키 등록 여부, 인증키, 서비스 URL) |
| GET | `/api/map/cadastral/{z}/{x}/{y}?line=` | 로그인 | 연속지적도 그림 한 칸(PNG). `line=true` 는 3D 용 |
| GET | `/api/map/parcel?lon=&lat=` | 로그인 | 그 위치의 필지 정보와 경계. 없으면 404 |
| GET | `/api/map/addresses?keyword=` | 로그인 | 지번·도로명 주소 검색 |
| GET | `/api/stplats/agrees` | 관리자 | 동의 이력 (`fromDe`, `toDe`, `stplatId`, `keyword`, `page`, `size`) |
| POST | `/api/page-access` | 로그인 | 화면을 열었다고 알린다 (`pageUrl`) |
| GET | `/actuator/health` | 없음 | Actuator 헬스체크 |

`/api/**` 는 기본적으로 로그인이 필요하고, 관리자 전용 경로까지 `cmn/config/WebMvcConfig.java`
한 곳에서 정한다. 다만 `/api/holidays` 와 `/api/schedules` 는 GET 과 쓰기의 권한이 달라서
인터셉터로 가르지 못한다. 이 둘만 서비스에서 확인한다(위 "일정관리와 공휴일" 참고). 업무 API 를 추가할 때는 `CLAUDE.md` 8항의 계층 구조를 따른다.

CORS 는 `cmn/config/CorsConfig.java` 에서 `app.cors.allowed-origins` (기본 `http://localhost:5173`)로 제어한다.

## 자주 막히는 것

### 인증 메일이 오지 않는다

**기본값이 "보내지 않음"이다.** 버그가 아니다.

`app.mail.enabled` 가 비어 있으면(기본) `LogEmailSender` 가 떠서 인증코드를 **로그에만** 남긴다.
콘솔에서 `[개발용]` 으로 검색하면 코드가 있다.

```
[개발용] 메일을 보내지 않고 인증코드를 로그에만 남긴다. email=..., code=......
```

실제로 보내려면 환경변수 셋을 주고 띄운다. Gmail 은 2단계 인증을 켠 뒤
**앱 비밀번호**를 발급받아야 한다. 계정 비밀번호로는 로그인하지 못한다.

```powershell
$env:MAIL_ENABLED = "true"
$env:MAIL_USERNAME = "보내는계정@gmail.com"
$env:MAIL_PASSWORD = "앱비밀번호16자리"
$env:MAIL_FROM = "보내는계정@gmail.com"
.\mvnw.cmd spring-boot:run
```

IntelliJ 실행 버튼으로 띄운다면 실행/디버그 구성 편집 → 환경 변수에 같은 값을 넣거나,
`backend/config/application.yml` 에 적는다(그 폴더는 저장소에 올라가지 않는다).
`MAIL_FROM` 은 Gmail 에서 `MAIL_USERNAME` 과 같아야 반송되지 않는다.

### java: package ... does not exist 인데 Maven 으로는 컴파일된다

`./mvnw -o compile` 은 되는데 IntelliJ 만 빨간 줄이 뜨면 **jar 가 없는 게 아니라
`~/.m2` 에 "받다 실패했음" 표시가 쌓인 것**이다.

pom 의 전자정부 저장소(`maven.egovframe.go.kr`)가 간헐적으로 모든 경로에 HTTP 400 을 준다.
그때 Maven 이 `*.lastUpdated` 표시를 남기는데, **그 표시가 있으면 캐시에 멀쩡히 있는 jar 도
건너뛴다.** 그래서 Maven 오프라인(`-o`)은 통과하고 IntelliJ 만 깨지는 모양이 된다.

표시만 지우면 된다. jar 를 다시 받을 필요도, 오프라인 모드를 켤 필요도 없다.

```powershell
Get-ChildItem "$env:USERPROFILE\.m2\repository" -Recurse -Filter *.lastUpdated | Remove-Item -Force
```

지운 뒤 IntelliJ Maven 도구창에서 **새로고침(Reload All Maven Projects)** 을 누른다.

표시를 다시 쌓는 주범은 IntelliJ 의 소스 자동 내려받기다. 저장소가 막힌 동안에는 꺼 둔다.
**Settings → Build, Execution, Deployment → Build Tools → Maven → Importing →
`Automatically download Sources` 해제.**

전자정부 산출물은 Maven Central 에 없어서 이 저장소를 pom 에서 뺄 수 없다.
이미 받아 둔 것으로는 빌드가 되지만, **새 전자정부 의존성이 필요한데 서버가 막혀 있으면
살아날 때까지 기다리는 수밖에 없다.**

### 기동할 때 JWT 경고가 뜬다

`JWT_SECRET` 이 비어 있으면 기동할 때마다 임의 키를 만든다. 재기동하면 기존 로그인이 전부 끊긴다.
개발 중에는 그대로 둬도 되지만, 로그인을 유지하고 싶으면 환경변수로 넣는다.

## IntelliJ 설정

1. `File > Open` 에서 이 저장소 폴더를 연다.
2. `pom.xml` 이 자동 인식되지 않으면 우클릭 → `Add as Maven Project`.
3. `File > Project Structure > SDK` 를 Java 17 로 지정.
4. `BackendApplication` 실행. `Edit Configurations` 에서 Active profiles 에 `h2` 를 넣으면 DB 없이 실행된다.
5. Lombok 애노테이션 처리가 꺼져 있으면
   `Settings > Build, Execution, Deployment > Compiler > Annotation Processors` 에서 활성화한다.
