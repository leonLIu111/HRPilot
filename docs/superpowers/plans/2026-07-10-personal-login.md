# AI 秒聘个人版真实登录 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为 AI 秒聘增加单管理员真实登录、Session/remember-me Cookie、CSRF、防绕过的 API 与前端路由守卫，以及完整登录页和退出闭环。

**Architecture:** 后端使用 Spring Security、配置驱动的单用户 `UserDetailsService`、服务端 Session 与 token-based remember-me；认证端点继续返回项目统一 `R<T>` 信封。前端使用 Axios Cookie/CSRF 支持、Zustand 认证状态和 React Router 守卫，登录页保持现有浅色 editorial SaaS 视觉。

**Tech Stack:** Java 17, Spring Boot 3.3.5, Spring Security 6.3.x, MockMvc, React 18, TypeScript strict, React Router 6, Zustand 4, Axios 1.7, Ant Design 5, CSS Modules.

## Global Constraints

- 只做个人版单管理员登录，不新增企业、租户、成员、计费、注册、找回密码或复杂 RBAC。
- 不给现有业务表增加 `tenant_id` 或 `user_id`。
- 密码、remember-me 签名密钥、Cookie 和 CSRF Token 不得进入日志或 API 响应。
- 生产环境必须显式提供 `MIAOPIN_ADMIN_USERNAME`、`MIAOPIN_ADMIN_PASSWORD`、`MIAOPIN_AUTH_REMEMBER_KEY`。
- 前端不在 `localStorage`、`sessionStorage` 或 Zustand 持久化中保存密码、Session ID 或认证令牌。
- `/api/v1/**` 除认证探针、健康检查和开发文档资源外必须真实鉴权。
- 所有认证与安全错误必须返回 JSON `R<T>` 信封，不返回 Spring Security 默认 HTML。
- Session Cookie 使用 HttpOnly 与 SameSite=Lax；生产环境通过 HTTPS 配置 Secure。
- 所有修改类请求（包括登录和退出）都使用 CSRF；登录页先调用 `/auth/me` 获取 CSRF Cookie。
- 保护现有脏工作区：实现阶段不提交任何混入用户已有修改的文件；只在验证后报告本次差异。

---

## Planned File Structure

### Backend

- Create `backend/src/main/java/com/miaopin/modules/auth/config/AuthProperties.java`: 管理员和 remember-me 配置。
- Create `backend/src/main/java/com/miaopin/modules/auth/config/SecurityConfig.java`: 过滤链、用户、密码、Session、CSRF、JSON 错误处理。
- Create `backend/src/main/java/com/miaopin/modules/auth/security/PersonalRememberMeServices.java`: 为 JSON 登录显式签发 remember-me Cookie。
- Create `backend/src/main/java/com/miaopin/modules/auth/dto/LoginRequest.java`: 登录请求校验。
- Create `backend/src/main/java/com/miaopin/modules/auth/dto/AuthUserResponse.java`: 前端安全用户模型。
- Create `backend/src/main/java/com/miaopin/modules/auth/controller/AuthController.java`: login/me/logout 三个端点。
- Create `backend/src/test/java/com/miaopin/modules/auth/AuthControllerTest.java`: 认证、会话、CSRF 和 API 保护集成测试。
- Modify `backend/pom.xml`: 增加 security starter 和 security test。
- Modify `backend/src/main/java/com/miaopin/MiaopinApplication.java`: 注册 `AuthProperties`。
- Modify `backend/src/main/resources/application.yml`: 本地安全配置和 Cookie 属性。
- Modify `backend/src/main/resources/application-prod.yml`: 生产必填环境变量和 Secure Cookie。

### Frontend

