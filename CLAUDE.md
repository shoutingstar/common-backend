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
| 데이터 접근 | MyBatis (`mybatis-spring-boot-starter` 3.0.5). DAO 인터페이스 + XML Mapper |
| DB | PostgreSQL 17 (`local` 프로파일) / H2 (`h2` 프로파일, 테스트용) |
| 로깅 | Log4j2 (eGovFrame 표준, Logback 제외됨) |
| 기본 패키지 | `com.ldh.backend` (공통 기능은 `cmn.<기능명>` 아래 기능별 폴더) |
| 인증 | JWT (jjwt) + BCrypt, httpOnly 쿠키. Spring Security 본체는 쓰지 않는다 |
| 주요 테이블 | `cmn_user`, `cmn_auth_token`, `cmn_email_auth`, `cmn_authority`, `cmn_program`, `cmn_menu`, `cmn_menu_authority`, `cmn_schedule`, `cmn_holiday`, `cmn_dept`, `cmn_jbps`, `cmn_work_authority`, `cmn_access_hist`, `cmn_page_access_hist`, `cmn_prvc_access_hist`, `cmn_user_work_hist`, `cmn_admin_work_hist`, `cmn_use_aply_hist`, `cmn_auth_chg_hist`, `cmn_administ_code`, `cmn_banner`, `cmn_inquiry`, `cmn_code`, `cmn_code_detail`, `cmn_bbs`, `cmn_bbs_file`, `cmn_stplat`, `cmn_stplat_agre`, `cmn_ntcn` |

## 1. 기본 개발 원칙

- 기존 프로젝트의 소스코드와 디렉터리 구조를 먼저 분석한 후 개발을 진행한다.
- 기존 기술 스택, 라이브러리 및 버전을 우선적으로 준수한다.
- 기존 기능과 중복되는 기능이 있는지 먼저 확인한다.
- 기존 소스코드를 임의로 삭제하거나 불필요하게 변경하지 않는다.
- 개발 목적에 맞는 최소한의 변경을 원칙으로 한다.
- 요구사항이 불명확하거나 중요한 설계 결정이 필요한 경우 임의로 판단하지 않고 사용자에게 확인한다.

## 2. 공통 요소 관리 (CMN)

공통 기능은 반드시 `cmn` 패키지 하위에서 관리한다.
`cmn` 안에서는 **기능 단위로 대표 폴더**를 만들고 그 아래에 계층 폴더를 둔다.
계층을 먼저 나눈 뒤 그 밑에 모든 기능을 늘어놓지 않는다.

```
backend/
└── src/main/java/
    └── com/ldh/backend/
        ├── cmn/
        │   ├── config/            ← 기능에 속하지 않는 횡단 요소
        │   ├── interceptor/
        │   ├── exception/
        │   ├── util/
        │   └── <기능명>/          ← 기능별 대표 폴더
        │       ├── controller/
        │       ├── service/
        │       ├── service/impl/
        │       ├── dao/
        │       ├── dto/
        │       └── vo/
        └── 업무별 패키지/
```

`config` `interceptor` `exception` `util` 은 특정 기능의 것이 아니므로 `cmn` 바로 아래에 둔다.
이 네 개 외에는 `cmn` 바로 아래에 클래스를 두지 않는다.

### 현재 cmn 기능 폴더

| 기능 폴더 | 담당 | API |
| --- | --- | --- |
| `cmn/health/` | 상태 확인 | `/api/health` |
| `cmn/login/` | 회원가입, 로그인, 아이디 찾기, 비밀번호 재설정, 토큰 재발급, 로그아웃 | `/api/auth/**` |
| `cmn/user/` | 사용자 조회, 계정 관리(권한·직위·부서·계정상태), 관리자 여부 판정, 마이페이지(내 정보·비밀번호·프로필 사진) | `/api/users/**`, `/api/auth/me` |
| `cmn/menu/` | 메뉴 트리 관리 | `/api/menus/**` |
| `cmn/program/` | 프로그램(화면 URL) 관리 | `/api/programs/**` |
| `cmn/authority/` | 권한 목록, 권한-메뉴 매핑 | `/api/authorities/**` |
| `cmn/schedule/` | 일정관리 (개인일정 / 전사공용일정) | `/api/schedules/**` |
| `cmn/holiday/` | 공휴일관리 (법정·임시·회사지정), 공공데이터 동기화 | `/api/holidays/**` |
| `cmn/dept/` | 부서관리 (등록·수정·삭제) | `/api/depts/**` |
| `cmn/jbps/` | 직위관리 (등록·수정·삭제) | `/api/jbps/**` |
| `cmn/workauth/` | 업무권한관리 (등록·수정·삭제) | `/api/work-auths/**` |
| `cmn/authhist/` | 이용 신청 접수·승인·반려, 이용신청·권한변경 이력 조회, 엑셀 다운로드 | `/api/auth-hist/**` |
| `cmn/administcode/` | 행정코드관리 (법정동·행정동), 법정동 공공데이터 동기화 | `/api/administ-codes/**` |
| `cmn/banner/` | 배너관리, 메인화면 하단 배너 | `/api/banners/**` |
| `cmn/inquiry/` | 1:1 문의 등록·조회, 관리자 답변 | `/api/inquiries/**` (관리자는 `/api/inquiries/manage/**`) |
| `cmn/code/` | 공통코드·상세코드 관리, 코드 이름 조회 | `/api/codes/**` |
| `cmn/bbs/` | 게시판(공지사항·자유게시판), 첨부파일 | `/api/notices/**`, `/api/boards/**` |
| `cmn/stplat/` | 약관 버전 관리, 가입·로그인할 때 동의 받기, 동의 이력 | `/api/stplats/**` |
| `cmn/ntcn/` | 알림 보내기, 내 알림 조회와 읽음 처리 | `/api/ntcns/**` |
| `cmn/map/` | 지도 (연속지적도 그림, 필지 정보, 주소·지번 검색). 브이월드 API 를 대신 부른다 | `/api/map/**` |
| `cmn/accesshist/` | 로그인·페이지·개인정보 접속이력 적재·조회, 접속통계, 엑셀 다운로드 | `/api/access-hist/**`, `/api/access-stats/**`, `/api/page-access` |
| `cmn/workhist/` | 사용자·관리자 업무 이력 적재·조회, 엑셀 다운로드 | `/api/work-hist/**` |

각 폴더는 `controller` / `service` / `service/impl` / `dao` / `dto` / `vo` 구성을 따른다.
`health` 와 `map` 은 DB 를 쓰지 않아 `dao` 가 없다.

### DAO 와 테이블

