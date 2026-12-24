# yoyang — 요양보호사·수급자 상호 선호 매칭 파일럿

> **정성드림 방문요양센터(드림센터) 연계 파일럿 프로젝트**
> 요양보호사와 환자(수급자·보호자) 사이의 조건·성향 불일치로 생기는 갈등과 조기 이탈을 줄이기 위해,
> 익명·가명 ID 기반으로 **상호 선호와 경계선(금기 조건)**을 점수화해 매칭하는 프로그램입니다.

이 저장소는 단순 구인·구직 사이트가 아닙니다. 현재 코드는 **정성드림 방문요양센터(성북구 석관동·장위동·이문동 중심) 웹 프로토타입**이며, 이 문서(`README.md`, `openapi.yaml`)는 위 파일럿 모델과 `main` 브랜치의 최신 코드를 기준으로 정리한 것입니다.

> 문서 기준: Spring Security 로그인·회원가입이 추가된 `5814e01`과 `.gitignore` 정리 커밋 `d2b6843` 시점의 `main` 코드. 저장소 루트에 남아 있던 다른 프로젝트('국내 투자정보 REST API')의 문서는 제거·교체했습니다.

---

## 1. 왜 이 프로젝트인가

방문요양 현장에서는 요양보호사와 환자(수급자·보호자)의 조건이 맞지 않아 다음과 같은 문제가 반복됩니다.

- **조건·성향 불일치로 인한 갈등** — 돌봄 방식, 대화 방식, 생활 리듬이 맞지 않아 관계가 틀어짐
- **언어적·물리적 위해** — 요양보호사가 언어폭력·물리적 위해를 가하는 경우, 반대로 환자가 요양보호사를 무시하는 경우
- **규정 외 부당 가사 요구·무시** — 장기요양 급여 범위를 넘는 집안일을 요구하거나 돌봄 노동을 무시하는 경우
- **조기 이탈** — 위 갈등으로 요양보호사가 오래 돌보지 못하고 교체되면서 **돌봄 연속성(장기 근속)**이 끊김

→ 그래서 **매칭 단계에서 서로의 선호·경계 조건을 미리 맞춰 보는 것**이 핵심입니다.

## 2. 해결 방식 — '상호 선호·경계선 매칭'

1. **가명 프로필 등록**: 실명·주민번호·상세 병력 대신 가명 ID와 매칭에 필요한 조건만 기록합니다.
2. **상호 조건 입력**: 요양보호사와 환자(보호자)가 각자 선호와 금기 조건을 입력합니다.
3. **점수화 매칭**: 양측 조건의 일치도를 점수로 계산하고, **금기·경계 조건은 점수로 상쇄하지 않고 하드 제약으로 우선 차단**합니다.
4. **조율·배정**: 드림센터 코디네이터가 점수 근거(설명 가능한 breakdown)를 보고 최종 조율합니다.
5. **피드백·검증**: 매칭 후 양측 피드백을 수집하고 **교체율 감소·근속 유지율**로 파일럿 효과를 검증합니다.

### 매칭 축 (파일럿 설계)

| 축 | 예시 | 처리 방식 |
| --- | --- | --- |
| 가사 범위 | 집안일 없음 / 식사 준비만 / 일상생활 지원(세탁·정리) / 일반 가사 | 범위 불일치 시 하드 제약(`HOUSEKEEPING_BOUNDARY_MISMATCH`) |
| 치매·중증 케어 가능 여부 | 치매 대응 가능, 중증 와상 케어 가능 | 케어 필요가 역량을 넘으면 하드 제약(`CARE_CAPABILITY_UNMET`) |
| 소통 성향 | 조용한 돌봄 / 대화·말벗 선호 / 짧고 분명한 안내 / 천천히 반복 설명 | 양측 선호 일치도로 점수화 |
| 금기 조건(레드라인) | 폭언·폭력 이력, 특정 신체 접촉 거부, 흡연·반려동물, 선호 성별 등 | 충돌 시 매칭 차단(`RED_LINE_CONFLICT`, `SEX_PREFERENCE_MISMATCH`) |
| 케어 역량·경력 | 신체활동·식사·정서·병원동행 가능 여부, 경력 연수 | 필요 역량 충족도·경력 적합도로 점수화 |
| 지역·시간 | 성북구 석관동·장위동·이문동, 방문 가능 시간대 | 일정·지역 적합도로 점수화 |