- Create `frontend/src/types/auth.ts`: 登录与当前用户类型。
- Create `frontend/src/api/authApi.ts`: login/me/logout API。
- Create `frontend/src/stores/authStore.ts`: 会话恢复、登录、退出和 401 状态。
- Create `frontend/src/components/auth/ProtectedRoute.tsx`: 后台路由守卫与恢复失败状态。
- Create `frontend/src/pages/LoginPage/index.tsx`: 登录表单和登录后返回。
- Create `frontend/src/pages/LoginPage/LoginPage.module.css`: 响应式登录页视觉。
- Modify `frontend/src/api/client.ts`: Cookie、CSRF、静默认证探针和 401 事件。
- Modify `frontend/src/routes/index.tsx`: `/login` 与 `/app/*` 守卫。
- Modify `frontend/src/pages/LandingPage.tsx`: 两个入口进入登录流程。
- Modify `frontend/src/components/layout/TopHeader.tsx`: 真实用户与退出。
- Modify `frontend/src/components/layout/TopHeader.module.css`: 用户菜单按钮样式。
- Modify `README.md`: 本地默认账号、环境变量和验证命令。

---

### Task 1: Backend security boundary

**Files:**
- Modify: `backend/pom.xml`
- Create: `backend/src/main/java/com/miaopin/modules/auth/config/AuthProperties.java`
- Create: `backend/src/main/java/com/miaopin/modules/auth/config/SecurityConfig.java`
- Create: `backend/src/main/java/com/miaopin/modules/auth/security/PersonalRememberMeServices.java`
- Modify: `backend/src/main/java/com/miaopin/MiaopinApplication.java`
- Modify: `backend/src/main/resources/application.yml`
- Modify: `backend/src/main/resources/application-prod.yml`
- Test: `backend/src/test/java/com/miaopin/modules/auth/AuthControllerTest.java`

**Interfaces:**
- Produces: `AuthProperties`, `AuthenticationManager`, `UserDetailsService`, `PasswordEncoder`, `SecurityContextRepository`, `CsrfTokenRepository`, `PersonalRememberMeServices`.
- Protects: all `/api/v1/**` except `/api/v1/auth/login`, `/api/v1/auth/me`, `/api/v1/health`, health/docs/dev resources.

- [ ] **Step 1: Add failing security tests**

Create the test shell with deterministic in-memory H2 and auth properties:

```java
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:miaopin-auth;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.ai.dashscope.api-key=",
        "miaopin.ai.provider=mock",
        "miaopin.auth.username=test-admin",
        "miaopin.auth.password=test-password",
        "miaopin.auth.display-name=测试管理员",
        "miaopin.auth.remember-key=test-remember-key-at-least-32-characters"
})
@AutoConfigureMockMvc
class AuthControllerTest {
    @Autowired MockMvc mockMvc;

    @Test
    void protectedApiRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/jobs"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40002));
    }

    @Test
    void csrfRejectsUnsafeRequestWithoutToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test-admin","password":"test-password","rememberMe":false}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40001));
    }
}
```

- [ ] **Step 2: Verify tests fail before Spring Security exists**

Run: `cd backend && mvn -q -Dtest=AuthControllerTest test`

Expected: compilation failure because the test class or security behavior is not implemented; it must not pass accidentally.

- [ ] **Step 3: Add Spring Security dependencies**

Add these dependencies without altering the existing Spring AI version management:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-test</artifactId>
    <scope>test</scope>
</dependency>
```

- [ ] **Step 4: Add validated authentication configuration**

`AuthProperties` must bind `miaopin.auth`, validate non-blank secrets, require remember duration >= 3600 seconds, and override `toString()` so secrets can never be printed:

```java
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "miaopin.auth")
public class AuthProperties {
    @NotBlank private String username;
    @NotBlank private String password;
    @NotBlank private String displayName = "个人管理员";
    @NotBlank private String rememberKey;
    @Min(3600) private int rememberSeconds = 604800;