| DAO | 담당 테이블 | SQL |
| --- | --- | --- |
| `cmn/user/dao/UserDAO.java` | `cmn_user` | `resources/mapper/UserDAO.xml` |
| `cmn/login/dao/AuthTokenDAO.java` | `cmn_auth_token` | `resources/mapper/AuthTokenDAO.xml` |
| `cmn/login/dao/EmailAuthDAO.java` | `cmn_email_auth` | `resources/mapper/EmailAuthDAO.xml` |
| `cmn/menu/dao/MenuDAO.java` | `cmn_menu` | `resources/mapper/MenuDAO.xml` |
| `cmn/program/dao/ProgramDAO.java` | `cmn_program` | `resources/mapper/ProgramDAO.xml` |
| `cmn/authority/dao/AuthorityDAO.java` | `cmn_authority`, `cmn_menu_authority` | `resources/mapper/AuthorityDAO.xml` |
| `cmn/schedule/dao/ScheduleDAO.java` | `cmn_schedule` | `resources/mapper/ScheduleDAO.xml` |
| `cmn/holiday/dao/HolidayDAO.java` | `cmn_holiday` | `resources/mapper/HolidayDAO.xml` |
| `cmn/dept/dao/DeptDAO.java` | `cmn_dept` | `resources/mapper/DeptDAO.xml` |
| `cmn/jbps/dao/JbpsDAO.java` | `cmn_jbps` | `resources/mapper/JbpsDAO.xml` |
| `cmn/workauth/dao/WorkAuthDAO.java` | `cmn_work_authority` | `resources/mapper/WorkAuthDAO.xml` |
| `cmn/authhist/dao/UseAplyHistDAO.java` | `cmn_use_aply_hist` | `resources/mapper/UseAplyHistDAO.xml` |
| `cmn/authhist/dao/AuthChgHistDAO.java` | `cmn_auth_chg_hist` | `resources/mapper/AuthChgHistDAO.xml` |
| `cmn/administcode/dao/AdministCodeDAO.java` | `cmn_administ_code` | `resources/mapper/AdministCodeDAO.xml` |
| `cmn/banner/dao/BannerDAO.java` | `cmn_banner` | `resources/mapper/BannerDAO.xml` |
| `cmn/inquiry/dao/InquiryDAO.java` | `cmn_inquiry` | `resources/mapper/InquiryDAO.xml` |
| `cmn/code/dao/CodeDAO.java` | `cmn_code`, `cmn_code_detail` | `resources/mapper/CodeDAO.xml` |
| `cmn/bbs/dao/BbsDAO.java` | `cmn_bbs`, `cmn_bbs_file` | `resources/mapper/BbsDAO.xml` |
| `cmn/stplat/dao/StplatDAO.java` | `cmn_stplat` | `resources/mapper/StplatDAO.xml` |
| `cmn/stplat/dao/StplatAgreDAO.java` | `cmn_stplat_agre` | `resources/mapper/StplatAgreDAO.xml` |
| `cmn/ntcn/dao/NtcnDAO.java` | `cmn_ntcn` | `resources/mapper/NtcnDAO.xml` |
| `cmn/accesshist/dao/AccessHistDAO.java` | `cmn_access_hist` | `resources/mapper/AccessHistDAO.xml` |
| `cmn/accesshist/dao/PageAccessHistDAO.java` | `cmn_page_access_hist` | `resources/mapper/PageAccessHistDAO.xml` |
| `cmn/accesshist/dao/PrvcAccessHistDAO.java` | `cmn_prvc_access_hist` | `resources/mapper/PrvcAccessHistDAO.xml` |
| `cmn/accesshist/dao/AccessStatsDAO.java` | `cmn_access_hist`, `cmn_page_access_hist` (세기만 한다) | `resources/mapper/AccessStatsDAO.xml` |
| `cmn/workhist/dao/UserWorkHistDAO.java` | `cmn_user_work_hist` | `resources/mapper/UserWorkHistDAO.xml` |
| `cmn/workhist/dao/AdminWorkHistDAO.java` | `cmn_admin_work_hist` | `resources/mapper/AdminWorkHistDAO.xml` |

XML 의 `namespace` 는 DAO 인터페이스의 전체 경로와 똑같이 맞춘다.
(예: `com.ldh.backend.cmn.user.dao.UserDAO`)

### 횡단 요소

| 경로 | 내용 |
| --- | --- |
| `cmn/config/EgovConfig.java` | eGovFrame 공통 빈 (`messageSource`, `leaveaTrace`, traceHandler) + `PasswordEncoder` |
| `cmn/config/CorsConfig.java` | `/api/**` CORS 설정 |
| `cmn/config/WebMvcConfig.java` | 인터셉터 등록 (열어 둘 경로, 관리자 전용 경로 정의) |
| `cmn/interceptor/AuthInterceptor.java` | 보호 API 토큰 검증 |
| `cmn/interceptor/AdminInterceptor.java` | 관리자 전용 API 권한 확인 |
| `cmn/interceptor/PrvcAccessInterceptor.java` | `@PrvcAccess` 가 붙은 API 의 개인정보 접속이력 적재 |
| `cmn/interceptor/WorkHistInterceptor.java` | `@WorkHist` 가 붙은 API 의 업무 이력 적재 |
| `cmn/interceptor/HandledException.java` | 요청에서 난 예외를 봐 두었다가 두 이력의 실패 사유로 쓴다 |
| `cmn/exception/` | `BadRequestException`(400), `UnauthorizedException`(401), `ForbiddenException`(403), `NotFoundException`(404), `DuplicateException`(409), 전역 예외 처리 |
| `cmn/util/JwtProvider.java` | JWT 발급·검증 |
| `cmn/util/CookieUtil.java` | httpOnly 토큰 쿠키 생성 |
| `cmn/util/ClientIpUtil.java` | 접속지 IP 추출 (프록시 헤더를 먼저 본다) |
| `cmn/util/DataGoKrApi.java` | 공공데이터포털 호출 공통 (서비스키 인코딩, 시간 제한, 거절 사유) |
| `cmn/util/LikePattern.java` | 부분일치 검색어 (`%`, `_` 이스케이프). SQL 에는 `ESCAPE '!'` 를 붙인다 |
| `cmn/util/ImageStore.java` | 올린 이미지 저장·읽기·삭제 (형식 판정, 경로 확인, 트랜잭션 뒤 정리). 프로필 사진·배너·문의가 함께 쓴다 |
| `cmn/util/AttachFileStore.java` | 문서·그림 첨부파일 저장·찾기·삭제 (확장자와 내용 확인). 게시판이 쓴다 |
| `cmn/util/UploadStorage.java` | 업로드 폴더에 쓰고 지우기, 폴더 밖 차단, 트랜잭션 뒤 정리. 위 두 저장소만 쓴다 |

### 기능 사이의 참조