**점수 원칙 (설계 개념)**
- 상호성: 각 축의 점수는 한쪽 선호가 아니라 **양측의 일치도(예: `min(요양보호사 선호도, 수급자 선호도)`)**로 계산합니다.
- 하드 제약 우선: 금기·경계 조건 위반이 하나라도 있으면 총점과 무관하게 `BLOCKED`(점수 0) 처리합니다.
- 설명 가능성: 총점과 함께 축별 가중치·양측 일치도·근거 문장(`ScoreBreakdown`)을 제공합니다.
- 최소 정보: 매칭 화면과 API는 가명 ID를 기본으로 하며, 실명·주민번호·병력은 저장하지 않습니다.

> 위 점수식·축은 **파일럿 설계**이며, 현재 코드에는 아직 매칭 로직이 구현되어 있지 않습니다.

## 3. 드림센터 연계 파일럿

- **현장**: 정성드림 방문요양센터(성북구 석관동, 석관동·장위동·이문동 중심 방문요양)
- **역할**: 드림센터가 실제 장기요양기관으로서 요양보호사·수급자 모집과 배정을 담당하고, 이 시스템은 센터 내부 배정·관리 솔루션으로 파일럿을 실증합니다.
- **운영 흐름(안)**
  1. 참여 동의 및 가명 ID 발급
  2. 요양보호사·수급자(보호자) 조건 입력
  3. 상호 선호·경계선 매칭 점수 산출 및 하드 제약 차단
  4. 코디네이터 조율 후 배정
  5. 4주·12주 시점 피드백 수집 및 지표 산출
- **검증 지표**
  - **교체율**: `교체 건수 / 매칭 성립 건수` — 파일럿 전후 감소 여부
  - **근속 유지율**: `90일(3개월) 이상 유지된 매칭 / 매칭 성립 건수` — 돌봄 연속성
  - 갈등·경계 침해 신고 건수, 당사자 만족도

## 4. 기술 스택 및 설정

| 항목 | 내용 |
| --- | --- |
| 언어/프레임워크 | Java 17, Spring Boot 4.1.1, Maven |
| 패키지 | `com.yoyang` (`YoyangApplication`) |
| 뷰 | Mustache (`spring-boot-starter-mustache`) |
| 보안 | Spring Security (`spring-boot-starter-security`) — 폼 로그인, BCrypt, 세션, remember-me |
| 데이터 | Spring Data JPA, JDBC, MySQL (`mysql-connector-j`), H2(`test` 스코프) |
| 테스트 | `spring-boot-starter-test`, `spring-boot-security-test` |
| 기본 포트 | `8087` (`server.port=${APP_PORT:8087}`) |
| 환경 변수 | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, (선택) `APP_PORT` |
| 설정 파일 | `src/main/resources/application.properties` — `spring.config.import=optional:file:./.env[.properties]` |

`application.properties`의 주요 설정:
- `spring.datasource.url=${DB_URL}`, `username=${DB_USERNAME}`, `password=${DB_PASSWORD}` — MySQL 접속 정보는 환경 변수 또는 `./.env`에서 읽습니다.
- `spring.jpa.hibernate.ddl-auto=update` — 개발용 자동 스키마 갱신 (`Member` → `signup_members`, `Carer` → `carer` 테이블)
- `spring.jpa.show-sql=true`, `spring.jpa.properties.hibernate.format_sql=true` — SQL 로그 출력
- `spring.mvc.pathmatch.matching-strategy=ant_path_matcher`
- `logging.level.org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping=TRACE`
- 세션 만료 의도: 파일에 `server:` / `servlet:` / `session:` / `timeout: 1m`이 **YAML 블록 모양**으로 적혀 있습니다. `.properties` 파일에서는 `server.servlet.session.timeout=1m` 키로 읽히지 않을 수 있으므로, 실제 세션 만료 시간이 1분으로 적용되는지는 실행 환경에서 확인이 필요합니다.

> `ddl-auto=update`와 SQL 로그·TRACE 로그는 개발 편의 설정입니다. 운영·파일럿 배포 전에는 명시적 스키마 마이그레이션과 로그 레벨 조정이 필요합니다.

## 5. 현재 구현 상태

### 5.1 공개 웹 페이지 (`AboutController` — Mustache, `permitAll`)