    @Override
    public String toString() {
        return "AuthProperties{username='" + username + "', displayName='" + displayName
                + "', rememberSeconds=" + rememberSeconds + "}";
    }
}
```

Enable it alongside `AiProperties`:

```java
@EnableConfigurationProperties({AiProperties.class, AuthProperties.class})
```

- [ ] **Step 5: Configure local and production properties**

Add under the existing `miaopin` block in `application.yml`:

```yaml
  auth:
    username: ${MIAOPIN_ADMIN_USERNAME:admin}
    password: ${MIAOPIN_ADMIN_PASSWORD:miaopin-local-123}
    display-name: ${MIAOPIN_ADMIN_DISPLAY_NAME:个人管理员}
    remember-key: ${MIAOPIN_AUTH_REMEMBER_KEY:miaopin-local-remember-key-change-before-deploy}
    remember-seconds: ${MIAOPIN_AUTH_REMEMBER_SECONDS:604800}
```

Add Session cookie defaults:

```yaml
server:
  servlet:
    session:
      cookie:
        http-only: true
        same-site: lax
```

Override in `application-prod.yml` without secret defaults:

```yaml
server:
  servlet:
    session:
      cookie:
        secure: true

miaopin:
  auth:
    username: ${MIAOPIN_ADMIN_USERNAME}
    password: ${MIAOPIN_ADMIN_PASSWORD}
    display-name: ${MIAOPIN_ADMIN_DISPLAY_NAME:个人管理员}
    remember-key: ${MIAOPIN_AUTH_REMEMBER_KEY}
    remember-seconds: ${MIAOPIN_AUTH_REMEMBER_SECONDS:604800}
```

- [ ] **Step 6: Add remember-me service for JSON login**

Expose one explicit issuance method while retaining Spring Security automatic cookie login and logout support:

```java
public final class PersonalRememberMeServices extends TokenBasedRememberMeServices {
    public static final String COOKIE_NAME = "miaopin-remember";

    public PersonalRememberMeServices(String key, UserDetailsService userDetailsService,
                                      int validitySeconds) {
        super(key, userDetailsService, RememberMeTokenAlgorithm.SHA256);
        setMatchingAlgorithm(RememberMeTokenAlgorithm.SHA256);
        setCookieName(COOKIE_NAME);
        setTokenValiditySeconds(validitySeconds);
        setUseSecureCookie(null);
    }

    public void remember(HttpServletRequest request, HttpServletResponse response,
                         Authentication authentication) {
        onLoginSuccess(request, response, authentication);
    }
}
```

- [ ] **Step 7: Configure the security filter chain**

`SecurityConfig` must create an in-memory BCrypt user, cookie CSRF repository (`XSRF-TOKEN` / `X-XSRF-TOKEN`), JSON entry point/denied handler, remember-me integration, same-origin H2 frames, and these authorization rules:

```java
http
    .cors(Customizer.withDefaults())
    .csrf(csrf -> csrf
            .csrfTokenRepository(csrfTokenRepository)
            .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
            .ignoringRequestMatchers("/h2-console/**"))
    .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/v1/auth/login", "/api/v1/auth/me",
                    "/api/v1/health", "/actuator/health",
                    "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",
                    "/h2-console/**").permitAll()
            .requestMatchers("/api/v1/**").authenticated()
            .anyRequest().permitAll())
    .exceptionHandling(errors -> errors
            .authenticationEntryPoint((request, response, exception) ->
                    writeError(response, HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED))
            .accessDeniedHandler((request, response, exception) ->
                    writeError(response, HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN)))
    .rememberMe(remember -> remember.rememberMeServices(rememberMeServices))
    .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
    .formLogin(AbstractHttpConfigurer::disable)
    .httpBasic(AbstractHttpConfigurer::disable)
    .logout(AbstractHttpConfigurer::disable);