- 다른 기능의 기능이 필요하면 그 기능의 **Service 인터페이스**를 주입받는다.
  (예: `EgovLoginController` 가 `/api/auth/me` 에서 `EgovUserService.selectUser` 를 쓴다.)
- 다른 기능의 DAO 를 직접 주입받는 것은 ServiceImpl 안에서만, 꼭 필요할 때만 한다.
  (예: `EgovMenuServiceImpl` 이 메뉴 삭제 전에 `AuthorityDAO` 로 매핑을 정리한다.)
- 같은 메서드를 두 기능의 Service 에 중복해서 두지 않는다. 담당 기능 한 곳에만 둔다.

### 권한 처리

- 사용자 한 명에게 권한 하나(`cmn_user.auth_cd`)를 준다.
- 화면(메뉴) 접근 가능 여부는 `cmn_menu_authority` 가 정한다. 코드에 메뉴를 하드코딩하지 않는다.
- 관리자 전용 API 는 `WebMvcConfig` 의 `adminInterceptor` 경로 목록에 추가해서 막는다.
  컨트롤러마다 권한 검사 코드를 넣지 않는다.
- 권한은 토큰이 아니라 요청마다 DB 에서 읽는다. 권한을 내리면 즉시 막히게 하기 위해서다.

### 회원가입·계정찾기 규칙

- 비밀번호 규칙은 `cmn/login/util/PasswordPolicy.java` 한 곳에서만 정한다.
  화면에도 같은 규칙이 `frontend/src/cmn/login/utils/password.ts` 에 있으니 바꿀 때 둘 다 고친다.
- 이메일 인증을 마치지 않으면 가입시키지 않는다. 확인은 서버에서 한다.
- 메일 발송은 `EmailSender` 를 거친다. 기본값은 로그에 코드를 남기는 `LogEmailSender` 다.
  실제 발송 구현을 붙일 때는 `app.mail.enabled: true` 로 올리고 SMTP 정보는 환경변수로 주입한다.
- 인증코드·비밀번호 같은 값은 응답 본문에 담지 않는다.
- **이메일 인증코드는 목적(`cmn_email_auth.purpose`)까지 맞아야 통과한다.**
  값은 `cmn/login/util/EmailAuthPurpose.java` 에 있다 (`SIGNUP` / `FIND_ID` / `RESET_PW`).
  가입용으로 받은 코드로 남의 비밀번호를 재설정하는 식의 재사용을 막으려는 것이다.
  인증 관련 기능을 더할 때는 목적을 새로 하나 만들고, 기존 목적을 돌려쓰지 않는다.
- 가입은 아직 안 쓴 이메일이어야 하고, 찾기·재설정은 반대로 가입된 이메일이어야 한다.
- **아이디 찾기·비밀번호 재설정은 화면의 "인증했다"를 믿지 않는다.**
  인증코드를 함께 받아 서버에서 다시 확인한다. 화면을 거치지 않고 API 만 호출해도 막힌다.
- 비밀번호를 바꾸면 그 계정의 Refresh 토큰을 모두 폐기하고, 쓴 인증코드를 만료시킨다.

- **인증코드 확인은 틀린 횟수가 반드시 남아야 한다.** `verifyEmailCode` 와 그것을 부르는
  `findLoginId`·`resetPassword` 의 `noRollbackFor = BadRequestException.class` 를 지우지 않는다.
  예외와 함께 횟수가 되돌아가면 6자리 코드를 끝없이 찍어 볼 수 있다.
  대신 이 메서드들에서는 거절하는 검사를 **모두 데이터를 바꾸기 전에** 끝낸다.
- 인증코드는 `selectLatestByEmailForUpdate` 로 행을 잠그고 확인한다. 동시에 보낸 요청이 제한을 빠져나가지 못하게 한다.

### 마이페이지 규칙

- 대상은 **언제나 토큰에서 꺼낸 본인**이다. 사용자 번호를 경로나 본문으로 받지 않는다.
  남의 것을 건드릴 수 있는 길을 아예 만들지 않으려는 것이다.
- 수정 요청 DTO 에는 **고칠 수 있는 항목만** 둔다.
  아이디·이메일·권한·사용여부를 넣지 않으므로 본문에 끼워 넣어도 그대로 버려진다.
- 수정 검증 규칙은 회원가입과 같게 맞춘다. 가입은 되는데 수정은 안 되는 값이 생기지 않게 한다.
- 비밀번호 변경은 이메일 인증 대신 **기존 비밀번호**로 본인을 확인한다.
  바꾸면 Refresh 토큰을 모두 폐기한다 (재설정과 같다).
- 비밀번호 해시는 `EgovConfig` 의 `PasswordEncoder` 빈 하나만 쓴다.
  `new BCryptPasswordEncoder()` 를 각자 만들지 않는다. 강도가 갈리면 같은 비밀번호가 다르게 저장된다.
- **업로드 파일은 보내온 파일명과 Content-Type 을 믿지 않는다.**
  실제 바이트 시그니처로 형식을 판정하고 저장할 이름은 서버가 짓는다 (`ImageStore`).
  받는 형식은 JPG/PNG/GIF/WEBP 뿐이고 **SVG 는 받지 않는다** (스크립트를 넣을 수 있어 XSS 가 된다).
  내려줄 때는 판정한 Content-Type 과 `nosniff` 를 함께 단다.
- 업로드 파일은 저장소에 넣지 않는다 (`.gitignore` 의 `upload/`).

### 비밀값을 두는 자리

API 키·비밀번호·접속정보는 소스에 두지 않는다. 둘 자리는 두 곳뿐이다.

- **`backend/config/application.yml`** — `.gitignore` 에 들어 있고, Spring Boot 가
  실행 폴더의 `config/` 를 자동으로 읽어 `application.yml` 을 덮어쓴다.
  로컬 개발에서는 이쪽이 편하다. IntelliJ 실행 버튼으로 띄워도 그냥 먹는다.
- **환경변수** — CI 나 서버처럼 파일을 두기 어려운 곳에서 쓴다.

`src/main/resources/` 아래 파일에는 **기본값을 비워 두고 자리만 만든다**
(`${HOLIDAY_SERVICE_KEY:}`). 거기에 실제 값을 적으면 저장소에 그대로 올라간다.
한 번 올라간 비밀값은 지워도 커밋 기록에 남으므로, 올리기 전에 막는 것이 유일한 방법이다.

### 일정관리·공휴일 규칙

전자정부 공통컴포넌트(`COMTNRESTDE` 휴일관리, `COMTNSCHDULINFO` 일정정보)를 토대로 한 설계다.
공통컴포넌트 소스는 이 저장소에 넣지 않았다. Spring MVC + JSP 레거시라 붙지 않는다.

- **일정의 대상은 언제나 토큰에서 꺼낸 본인이다.** 마이페이지와 같은 원칙이다.
  `ScheduleRequest` 에 `userId` 를 두지 않으므로 본문에 끼워 넣어도 그대로 버려진다.