| 경로 | 뷰 | 내용 | 접근 |
| --- | --- | --- | --- |
| `GET /` | — | `redirect:/api/greetings`. `/api/greetings`는 인증이 필요하므로 비로그인 사용자는 결국 `/login`으로 이동합니다 | `permitAll` |
| `GET /about` | `about.mustache` | 드림센터(정성드림 방문요양센터) 소개 — 성북구 석관동, 석관동·장위동·이문동 중심 방문요양 | `permitAll` |
| `GET /about.html` | — | `redirect:/about` (레거시 경로). `permitAll` 목록에 없어 인증이 필요합니다 | 인증 필요 |
| `GET /services` | `services.mustache` | 장기요양 지원 및 활동 서비스 — 신체활동 지원, 식사 및 영양관리, 가사 및 일상생활지원, 정서지원 및 말벗, 병원동행 및 외출지원 | `permitAll` |
| `GET /caregivers` | `caregivers.mustache` | 요양보호사 소개 — 가상 프로필 4명(한서영·강민석·이정은·윤도현) | `permitAll` |
| `GET /directions` | `directions.mustache` | 찾아오시는 길 (6호선 돌곶이역·1호선 신이문역·버스 안내, 센터 외관·내부 사진) | `permitAll` |
| `GET /long-term-care` | `longTermCare.mustache` | 장기요양등급 안내 (등급별 월 한도액, 본인부담률, 방문시간별 비용 예시, 무료 상담 02-6396-9998) | `permitAll` |
| `GET /home.html` | 정적 파일 `static/home.html` | 초기 정적 페이지("Care Service in Your Heart"). `permitAll` 목록에 없어 인증이 필요합니다 | 인증 필요 |

### 5.2 인증·회원 기능 (Spring Security, `5814e01`에서 추가)

**관련 코드**

| 파일 | 역할 |
| --- | --- |
| `config/SecurityConfig.java` | `SecurityFilterChain` — 폼 로그인, 로그아웃, remember-me, 경로별 접근 규칙, BCrypt `PasswordEncoder` |
| `config/AppConfig.java` | 인메모리 테스트 계정(`dream`, `MANAGER` 역할) `UserDetailsService`와 JDBC `PersistentTokenRepository` |
| `apiController/LoginController.java` | `GET /login` — `login.mustache` 렌더링, `loginError`·CSRF 속성 전달 |
| `apiController/SignUpController.java` | `GET/POST /signup` — 회원가입 폼 렌더링, 검증·저장, PRG 리다이렉트 |
| `dto/SignupForm.java` | 회원가입 폼 객체 (비밀번호를 제외한 입력값의 앞뒤 공백 제거) |
| `service/MemberService.java` | 회원가입 검증·저장, `UserDetailsService.loadUserByUsername` (DB 회원 조회) |
| `entity/Member.java` | `signup_members` 테이블 엔티티 (PK는 `username`), `UserDetails` 변환 `Member.of()` |
| `repository/MemberRepository.java` | `JpaRepository<Member, String>` |
| `apiController/HeaderModelAdvice.java` | 모든 컨트롤러에 `loggedIn = request.getUserPrincipal() != null` 모델 속성 제공 |
| `templates/login.mustache`, `signup.mustache`, `layouts/header.mustache` | 로그인 화면, 회원가입 화면, 로그인 상태에 따라 바뀌는 공통 헤더 |
| `auth-flow.png` | 로그인 → `/api/greetings` → 헤더의 `loggedIn` → 로그아웃 → `/login` 흐름을 그린 시퀀스 다이어그램 |

**로그인·로그아웃 흐름 (요약, `auth-flow.png` 참고)**

1. `GET /login` — `LoginController`가 `login.mustache`를 렌더링 (아이디·비밀번호·"로그인 상태 유지" 체크박스·회원가입 링크).
2. `POST /login/processing` — Spring Security `formLogin` 필터가 처리 (`loginPage("/login")`, `loginProcessingUrl("/login/processing")`).
   - 성공: 세션에 인증 정보를 저장하고 **항상** `302 /api/greetings`로 이동 (`defaultSuccessUrl("/api/greetings", true)` — 이전 요청 주소와 무관).
   - 실패: `302 /login?error` → 로그인 화면에 "아이디 또는 비밀번호를 확인해 주세요." 표시.
   - `remember-me=on`을 함께 보내면 remember-me 쿠키를 발급.