```

`writeError` must set status, UTF-8 JSON content type and serialize `R.fail(errorCode)` with the application `ObjectMapper`.

- [ ] **Step 8: Run the boundary tests**

Run: `cd backend && mvn -q -Dtest=AuthControllerTest test`

Expected: `protectedApiRequiresAuthentication` and `csrfRejectsUnsafeRequestWithoutToken` pass; no HTML error body is returned.

---

### Task 2: Authentication API and session lifecycle

**Files:**
- Create: `backend/src/main/java/com/miaopin/modules/auth/dto/LoginRequest.java`
- Create: `backend/src/main/java/com/miaopin/modules/auth/dto/AuthUserResponse.java`
- Create: `backend/src/main/java/com/miaopin/modules/auth/controller/AuthController.java`
- Modify: `backend/src/test/java/com/miaopin/modules/auth/AuthControllerTest.java`

**Interfaces:**
- Consumes: `AuthenticationManager`, `SecurityContextRepository`, `PersonalRememberMeServices`, `CsrfTokenRepository`, `AuthProperties`.
- Produces: `POST /api/v1/auth/login`, `GET /api/v1/auth/me`, `POST /api/v1/auth/logout`.

- [ ] **Step 1: Add failing API lifecycle tests**

Add tests for wrong credentials, login, current user, protected access, remember cookie, logout, and CSRF:

```java
@Test
void rejectsWrongCredentialsWithoutAccountEnumeration() throws Exception {
    mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"username":"test-admin","password":"wrong","rememberMe":false}
                            """))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value(40002))
            .andExpect(jsonPath("$.message").value("账号或密码不正确"));
}

@Test
void loginRestoresCurrentUserAndProtectedApi() throws Exception {
    MvcResult login = login(false);
    MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
    assertThat(session).isNotNull();

    mockMvc.perform(get("/api/v1/auth/me").session(session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.username").value("test-admin"))
            .andExpect(jsonPath("$.data.displayName").value("测试管理员"))
            .andExpect(jsonPath("$.data.role").value("ADMIN"));

    mockMvc.perform(get("/api/v1/jobs").session(session))
            .andExpect(status().isOk());
}

@Test
void rememberMeIssuesDedicatedCookie() throws Exception {
    mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"username":"test-admin","password":"test-password","rememberMe":true}
                            """))
            .andExpect(status().isOk())
            .andExpect(cookie().exists(PersonalRememberMeServices.COOKIE_NAME));
}

@Test
void logoutRequiresCsrfAndInvalidatesSession() throws Exception {
    MvcResult login = login(false);
    MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);

    mockMvc.perform(post("/api/v1/auth/logout").session(session))
            .andExpect(status().isForbidden());
    mockMvc.perform(post("/api/v1/auth/logout").session(session).with(csrf()))
            .andExpect(status().isOk());
    mockMvc.perform(get("/api/v1/jobs").session(session))
            .andExpect(status().isUnauthorized());
}

