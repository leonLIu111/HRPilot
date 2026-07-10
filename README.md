# AI秒聘 全栈 MVP

> 状态：**Phase 0 — 骨架已就绪**
> 计划文档：[`PLAN_v1.1.md`](./PLAN_v1.1.md) · PRD：[`ai_miaopin_prd_from_video.md`](./ai_miaopin_prd_from_video.md)

## 技术栈

| 层 | 选型 |
|---|---|
| 后端 | Java 17 + Spring Boot 3.3.5 + Maven + Spring Data JPA + H2 (MODE=MySQL) + Lombok + springdoc-openapi |
| 前端 | React 18 + Vite 5 + TypeScript (strict) + Ant Design 5 + React Router 6 + @tanstack/react-query + Zustand + Axios + ECharts + Framer Motion + zod + dayjs |

> PLAN_v1.1 选定 Java 21；本机本阶段使用 Java 17（Spring Boot 3.3 仍支持），见 `PLAN_v1.1.md §14.3` 待确认 #A。

## 目录

```
.
├── PLAN_v1.1.md          # 当前生效的开发计划
├── PLAN.md               # v1.0（旧版，仅作背景）
├── ai_miaopin_prd_from_video.md
├── ai_miaopin_claude_prompts_md/   # 历史 phase prompt（仅背景）
├── backend/              # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/miaopin/
│       ├── MiaopinApplication.java
│       ├── common/{api,exception}/      # R/BizException/GlobalExceptionHandler
│       ├── config/                      # Cors/OpenApi/Jackson
│       └── modules/demo/                # DemoController（占位 /api/v1/demo/health）
├── frontend/             # Vite + React 前端
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── src/
│       ├── main.tsx, App.tsx
│       ├── router/
│       ├── layouts/{Public,Console}Layout.tsx
│       ├── pages/{landing,dashboard}/
│       ├── services/http.ts             # Axios 封装 + ApiEnvelope 类型
│       └── styles/                      # reset.css / tokens.css（Phase 3 由 design-system 接管）
└── start.sh              # 一键启双端
```

## 一键启动

```bash
./start.sh
```

分别启动：

```bash
# 后端
cd backend && mvn spring-boot:run

# 前端
cd frontend && npm run dev
```

## 关键 URL

| URL | 说明 |
|---|---|
| http://localhost:5173 | 前端 Vite dev |
| http://localhost:5173/login | 个人版管理员登录 |
| http://localhost:5173/app/dashboard | Dashboard 占位页（调 `/api/v1/demo/health`） |
| http://localhost:8080/api/v1/demo/health | 后端占位健康检查（返回 R 信封） |
| http://localhost:8080/actuator/health | Spring Boot Actuator |
| http://localhost:8080/swagger-ui.html | OpenAPI UI |
| http://localhost:8080/v3/api-docs | OpenAPI JSON |
| http://localhost:8080/h2-console | H2 控制台（dev only） |

## 个人版登录

当前版本提供单管理员真实登录，使用服务端 Session、HttpOnly Cookie、CSRF 防护和可选的 7 天 remember-me Cookie。`/app/*` 页面与 `/api/v1/**` 业务接口都需要登录；暂不包含企业租户、成员管理、注册、找回密码和复杂角色权限。

本地开发默认凭证：

```text
账号：admin
密码：miaopin-local-123
```

公网或生产部署前必须通过环境变量替换默认值：

```bash
export MIAOPIN_ADMIN_USERNAME='your-admin-name'
export MIAOPIN_ADMIN_PASSWORD='use-a-strong-password'
export MIAOPIN_ADMIN_DISPLAY_NAME='个人管理员' # 可选
export MIAOPIN_AUTH_REMEMBER_KEY='use-a-long-random-signing-key'
export MIAOPIN_AUTH_REMEMBER_SECONDS='604800'   # 可选，默认 7 天
```

生产 profile 会强制使用 Secure Cookie，因此部署入口需要 HTTPS。管理员密码和 remember-me 签名密钥不得提交到仓库。

## 验证

```bash
# 后端
cd backend
mvn clean package           # 编译 + 打包
mvn test                    # 单元测试（contextLoads）
java -jar target/miaopin-backend.jar
# 另一终端：
curl http://localhost:8080/api/v1/demo/health
curl http://localhost:8080/actuator/health

# 前端
cd frontend
npm install
npm run typecheck           # tsc -b --noEmit
npm run build               # 生产构建
npm run dev                 # dev server
```

## API 协议

统一响应信封（`R<T>`）：

```json
{
  "code": 0,
  "message": "ok",
  "data": { "status": "UP", "phase": "0-skeleton", "timestamp": "..." },
  "traceId": "..."
}
```

- 强制前缀 `/api/v1`（前端 axios `baseURL: '/api/v1'`）
- 前端通过 Vite proxy 把 `/api` 转发到 `http://localhost:8080`

## 下一阶段

按 `PLAN_v1.1.md §12` 推进：

- **Phase 1**：后端基础框架完善（PageR、enum 类补全、OpenAPI tag 分组）
- **Phase 2A**：枚举 + Entity + schema.sql + data.sql（H2 MODE=MySQL 自动建表）
- **Phase 2B**：Job 基础 API（CRUD / 筛选 / 分页 / 软删）
- **Phase 2C**：Candidate + Dashboard 基础 API
- **Phase 3**：前端 Design System 完整落地（tokens / antd-theme / 6 个公共组件）+ Landing Page 黑绿科技首屏

## 已知偏差（待确认）

- **Java 版本**：PLAN 写 21，本机 17，Phase 0 用 17 通过；P1 阶段确认是否升级 21。
- **maven 编译警告**：`HHH90000025 H2Dialect 不需显式指定`；Phase 2A 移除显式 dialect 即可。
- **spring.jpa.open-in-view**：默认 true；Phase 1 显式 `false`。