3. `GET /api/greetings` — 세션 쿠키와 함께 요청하면 `yoController`가 `@AuthenticationPrincipal UserDetails`의 `username`을 모델에 담아 `greetings.mustache`를 렌더링. `HeaderModelAdvice`가 `loggedIn=true`를 넘겨 헤더가 닉네임·로그아웃 버튼을 표시.
4. `POST /logout` — 로그아웃 필터가 세션을 무효화하고 remember-me 토큰을 정리한 뒤 `302 /login`으로 이동. CSRF가 꺼져 있어 `GET /logout`도 같은 로그아웃 필터에 매칭됩니다. 헤더의 로그아웃 버튼은 `POST /logout` 폼입니다.
   - 참고: `layouts/header.mustache`에는 로그인 상태에서 60초 카운트다운("다음 로그인 상태 확인까지 N초") 뒤 자동으로 `logoutForm`을 제출하는 스크립트가 들어 있습니다. 로그인 사용자 이름은 `/api/greetings`만 모델에 전달하므로 다른 페이지의 헤더에서는 이름 없이 로그아웃 버튼만 표시됩니다.

**접근 규칙 (`SecurityConfig.authorizeHttpRequests`)**

| 규칙 | 대상 | 비고 |
| --- | --- | --- |
| `permitAll` | `/login`, `/login/processing`, `/signup`, `/vendor/**`, `/favicon.ico`, `/`, `/about`, `/caregivers`, `/services`, `/long-term-care`, `/directions`, `/images/**`, `/css/**` | H2 콘솔(`PathRequest.toH2Console()`)도 `permitAll`로 등록되어 있으나 H2는 `test` 스코프 의존성이라 일반 실행 프로필에서는 동작하지 않습니다 |
| `hasRole("MANAGER")` | `/manager/**` | `ROLE_MANAGER` 권한이 있어야 접근. 이 규칙에 매핑된 컨트롤러는 아직 없습니다 |
| `authenticated()` | 위 외 모든 경로 (`anyRequest()`) | `/api/greetings`, `/api/createCarer`, `/api/v1/status`, `/about.html`, `/home.html` 포함 |

- 인증 방식은 **폼 로그인 + 세션**입니다. `httpBasic`은 비활성화되어 있습니다.
- 인증 없이 보호 경로에 접근하면 `302`로 로그인 화면(`/login`)으로 리다이렉트됩니다. 따라서 **`GET /api/v1/status`도 현재는 로그인 없이 호출하면 `{"status":"ok"}`가 아니라 `302 /login`을 받습니다.**
- 세션: 서버 세션을 사용하며, 로그인 후 발급되는 세션 쿠키로 인증 상태를 유지합니다.
- remember-me: `http.rememberMe(configurer -> configurer.tokenRepository(tokenRepository))`로 켜져 있고, `AppConfig`의 `JdbcTokenRepositoryImpl`이 **DB의 `persistent_logins` 테이블**에 토큰을 저장합니다. `setCreateTableOnStartup(true)`는 주석 처리되어 있어 테이블이 미리 있어야 합니다. 로그인 화면의 체크박스 이름은 `remember-me`(`value="on"`)입니다. 유효 기간은 별도 설정이 없어 Spring Security 기본값을 따릅니다.
- CSRF: `AbstractHttpConfigurer::disable`로 꺼져 있습니다. 그래서 `login.mustache`의 숨은 CSRF 입력 값은 빈 문자열이고, 로그아웃도 `GET /logout`에 매칭됩니다.
- 권한(역할): 회원가입으로 만들어지는 회원의 역할은 항상 `ROLE_USER`(`Member.role` 기본값)이며, `ROLE_MANAGER`는 `AppConfig`의 인메모리 테스트 계정(`dream`)에만 부여되어 있습니다. 회원가입 화면에는 역할을 고르는 입력이 없습니다.

**회원가입 (`GET/POST /signup`)**