private MvcResult login(boolean rememberMe) throws Exception {
    return mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"username":"test-admin","password":"test-password","rememberMe":%s}
                            """.formatted(rememberMe)))
            .andExpect(status().isOk())
            .andReturn();
}
```

- [ ] **Step 2: Verify lifecycle tests fail**

Run: `cd backend && mvn -q -Dtest=AuthControllerTest test`

Expected: 404 or compilation failures for missing DTO/controller.

- [ ] **Step 3: Add request and response DTOs**

```java
public record LoginRequest(
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Size(max = 200) String password,
        boolean rememberMe
) {}

public record AuthUserResponse(
        String id,
        String username,
        String displayName,
        String role
) {}
```

- [ ] **Step 4: Implement login, me and logout**

The controller must:

1. Authenticate using `UsernamePasswordAuthenticationToken.unauthenticated`.
2. Convert all `AuthenticationException` failures to `BizException(ErrorCode.UNAUTHORIZED, "账号或密码不正确")`.
3. Save the successful `SecurityContext` through `SecurityContextRepository`.
4. Issue remember-me only when requested.
5. Force `csrfToken.getToken()` in `/me` before checking authentication so anonymous callers still receive the CSRF cookie.
6. In logout, call remember-me logout, `SecurityContextLogoutHandler`, and `csrfTokenRepository.saveToken(null, request, response)`.

Core implementation:

```java
Authentication authentication = authenticationManager.authenticate(
        UsernamePasswordAuthenticationToken.unauthenticated(
                request.username().trim(), request.password()));
SecurityContext context = SecurityContextHolder.createEmptyContext();
context.setAuthentication(authentication);
SecurityContextHolder.setContext(context);
securityContextRepository.saveContext(context, servletRequest, servletResponse);
if (request.rememberMe()) {
    rememberMeServices.remember(servletRequest, servletResponse, authentication);
}
return R.ok(toResponse(authentication));
```

Map the response to fixed id `personal-admin`, `authentication.getName()`, configured display name, and role `ADMIN`.

- [ ] **Step 5: Run backend tests**

Run: `cd backend && mvn -q -Dtest=AuthControllerTest test`

Expected: all authentication tests pass.

Run: `cd backend && mvn -q test`

Expected: full backend suite passes with no regression.

---

### Task 3: Frontend authentication state and route protection

**Files:**
- Create: `frontend/src/types/auth.ts`
- Create: `frontend/src/api/authApi.ts`
- Create: `frontend/src/stores/authStore.ts`
- Create: `frontend/src/components/auth/ProtectedRoute.tsx`
- Modify: `frontend/src/api/client.ts`
- Modify: `frontend/src/routes/index.tsx`

**Interfaces:**
- Produces: `AuthUser`, `LoginRequest`, `useAuthStore`, `AUTH_UNAUTHORIZED_EVENT`, `ProtectedRoute`.
- Consumes: backend `/auth/login`, `/auth/me`, `/auth/logout` endpoints.

- [ ] **Step 1: Add strict authentication types and API wrapper**

```ts
export interface AuthUser {
  id: string;
  username: string;
  displayName: string;
  role: 'ADMIN';
}

export interface LoginRequest {
  username: string;
  password: string;
  rememberMe: boolean;
}
```

```ts
export const getCurrentUser = () => get<AuthUser>('/auth/me');
export const login = (body: LoginRequest) => post<AuthUser, LoginRequest>('/auth/login', body);
export const logout = () => post<void>('/auth/logout');
```

- [ ] **Step 2: Configure Axios Cookie, CSRF and 401 signaling**

Add to `axios.create`:

```ts
withCredentials: true,
withXSRFToken: true,
xsrfCookieName: 'XSRF-TOKEN',
xsrfHeaderName: 'X-XSRF-TOKEN',
```

Export `AUTH_UNAUTHORIZED_EVENT = 'miaopin:unauthorized'`. In the error interceptor:

- suppress global toast for `/auth/me` and `/auth/login`;
- dispatch the event for error code `40002` on non-auth business requests;
- retain existing toasts for other errors.

```ts
const requestUrl = err.config?.url ?? '';
const isAuthRequest = requestUrl.includes('/auth/login') || requestUrl.includes('/auth/me');
if (code === ApiErrorCode.UNAUTHORIZED && !isAuthRequest) {
  window.dispatchEvent(new Event(AUTH_UNAUTHORIZED_EVENT));
}
if (!isAuthRequest && code !== ApiErrorCode.NOT_FOUND) {
  message.error(msg);
}
```

- [ ] **Step 3: Implement the Zustand authentication state machine**

Use status values `idle | loading | authenticated | anonymous | error`. Required actions:

```ts
interface AuthState {
  user: AuthUser | null;
  status: AuthStatus;
  hydrate: () => Promise<void>;
  signIn: (request: LoginRequest) => Promise<AuthUser>;
  signOut: () => Promise<void>;
  markAnonymous: () => void;
}
```

`hydrate` maps only `ApiError` with `code === 40002` to `anonymous`; network/server errors map to `error`. `signOut` clears state in `finally`.

- [ ] **Step 4: Implement `ProtectedRoute`**

On `idle`, call `hydrate`. Subscribe to `AUTH_UNAUTHORIZED_EVENT` and call `markAnonymous`. Render:

```tsx
if (status === 'idle' || status === 'loading') {
  return <LoadingState fullscreen tip="正在确认登录状态…" />;
}
if (status === 'error') {
  return <ErrorState title="暂时无法确认登录状态" onRetry={() => void hydrate()} />;
}
if (status === 'anonymous') {
  const from = `${location.pathname}${location.search}${location.hash}`;
  return <Navigate to="/login" replace state={{ from }} />;
}
return <Outlet />;
```

- [ ] **Step 5: Wire protected routes**

Add public `/login`, then wrap the existing `/app` route with an outlet guard:

```tsx
<Route path="/login" element={<LoginPage />} />
<Route element={<ProtectedRoute />}>
  <Route path="/app" element={<AppLayout />}>
    <Route index element={<Navigate to="/app/dashboard" replace />} />
    <Route path="dashboard" element={<DashboardPage />} />
    <Route path="jobs" element={<JobManagementPage />} />
    <Route path="jobs/create-ai" element={<JobAiCreatePage />} />
    <Route path="candidates" element={<CandidateManagementPage />} />
    <Route path="interviews" element={<InterviewManagementPage />} />
    <Route path="talent-pool" element={<TalentPoolPage />} />
    <Route path="help" element={<HelpCenterPage />} />
  </Route>
</Route>
```

- [ ] **Step 6: Typecheck the authentication foundation**

Run: `cd frontend && npm run typecheck`

Expected: PASS with no TypeScript diagnostics.

---

### Task 4: Login page, landing entry and user menu

**Files:**
- Create: `frontend/src/pages/LoginPage/index.tsx`
- Create: `frontend/src/pages/LoginPage/LoginPage.module.css`
- Modify: `frontend/src/pages/LandingPage.tsx`
- Modify: `frontend/src/components/layout/TopHeader.tsx`
- Modify: `frontend/src/components/layout/TopHeader.module.css`

**Interfaces:**
- Consumes: `useAuthStore.signIn`, `useAuthStore.signOut`, `AuthUser`, router state `{ from?: string }`.
- Produces: responsive `/login` UI and real user/logout interaction.

- [ ] **Step 1: Build the login form behavior**

Use Ant Design `Form`, `Input`, `Checkbox`, `Button`, icons and an inline error alert. On mount, call `hydrate` when status is `idle`; redirect authenticated users to a validated target where only paths beginning `/app/` are allowed.

```tsx
interface LoginValues {
  username: string;
  password: string;
  rememberMe: boolean;
}

function safeReturnPath(value: unknown): string {
  return typeof value === 'string' && value.startsWith('/app/')
    ? value
    : '/app/dashboard';
}

const onFinish = async (values: LoginValues) => {
  setSubmitError(null);
  setSubmitting(true);
  try {
    await signIn(values);
    navigate(returnPath, { replace: true });
  } catch (error) {
    setSubmitError(error instanceof ApiError && error.code === 40002
      ? '账号或密码不正确'
      : '登录服务暂时不可用，请稍后重试');
  } finally {
    setSubmitting(false);
  }
};
```

The visible form contains only username, password, remember-me and submit. It must not display fake registration or forgot-password links.

- [ ] **Step 2: Implement the responsive visual layout**

CSS module requirements:

- full viewport warm white/green atmospheric background;
- max-width 1180px two-column shell on desktop;
- brand story panel with three compact capability rows;
- 440px white form card, 24px radius, soft shadow;
- 48px controls and clear focus state;
- below 860px, hide long brand copy and use a centered one-column card;
- below 480px, remove outer shadow/border and use 20px horizontal padding;
- no dark-tech theme, excessive gradients or stock imagery.

- [ ] **Step 3: Connect Landing Page entry buttons**

Change both actionable entry points without changing layout:

```tsx
<button className={styles.loginBtn} onClick={() => navigate('/login')}>登录</button>
<button className={styles.ctaPrimary} onClick={() => navigate('/login')}>开启秒聘 …</button>
```

- [ ] **Step 4: Replace static header user with a real dropdown**

Read `user` and `signOut` from the store. Use an accessible button inside Ant Design `Dropdown`, derive a two-character avatar label from `displayName`, show role label “个人管理员”, and add one destructive menu item:

```tsx
const menuItems: MenuProps['items'] = [{
  key: 'logout',
  danger: true,
  icon: <LogoutOutlined />,
  label: '退出登录',
  onClick: async () => {
    await signOut();
    navigate('/login', { replace: true });
  },
}];
```

The user trigger must be a borderless `<button type="button">` with keyboard focus styling, not a clickable `<div>`.

- [ ] **Step 5: Verify frontend build**

Run: `cd frontend && npm run typecheck`

Expected: PASS.

Run: `cd frontend && npm run build`

Expected: PASS and `dist/` generated.

---

### Task 5: Documentation and end-to-end verification

**Files:**
- Modify: `README.md`
- Verify: all files from Tasks 1-4

**Interfaces:**
- Produces: reproducible local login instructions and runtime evidence.

- [ ] **Step 1: Document local and production configuration**

Add a “个人版登录” section with:

```text
本地默认账号：admin
本地默认密码：miaopin-local-123

公网或生产部署前必须设置：
MIAOPIN_ADMIN_USERNAME
MIAOPIN_ADMIN_PASSWORD
MIAOPIN_ADMIN_DISPLAY_NAME（可选）
MIAOPIN_AUTH_REMEMBER_KEY（至少使用高熵随机值）
MIAOPIN_AUTH_REMEMBER_SECONDS（可选，默认 604800）
```

State that production uses HTTPS/Secure Cookie and that multi-tenant SaaS is not included.

- [ ] **Step 2: Run complete static verification**

Run: `cd backend && mvn -q test`

Expected: PASS.

Run: `cd frontend && npm run typecheck && npm run build`

Expected: PASS.

- [ ] **Step 3: Start backend with deterministic local settings**

Run:

```bash
cd backend
MIAOPIN_AI_PROVIDER=mock \
MIAOPIN_ADMIN_USERNAME=admin \
MIAOPIN_ADMIN_PASSWORD=miaopin-local-123 \
MIAOPIN_AUTH_REMEMBER_KEY=miaopin-runtime-test-remember-key-32chars \
mvn spring-boot:run
```

Expected: application starts on port 8080 without printing secret values.

- [ ] **Step 4: Verify HTTP auth/CSRF/session lifecycle**

Use a temporary cookie jar. First call `GET /api/v1/auth/me` to receive `XSRF-TOKEN`, URL-decode it, then send `X-XSRF-TOKEN` on login/logout.

Expected sequence:

1. unauthenticated `/api/v1/jobs` returns HTTP 401 and code `40002`;
2. wrong login returns HTTP 401 and message `账号或密码不正确`;
3. correct login returns HTTP 200, `JSESSIONID`, and user `admin`;
4. authenticated `/auth/me` and `/jobs` return HTTP 200;
5. logout without CSRF returns HTTP 403 and code `40001`;
6. logout with CSRF returns HTTP 200;
7. the old session can no longer access `/jobs`.

- [ ] **Step 5: Verify browser flow**

Start frontend with `npm run dev`, then verify at desktop and mobile viewport widths:

- landing login and primary CTA open `/login`;
- direct `/app/jobs` redirects to login and returns to jobs after success;
- refresh preserves Session login;
- remember-me Cookie is created only when checked;
- wrong password remains inline without duplicate global toast;
- top header displays configured user and logout works;
- browser back after logout cannot reveal protected content.

- [ ] **Step 6: Review final diff without committing user work**

Run: `git diff --check` and `git status --short`.

Expected: no whitespace errors; pre-existing user changes remain present and unstaged. Do not create an implementation commit because `backend/pom.xml` already contains unrelated user edits in the shared dirty checkout.