- **남의 개인일정은 SQL 에서부터 뺀다.** 화면이나 서비스에서 뒤늦게 거르지 않는다.
  번호를 직접 찍어 불러도 403 이 아니라 **404** 를 준다.
  403 은 "그 번호의 일정이 있다"는 사실을 알려 주는 셈이기 때문이다. 관리자도 예외가 아니다.
- 고칠 수 있는지(`editable`)는 **서버가 판정해서 내려 준다.** 화면이 따로 계산하면
  서버와 어긋나고, 어긋나면 눌러 봐야 거절당하는 버튼이 생긴다.
- 기간 조회는 걸쳐 있는 것까지 찾는다 (`bgn_de <= to AND end_de >= from`).
  시작일만 보면 달을 걸친 일정이 달력에서 사라진다.
- 종일 일정이면 시각을 `NULL` 로 저장한다. 화면이 알아서 숨기게 두지 않는다.
- **공휴일은 조회만 전체 공개, 쓰기는 관리자 전용이다.**
  같은 `/api/holidays` 경로를 메서드로 갈라야 해서 `AdminInterceptor` 로 막을 수 없다.
  그래서 이 기능만 `EgovHolidayServiceImpl` 에서 `userService.isAdmin` 으로 확인한다.
  새 기능을 만들 때 경로 전체가 관리자 전용이면 종전대로 `WebMvcConfig` 에 넣는다.
- 휴일구분·출처구분·일정구분 코드값은 `util/HolidayCode.java`, `util/ScheduleCode.java`
  한 곳에만 둔다. 이름은 공통코드에서 읽는다(아래 "공통코드 규칙").
- 같은 날짜에 같은 이름의 휴일은 한 번만 들어간다. **날짜만으로 막지 않는다.**
  2025-05-05 처럼 어린이날과 부처님오신날이 겹치는 해가 실제로 있다.
- **공공데이터 동기화는 이미 있는 날을 건드리지 않는다.** 덮어쓰면 관리자가 손으로
  고쳐 둔 것과 회사지정휴일이 되돌아간다. 여러 번 눌러도 안전해야 한다.
- 공공데이터 서비스키는 환경변수 `HOLIDAY_SERVICE_KEY` 로만 받는다. 로그에 남기지 않고,
  키가 들어가는 주소도 로그에 남기지 않는다.
- 공공데이터 응답은 건수에 따라 모양이 달라진다 (0 건이면 `items` 가 빈 문자열,
  1 건이면 `item` 이 객체, 여러 건이면 배열). 셋 다 받아 주고 테스트로 지킨다.
- 외부 API 테스트는 네트워크를 타지 않는다. `PublicHolidayClient` 를 바꿔 끼운다.
  망이 끊긴 자리에서 빨간불이 뜨면 그건 코드가 깨진 게 아니라 테스트가 잘못 만들어진 것이다.

### 접속이력·부서 규칙

로그인 이력은 `cmn_access_hist`, 페이지 접속이력은 `cmn_page_access_hist`,
개인정보 접속이력은 `cmn_prvc_access_hist` 에 쌓고, 관리자만 조회한다 (`/api/access-hist/**`).
부서는 `cmn_dept` 에 두고 `cmn_user.dept_id` 로 잇는다.

- **이력은 접속 당시의 값을 함께 적어 둔다** (`user_nm`, `auth_cd`, `dept_nm`).
  `cmn_user` 를 조인하면 이름이나 부서가 바뀔 때 과거 기록까지 현재 값으로 바뀐다.
  이력은 "그때 무슨 일이 있었는지"를 남기는 것이라 그러면 쓸모가 없다.
  권한명(`auth_nm`)만 예외로 `cmn_authority` 를 조인한다. 코드가 가리키는 이름일 뿐이라서다.
- **`user_id` 에 외래키를 걸지 않았다.** 사용자가 지워져도 이력은 남아야 하고,
  실패 기록은 로그인과 다른 트랜잭션에서 적히므로 외래키가 걸리면 기록이 로그인을 깨뜨린다.
  없는 아이디로 시도한 건은 붙일 사용자가 없어 `user_id` 가 `NULL` 이다.
- **실패 이력은 `REQUIRES_NEW` 로 따로 떼어 낸 트랜잭션에 적는다.**
  `login()` 은 `@Transactional` 이고 바로 뒤에 예외를 던진다. 같은 트랜잭션에 적으면
  그 기록까지 함께 되돌아가서, 정작 남겨야 할 실패 이력이 하나도 쌓이지 않는다.
- **기록이 로그인 결과를 바꾸지 못하게 한다.** 실패 기록은
  `EgovLoginServiceImpl.recordLoginFail` 에서 감싸고, 터지면 흔적만 남기고 넘어간다.
  비밀번호가 틀린 사람에게 401 대신 500 을 돌려주는 쪽이 더 나쁘다.
- **로그아웃 일시는 아직 닫히지 않은 가장 최근 성공 이력 한 건에만 찍는다.**
  Refresh 토큰만으로는 어느 자리에서 나갔는지 알 수 없다. 여러 자리에서 로그인해 있으면
  최근 것부터 닫힌다. 토큰을 폐기하기 전에 누구인지 먼저 알아 둔다.
- 접속지 IP 는 `ClientIpUtil` 로 꺼낸다. 프록시가 붙여 주는 헤더를 먼저 보고
  없을 때만 소켓 주소를 쓴다. **헤더는 꾸며낼 수 있으므로 접근 제어에 쓰지 않는다.** 기록용이다.
- 조회 기간은 날짜로 받아 **시작일 00:00:00 ~ 종료일 23:59:59.999999999** 로 넓힌다.
  종료일을 그대로 쓰면 그 날 기록이 통째로 빠진다.
- 한 번에 가져올 수 있는 건수는 `AccessHistSearchRequest.MAX_SIZE` 로 막는다.
  달라는 대로 주면 이력이 쌓일수록 한 번의 조회가 서버를 눕힌다.
- **엑셀은 화면에 보이는 쪽이 아니라 검색조건에 맞는 전부를 담는다.**
  Apache POI 의 `SXSSFWorkbook`(스트리밍)을 쓰고, 다 쓰면 `dispose()` 로 임시파일을 지운다.
  `AccessHistExcelWriter.MAX_ROWS` 를 넘으면 조용히 자르지 않고 기간을 좁혀 달라고 알린다.
  잘린 줄 모르는 쪽이 더 위험하다.