- `GET /signup`: 빈 `SignupForm`으로 `signup.mustache` 렌더링. 가입 직후 리다이렉트로 돌아오면 flash 속성 `registered=true`로 "회원가입이 완료되었습니다." 표시.
- `POST /signup`: `MemberService.register(form)`이 검증 후 저장합니다.
  - 성공: `redirect:/signup` (PRG 패턴 — 새로고침으로 중복 가입되는 것을 방지). **가입 후 자동 로그인은 되지 않으므로** `/login`에서 로그인해야 합니다.
  - 검증 오류: `400`, 회원가입 화면을 다시 렌더링하며 필드별 오류(`<field>Error`)와 `firstError`(첫 오류 필드로 초점 이동)를 전달.
  - 저장소 오류(`DataAccessException`): `503`, `storageError=true`로 "가입 정보를 저장하지 못했습니다." 표시.
- 비밀번호는 `BCryptPasswordEncoder`로 해시해 저장하고, 빈 이메일·주소는 `null`로 저장합니다.

| 필드 | 필수 | 검증 규칙 |
| --- | --- | --- |
| `username` | 필수 | 4~50자, `signup_members`의 PK. 중복이면 "이미 사용 중인 아이디입니다." |
| `password` | 필수 | 8자 이상 (앞뒤 공백 제거 안 함), BCrypt 해시 저장 |
| `name` | 필수 | 255자 이하 |
| `memberType` | 필수 | `직원` / `요양보호사` / `고객` / `기관관계자` |
| `age` | 요양보호사만 필수 | 0 이상 정수 (다른 회원구분은 선택, 입력하면 정수 검증) |
| `gender` | 필수 | `남자` / `여자` / `젠더` / `밝히지 않음` |
| `email` | 선택 | 255자 이하, `[^\s@]+@[^\s@]+` 형식 |
| `mobile` | 필수 | 3~32자, `[+0-9() -]` 문자와 숫자 1자 이상 |
| `address` | 선택 | 255자 이하 |

**`Member` 엔티티 (`signup_members` 테이블)**

| 필드 | 타입 | 제약 | 설명 |
| --- | --- | --- | --- |
| `username` | `String` | PK, length 50 | 로그인 아이디 |
| `password` | `String` | not null | BCrypt 해시 |
| `name` | `String` | not null | 이름 |
| `memberType` | `String` | not null | 회원구분 (`직원`·`요양보호사`·`고객`·`기관관계자`) |
| `age` | `Integer` | nullable | 나이 (요양보호사는 필수 입력) |
| `gender` | `String` | not null | 성별 |
| `email` | `String` | nullable | 이메일 |
| `mobile` | `String` | not null | 휴대전화 번호 |
| `address` | `String` | nullable | 주소 |
| `role` | `String` | not null, 기본값 `ROLE_USER` | 권한 (`Member.of()`가 그대로 `UserDetails` authority로 사용) |
| `accountExpired` / `accountLocked` / `credentialExpired` | `boolean` | not null, 기본 `false` | 계정 상태 |
| `enabled` | `boolean` | not null, 기본 `true` | 계정 활성 여부 |

### 5.3 API·폼 (`yoController`, `StatusController`)

| 메서드·경로 | 반환 | 내용 | 접근 |
| --- | --- | --- | --- |
| `GET /api/v1/status` | `application/json` → `{"status": "ok"}` | 애플리케이션 응답 상태 확인 (`StatusController`) | 인증 필요 — 비로그인 시 `302 /login` |
| `GET /api/greetings` | `greetings` 뷰 (`greetings.mustache`) | 로그인 후 홈 화면. `username` 모델 속성으로 헤더에 사용자 이름 표시 (`yoController`) | 인증 필요 — 비로그인 시 `302 /login` |
| `GET /api/createCarer` | `registerCarer` 뷰 (`registerCarer.mustache`) | 요양보호사 등록 폼 화면 (`yoController`) | 인증 필요 — 비로그인 시 `302 /login` |

현재 코드에서 확인되는 한계:
- `yoController`는 폼 **화면(GET)**만 제공하며, `registerCarer.mustache`의 `<form method="post" action="createCarer">`가 보낼 `POST /api/createCarer` 핸들러가 없습니다. `CarerRepository`를 통한 저장·조회 로직도 연결되어 있지 않습니다.
- `yoController`는 `@RestController`로 선언되어 있지만 반환값이 `ModelAndView`(뷰 이름)여서 Mustache 뷰로 렌더링됩니다 (`auth-flow.png`의 홈 화면 흐름).
- `AboutController`의 `layouts/header.mustache`에는 로그인 상태에 따른 로그인/로그아웃·회원가입 메뉴가 있으나, 로그인 사용자 이름(`username`)은 `/api/greetings`에서만 모델에 전달됩니다.
- 환자(수급자)·보호자 모델, 매칭 로직, 피드백, 파일럿 지표는 **미구현(설계)**입니다.

