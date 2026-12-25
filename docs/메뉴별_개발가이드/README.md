# 메뉴별 개발 가이드

메뉴마다 필요한 SQL, 백엔드 코드, 화면 코드를 문서 하나에 모았다.
위에서부터 차례로 복사해 붙여넣으면 그 메뉴가 만들어진다.
백엔드(`common-backend`)와 화면(`common-frontend`)을 함께 다룬다.

- 코드는 저장소의 파일을 **그대로** 옮긴 것이다. 기준 커밋은 백엔드 `750058a`, 화면 `5faa6e3` 이다.
- 그 뒤에 코드가 바뀌면 이 문서는 저절로 바뀌지 않는다. **둘이 다르면 저장소의 파일이 맞다.**
- 시험 코드는 싣지 않았다. 백엔드 저장소의 `src/test/java/` 아래 같은 기능 폴더에 있다.
- 왜 그렇게 만들었는지는 [개발내역](../개발내역.md)에, 메뉴가 하는 일은 [메뉴별 작업내역](../메뉴별_작업내역.md)에 있다.

## 1. 무엇을 하려는가

| 하려는 일 | 볼 곳 |
| --- | --- |
| 빈 폴더에서 전부 만든다 | [3. 처음부터 모두 붙이기](#3-처음부터-모두-붙이기) |
| 기본 묶음이 있는 프로젝트에 메뉴 하나를 더한다 | [4. 메뉴 하나만 더하기](#4-메뉴-하나만-더하기) |
| 이 프로젝트에 없는 새 메뉴를 만든다 | [6. 새 메뉴 만들기](#6-새-메뉴-만들기) |
| 다른 프로젝트로 메뉴를 떼어 간다 | [7. 다른 프로젝트로 떼어 가기](#7-다른-프로젝트로-떼어-가기) |

## 2. 문서 목록

번호는 [메뉴별 작업내역](../메뉴별_작업내역.md)과 같다.

### 기본 묶음 — 서로를 부르므로 한꺼번에 붙인다

| 번호 | 문서 | 화면 | 누가 쓰나 | 백엔드 파일 | 화면 파일 | 테이블 |
| --- | --- | --- | --- | --- | --- | --- |
| 00-1 | [공통 기반 (백엔드)](00-1_공통기반_백엔드.md) | - | - | 30 | 0 | - |
| 00-2 | [공통 기반 (화면)](00-2_공통기반_화면.md) | - | - | 0 | 44 | - |
| 01 | [로그인·회원가입](01_로그인_회원가입.md) | `/login`, `/signup`, `/find-id`, `/reset-password` | 로그인 전 | 25 | 14 | `cmn_auth_token`, `cmn_email_auth` |
| 02 | [마이페이지](02_마이페이지.md) | `/mypage` | 로그인한 모두 | 17 | 4 | `cmn_user` |
| 08 | [메뉴관리](08_메뉴관리.md) | `/system/menu` | 관리자 | 25 | 10 | `cmn_authority`, `cmn_program`, `cmn_menu`, `cmn_menu_authority` |
| 10 | [부서관리](10_부서관리.md) | `/system/dept` | 관리자 | 8 | 3 | `cmn_dept` |
| 11 | [접속이력조회](11_접속이력조회.md) | `/system/access-hist` | 관리자 | 37 | 8 | `cmn_access_hist`, `cmn_page_access_hist`, `cmn_prvc_access_hist` |
| 12 | [직위관리](12_직위관리.md) | `/system/jbps` | 관리자 | 8 | 3 | `cmn_jbps` |
| 13 | [사용자계정관리](13_사용자계정관리.md) | `/system/user` | 관리자 | 0 | 4 | - |
| 14 | [사용자활동이력](14_사용자활동이력.md) | `/system/work-hist` | 관리자 | 17 | 4 | `cmn_user_work_hist`, `cmn_admin_work_hist` |
| 15 | [업무권한관리](15_업무권한관리.md) | `/system/work-auth` | 관리자 | 8 | 3 | `cmn_work_authority` |
| 16 | [접근권한이력조회](16_접근권한이력조회.md) | `/system/auth-hist` | 관리자 | 16 | 5 | `cmn_use_aply_hist`, `cmn_auth_chg_hist` |
| 20 | [공통코드관리](20_공통코드관리.md) | `/system/code` | 관리자 | 13 | 5 | `cmn_code`, `cmn_code_detail` |
| 21 | [약관관리](21_약관관리.md) | `/system/stplat` | 관리자 | 17 | 7 | `cmn_stplat`, `cmn_stplat_agre` |
| 23 | [알림](23_알림.md) | 머리말의 종 아이콘 | 로그인한 모두 | 8 | 3 | `cmn_ntcn` |

### 추가 메뉴 — 기본 묶음 위에 하나씩 붙인다

| 번호 | 문서 | 화면 | 누가 쓰나 | 백엔드 파일 | 화면 파일 | 테이블 |
| --- | --- | --- | --- | --- | --- | --- |
| 03 | [홈](03_홈.md) | `/` | 로그인한 모두 | 4 | 4 | - |
| 04 | [공지사항](04_공지사항.md) | `/notice` | 로그인한 모두 (쓰기는 관리자) | 16 | 9 | `cmn_bbs`, `cmn_bbs_file` |
| 05 | [일정관리](05_일정관리.md) | `/schedule` | 로그인한 모두 | 9 | 4 | `cmn_schedule` |
| 06 | [자유게시판](06_자유게시판.md) | `/board` | 로그인한 모두 | 0 | 0 | - |
| 07 | [문의하기](07_문의하기.md) | `/inquiry` | 로그인한 모두 | 13 | 6 | `cmn_inquiry` |
| 09 | [공휴일관리](09_공휴일관리.md) | `/system/holiday` | 관리자 | 13 | 3 | `cmn_holiday` |
| 17 | [행정코드관리](17_행정코드관리.md) | `/system/administ-code` | 관리자 | 15 | 4 | `cmn_administ_code` |
| 18 | [배너관리](18_배너관리.md) | `/system/banner` | 관리자 | 10 | 5 | `cmn_banner` |
| 19 | [문의관리](19_문의관리.md) | `/system/inquiry` | 관리자 | 1 | 2 | - |
| 22 | [접속통계](22_접속통계.md) | `/system/access-stats` | 관리자 | 7 | 7 | - |
| 24 | [지도](24_지도.md) | `/map` | 로그인한 모두 | 7 | 10 | - |

### 문서 하나의 짜임새

1. **먼저 있어야 하는 것** — 함께 필요한 다른 문서와 인증키
2. **DB** — `schema.sql` 에 붙일 SQL. 테이블, 한글 코멘트, 메뉴 등록까지 들어 있다
3. **백엔드** — VO → DTO → DAO → SQL(XML) → 서비스 → 컨트롤러 순서
4. **화면** — 타입 → 서버 호출 → 부품 → 화면 순서
5. **라우터에 등록** — `App.tsx` 에 더할 줄
6. **확인하기**와 **조심할 것**

코드 위의 제목이 파일 경로다. `backend/` 로 시작하면 백엔드 저장소, `frontend/` 로 시작하면 화면 저장소다.

## 3. 처음부터 모두 붙이기

JDK 17, Node.js, PostgreSQL 17 이 있어야 한다.

### 3-1. 기본 묶음

로그인은 사용자·부서·약관·이력을 부르고, 이력은 다시 사용자와 메뉴를 부른다.
그래서 **기본 묶음은 중간에 컴파일하지 않고 끝까지 붙인 뒤에 한 번에 한다.**

1. [공통 기반 (백엔드)](00-1_공통기반_백엔드.md)과 [공통 기반 (화면)](00-2_공통기반_화면.md)을 붙인다.
2. `schema.sql` 에 아래 순서로 SQL 을 이어 붙인다. **순서를 지킨다.** 앞의 테이블을 뒤의 테이블이 가리킨다.

   [08](08_메뉴관리.md) → [10](10_부서관리.md) → [12](12_직위관리.md) → [15](15_업무권한관리.md) → [02](02_마이페이지.md) → [01](01_로그인_회원가입.md) → [20](20_공통코드관리.md) → [21](21_약관관리.md) → [11](11_접속이력조회.md) → [14](14_사용자활동이력.md) → [16](16_접근권한이력조회.md) → [13](13_사용자계정관리.md) → [23](23_알림.md)

3. 같은 문서들의 백엔드와 화면 코드를 붙인다. 이것은 순서가 상관없다.
4. 확인한다.

   ```powershell
   .\mvnw.cmd compile
   ```

   ```powershell
   npm run build
   ```

### 3-2. 추가 메뉴

아래 순서로 붙이면 앞의 것이 모자라 막히는 일이 없다. 하나를 붙일 때마다 컴파일해 볼 수 있다.

| 순서 | 문서 | 먼저 있어야 하는 추가 메뉴 |
| --- | --- | --- |
| 1 | 18. [배너관리](18_배너관리.md) | 없음 |
| 2 | 04. [공지사항](04_공지사항.md) | 없음 |
| 3 | 06. [자유게시판](06_자유게시판.md) | 04 |
| 4 | 03. [홈](03_홈.md) | 04, 18 |
| 5 | 09. [공휴일관리](09_공휴일관리.md) | 없음 |
| 6 | 05. [일정관리](05_일정관리.md) | 09 |
| 7 | 07. [문의하기](07_문의하기.md) | 없음 |
| 8 | 19. [문의관리](19_문의관리.md) | 07 |
| 9 | 17. [행정코드관리](17_행정코드관리.md) | 없음 |
| 10 | 22. [접속통계](22_접속통계.md) | 없음 |
| 11 | 24. [지도](24_지도.md) | 없음 |

## 4. 메뉴 하나만 더하기

기본 묶음이 이미 있는 프로젝트라면 그 메뉴의 문서만 본다.

1. 문서의 **먼저 있어야 하는 것**을 확인한다.
2. **DB** 의 SQL 을 `schema.sql` 맨 아래에 붙인다.
3. **백엔드**와 **화면**의 코드를 붙인다.
4. `App.tsx` 에 `import` 와 `Route` 줄을 더한다.
5. 서버를 다시 켠다. 테이블과 메뉴가 만들어진다.

왼쪽 메뉴에 바로 나온다. 순서나 이름은 [메뉴관리](08_메뉴관리.md) 화면에서 바꾼다.

## 5. 첫 관리자 만들기

처음에는 가입 신청을 승인할 관리자가 없다. 회원가입을 한 뒤 **최초 한 번만** DB 에서 직접 승인한다.

```sql
UPDATE cmn_user
   SET auth_cd = 'ADMIN', acnt_stts_cd = '01', use_yn = 'Y', stts_chg_dt = CURRENT_TIMESTAMP
 WHERE login_id = '<로그인ID>';

UPDATE cmn_use_aply_hist
   SET aprv_rslt_cd = 'A', aprv_dt = CURRENT_TIMESTAMP, prcs_rsn = '최초 관리자 DB 지정'
 WHERE login_id = '<로그인ID>' AND aprv_rslt_cd = 'W';
```

그다음부터는 [접근권한이력조회](16_접근권한이력조회.md)에서 승인한다.

## 6. 새 메뉴 만들기

[부서관리](10_부서관리.md)가 가장 단순하다. 코드·이름·정렬순서·사용여부가 있는 목록이라면 이것을 본뜬다.

### 6-1. 복사하고 이름 바꾸기

[부서관리](10_부서관리.md) 문서의 코드를 새 폴더에 붙이고, **파일 이름과 내용에서** 아래를 바꾼다. 대소문자를 구분해서 바꾼다.

| 찾을 말 | 바꿀 말 (거래처라면) | 나오는 곳 |
| --- | --- | --- |
| `Dept` | `Clnt` | 클래스, 타입, 함수 이름 |
| `DEPT` | `CLNT` | 상수 |
| `dept` | `clnt` | 패키지, 컬럼, 주소, 변수 |
| `부서` | `거래처` | 안내 문구, 한글 코멘트 |

> **테이블 이름은 먼저 승인받고 정한다** (`CLAUDE.md` 4항). 위의 `clnt` 는 보기일 뿐이다.
> 컬럼에는 빠짐없이 한글 `COMMENT ON COLUMN` 을 단다.

### 6-2. 부서에만 있는 것 지우기

부서는 소속 사용자를 센다. 새 메뉴에 사용자가 딸리지 않으면 아래를 지운다.

| 파일 | 지울 것 |
| --- | --- |
| `DeptDAO.java` | `countUsers` |
| `DeptDAO.xml` | `countUsers`, `user_cnt` 가 있는 두 곳(앞줄 끝의 쉼표까지) |
| `DeptVO.java`, `DeptResponse.java` | `userCnt` (마지막 항목이므로 앞줄 끝의 쉼표까지) |
| `EgovDeptServiceImpl.java` | 삭제할 때 사용자 수를 세어 막는 부분 |
| `dept.ts` | `userCnt`, `DEPT_NONE` |
| `DeptManagePage.tsx` | `userCnt: dept.userCnt` 를 `userCnt: 0` 으로 바꾼다 |

화면의 "소속 인원" 열도 필요 없으면 `BaseCodePage.tsx` 를 새 이름으로 복사해 그 열을 지우고 쓴다.
원래 파일에서 지우면 부서·직위·업무권한 화면에서도 사라진다.

### 6-3. 등록할 곳

| 파일 | 더할 것 | 빠뜨리면 |
| --- | --- | --- |
| `schema.sql` | 테이블, 메뉴 등록 SQL | 서버가 켜져도 화면이 비어 있다 |
| `WebMvcConfig.java` | 관리자만 쓴다면 `adminInterceptor` 에 주소 | **일반사용자도 API 를 부를 수 있다** |
| `WorkHistCode.java` | `INFO_` 값 하나 | 컴파일되지 않는다 |
| `schema.sql` 의 `cmn_code_detail` | `WORK_INFO_SE` 에 같은 값 한 줄 | 활동이력에 이름 대신 코드값이 나온다 |
| `App.tsx` | `import` 와 `Route` | 메뉴를 누르면 홈으로 간다 |
| `menuIcons.ts` | 경로와 아이콘 | 문서 아이콘이 나온다 |

다른 모양의 화면이 필요하면 아래를 본뜬다.

| 필요한 것 | 본뜰 메뉴 |
| --- | --- |
| 줄이 많아 서버에서 쪽을 나누는 목록 | [행정코드관리](17_행정코드관리.md), [공지사항](04_공지사항.md) |
| 이미지 한 장 올리기 | [배너관리](18_배너관리.md) |
| 첨부파일 여러 개 | [공지사항](04_공지사항.md) |
| 본인 것만 보이는 화면 | [문의하기](07_문의하기.md), [일정관리](05_일정관리.md) |
| 기간으로 찾고 엑셀로 받기 | [접속이력조회](11_접속이력조회.md) |
| 바깥 API 부르기 | [공휴일관리](09_공휴일관리.md), [지도](24_지도.md) |

## 7. 다른 프로젝트로 떼어 가기

기본 묶음이 없는 프로젝트라면, 문서의 **먼저 있어야 하는 것** 표에 나온 클래스가 없어서 컴파일되지 않는다.
함께 가져가거나 아래처럼 뺀다.

| 코드에 있는 것 | 뺄 때 | 빼면 |
| --- | --- | --- |
| `@WorkHist(...)`, `WorkHistContext...` | 줄을 지운다 | 활동이력에 남지 않는다 |
| `@PrvcAccess(...)`, `PrvcAccessContext...` | 줄을 지운다 | 개인정보를 본 기록이 남지 않는다 |
| `CodeNames.name(...)`, `CodeNames.of(...)` | 그 프로젝트의 코드 이름 조회로 바꾼다 | - |
| `extends EgovAbstractServiceImpl`, `leaveaTrace(...)` | 전자정부 표준프레임워크가 아니면 지운다 | - |
| `cmn/exception/` | **빼지 않고 함께 가져간다** | - |

패키지 이름 `com.ldh.backend` 를 바꿀 때는 네 곳을 함께 바꾼다.

1. 자바 파일의 `package` 와 `import`
2. `mapper/*.xml` 의 `namespace`
3. `application.yml` 의 `mybatis.type-aliases-package`
4. `application.yml` 의 `logging.level`

## 8. 모두 붙인 뒤의 App.tsx

```tsx
import { lazy, Suspense } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router'
import AdminRoute from '@/cmn/login/components/AdminRoute'
import AppLayout from '@/cmn/layout/components/AppLayout'
import HomePage from '@/cmn/home/components/HomePage'
import FindIdPage from '@/cmn/login/components/FindIdPage'
import LoginPage from '@/cmn/login/components/LoginPage'
import ResetPasswordPage from '@/cmn/login/components/ResetPasswordPage'
import ProtectedRoute from '@/cmn/login/components/ProtectedRoute'
import MyPage from '@/cmn/user/components/MyPage'
import BbsPage from '@/cmn/bbs/components/BbsPage'
import { FREE_BOARD, NOTICE } from '@/cmn/bbs/types/bbs'
import InquiryPage from '@/cmn/inquiry/components/InquiryPage'
import SchedulePage from '@/cmn/schedule/components/SchedulePage'
import SignupPage from '@/cmn/login/components/SignupPage'
import { AuthProvider } from '@/cmn/login/hooks/useAuth'
import MenuManagePage from '@/system/menu/components/MenuManagePage'
import HolidayManagePage from '@/system/holiday/components/HolidayManagePage'
import CodeManagePage from '@/system/code/components/CodeManagePage'
import DeptManagePage from '@/system/dept/components/DeptManagePage'
import AccessHistPage from '@/system/accesshist/components/AccessHistPage'
import AdministCodeManagePage from '@/system/administcode/components/AdministCodeManagePage'
import BannerManagePage from '@/system/banner/components/BannerManagePage'
import AuthHistPage from '@/system/authhist/components/AuthHistPage'
import InquiryManagePage from '@/system/inquiry/components/InquiryManagePage'
import JbpsManagePage from '@/system/jbps/components/JbpsManagePage'
import AccessStatsPage from '@/system/accessstats/components/AccessStatsPage'
import StplatManagePage from '@/system/stplat/components/StplatManagePage'
import UserAccountPage from '@/system/user/components/UserAccountPage'
import WorkAuthManagePage from '@/system/workauth/components/WorkAuthManagePage'
import WorkHistPage from '@/system/workhist/components/WorkHistPage'

/** 지도 라이브러리가 커서 이 화면에 들어올 때 내려받는다. */
const MapPage = lazy(() => import('@/cmn/map/components/MapPage'))

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/signup" element={<SignupPage />} />
          <Route path="/find-id" element={<FindIdPage />} />
          <Route path="/reset-password" element={<ResetPasswordPage />} />
          <Route element={<ProtectedRoute />}>
            <Route element={<AppLayout />}>
              <Route path="/" element={<HomePage />} />
              <Route path="/mypage" element={<MyPage />} />
              {/* cmn_program.program_url 과 같은 경로여야 메뉴에서 이동한다. */}
              <Route path="/notice" element={<BbsPage key="notice" board={NOTICE} />} />
              <Route path="/schedule" element={<SchedulePage />} />
              <Route path="/map" element={<Suspense><MapPage /></Suspense>} />
              <Route path="/board" element={<BbsPage key="board" board={FREE_BOARD} />} />
              <Route path="/inquiry" element={<InquiryPage />} />
              <Route element={<AdminRoute />}>
                <Route path="/system/menu" element={<MenuManagePage />} />
                <Route path="/system/holiday" element={<HolidayManagePage />} />
                <Route path="/system/dept" element={<DeptManagePage />} />
                <Route path="/system/access-hist" element={<AccessHistPage />} />
                <Route path="/system/jbps" element={<JbpsManagePage />} />
                <Route path="/system/user" element={<UserAccountPage />} />
                <Route path="/system/work-hist" element={<WorkHistPage />} />
                <Route path="/system/work-auth" element={<WorkAuthManagePage />} />
                <Route path="/system/auth-hist" element={<AuthHistPage />} />
                <Route path="/system/administ-code" element={<AdministCodeManagePage />} />
                <Route path="/system/banner" element={<BannerManagePage />} />
                <Route path="/system/inquiry" element={<InquiryManagePage />} />
                <Route path="/system/code" element={<CodeManagePage />} />
                <Route path="/system/stplat" element={<StplatManagePage />} />
                <Route path="/system/access-stats" element={<AccessStatsPage />} />
              </Route>
            </Route>
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}

export default App
```

## 9. 자주 막히는 것

| 증상 | 볼 곳 |
| --- | --- |
| 메뉴가 왼쪽에 나오지 않는다 | 메뉴관리의 `권한별 메뉴` 탭에서 체크돼 있는지, 메뉴의 사용여부가 켜져 있는지 |
| 메뉴를 누르면 홈으로 간다 | `App.tsx` 의 경로와 프로그램 경로가 같은지 |
| `relation "cmn_..." does not exist` | `schema.sql` 에 붙인 순서. 가리키는 테이블이 먼저 있어야 한다 |
| `Invalid bound statement (not found)` | `mapper/*.xml` 의 `namespace` 와 DAO 의 패키지가 같은지 |
| 코드 이름 대신 `01` 같은 값이 나온다 | `cmn_code_detail` 에 그 값이 있는지. DB 를 직접 고쳤다면 서버를 다시 켠다 |
| 화면의 API 가 502 로 실패한다 | 백엔드가 8080 에서 켜져 있는지 |
| `package ... does not exist` | IntelliJ 라면 Maven 새로고침. 백엔드 [README](../../README.md#자주-막히는-것)에 자세히 있다 |