- 결과·인증단계·처리유형·실패사유 문구는 `util/AccessHistCode.java` 한 곳에만 둔다.
- 엑셀 열 구성은 `util/AccessHistExcelColumns.java` 에 있다. 화면 그리드(`accessHistColumns.tsx`)와 차례를 맞춘다.
- **다른 사람의 개인정보를 내려 주거나 고치는 API 를 만들면 `@PrvcAccess` 를 붙인다.**
  붙이지 않으면 개인정보 접속이력에 남지 않는다. 여러 명을 다루면 컨트롤러에서
  `PrvcAccessContext.record` 로 건수와 대상자를 알려 준다. 한 명이면 경로 변수 이름을 `{userId}` 로 둔다.
  인터셉터가 그 이름으로 대상자를 찾는다. 본인 정보(`/api/users/me`)에는 붙이지 않는다.
- 처리 대상자(`trgt_info`)는 `PrvcSubject` 로만 만들고 읽는다. 한 줄에 한 명이고 이름의 줄바꿈은 지운다.
  쉼표로 이으면 이름에 쉼표를 넣어 다른 사람을 꾸며 넣을 수 있다.
- **`PrvcAccessInterceptor` 는 `AdminInterceptor` 보다 먼저 등록한다.** 뒤에 두면 권한이 없어
  막힌 시도가 남지 않는다. `AccessHistApiTest` 가 지킨다.
- 개인정보 이력의 실패 사유에는 우리가 만든 예외의 문구만 적는다. 그 밖의 예외 문구에는 SQL 이나 입력값이 섞일 수 있다.
- 페이지 접속이력은 화면에서 **경로만** 받는다. 이름·권한·성공 여부를 화면이 보낸 대로 믿지 않는다.
  관리자 화면 판정은 `/system/` 으로 시작하는지로 한다. 프론트 `AdminRoute` 범위를 바꾸면 함께 고친다.
- **소속이 남아 있는 부서는 지우지 못한다.** 지우면 사용자의 부서가 말없이 사라진다.
  쓰지 않게 된 부서는 `use_yn` 을 `N` 으로 둔다.
- 사용자의 부서 지정은 `PUT /api/users/{userId}/dept` 다. `deptId` 를 `null` 로 보내면
  부서 미지정으로 되돌린다. 비우는 것은 허용하고, 값을 줬다면 있는 부서여야 한다.

### 접속통계 규칙

- 통계는 저장하지 않고 조회할 때 이력에서 센다. 이력을 지우면 통계도 함께 사라진다.
- **구간 이름은 `AccessStatsUnit` 과 `AccessStatsDAO.xml` 의 `TO_CHAR` 형식이 같아야 한다.** 어긋나면 오류 없이 0 으로 나온다.
- 기록이 없는 구간은 서비스가 0 으로 채운다. 빠뜨리면 그래프에서 쉬는 날이 사라져 매일 접속한 것처럼 보인다.
- 전체 접속자 수는 구간의 합으로 구하지 않고 따로 센다. 같은 사람이 여러 구간에 있기 때문이다.
- 화면은 `page_url` 로 묶고 대소문자와 끝의 `/` 는 가리지 않는다. 이름은 가장 최근 기록의 것을 쓴다.
- 응답에 아이디·이름을 담지 않는다. 담게 되면 `@PrvcAccess` 를 붙인다.

### 업무 이력 규칙

- **등록·수정·삭제·다운로드 API 를 만들면 `@WorkHist` 를 붙인다.** 빠뜨린 등록·수정·삭제 API 는
  `WorkHistApiTest.everyWritingApiIsRecorded` 가 잡는다. 다운로드는 GET 이라 잡지 못하니 직접 챙긴다.
- 사용자 업무인지 관리자 업무인지는 `pageUrl` 이 `/system/` 으로 시작하는지로 갈린다. 누가 했는지로 가르지 않는다.
- 무엇을 바꿨는지는 ServiceImpl 에서 `WorkHistContext.detail` 로 알려 준다. 바뀌기 전 값은 서비스만 알기 때문이다.
  실패도 남으므로 거절하는 검사보다 먼저 부른다. 다른 사용자를 다루면 `WorkHistContext.target` 도 부른다.
- **업무 내용에 개인일정의 제목·날짜, 비밀번호, 연락처·주소의 값을 적지 않는다.** 이력은 관리자가 본다.
  남의 개인일정은 관리자에게도 404 인데 이력으로 새면 그 규칙이 무너진다.
- 사용자 업무는 성공만 남긴다. 화면에 결과 칸이 없어 실패가 한 일처럼 보인다.
- `WorkHistInterceptor` 도 `AdminInterceptor` 보다 먼저 등록한다. 이유는 개인정보 접속이력과 같다.
- 활동정보구분·업무유형 코드는 `util/WorkHistCode.java` 한 곳에만 둔다.
  엑셀 열(`WorkHistExcelColumns`)은 화면 그리드(`workHistColumns.tsx`)와 차례를 맞춘다.

### 행정코드 규칙

- 공공데이터포털을 부르는 클라이언트는 `cmn/util/DataGoKrApi` 를 쓴다. 서비스키 인코딩과 거절 처리를 다시 만들지 않는다.
  예외 메시지에는 주소(서비스키 포함)가 들어 있을 수 있어 로그에 예외를 통째로 남기지 않는다.
- **법정동은 공공데이터가 원본이다.** 받은 줄(`src_se_cd = '01'`)은 사용여부만 고치게 하고 지우지 못하게 한다.
- **`LegalDongClient.fetchAll` 은 빠짐없이 받았을 때만 돌려준다.** 덜 받은 목록을 넘기면
  받지 못한 코드가 모두 폐지로 바뀐다. 읽지 못하는 줄도 건너뛰지 않고 통째로 멈춘다.
- 폐지는 지우지 않고 `abl_de` 와 `use_yn = 'N'` 으로 둔다. 폐지일이 있으면 동기화가 끈 것이고,
  폐지일 없이 `N` 이면 관리자가 끈 것이다. 동기화는 앞의 것만 되살린다.
- 받아 오는 동안에는 트랜잭션을 열지 않는다. 다 받은 뒤 `TransactionTemplate` 으로 한 번에 반영한다.
- 구분·출처 코드는 `util/AdministCodeType.java` 한 곳에만 둔다.

### 배너 규칙

- 이미지 업로드는 `cmn/util/ImageStore` 를 쓴다. 형식 판정과 경로 확인을 다시 만들지 않는다.
  하위 폴더와 파일명 앞부분에는 서버가 정한 값만 넘긴다.
- **파일은 트랜잭션이 되돌려 주지 않는다.** 옛 이미지는 DB 가 확정된 뒤에 지우고, 되돌려지면 새로 저장한 쪽을 지운다.
  `ImageStore.cleanUpAfterTransaction` 이 맡는다.