### 5.4 `Carer` 엔티티 (구현됨)

`com.yoyang.entity.Carer` — JPA 엔티티, PK 자동 증가(IDENTITY)

| 필드 | 타입 | 제약 | 설명 |
| --- | --- | --- | --- |
| `id` | `Long` | PK, auto-increment | 요양보호사 ID |
| `name` | `String` | not null, length 100 | 이름 |
| `sex` | `String` | not null, length 30 | 성별 (등록 폼 선택지: 남 / 여 / 젠더 / 밝히지 않음) |
| `age` | `int` | not null | 나이 |
| `description` | `String` | not null, length 2000 | 소개 |
| `careerYear` | `int` | not null | 경력 연수 |

보조 파일: `com.yoyang.repository.CarerRepository`(JPA 리포지토리, `yoController`에 `Optional`로 주입되어 있으나 아직 사용되지 않음), 참고 메모 `요양보호사등급산정기준.txt`(일반/우수/일등급 등급 아이디어), `요양보호사관리.txt`(조회·등록 API, 역할 `caregiver`/`manager`/`administer` 아이디어), `요양보호사_고객특성_checklist (1).txt`(고객 특성 체크리스트 초안).

### 5.5 템플릿·정적 자산

- Mustache: `layouts/header`, `about`, `caregivers`, `directions`, `greetings`, `longTermCare`, `login`, `registerCarer`, `services`, `signup`
- 정적 자산: `static/css/*`, `static/images/*`(about·caregivers·directions·long-term-care·services), `static/vendor/bootstrap/*`, `static/home.html`
- 루트: `auth-flow.png` (인증 흐름 다이어그램)

### 5.6 보안·운영 주의사항

- **테스트 계정 하드코딩**: `AppConfig`가 인메모리 `UserDetailsService`에 테스트 계정(`dream`, `MANAGER`)을 만들면서 비밀번호를 소스 코드에 직접 적어 두었습니다. 이 문서에는 값을 적지 않았습니다. 운영 전에는 계정을 제거하거나 환경 변수·외부 설정으로 옮기고, 노출된 비밀번호는 교체해야 합니다.
- **`UserDetailsService` 빈이 둘**: `AppConfig`의 인메모리 `UserDetailsService`와 DB 회원을 조회하는 `MemberService`(`@Service`, `UserDetailsService` 구현)가 함께 존재합니다. Spring Security가 어느 것을 기본 인증 제공자로 연결하는지는 실행 환경에서 확인해야 하며, 가입 회원 로그인과 테스트 계정 로그인이 모두 의도대로 동작하는지 점검이 필요합니다. 하나로 합치는 정리가 필요합니다.
- **CSRF 비활성화**: 폼 로그인·회원가입·로그아웃이 모두 CSRF 토큰 없이 동작합니다. 운영 전에는 CSRF를 다시 켜고 화면에 토큰을 넣는 작업이 필요합니다.
- **remember-me 테이블**: `JdbcTokenRepositoryImpl`이 사용하는 `persistent_logins` 테이블은 JPA 엔티티가 아니어서 `ddl-auto=update`로 만들어지지 않습니다. DB에 아래 표준 Spring Security 스키마가 먼저 있어야 합니다.
  ```sql
  create table persistent_logins (
    username  varchar(64) not null,
    series    varchar(64) primary key,
    token     varchar(64) not null,
    last_used timestamp   not null
  );
  ```
- **세션 만료 설정**: `application.properties`의 세션 타임아웃은 YAML 블록 형태로 적혀 있어 실제 적용 여부를 확인해야 하며, 헤더 스크립트는 60초마다 자동 로그아웃을 시도합니다.
- **상태 확인 엔드포인트**: `/api/v1/status`가 `permitAll` 목록에 없어 인증 없이 호출하면 `302 /login`을 받습니다. 모니터링·헬스체크용으로 공개하려면 `SecurityConfig`의 `permitAll` 목록에 추가해야 합니다.
- **개인정보 최소화 격차**: 파일럿 원칙은 가명 ID·최소 정보인데, 현재 회원가입은 이름·휴대전화·이메일·주소를 평문 컬럼으로 저장합니다. 파일럿 전에는 수집 항목을 최소화하거나 별도 동의·보관 정책을 정해야 합니다.
- **`/manager/**` 경로**: `ROLE_MANAGER` 규칙만 있고 매핑된 컨트롤러는 아직 없습니다.

## 6. API 계약 (`openapi.yaml`)

전체 계약은 [`openapi.yaml`](openapi.yaml)에 있습니다. **OpenAPI 3.0.3** 기준이며, 모든 오퍼레이션에 `x-status: 구현됨` 또는 `x-status: 설계`를 표기해 구분했습니다.

| 메서드·경로 | 내용 | 상태 |
| --- | --- | --- |
| `GET /api/v1/status` | 앱 응답 상태 확인 → 인증 시 `{"status":"ok"}`, 비인증 시 `302 /login` | 구현됨 |
| `GET /api/greetings` | 로그인 후 홈 화면 (`username` 모델 속성) | 구현됨 |
| `GET /api/createCarer` | 요양보호사 등록 폼 화면 | 구현됨 |
| `GET /login` | 로그인 화면 (`?error` 시 실패 메시지) | 구현됨 |
| `POST /login/processing` | 폼 로그인 처리 → 성공 `302 /api/greetings`, 실패 `302 /login?error` | 구현됨 |
| `POST /logout` | 로그아웃 → `302 /login` | 구현됨 |
| `GET /signup` | 회원가입 화면 | 구현됨 |
| `POST /signup` | 회원가입 제출 → 성공 `302 /signup`(PRG), 검증 오류 `400`, 저장 오류 `503` | 구현됨 |
| `GET /api/v1/caregivers` | 요양보호사 프로필 목록·조건 검색 | 설계 |
| `POST /api/v1/caregivers` | 요양보호사 프로필 등록(가명 ID, 케어 역량, 가사 범위, 소통 성향, 금기 조건) | 설계 |
| `GET /api/v1/caregivers/{caregiverId}` | 요양보호사 프로필 상세 | 설계 |
| `GET /api/v1/care-recipients` | 수급자(환자·보호자) 프로필 목록·조건 검색 | 설계 |
| `POST /api/v1/care-recipients` | 수급자 프로필 등록(장기요양등급, 치매·중증 여부, 필요 케어, 가사 범위, 소통 선호, 금기 조건) | 설계 |
| `GET /api/v1/care-recipients/{recipientId}` | 수급자 프로필 상세 | 설계 |
| `POST /api/v1/matches` | 상호 조건 점수화 및 매칭 생성(하드 제약 위반 시 `BLOCKED`) | 설계 |
| `GET /api/v1/matches` | 매칭 목록 조회(상태 필터) | 설계 |
| `GET /api/v1/matches/{matchId}` | 매칭 상세(점수·축별 breakdown·위반 목록) | 설계 |
| `PATCH /api/v1/matches/{matchId}` | 매칭 상태 변경(상호 수락·진행·종료) | 설계 |
| `POST /api/v1/matches/{matchId}/feedback` | 매칭 후 양측/코디네이터 피드백 등록 | 설계 |
| `GET /api/v1/matches/{matchId}/feedback` | 매칭 피드백 목록 조회 | 설계 |
| `GET /api/v1/pilot/metrics` | 파일럿 지표(교체율·90일 근속 유지율·갈등 신고·만족도) | 설계 |

## 7. 로컬에서 실행하기

필요: JDK 17 이상, Maven, (DB를 쓸 경우) MySQL

```bash
# 환경 변수 (예: .env 파일 또는 셸 환경)
DB_URL=jdbc:mysql://127.0.0.1:3306/yoyang
DB_USERNAME=<사용자>
DB_PASSWORD=<비밀번호>
APP_PORT=8087   # 생략 시 기본 8087

mvn spring-boot:run
```

remember-me를 쓰려면 위 `persistent_logins` 테이블을 먼저 만듭니다.

상태 확인 (인증 필요):