- **링크 주소는 `http(s)://` 와 `/` 로 시작하는 경로만 받는다.** `javascript:` 를 받으면 누른 사람의 화면에서
  스크립트가 돈다. `//` 와 `/\` 는 사이트 안 경로처럼 보여도 바깥으로 나가므로 막는다.
- 게시 여부는 저장하지 않고 사용여부와 기간으로 그때그때 구한다.
  `BannerStatus` 와 `BannerDAO.selectShowing` 의 조건을 함께 고친다.
- `/api/banners/main` 과 이미지 말고는 관리자 전용이다. 게시 중이 아닌 배너의 이미지는 일반 사용자에게 404 를 준다.

### 문의 규칙

- **`/api/inquiries` 의 대상은 언제나 토큰에서 꺼낸 본인이다.** 관리자도 이 경로로는 자기 문의만 본다.
  남의 문의는 403 이 아니라 404 를 준다. 관리자가 남의 문의를 볼 때는 `/manage` 아래만 쓴다.
- `/manage` 아래에 API 를 더하면 `@PrvcAccess` 를 붙인다. 이름과 문의 내용이 함께 내려간다.
- 답변이 달린 문의는 고치거나 지우지 못한다. 읽고 나서 거르지 않고 **SQL 의 `prcs_stts_cd = '01'`** 로 가른다.
  고치는 사이에 답변이 달리면 답변과 다른 질문이 남기 때문이다.
- 답변 요청에는 화면에서 보던 처리상태를 함께 받는다. 그 사이 바뀌었으면 409 로 막아 먼저 쓴 답변을 지킨다.
- 답변한 관리자 이름은 관리자에게만 준다 (`InquiryResponse.forWriter` / `forAdmin`).
- 업무 이력에는 문의 제목만 적고 내용과 답변은 적지 않는다.
- 처리상태 코드는 `util/InquiryStatus.java` 한 곳에만 둔다.

### 알림 규칙

- 알림을 보내려면 그 일을 처리하는 ServiceImpl 에서 `EgovNtcnService` 를 부른다. **같은 트랜잭션에서, 거절하는 검사를 모두 지난 뒤에** 부른다.
- **알림에 이름·아이디·연락처를 적지 않는다.** 알림을 읽는 것은 개인정보 접속이력에 남지 않는다.
- `link_url` 에는 서버가 정한 화면 경로만 넣는다. 사용자가 보낸 값을 넣지 않는다.
- 관리자 화면(`/system/`)으로 가는 알림은 조회할 때 지금도 관리자인지 다시 본다.
- 조회와 읽음 처리의 대상은 토큰에서 꺼낸 본인이다. 남의 알림은 404 다.
- 모두 읽음은 화면에 보이던 마지막 번호까지만 바꾼다. 그 사이 온 알림이 보지도 않은 채 읽음이 되지 않게 한다.
- 읽음 처리에는 `@WorkHist` 를 붙이지 않는다. 업무가 아니다.
- 사용자를 지우는 코드를 만들면 `cmn_ntcn` 을 먼저 지운다. 외래키가 걸려 있다.

### 지도 규칙

- 지도 데이터는 우리 DB 에 두지 않는다. 브이월드는 `VworldClient` 한 곳에서만 부른다.
- 인증키는 환경변수 `VWORLD_API_KEY` 나 `config/application.yml` 로만 받는다. 키와 키가 든 주소는 로그에 남기지 않는다.
- **인증키는 로그인한 사용자의 브라우저에도 내려간다** (`/api/map/config`). 배경지도와 3D 는 브라우저가 직접 부르기 때문이다. 발급할 때 서비스 URL 을 제한해 둔다.
- 지적도 그림은 서버를 거친다. 브이월드 WMS 응답에는 CORS 헤더가 없어 3D(WebGL)가 쓰지 못한다.
- **브이월드는 거절도 HTTP 200 으로 준다.** 상태 코드로 성공을 판단하지 않고 내용을 본다.
- 지적도 스타일 이름은 2D 와 3D 가 다르다. 3D 는 끝에 `_line` 이 붙고, 그림을 512픽셀로 받는다. 256픽셀이면 3D 가 쓰는 단계에서 빈 그림이 온다.
- 테스트는 가짜 서버로 한다. 브이월드에 직접 붙지 않는다.

### 공통코드 규칙

- **코드값의 뜻은 자바, 이름은 DB 다.** 각 기능의 `util/*Code.java` 에는 상수와 유효성 검사만 두고,
  이름은 `CodeNames` 로 읽는다. 자바나 화면에 코드 이름을 다시 적지 않는다.
- 프로그램이 판단에 쓰는 코드를 더하면 상수와 `schema.sql` 의 시스템 코드 목록(`sys_yn = 'Y'`)을 **함께** 고친다.
  한쪽만 고치면 `CodeApiTest` 가 실패한다. 새 코드ID 를 만들면 그 테스트의 목록에도 넣는다.
- 판단에 쓰지 않고 고르기만 하는 값은 상수를 만들지 말고 공통코드관리 화면에서 등록해 `/api/codes/{codeId}/names` 로 읽는다.
- `sys_yn` 은 요청으로 받지 않는다. 시스템 코드의 값을 지우거나 끄는 길을 열면 로그인·승인 같은 판단이 깨진다.
- 시스템 코드 등록 SQL 은 없는 줄만 넣는다. 덮어쓰면 관리자가 바꾼 이름이 재기동 때 되돌아간다.
- 상세코드를 바꾸는 코드를 만들면 `reloadNamesAfterCommit` 을 부른다. 확정 전에 갈아 끼우면 취소된 이름이 화면에 나온다.

### 약관 규칙

- **시행일이 된 버전은 어떤 API 로도 고치거나 지우지 못하게 한다.** 동의한 글이 나중에 달라지면 무엇에 동의했는지 알 수 없다.
  동의 이력이 약관명과 버전을 조인해서 읽는 것도 이 규칙 덕분이다. 사용여부만 바꿀 수 있다.
- 한 줄이 버전 하나다. 같은 약관은 `frst_stplat_id`(첫 버전 번호)로 묶고, 첫 버전은 비어 있어 `COALESCE` 로 읽는다.
- 시행 중인 버전은 저장하지 않고 사용여부·시행일·버전으로 구한다.
  `StplatDAO.selectCurrent` 와 `selectStplatList` 의 상태 판정을 함께 고친다.
- 버전을 더하거나 고칠 때는 `selectVersionsForUpdate` 로 그 약관을 먼저 잠근다. 시행 전 버전은 하나만 둔다.
- 동의는 화면이 보낸 번호를 믿지 않고 **서버가 지금 물어야 할 약관**과 맞춰 본다. 필수가 빠지면 400 이다.
- 동의 기록은 쌓기만 한다. 선택 약관은 동의하지 않은 것(`N`)도 남긴다. 줄이 없으면 아직 묻지 않은 것이다.
- 재동의는 화면(`StplatGate`)에서만 막는다. 동의 여부로 API 를 막는 인터셉터는 없다.
- 회원가입에서 수집하는 항목이 늘면 약관관리에서 개인정보 동의의 새 버전을 등록해야 한다. `schema.sql` 의 첫 약관은 고쳐도 이미 있는 DB 에 반영되지 않는다.

### 게시판 규칙

- 공지사항과 자유게시판은 서비스와 테이블을 함께 쓰고 `bbsSeCd` 로 가른다. 컨트롤러만 둘이다.
  업무 이력에 남는 메뉴(`@WorkHist` 의 `pageUrl`)와 API 경로가 다르기 때문이다.
- **글은 언제나 `bbsSeCd` 와 번호를 함께 걸어 찾는다.** 번호만으로 찾으면 공지를 자유게시판 경로로 불러 다른 권한 규칙을 타게 된다.
- 쓰기 권한은 같은 경로를 메서드로 갈라야 해서 `EgovBbsServiceImpl` 에서 확인한다 (공휴일과 같다).
- 자유게시판의 남의 글은 관리자도 고치지 못하고 지우기만 한다.
- 공지유형(`NTC_TY`)과 팝업은 공지사항만 쓴다. 자유게시판으로 들어온 값은 버리고 기본값으로 둔다.
- 팝업을 켜면 시작일과 종료일이 모두 있어야 하고, 두 날을 포함해 띄운다. 팝업을 끄면 기간도 지운다.
- 모두가 보는 글이라 응답에 작성자 아이디·번호와 첨부파일 저장 경로를 담지 않는다.
- **첨부파일은 `AttachFileStore` 로만 받고, 늘 `attachment` 로 내려준다.** 그림이라도 화면에 바로 띄우지 않는다.
  받을 형식을 더하면 확장자와 내용 확인을 함께 넣고, 프론트 `FILE_EXTENSIONS` 도 고친다. HTML·SVG·실행 파일은 더하지 않는다.
- 파일 크기 한도를 바꾸면 `AttachFileStore`, `application.yml` 의 `multipart`, `GlobalExceptionHandler` 의 문구, 프론트 `MAX_FILE_BYTES` 를 함께 고친다.

### 이용 신청·권한 변경 규칙

- **가입하면 승인대기(`04`)이고, 관리자가 승인해야 로그인된다.** 신청한 계정권한은 이력에만 적어 두고
  `cmn_user.auth_cd` 는 승인할 때 바꾼다. 가입할 때 바로 넣으면 관리자 권한을 신청한 것만으로 관리자가 된다.
- 승인·반려는 `updateAprvRslt` 가 대기 중인 줄만 바꾸고, 0 건이면 409 를 준다. 두 관리자가 함께 눌러도 한 번만 처리된다.
- 승인대기·반려 상태는 이용 신청 처리로만 바꾼다. 계정 수정·권한 부여·부서 지정 API 는 400 으로 막는다.
  여기서 정상으로 돌릴 수 있으면 승인 기록 없이 들어오게 된다.
- 반려된 계정은 아이디·이메일 중복으로 세지 않는다. 같은 이메일을 인증하면 그 계정을 이어 쓴다(`updateReapply`).
- **계정권한이나 업무권한을 바꾸는 코드를 만들면 `EgovAuthChgHistService.insertAuthChg` 를 같은 트랜잭션에서 부른다.**
  처리 사유가 없으면 400 이다. 실제로 바뀌었을 때만 남긴다. 최초 승인은 이용신청이력에 남으므로 여기 적지 않는다.
- 업무권한(`cmn_work_authority`)은 기록·표시용이다. **메뉴나 API 접근을 업무권한으로 가르지 않는다.**
- 이력의 업무권한은 번호가 아니라 이름으로 적는다. 목록에서 이름을 바꾸거나 지워도 과거 기록은 그대로여야 한다.
- `/api/auth/signup-options` 는 로그인 전에 열려 있다. 번호와 이름 말고 다른 값을 담지 않는다.
- 승인결과 코드는 `util/AuthHistCode.java` 한 곳에만 둔다.
  엑셀 열(`AuthHistExcelColumns`)은 화면 그리드(`authHistColumns.tsx`)와 차례를 맞춘다.

### 사용자 계정·직위 규칙

- 계정상태는 `cmn_user.acnt_stts_cd` 하나로 판단한다 (`01` 정상, `02` 잠금, `03` 정지, `04` 승인대기, `05` 승인반려).
  코드값은 `cmn/user/util/AccountStatusCode.java` 한 곳에만 둔다.
  `use_yn` 은 상태를 바꿀 때 함께 맞출 뿐이고, **로그인 판단에는 쓰지 않는다.**
- **`login()` 의 `noRollbackFor = UnauthorizedException.class` 를 지우지 않는다.**
  비밀번호가 틀리면 예외를 던지는데, 이게 없으면 올린 실패 횟수까지 되돌아가서 몇 번을 틀려도 잠기지 않는다.
- 실패 횟수 증가와 잠금은 `updateLoginFail` 한 문장에서 한다. 읽고 나서 따로 쓰면 동시에 시도할 때 횟수를 놓친다.
- 잠금·정지·승인대기·반려 여부는 **비밀번호가 맞을 때만** 알려 준다. 틀렸을 때는 늘 같은 문구를 준다.
- 상태변경일시(`stts_chg_dt`)는 상태가 실제로 바뀔 때만 찍는다. 직위만 고쳤는데 날짜가 밀리면 안 된다.
- 잠금·정지로 바꾸면 Refresh 토큰을 모두 폐기한다. `isAdmin` 도 정상 계정일 때만 참이다.
- **본인의 권한(업무권한 포함)과 계정상태는 바꾸지 못한다.** 되돌려 줄 관리자가 없을 수 있다.
- 아이디 검색은 `LIKE` 특수문자(`%`, `_`)를 `!` 로 이스케이프한다. 아이디에 `_` 가 흔하다.
- 직위 규칙은 부서와 같다. 쓰는 사용자가 남은 직위는 지우지 못하고, `use_yn` 을 `N` 으로 둔다.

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
신규 DB 객체를 만들 때는 **테이블명만** 사용자에게 사전 확인을 받는다.
컬럼명·데이터 타입 등 나머지 설계는 요구사항에 맞게 작성해도 된다.
단, 생성 후 **모든 컬럼에 한글명 코멘트를 반드시 단다.**

### 사전 승인이 필요한 것

- 테이블명 (CREATE TABLE 의 이름)
- 테이블 삭제 (DROP TABLE)
- 기존 테이블의 구조 변경 (컬럼 삭제, 타입 변경 등 기존 데이터에 영향이 가는 ALTER)

### 승인 없이 진행해도 되는 것

- 컬럼명, 데이터 타입, NULL 허용 여부, 기본값
- PK, FK, 인덱스, 시퀀스
- 신규 테이블에 대한 컬럼 추가
- 뷰 생성

### 필수 진행 절차

1. 요구사항을 분석하고 DB 구조의 필요성을 검토한다.
2. 기존 테이블 및 컬럼을 먼저 확인한다 (중복 생성 방지).
3. 신규 테이블이 필요한 이유와 **테이블명**을 제안하고 승인을 요청한다.
4. 승인 후 컬럼 설계를 포함한 DDL 을 작성하고 실행한다.
5. **모든 컬럼에 한글명 코멘트를 단다.** 코멘트 없는 컬럼을 남기지 않는다.
6. 작성한 DDL 을 `src/main/resources/db/schema.sql` 에 반영한다.

### 컬럼 한글 코멘트 (필수)

DDL 바로 다음에 `COMMENT ON COLUMN` 을 함께 작성한다. 예시:

```sql
CREATE TABLE IF NOT EXISTS user_info (
    user_id    VARCHAR(30)              NOT NULL,
    user_nm    VARCHAR(100)             NOT NULL,
    use_yn     CHAR(1)                  NOT NULL DEFAULT 'Y',
    reg_dt     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_user_info PRIMARY KEY (user_id)
);

COMMENT ON COLUMN user_info.user_id IS '사용자 ID';
COMMENT ON COLUMN user_info.user_nm IS '사용자명';
COMMENT ON COLUMN user_info.use_yn  IS '사용여부';
COMMENT ON COLUMN user_info.reg_dt  IS '등록일시';
```

- 컬럼을 추가할 때도 그 컬럼의 코멘트를 같이 작성한다.
- 컬럼명을 바꾸면 코멘트도 함께 갱신한다.
- 코멘트는 DBeaver 등 도구에서 컬럼 설명으로 보이므로 의미가 분명한 한글 명칭을 쓴다.

### 절대 금지 사항

- 사용자 승인 없이 테이블명을 임의로 결정하지 않는다.
- 사용자 승인 없이 테이블을 삭제하지 않는다.
- 기존 테이블 구조를 임의로 변경하지 않는다.
- 기존 데이터를 삭제하거나 초기화하지 않는다.
- 한글 코멘트가 없는 컬럼을 만들지 않는다.
- DB 구조에 대한 판단이 불명확하면 반드시 사용자에게 질문한다.

**DB 테이블 명칭의 결정 권한은 사용자에게 있다.**

> 이 저장소에서 DDL 은 `src/main/resources/db/schema.sql` 과 `db/init.sql` 에 있다.
> 스키마 변경은 위 절차를 거친 뒤 해당 파일에 반영한다.
>
> `schema.sql` 은 "있어야 할 최종 상태"를 담는다 (`CREATE TABLE IF NOT EXISTS`).
> 이미 만들어진 테이블의 구조를 바꾸는 작업(ALTER)은 `db/migration/<날짜>-<이름>.sql` 에 따로 두고,
> 그 파일을 `schema.sql` 보다 먼저 실행한다. 마이그레이션 파일은 혼자 돌아가도 되게 쓴다.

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
- DB 테이블 명칭을 임의로 확정하지 않는다. 컬럼 설계는 진행하되 한글 코멘트를 빠뜨리지 않는다.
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
- DB 접근 및 DAO 를 직접 호출하지 않는다.
- 실제 업무 처리는 반드시 Service 계층으로 전달한다.
- Service 실행 결과를 받아 API 응답 형태로 반환한다.

### 8-2. Service 계층

- Service 는 업무 기능에 대한 인터페이스를 정의한다.
- Controller 에서 호출할 업무별 메서드를 선언한다.
- 구현 로직을 직접 작성하지 않는다.
- 구현체는 반드시 ServiceImpl 에서 관리한다.

### 8-3. ServiceImpl 계층

- 실제 비즈니스 로직은 ServiceImpl 에서 구현한다.
- DB 조회, 등록, 수정, 삭제 등의 처리는 ServiceImpl 에서 DAO 를 호출하여 수행한다.
- 업무 규칙 및 데이터 처리 로직을 ServiceImpl 에서 관리한다.
- 필요한 경우 여러 DAO 및 다른 기능의 Service 를 조합하여 처리한다.
- 트랜잭션 처리가 필요한 경우 적절한 트랜잭션 관리를 적용한다.

### 8-4. DAO 계층

- DAO 는 데이터베이스 접근 및 SQL 실행을 담당한다.
- DAO 인터페이스는 기능 폴더의 `dao` 아래에 `<이름>DAO.java` 로 둔다.
- SQL 은 MyBatis XML(`src/main/resources/mapper/<이름>DAO.xml`) 에 작성하고,
  `namespace` 를 DAO 인터페이스의 전체 경로와 똑같이 맞춘다.
- DAO 에 비즈니스 로직을 작성하지 않는다.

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
DAO             SQL 실행
  │
  ▼
Database
```

### 8-6. 필수 준수 사항

- Controller 에 비즈니스 로직을 작성하지 않는다.
- Controller 에서 DAO 를 직접 호출하지 않는다.
- Service 인터페이스와 ServiceImpl 구현체를 분리한다.
- 비즈니스 로직은 ServiceImpl 에서 구현한다.
- 데이터베이스 접근은 DAO 를 통해 수행한다.
- 기존 전자정부프레임워크의 계층 구조 및 네이밍 규칙을 우선적으로 준수한다.

### 8-7. 기능 폴더 표준 구성

새 기능은 **대표 폴더를 먼저 만들고** 그 아래에 계층 폴더를 둔다.
공통 기능은 `com.ldh.backend.cmn.<기능명>`, 업무 기능은 `com.ldh.backend.<업무명>` 아래에 만든다.

```
<기능명>/
├── controller/Egov<기능>Controller.java    # API 요청·응답
├── service/Egov<기능>Service.java          # Service 인터페이스
├── service/impl/Egov<기능>ServiceImpl.java # 비즈니스 로직
├── dao/<기능>DAO.java                      # DB 접근 인터페이스
├── dto/<기능>Request.java                  # 요청·응답 record
│   dto/<기능>Response.java
└── vo/<기능>VO.java                        # 테이블 1:1 VO
```

SQL 은 `src/main/resources/mapper/<기능>DAO.xml` 에 둔다.
현재 업무 패키지는 없다. `cmn` 아래 기능 폴더만 있는 상태다.

## 최종 원칙

기존 프로젝트 구조를 존중하고, 공통 기능은 `cmn` 에서 통합 관리하며,
전자정부프레임워크 기반으로 커스터마이징한다.
특히 테이블명은 사용자의 사전 승인 없이 정하지 않으며, 생성한 모든 컬럼에는 한글명 코멘트를 단다.