```bash
# 로그인 없이 호출 → 302 /login
curl -i http://127.0.0.1:8087/api/v1/status

# 회원가입 후(또는 테스트 계정으로) 로그인해 세션 쿠키를 받아 호출
curl -i -c cookies.txt -d 'username=<아이디>&password=<비밀번호>' http://127.0.0.1:8087/login/processing
curl -i -b cookies.txt http://127.0.0.1:8087/api/v1/status
# {"status":"ok"}
```

화면 확인: `http://127.0.0.1:8087/about`, `/services`, `/caregivers`, `/directions`, `/long-term-care`, `/login`, `/signup`, 로그인 후 `/api/greetings`, `/api/createCarer`

## 8. 디렉터리 구조

```
.
├── README.md
├── openapi.yaml
├── pom.xml
├── auth-flow.png
├── 요양보호사_고객특성_checklist (1).txt
├── 요양보호사관리.txt
├── 요양보호사등급산정기준.txt
└── src/main
    ├── java/com/yoyang
    │   ├── YoyangApplication.java
    │   ├── apiController
    │   │   ├── AboutController.java       # /, /about, /about.html, /services, /caregivers, /directions, /long-term-care
    │   │   ├── HeaderModelAdvice.java     # loggedIn 모델 속성
    │   │   ├── LoginController.java       # GET /login
    │   │   ├── SignUpController.java      # GET/POST /signup
    │   │   ├── StatusController.java      # GET /api/v1/status
    │   │   └── yoController.java          # GET /api/greetings, GET /api/createCarer
    │   ├── config
    │   │   ├── AppConfig.java             # 인메모리 테스트 계정, PersistentTokenRepository
    │   │   └── SecurityConfig.java        # SecurityFilterChain (form login, remember-me, 접근 규칙)
    │   ├── dto
    │   │   └── SignupForm.java
    │   ├── entity
    │   │   ├── Carer.java                 # JPA 엔티티
    │   │   └── Member.java                # signup_members 엔티티 (PK username)
    │   ├── repository
    │   │   ├── CarerRepository.java
    │   │   └── MemberRepository.java
    │   └── service
    │       └── MemberService.java         # 회원가입 검증·저장, UserDetailsService
    └── resources
        ├── application.properties
        ├── static/...
        └── templates/
            ├── layouts/header.mustache
            ├── about · caregivers · directions · longTermCare · services
            ├── greetings · login · registerCarer · signup
```

## 9. 로드맵 (파일럿 기준)

| 단계 | 내용 | 상태 |
| --- | --- | --- |
| Phase 0 | README·OpenAPI 문서를 요양 돌봄 매칭 모델과 최신 코드 기준으로 정리 | 완료(이 문서) |
| Phase 1 | 로그인·회원가입(폼 로그인, `Member`, `ROLE_MANAGER` 경로 제한) 구현됨. 남은 일: 요양보호사 등록 저장 완성(`POST /api/v1/caregivers`), 가명 ID·선호/경계 필드 확장, 코디네이터 등 역할 체계 | 일부 구현 |
| Phase 2 | 수급자·보호자 조건 입력(`/api/v1/care-recipients`) | 설계 |
| Phase 3 | 상호 선호·경계선 매칭 점수 엔진 및 하드 제약 차단(`/api/v1/matches`) | 설계 |
| Phase 4 | 드림센터 연계 파일럿 운영, 매칭 후 피드백 수집(`/api/v1/matches/{matchId}/feedback`) | 설계 |
| Phase 5 | 교체율 감소·90일 근속 유지율 등 지표 산출(`/api/v1/pilot/metrics`) 및 사업계획서 반영 | 설계 |

## 10. 개인정보·윤리 원칙

- 가명 ID 중심으로 최소 정보만 수집하며, 실명·주민번호·상세 병력은 저장하지 않습니다.
- 참여 전 목적·항목·보관 기간·철회 방법을 안내하고 동의를 받습니다.
- 금기·경계 조건은 매칭 목적 외에는 공개하지 않으며, 기관 코디네이터 등 권한 있는 역할만 열람합니다.
- 폭언·폭력·학대·부당 가사 요구가 확인되면 매칭 종료와 함께 센터의 신고·보호 절차를 따릅니다.
- 현재 구현된 회원가입(`Member`)은 이름·휴대전화·이메일·주소를 일반 컬럼으로 저장하므로, 파일럿 배포 전에는 위 원칙에 맞게 수집 항목을 줄이거나 동의·보관·파기 절차를 별도로 마련해야 합니다.
