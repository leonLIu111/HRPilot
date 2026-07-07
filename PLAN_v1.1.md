# AI秒聘 全栈开发 Plan v1.1.1

> 状态：Phase 0 即将开始
> 技术栈：Java 21 + Spring Boot 3.3 + Spring Data JPA + H2/MySQL / React 18 + Vite + TypeScript + Ant Design 5
> 单一原则：单体全栈 MVP，可启动可回滚；AI、简历解析、第三方同步全部先 Mock。
> 当前生效：本文件 `PLAN_v1.1.md`（v1.1.1 精修）。
> 变更摘要：见附录 C（v1.0 → v1.1.0 → v1.1.1）。

---

## 0. 阅读路径

- PRD：`ai_miaopin_prd_from_video.md`
- 旧版 Phase Prompt：`ai_miaopin_claude_prompts_md/0X_phase_*.md`（仅作背景）
- v1.0：`PLAN.md`
- v1.1.0：`PLAN_v1.1.md`（上一版）
- v1.1.1：`PLAN_v1.1.md`（本文件，**当前生效**）

---

## 1. PRD 理解摘要

AI秒聘 是面向招聘团队的「AI 招聘管理系统」，不是 ATS，也不是简历库，而是把以下链路串成一套工作流：

```
岗位创建 → AI 标签推理 → AI 生成 JD → 候选人导入 → AI 评估报告
→ 面试管理 → 人才池沉淀 → 招聘看板
```

视频里拆出 12 个核心页面：官网首页、数据中心、岗位管理、AI 创建岗位三步、候选人管理、简历导入、AI 评估报告、面试管理、人才池等。视觉风格：白底后台 + 鼠尾草绿点缀 + 圆角卡片 + 柔和阴影 + 大面积留白；Landing Page 使用黑绿科技背景。

关键流程三条：

1. **AI 创建岗位**：自然语言 → AI 标签（技能 / 经验 / 通用能力 三组）→ AI 自动填充结构化字段 → 生成职责 + 任职资格 → 保存。
2. **简历评估**：上传 PDF/DOCX → mock 解析 → AI 评分 / 等级 / 风险 / 雷达 → 生成报告号 → 入候选人 / 人才池。
3. **数据回流**：岗位新增、候选人入库、面试状态变化 → 数据中心指标更新。

PRD 中标注「待确认」的字段（Offer 口径、完成率口径、统招 / 编招字段名等）在 Plan 中先以 PRD 当前表述落地，第 14 章列出「待产品确认」清单，本轮不阻塞开发。

---

## 2. MVP 边界

### P0｜必做（必须演示完整）

- 官网首页 + 高颜值设计 token（Phase 3 落地）。
- 后台 Layout：左侧导航 + 顶部 + 用户卡。
- 数据中心：6 张 KPI 卡 + 折线 + 饼图 + 漏斗 + 部门进度条。
- 岗位管理：筛选 / CRUD / 批量 / 状态修改 / 表头配置 / 分页。
- AI 创建岗位三步流程：自然语言 → 标签分组 → 表单 + JD。
- 候选人管理：筛选 / CRUD / 批量 AI 评估 / 批量删除 / 导入 / 表头配置。
- 简历导入：拖拽 PDF/DOCX + 批量执行 Mock AI 评估。
- AI 评估报告：评分 / 等级 / 结论 / 匹配度 / 风险 / 雷达 / 匹配分析。
- 面试管理：CRUD / 状态流转 / 轮次 / Offer + 入职。
- 人才池：CRUD / 移入移出。
- 全局：表头配置、筛选、分页、查询、重置、空 / 加载 / 错误三态。
- **全链路演示**：从 Landing 到 Dashboard 数据回流的 60s 完整 demo。

### P1｜第二阶段

- 真实 AI 接入（替换 Mock，接口形态不变）。
- 真实简历解析（Apache PDFBox + Tika）。
- AI 报告 PDF 下载 / 分享链接（短 token）。
- Dashboard 真实 SQL 聚合（基于 §10 固定口径）。
- 批量 AI 评估 + 进度条。
- 日志 / 异常监控 / 接口审计。
- 登录权限（管理员 / HR / 面试官 / 只读）。

### 暂不做（明确排除）

- 第三方招聘平台（Boss 直聘 / 智联 / 猎聘）真实同步。
- 浏览器插件。
- 多租户。
- Excel 导出 / 邮件通知。
- 完整 i18n 文案（仅前台支持切换占位）。
- **微服务 / Docker / K8s / 消息队列 / 监控告警**。
- **真实支付 / 商业化**。
- **生产级安全体系（审计日志、密钥管理、防 SQL 注入的纵深防御）**。
- 复杂角色权限矩阵。

---

## 3. 技术栈最终选择

> 收口原则：MVP 阶段只选一种；如出现并列，强制收敛到第一行。

### 3.1 后端技术栈（最终收口）

| 类目 | 选定 | 备选 | 决策理由 |
|---|---|---|---|
| **语言** | **Java 21** LTS | Java 17 LTS | Spring Boot 3.3 官方推荐 21；21 虚拟线程（GA）在 Mock AI 阻塞调用场景更省线程；新项目无历史包袱；本机需安装 JDK 21 |
| 框架 | Spring Boot 3.3.x | 3.2.x | 当前稳定线；3.4 升级放到 P1 |
| 构建 | Maven 3.9.x | Gradle | 单模块无需 Gradle 灵活度 |
| **ORM** | **Spring Data JPA** | MyBatis Plus | MVP 表少 + Entity 即表省 mapper；切 MySQL 仅一行 dialect；复杂 SQL 用 `@Query(nativeQuery=true)`；**显式不选 MyBatis Plus** |
| **DB dev** | **H2 file `MODE=MySQL`** | MySQL 8 | 零依赖启动；schema 与 MySQL 8 兼容 |
| DB prod | MySQL 8（预留） | – | 切 profile 即可 |
| **Lombok** | **启用** | 不启用 | MVP 速度优先；如团队规范禁 Lombok 可在 P1 全量移除 |
| API 文档 | springdoc-openapi 2.x | – | Swagger UI `/swagger-ui` |
| DTO 映射 | 手工 getter/setter | MapStruct | MVP 字段少，MapStruct 引入成本不划算 |
| 测试 | JUnit 5 + MockMvc | Testcontainers | 不引入 Docker 依赖 |

### 3.2 前端技术栈（最终收口）

| 类目 | 选定 | 备选 | 决策理由 |
|---|---|---|---|
| 语言 | TypeScript 5 strict | – | 类型安全 |
| 框架 | React 18 | React 19 | 18 生态成熟，AntD 5 完全支持 |
| 构建 | Vite 5 | Webpack | 启动快 |
| UI 库 | Ant Design 5 | Element Plus / Tailwind | 用户指定；token 全局可控 |
| **ProComponents** | **不使用** | 使用 | ProTable 强绑定 schema，自由度受限；用 AntD `Table` + 自封装 `TableColumnSetting` 替代 |
| 图表 | ECharts 5（echarts-for-react） | Recharts | 漏斗/雷达 ECharts 更稳；AntD 无对位组件 |
| 状态 | Zustand | Redux Toolkit | 数据流简单 |
| 数据缓存 | @tanstack/react-query | SWR | 接口缓存 + 三态统一 |
| HTTP | Axios + 拦截器 | Fetch | 拦截器方便统一 traceId / 错误 |
| 路由 | React Router 6 | TanStack Router | 主流 |
| 校验 | zod | Yup | TS-first |
| 时间 | dayjs | Moment | 体积小 |
| **动效** | **Framer Motion（限定范围）** | 全局动效库 | **仅用于 3 处**：AI 思考蒙层、Step 切换、卡片 hover；其余用 CSS transition |
| i18n | 简单自封装 | i18next | MVP 只需中英切换 |
| 上传 | antd `Upload` | – | 够用 |

### 3.3 不选 X 的最终清单

- 不选 MyBatis Plus → 见 §3.1。
- 不选 Element Plus → 用户已指定 React + AntD。
- 不选 Tailwind → AntD token 全局可控，避免主题冲突。
- 不选 Recharts → ECharts 对漏斗 / 雷达更稳。
- 不选 Redux → 数据流简单，Zustand 足矣。
- 不选 ProComponents → 自由度优先。
- 不选微服务 / Docker / K8s → MVP 阶段单机即可。

---

## 4. 总体架构

### 4.1 后端架构

```
HTTP 请求
   ↓
Controller（REST + @Valid + OpenAPI 注解）
   ↓
Service（业务编排、事务边界、Mock 能力注入）
   ↓
Repository（Spring Data JPA）
   ↓
Entity ↔ H2（dev，MODE=MySQL）/ MySQL 8（prod，一行 dialect 切换）
```

- 统一响应 `R<T> = { code, message, data, traceId }`
- 全局异常处理 `@RestControllerAdvice`，业务异常 `BizException`
- 实体与 DTO 完全分离（请求 `XxxReq` / 响应 `XxxResp`），Repository 只返回 Entity，Service 完成映射。
- 文件存储仅保留 `filePath` + `fileName` + `fileSize`，PDF 文本走 mock；切换到真实解析只换 Service 实现。
- AI 能力抽象为 `AiService` 接口，`MockAiService` 实现先跑通。

### 4.2 前端架构

```
main.tsx → App.tsx
   ├── /            → PublicLayout → LandingPage
   └── /app/*       → ConsoleLayout
         ├── /dashboard        → DashboardPage
         ├── /jobs             → JobListPage
         ├── /jobs/ai-create   → JobAiCreatePage
         ├── /jobs/new         → JobFormPage（手动）
         ├── /candidates       → CandidateListPage（含导入弹窗）
         ├── /reports/:id      → AiReportPage
         ├── /interviews       → InterviewPage
         └── /talent-pool      → TalentPoolPage
```

- Design System：AntD `ConfigProvider` 注入 token（颜色 / 圆角 / 字体 / 阴影 / 间距）。
- 状态：Zustand 维护「当前用户、表头配置、Mock AI 开关」。
- 数据：React Query 做缓存与三态统一。
- 路由守卫：`/app/*` 占位登录（无真实鉴权）。

### 4.3 前后端交互（v1.1.1 强制约束）

- **协议**：REST + JSON；基础路径 **强制 `/api/v1`**，禁止裸 `/api/...` 或裸路径。
- **AI 命名空间**：`/api/v1/ai/jobs/*` 与 `/api/v1/ai/reports/*`。
- **候选人评估**：`/api/v1/candidates/{id}/evaluation`（v1.0 是 `/start-evaluation`，v1.1 收敛为单数名词 `/evaluation`）。
- **统一信封**：`{ code:0, message:"ok", data:..., traceId }`。
- **列表分页**：`{ list, total, page, pageSize }`。
- **时间**：ISO-8601；Jackson `JavaTimeModule`。
- **CORS**：dev 默认 `http://localhost:5173`。

### 4.4 AI Mock 策略

- `AiService` 接口定义 4 个方法：
  - `analyzeJobDescription(text)` → `JobAiDraft`
  - `generateTags(text)` → `TagsByGroup`
  - `fillJobForm(text, tags)` → `JobAiDraft`
  - `evaluateCandidate(candidateId, jobId)` → `AiEvaluationReport`
- `MockAiService` 使用关键词词典 + 模板拼装，固定 seed 保证演示一致。
- 评估分数取 `seedRandom(candidateId ^ jobId)`，确保同一对候选人-岗位分数稳定。
- 简历文本 mock：`resume_file.parsed_text` 注入 5 份示例，覆盖 HRBP / 跨境电商 / 前端 / 数据 / 产品。

---

## 5. 后端目录结构

```
backend/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/miaopin/
    │   │   ├── MiaopinApplication.java
    │   │   ├── common/
    │   │   │   ├── api/{R.java, PageR.java, ApiError.java}
    │   │   │   ├── exception/{BizException.java, GlobalExceptionHandler.java}
    │   │   │   ├── enums/         # 见 §7
    │   │   │   │   ├── JobStatusEnum.java
    │   │   │   │   ├── RecruitTypeEnum.java
    │   │   │   │   ├── WorkTypeEnum.java
    │   │   │   │   ├── JobAiTagGroupEnum.java
    │   │   │   │   ├── JobAiTagSourceEnum.java
    │   │   │   │   ├── CandidateInterviewStatusEnum.java
    │   │   │   │   ├── AiReportStatusEnum.java
    │   │   │   │   ├── AiGradeEnum.java
    │   │   │   │   ├── AiConclusionEnum.java
    │   │   │   │   ├── RiskLevelEnum.java
    │   │   │   │   ├── PoolStatusEnum.java
    │   │   │   │   ├── InterviewStatusEnum.java
    │   │   │   │   ├── EntryStatusEnum.java
    │   │   │   │   └── CandidateSourceEnum.java
    │   │   │   └── util/IdGenerator.java
    │   │   ├── config/{CorsConfig.java, OpenApiConfig.java, JacksonConfig.java}
    │   │   ├── ai/{AiService.java, MockAiService.java, AiMockSeed.java, dto/JobAiDraft.java}
    │   │   └── modules/
    │   │       ├── dashboard/{controller, service, dto}
    │   │       ├── job/{controller, service, service/impl, repository, entity, dto}
    │   │       ├── candidate/{controller, service, service/impl, repository, entity, dto}
    │   │       ├── resume/{controller, service, repository, entity, dto}
    │   │       ├── aireport/{controller, service, repository, entity, dto}
    │   │       ├── interview/{controller, service, repository, entity, dto}
    │   │       └── talentpool/{controller, service, repository, entity, dto}
    │   └── resources/
    │       ├── application.yml
    │       ├── application-dev.yml
    │       ├── application-prod.yml
    │       └── db/{schema.sql, data.sql}
    └── test/java/com/miaopin/modules/...
```

---

## 6. 前端目录结构

```
frontend/
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
├── README.md
└── src/
    ├── main.tsx
    ├── App.tsx
    ├── styles/{reset.css, tokens.css, fonts.css}
    ├── design-system/                        # Phase 3 强制落地
    │   ├── tokens.ts          # 与 tokens.css 同源，TS 侧常量
    │   ├── antd-theme.ts
    │   ├── components/{SectionCard.tsx, KpiCard.tsx, EmptyState.tsx, StepShell.tsx, AiThinkingOverlay.tsx, TableColumnSetting.tsx}
    │   ├── icons/index.tsx    # 自绘 SVG 图标库，不使用 emoji
    │   └── motion/variants.ts # Framer Motion 预设变体（仅 3 处使用）
    ├── router/index.tsx
    ├── layouts/{PublicLayout.tsx, ConsoleLayout.tsx}
    ├── pages/
    │   ├── landing/LandingPage.tsx
    │   ├── dashboard/DashboardPage.tsx
    │   ├── job/{JobListPage.tsx, JobAiCreatePage.tsx, JobFormPage.tsx}
    │   ├── candidate/{CandidateListPage.tsx, ResumeImportDialog.tsx, CandidateAssignJobDialog.tsx}
    │   ├── report/AiReportPage.tsx
    │   ├── interview/InterviewPage.tsx
    │   └── talentpool/TalentPoolPage.tsx
    ├── components/
    │   ├── TagGroupSelector.tsx
    │   ├── CustomTagDialog.tsx
    │   ├── JobFormFields.tsx
    │   └── ReportRadarChart.tsx
    ├── i18n/{zh.ts, en.ts, useLocale.ts}
    ├── enums/{map.ts, types.ts}  # English code → Chinese label 映射（§7 同源）
    ├── services/
    │   ├── http.ts
    │   └── api/{dashboard.ts, job.ts, candidate.ts, resume.ts, ai.ts, interview.ts, talentPool.ts}
    ├── stores/{useUserStore.ts, useTableConfigStore.ts}
    ├── types/{domain.ts}
    ├── mocks/{mockResumeTexts.ts, mockAiEngine.ts}
    └── utils/{format.ts, traceId.ts}
```

> **v1.1 强化**：`design-system/` 与 `enums/` 是强制模块，Phase 3 落地，Phase 11 只做精修。

---

## 7. 枚举与状态模型（独立章节）

> **强制约束**：
> 1. DB 与 API 一律用 `code` 列（英文大写下划线）；
> 2. 中文 `label` 只在两层使用：Java 端 enum 内部 + 前端 `enums/map.ts`；
> 3. i18n 文案可继续覆盖 label。
> 4. **新增列 `适用模块` 与 `是否入库`**，方便代码定位与 schema 对齐。

### 7.1 岗位相关枚举

| 枚举名 | code（DB / API） | label（中文） | 适用模块 | 是否入库 |
|---|---|---|---|---|
| `JobStatusEnum` | `DRAFT` | 草稿 | 岗位 | 是（`miaopin_job.status`） |
| `JobStatusEnum` | `IN_PROGRESS` | 进行中 | 岗位 | 是 |
| `JobStatusEnum` | `PAUSED` | 暂停 | 岗位 | 是 |
| `JobStatusEnum` | `CLOSED` | 已关闭 | 岗位 | 是 |
| `JobStatusEnum` | `FINISHED` | 已完成 | 岗位 | 是 |
| `RecruitTypeEnum` | `SOCIAL_RECRUITMENT` | 社招 | 岗位 | 是（`miaopin_job.recruit_type`） |
| `RecruitTypeEnum` | `CAMPUS_RECRUITMENT` | 校招 | 岗位 | 是 |
| `RecruitTypeEnum` | `REFERRAL` | 内推 | 岗位 | 是 |
| `RecruitTypeEnum` | `OUTSOURCING` | 外包 | 岗位 | 是 |
| `RecruitTypeEnum` | `INTERNSHIP` | 实习 | 岗位 | 是 |
| `WorkTypeEnum` | `FULL_TIME` | 全职 | 岗位 | 是（`miaopin_job.work_type`） |
| `WorkTypeEnum` | `PART_TIME` | 兼职 | 岗位 | 是 |
| `WorkTypeEnum` | `INTERNSHIP` | 实习 | 岗位 | 是 |
| `JobAiTagGroupEnum` | `SKILL` | 技能 | 岗位标签 | 是（`miaopin_job_ai_tag.group_type`） |
| `JobAiTagGroupEnum` | `EXPERIENCE` | 经验 | 岗位标签 | 是 |
| `JobAiTagGroupEnum` | `GENERAL` | 通用能力 | 岗位标签 | 是 |
| `JobAiTagSourceEnum` | `AI` | AI 推理 | 岗位标签 | 是（`miaopin_job_ai_tag.source`） |
| `JobAiTagSourceEnum` | `MANUAL` | 人工选择 | 岗位标签 | 是 |
| `JobAiTagSourceEnum` | `CUSTOM` | 自定义 | 岗位标签 | 是 |

### 7.2 候选人相关枚举

| 枚举名 | code | label | 适用模块 | 是否入库 |
|---|---|---|---|---|
| `CandidateSourceEnum` | `IMPORT` | 手工导入 | 候选人 | 是（`miaopin_candidate.source`） |
| `CandidateSourceEnum` | `BOSS` | Boss 直聘 | 候选人 | 是 |
| `CandidateSourceEnum` | `ZHILIAN` | 智联招聘 | 候选人 | 是 |
| `CandidateSourceEnum` | `LIEPIN` | 猎聘 | 候选人 | 是 |
| `CandidateSourceEnum` | `AI_POOL` | AI 报告入库 | 候选人 | 是 |
| `CandidateInterviewStatusEnum` | `TO_SCREEN` | 待筛选 | 候选人 | 是（`miaopin_candidate.interview_status`） |
| `CandidateInterviewStatusEnum` | `TO_EVALUATE` | 待评估 | 候选人 | 是 |
| `CandidateInterviewStatusEnum` | `EVALUATING` | 评估中 | 候选人 | 是 |
| `CandidateInterviewStatusEnum` | `FIRST_ROUND` | 一面 | 候选人 | 是 |
| `CandidateInterviewStatusEnum` | `SECOND_ROUND` | 二面 | 候选人 | 是 |
| `CandidateInterviewStatusEnum` | `THIRD_ROUND` | 三面 | 候选人 | 是 |
| `CandidateInterviewStatusEnum` | `OFFER` | Offer | 候选人 | 是 |
| `CandidateInterviewStatusEnum` | `ONBOARDED` | 已入职 | 候选人 | 是 |
| `CandidateInterviewStatusEnum` | `REJECTED` | 已淘汰 | 候选人 | 是 |
| `PoolStatusEnum` | `IN_POOL` | 在库 | 候选人 | 是（`miaopin_candidate.pool_status`） |
| `PoolStatusEnum` | `NOT_IN_POOL` | 不在库 | 候选人 | 是 |

### 7.3 AI 评估相关枚举

| 枚举名 | code | label | 适用模块 | 是否入库 |
|---|---|---|---|---|
| `AiReportStatusEnum` | `NOT_EVALUATED` | 未评估 | AI 报告 | 是（`miaopin_ai_evaluation_report.status`） |
| `AiReportStatusEnum` | `EVALUATING` | 评估中 | AI 报告 | 是 |
| `AiReportStatusEnum` | `SUCCESS` | 评估成功 | AI 报告 | 是 |
| `AiReportStatusEnum` | `FAILED` | 评估失败 | AI 报告 | 是 |
| `AiGradeEnum` | `A` | A 强匹配 | AI 报告 | 是（`miaopin_ai_evaluation_report.grade` / `miaopin_candidate.grade`） |
| `AiGradeEnum` | `B` | B 基本匹配 | AI 报告 | 是 |
| `AiGradeEnum` | `C` | C 弱匹配 | AI 报告 | 是 |
| `AiGradeEnum` | `D` | D 明显不匹配 | AI 报告 | 是 |
| `AiConclusionEnum` | `STRONGLY_RECOMMEND` | 强烈推荐 | AI 报告 | 是（`miaopin_ai_evaluation_report.conclusion`） |
| `AiConclusionEnum` | `RECOMMEND` | 建议推进 | AI 报告 | 是 |
| `AiConclusionEnum` | `CAUTIOUS_RECOMMEND` | 谨慎推进 | AI 报告 | 是 |
| `AiConclusionEnum` | `NOT_RECOMMEND_YET` | 暂不建议推进 | AI 报告 | 是 |
| `AiConclusionEnum` | `NOT_RECOMMEND` | 不推荐 | AI 报告 | 是 |
| `RiskLevelEnum` | `LOW` | 低 | AI 报告 | 是（`miaopin_ai_evaluation_report.risk_level`） |
| `RiskLevelEnum` | `LOW_MID` | 中低 | AI 报告 | 是 |
| `RiskLevelEnum` | `MID` | 中 | AI 报告 | 是 |
| `RiskLevelEnum` | `MID_HIGH` | 中高 | AI 报告 | 是 |
| `RiskLevelEnum` | `HIGH` | 高 | AI 报告 | 是 |

### 7.4 面试与入职相关枚举

| 枚举名 | code | label | 适用模块 | 是否入库 |
|---|---|---|---|---|
| `InterviewStatusEnum` | `TO_SCHEDULE` | 待安排 | 面试 | 是（`miaopin_interview.status`） |
| `InterviewStatusEnum` | `IN_PROGRESS` | 进行中 | 面试 | 是 |
| `InterviewStatusEnum` | `DONE` | 已完成 | 面试 | 是 |
| `InterviewStatusEnum` | `REJECTED` | 已淘汰 | 面试 | 是 |
| `EntryStatusEnum` | `NOT_OFFERED` | 未 Offer | 面试 / 入职 | 是（`miaopin_interview.entry_status`） |
| `EntryStatusEnum` | `OFFERED` | 已 Offer | 面试 / 入职 | 是 |
| `EntryStatusEnum` | `PENDING_JOIN` | 待入职 | 面试 / 入职 | 是 |
| `EntryStatusEnum` | `ONBOARDED` | 已入职 | 面试 / 入职 | 是 |
| `EntryStatusEnum` | `GAVE_UP` | 放弃入职 | 面试 / 入职 | 是 |

> **关键提示**：
> - `CandidateInterviewStatusEnum.OFFER` 用于候选人主状态的「流程阶段」；
> - `InterviewStatusEnum.DONE` + `EntryStatusEnum.OFFERED` 组合表示「面试已完成 + Offer 已发」；
> - Dashboard 真实 SQL 永远只认 code，不认 label。

### 7.5 Java / TypeScript 模板

Java 模板（所有枚举必须支持 `of(code)` / `getCode()` / `getLabel()`）：

```java
public enum JobStatusEnum {
  DRAFT("DRAFT", "草稿"),
  IN_PROGRESS("IN_PROGRESS", "进行中"),
  PAUSED("PAUSED", "暂停"),
  CLOSED("CLOSED", "已关闭"),
  FINISHED("FINISHED", "已完成");

  private final String code;
  private final String label;
  JobStatusEnum(String code, String label) { this.code = code; this.label = label; }

  public static JobStatusEnum of(String code) {
    for (JobStatusEnum v : values()) if (v.code.equals(code)) return v;
    throw new BizException("UNKNOWN_STATUS", "未知状态: " + code);
  }
}
```

TypeScript 模板（`enums/map.ts`，与后端 label 同源）：

```ts
export const JobStatusLabel: Record<string, string> = {
  DRAFT: '草稿',
  IN_PROGRESS: '进行中',
  PAUSED: '暂停',
  CLOSED: '已关闭',
  FINISHED: '已完成',
};
export const labelOf = (code: string | undefined | null) =>
  code == null ? '—' : (JobStatusLabel[code] ?? code);
```

---

## 8. 数据库表设计

> 全部表前缀 `miaopin_`（dev 环境 H2 file MODE=MySQL，prod 直接换 MySQL）。
> **枚举字段一律存储英文 code**（如 `IN_PROGRESS`），中文 label **不进库**、只在前端 i18n 表里映射。
> 所有表统一带 `created_at` / `updated_at` / `is_deleted`，软删统一 `is_deleted = false`。

### 8.1 `miaopin_job` 岗位

| 字段 | 类型 | 是否必填 | 说明 / 示例 |
|---|---|---|---|
| id | BIGINT PK AUTO | Y | |
| name | VARCHAR(100) | Y | 岗位名称 |
| recruit_type | VARCHAR(20) | Y | 见 §7.1 `RecruitTypeEnum` |
| education | VARCHAR(20) | N | 学历 |
| experience | VARCHAR(20) | N | 经验 |
| category | VARCHAR(50) | Y | 岗位类别 |
| salary_min | INT | Y | 薪资下限 K |
| salary_max | INT | Y | 薪资上限 K |
| salary_months | VARCHAR(20) | N | 薪资结构 |
| reason | VARCHAR(50) | Y | 招聘原因 |
| level | VARCHAR(20) | N | 岗位职级 |
| is_key_position | BOOLEAN | Y | 是否关键岗位 |
| hc_count | INT | Y | HC 人数 |
| priority | VARCHAR(20) | N | 优先级 |
| status | VARCHAR(20) | Y | 见 §7.1 `JobStatusEnum` |
| work_type | VARCHAR(20) | Y | 见 §7.1 `WorkTypeEnum` |
| location | VARCHAR(100) | Y | |
| department | VARCHAR(100) | Y | |
| demand_month | VARCHAR(10) | Y | yyyy-MM |
| direct_leader | VARCHAR(50) | N | |
| recruiter | VARCHAR(50) | N | |
| hrbp_owner | VARCHAR(50) | N | |
| start_date | DATE | Y | |
| latest_arrival_date | DATE | N | |
| actual_finish_date | DATE | N | |
| description | TEXT | Y | 岗位描述 |
| remark | VARCHAR(500) | N | |
| created_at / updated_at | TIMESTAMP | Y | |
| is_deleted | BOOLEAN | Y | 软删 |

### 8.2 `miaopin_job_ai_tag` 岗位 AI 标签

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| job_id | BIGINT FK | Y | |
| group_type | VARCHAR(20) | Y | `SKILL` / `EXPERIENCE` / `GENERAL` |
| tag_name | VARCHAR(50) | Y | |
| source | VARCHAR(20) | Y | `AI` / `MANUAL` / `CUSTOM` |
| confidence | DECIMAL(3,2) | N | 置信度 |
| created_at | TIMESTAMP | Y | |

索引：`(job_id, group_type)`；约束：`UNIQUE(job_id, group_type, tag_name)`。

### 8.3 `miaopin_candidate` 候选人

| 字段 | 类型 | 是否必填 | 说明 / 示例 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| name | VARCHAR(50) | Y | |
| source | VARCHAR(20) | Y | 见 §7.2 `CandidateSourceEnum` |
| target_job_id | BIGINT FK | N | |
| applied_job_name | VARCHAR(100) | N | |
| latest_resume_id | BIGINT | N | |
| resume_version | INT | Y | |
| contact | VARCHAR(100) | N | |
| interview_status | VARCHAR(20) | Y | 见 §7.2 `CandidateInterviewStatusEnum` |
| pool_status | VARCHAR(20) | Y | `IN_POOL` / `NOT_IN_POOL` |
| grade | VARCHAR(2) | N | `A` / `B` / `C` / `D` |
| created_at / updated_at | TIMESTAMP | Y | |
| is_deleted | BOOLEAN | Y | |

### 8.4 `miaopin_resume_file` 简历文件

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| candidate_id | BIGINT FK | Y | |
| file_name | VARCHAR(200) | Y | 原文件名 |
| file_path | VARCHAR(500) | Y | 本地路径（`~/.miaopin/upload/`） |
| file_size | BIGINT | Y | 字节 |
| file_type | VARCHAR(10) | Y | `pdf` / `docx` |
| parsed_text | TEXT | N | mock 解析文本 |
| upload_time | TIMESTAMP | Y | |

### 8.5 `miaopin_ai_evaluation_report` AI 评估报告

| 字段 | 类型 | 是否必填 | 说明 / 示例 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| report_no | VARCHAR(40) UNIQUE | Y | `REP-yyyyMMdd-XXXXXX` |
| candidate_id | BIGINT FK | Y | |
| job_id | BIGINT FK | Y | |
| score | INT | Y | 0-100 |
| grade | VARCHAR(2) | Y | `A` / `B` / `C` / `D` |
| conclusion | VARCHAR(50) | Y | 见 §7.3 `AiConclusionEnum` |
| match_rate | INT | Y | 0-100 |
| resume_credibility | INT | Y | 0-100 |
| risk_level | VARCHAR(10) | Y | 见 §7.3 `RiskLevelEnum` |
| radar_json | TEXT | Y | 6 维 JSON |
| analysis_json | TEXT | Y | 匹配分析 JSON |
| status | VARCHAR(20) | Y | 见 §7.3 `AiReportStatusEnum` |
| model_version | VARCHAR(20) | Y | 固定 `mock-v1`，后续切真实模型填具体版本（如 `gpt-4o-2024-08`） |
| created_at | TIMESTAMP | Y | |

### 8.6 `miaopin_interview` 面试

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| candidate_id | BIGINT FK | Y | |
| job_id | BIGINT FK | Y | |
| round | VARCHAR(20) | Y | `FIRST_ROUND` / `SECOND_ROUND` / `THIRD_ROUND` |
| interview_time | DATETIME | Y | |
| status | VARCHAR(20) | Y | 见 §7.4 `InterviewStatusEnum` |
| offer_join_date | DATE | N | |
| entry_status | VARCHAR(20) | N | 见 §7.4 `EntryStatusEnum` |
| actual_join_date | DATE | N | |
| interviewer | VARCHAR(50) | N | |
| created_at / updated_at | TIMESTAMP | Y | |

### 8.7 `miaopin_talent_pool` 人才池

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| candidate_id | BIGINT UNIQUE | Y | 一候选人一条 |
| source | VARCHAR(20) | Y | `CANDIDATE` / `INTERVIEW` / `AI_POOL` |
| entered_at | TIMESTAMP | Y | |
| remark | VARCHAR(500) | N | |

### 8.8 Dashboard 指标

不建表，由 SQL 聚合现算（见 §10 Dashboard 指标口径）。

---

## 9. API 契约总览

> **强制前缀 `/api/v1`**；统一信封 `R<T>`；分页信封 `PageR<T>`。
> 所有 AI 资源收口在 `/api/v1/ai/...`；候选人评估改为单数名词 `/evaluation`（v1.0 的 `/start-evaluation` 已弃用）。
> 枚举字段在 JSON 里仍然以 code 字符串返回（`"status":"IN_PROGRESS"`），中文 label 不进接口，由前端 i18n 映射。

### 9.1 Dashboard `/api/v1/dashboard/*`

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| GET | `/api/v1/dashboard/summary` | `?startDate=&endDate=` | `SummaryResp` | 6 张 KPI + 趋势 |
| GET | `/api/v1/dashboard/funnel` | `?startDate=&endDate=` | `FunnelResp` | 投递→入职漏斗 |
| GET | `/api/v1/dashboard/job-category-distribution` | `?startDate=&endDate=` | `CategoryDistResp` | 岗位类别饼图 |
| GET | `/api/v1/dashboard/department-progress` | `?startDate=&endDate=` | `List<DepartmentProgressResp>` | 部门完成率 |

### 9.2 Job `/api/v1/jobs/*`

| Method | Path | Request | Response |
|---|---|---|---|
| GET | `/api/v1/jobs` | `JobQuery(name,recruitType,category,status,page,pageSize)` | `PageR<JobResp>` |
| GET | `/api/v1/jobs/{id}` | – | `JobResp` |
| POST | `/api/v1/jobs` | `JobReq` | `JobResp` |
| PUT | `/api/v1/jobs/{id}` | `JobReq` | `JobResp` |
| DELETE | `/api/v1/jobs/{id}` | – | `R<Void>` |
| POST | `/api/v1/jobs/batch-delete` | `BatchIdsReq` | `R<Void>` |
| PATCH | `/api/v1/jobs/{id}/status` | `{status}` | `R<Void>` |
| GET | `/api/v1/jobs/dropdown` | – | `List<DropdownItem>` |

### 9.3 AI Job `/api/v1/ai/jobs/*`

| Method | Path | Request | Response |
|---|---|---|---|
| POST | `/api/v1/ai/jobs/analyze-description` | `{text}` | `JobAiDraft` |
| POST | `/api/v1/ai/jobs/generate-tags` | `{text}` | `TagsByGroup` |
| POST | `/api/v1/ai/jobs/fill-form` | `{text, selectedTags}` | `JobAiDraft` |
| POST | `/api/v1/ai/jobs/generate-jd` | `{jobId}` | `{responsibilities, qualifications}` |
| POST | `/api/v1/ai/jobs/save` | `JobReq` | `JobResp` |

### 9.4 Candidate `/api/v1/candidates/*`

| Method | Path | Request | Response |
|---|---|---|---|
| GET | `/api/v1/candidates` | `CandidateQuery(name,interviewStatus,jobId,page,pageSize)` | `PageR<CandidateResp>` |
| GET | `/api/v1/candidates/{id}` | – | `CandidateResp` |
| DELETE | `/api/v1/candidates/{id}` | – | `R<Void>` |
| POST | `/api/v1/candidates/batch-delete` | `BatchIdsReq` | `R<Void>` |
| POST | `/api/v1/candidates/move-to-pool` | `BatchIdsReq` | `R<Integer>` |
| POST | `/api/v1/candidates/{id}/assign-job` | `{jobId}` | `R<Void>` |
| **POST** | **`/api/v1/candidates/{id}/evaluation`** | – | `{reportId}` |
| POST | `/api/v1/candidates/batch-evaluation` | `BatchIdsReq` | `{reportIds}` |

> 注意：**评估入口已从 v1.0 的 `/start-evaluation` 改为 `/evaluation`**；批量版本用 `/batch-evaluation`。

### 9.5 Resume `/api/v1/resumes/*`

| Method | Path | Request | Response |
|---|---|---|---|
| POST | `/api/v1/resumes/upload` | multipart `files[]` + `jobId` | `List<ResumeUploadResp>` |
| GET | `/api/v1/resumes/{id}` | – | `ResumeResp` |
| GET | `/api/v1/resumes/{id}/download` | – | binary stream |

### 9.6 AI Report `/api/v1/ai/reports/*`

| Method | Path | Request | Response |
|---|---|---|---|
| GET | `/api/v1/ai/reports/{id}` | – | `AiReportResp` |
| GET | `/api/v1/ai/reports` | `?candidateId=&jobId=&page=` | `PageR<AiReportResp>` |
| GET | `/api/v1/ai/reports/{id}/download` | – | binary stream |
| POST | `/api/v1/ai/reports/{id}/share` | `{ttlHours}` | `{shareToken, expireAt}` |

### 9.7 Interview `/api/v1/interviews/*`

| Method | Path | Request | Response |
|---|---|---|---|
| GET | `/api/v1/interviews` | `InterviewQuery(name,jobName,status,page,pageSize)` | `PageR<InterviewResp>` |
| GET | `/api/v1/interviews/{id}` | – | `InterviewResp` |
| POST | `/api/v1/interviews` | `InterviewReq` | `InterviewResp` |
| PUT | `/api/v1/interviews/{id}` | `InterviewReq` | `InterviewResp` |
| PATCH | `/api/v1/interviews/{id}/status` | `{status}` | `R<Void>` |
| PATCH | `/api/v1/interviews/{id}/entry` | `{entryStatus, actualJoinDate, offerJoinDate}` | `R<Void>` |
| POST | `/api/v1/interviews/batch-delete` | `BatchIdsReq` | `R<Void>` |

### 9.8 Talent Pool `/api/v1/talent-pool/*`

| Method | Path | Request | Response |
|---|---|---|---|
| GET | `/api/v1/talent-pool` | `TalentPoolQuery(...)` | `PageR<TalentPoolResp>` |
| POST | `/api/v1/talent-pool/add` | `{candidateId}` | `R<Void>` |
| DELETE | `/api/v1/talent-pool/{candidateId}` | – | `R<Void>` |
| POST | `/api/v1/talent-pool/batch-delete` | `BatchIdsReq` | `R<Void>` |

### 9.9 通用 DTO

```java
public class R<T> {
  private int code;
  private String message;
  private T data;
  private String traceId;
}

public class PageR<T> {
  private List<T> list;
  private long total;
  private int page;
  private int pageSize;
}

public class BatchIdsReq {
  @NotEmpty private List<Long> ids;
}
```

---

## 10. Dashboard 指标口径（v1.1.1 强化）

> 关键变更：v1.0 仅有口径草图。v1.1.1 **每个指标锁定 7 列**：「指标名 / 中文展示名 / 来源表 / 统计字段 / 统计逻辑 / 第一版是否 mock / 后续真实 SQL 口径」。

### 10.1 KPI 卡（6 张必做 + 2 张辅助）

| 指标名（英文） | 中文展示名 | 来源表 | 统计字段 | 统计逻辑 | 第一版是否 mock | 后续真实 SQL 口径 |
|---|---|---|---|---|---|---|
| `talentPoolTotal` | 人才库总数 | `miaopin_talent_pool` | `COUNT(*)` | 区间内入库的人才池条目总数 | 是（固定 1） | `SELECT COUNT(*) FROM miaopin_talent_pool WHERE entered_at BETWEEN :start AND :end` |
| `interviewCount` | 参与面试人数 | `miaopin_interview` | `COUNT(DISTINCT candidate_id)` | 区间内有面试记录的候选人数 | 是（固定 1） | `SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview WHERE interview_time BETWEEN :start AND :end` |
| `offerJobCount` | offer 岗位数 | `miaopin_interview` | `COUNT(DISTINCT job_id)` | 区间内 `entry_status='OFFERED'` 的去重岗位数 | 是（固定 1） | `SELECT COUNT(DISTINCT job_id) FROM miaopin_interview WHERE entry_status='OFFERED' AND interview_time BETWEEN :start AND :end` |
| `onboardedCount` | 入职数 | `miaopin_interview` | `COUNT(DISTINCT candidate_id)` | 区间内 `entry_status='ONBOARDED'` 的去重候选人数 | 是（固定 1） | `SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview WHERE entry_status='ONBOARDED' AND interview_time BETWEEN :start AND :end` |
| `hireCompletionRate` | 招聘完成率 | `miaopin_job` + `miaopin_interview` | `SUM(...) / NULLIF(SUM(hc_count),0)` | 区间内已入职 HC / 总 HC | 是（写死 50%） | `SELECT SUM(CASE WHEN i.entry_status='ONBOARDED' THEN j.hc_count ELSE 0 END) * 1.0 / NULLIF(SUM(j.hc_count),0) FROM miaopin_job j LEFT JOIN miaopin_interview i ON i.job_id=j.id AND i.entry_status='ONBOARDED' WHERE j.is_deleted=false` |
| `keyHireCompletionRate` | 关键岗位完成率 | `miaopin_job` (is_key_position=true) | 同上加过滤 | 仅算 `is_key_position=true` 的岗位 | 是（写死 0%） | 同上 `AND j.is_key_position = TRUE` |
| `arrivalRate` | 到岗率 | `miaopin_interview` | `COUNT(ONBOARDED) / NULLIF(COUNT(OFFERED),0)` | 区间内入职数 / Offer 数 | 是（写死 100%） | `SELECT COUNT(CASE WHEN entry_status='ONBOARDED' THEN 1 END) * 1.0 / NULLIF(COUNT(CASE WHEN entry_status='OFFERED' THEN 1 END),0) FROM miaopin_interview WHERE interview_time BETWEEN :start AND :end` |
| `hireConversionRate` | 入职转化率 | `miaopin_interview` | `COUNT(ONBOARDED) / NULLIF(COUNT(DISTINCT candidate),0)` | 区间内入职数 / 面试候选人数 | 是（写死 0%） | `SELECT COUNT(CASE WHEN entry_status='ONBOARDED' THEN 1 END) * 1.0 / NULLIF(COUNT(DISTINCT candidate_id),0) FROM miaopin_interview WHERE interview_time BETWEEN :start AND :end` |

### 10.2 候选人趋势折线

| 指标名 | 中文展示名 | 来源表 | 统计字段 | 统计逻辑 | 第一版 mock | 真实 SQL |
|---|---|---|---|---|---|---|
| `candidateTrend` | 候选人趋势 | `miaopin_candidate` | `DATE(created_at)` 分桶 `COUNT(*)` | 按日期分桶，统计当日新增候选人数 | 是（最近 7 天 0..6 模拟） | `SELECT DATE(created_at) AS d, COUNT(*) AS c FROM miaopin_candidate WHERE created_at BETWEEN :start AND :end GROUP BY DATE(created_at) ORDER BY d` |

### 10.3 漏斗图

| 阶段 | 来源表 | 统计逻辑 | 真实 SQL |
|---|---|---|---|
| 投递 | `miaopin_candidate` | 区间内候选人数 | `SELECT COUNT(*) FROM miaopin_candidate WHERE created_at BETWEEN :start AND :end` |
| 初筛 | `miaopin_candidate` | 状态非 `TO_SCREEN` / `TO_EVALUATE` | `SELECT COUNT(*) FROM miaopin_candidate WHERE interview_status NOT IN ('TO_SCREEN','TO_EVALUATE') AND created_at BETWEEN :start AND :end` |
| 一面 | `miaopin_interview` | 区间内去重候选人数，`round='FIRST_ROUND'` | `SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview WHERE round='FIRST_ROUND' AND interview_time BETWEEN :start AND :end` |
| 二面 | `miaopin_interview` | 同上 `round='SECOND_ROUND'` | 同上换 round |
| Offer | `miaopin_interview` | 区间内 `entry_status IN ('OFFERED','PENDING_JOIN','ONBOARDED')` | `SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview WHERE entry_status IN ('OFFERED','PENDING_JOIN','ONBOARDED') AND interview_time BETWEEN :start AND :end` |
| 入职 | `miaopin_interview` | 区间内 `entry_status='ONBOARDED'` | `SELECT COUNT(DISTINCT candidate_id) FROM miaopin_interview WHERE entry_status='ONBOARDED' AND interview_time BETWEEN :start AND :end` |

当前 Phase 4：写死 6 段示例数据（投递 200 → 入职 12 等）。

### 10.4 岗位类别分布（饼图）

| 指标名 | 来源表 | 统计逻辑 | 第一版 mock | 真实 SQL |
|---|---|---|---|---|
| `jobCategoryDistribution` | `miaopin_job` | `GROUP BY category COUNT(*)` | 是（5 类） | `SELECT category, COUNT(*) AS c FROM miaopin_job WHERE is_deleted=false AND created_at BETWEEN :start AND :end GROUP BY category` |

### 10.5 部门完成率（横向进度条）

| 指标名 | 来源表 | 统计逻辑 | 第一版 mock | 真实 SQL |
|---|---|---|---|---|
| `departmentProgress` | `miaopin_job` + `miaopin_interview` | `GROUP BY department`，每部门 = `已入职 HC / SUM(hc_count)` | 是（5 个部门） | `SELECT j.department, SUM(j.hc_count) AS total, SUM(CASE WHEN i.entry_status='ONBOARDED' THEN j.hc_count ELSE 0 END) AS onboarded FROM miaopin_job j LEFT JOIN miaopin_interview i ON i.job_id=j.id AND i.entry_status='ONBOARDED' WHERE j.is_deleted=false GROUP BY j.department` |

### 10.6 端到端联调验证用例

| 场景 | 期望变化 |
|---|---|
| 新建岗位 `status=IN_PROGRESS` | `talentPoolTotal` 不变；`hireCompletionRate` 分母 +1 |
| 候选人 `interview_status=ONBOARDED` | `onboardedCount` +1；`arrivalRate` 上升 |
| 候选人 `entry_status=OFFERED` | `offerJobCount` +1；`arrivalRate` 分母 +1 |
| 关键岗位下完成入职 | `keyHireCompletionRate` 上升 |

---

## 11. 前端 Design System 规范

> **v1.1 关键变更**：本节不仅是一份规范，而是一份 **Phase 3 必须落地的设计实现清单**。Phase 11 只做精修，禁止重建风格。

### 11.1 视觉方向

- **后台**：soft editorial premium，白底 + 鼠尾草绿点缀 + 温和阴影 + 大留白。融合 Notion 克制 + Figma 精确 + 招聘垂类专业温和。
- **Landing Page**：黑绿科技，深色 `#0B1410` + 节点连线动画 + 大字 Manrope 标题 + 单一 CTA。

### 11.2 颜色 Token

```css
:root {
  --color-bg-page:        #F7F9F7;
  --color-bg-surface:     #FFFFFF;
  --color-bg-elevated:    #FBFCFB;
  --color-line:           #E5EBE7;
  --color-line-soft:      #F0F4F1;

  --color-brand:          #2E7D5B;
  --color-brand-hover:    #246B4D;
  --color-brand-soft:     #E6F4EC;
  --color-brand-active:   #D2EBDE;

  --color-accent-mint:    #6FBE9D;
  --color-success:        #2E7D5B;
  --color-warning:        #C58A26;
  --color-danger:         #B04343;

  --color-text-primary:   #0F172A;
  --color-text-secondary: #4B5563;
  --color-text-tertiary:  #98A2B3;
  --color-text-on-brand:  #FFFFFF;

  --color-landing-bg:     #0B1410;
  --color-landing-fg:     #E6F4EC;
}
```

AntD `theme.token` 同步：colorPrimary=`#2E7D5B`、colorBgLayout=`#F7F9F7`、borderRadius=`12`、borderRadiusLG=`16`、fontFamily=`'Inter','PingFang SC', sans-serif`。

### 11.3 字体

- Display / 数字：`Manrope`（600/700）。
- Body / UI：`Inter`（400/500/600），中文 PingFang SC / 思源黑体 回退。
- 数字使用 `font-feature-settings: 'tnum';` 保证 KPI 与表格对齐。
- 标题层级：H1 32/40、H2 24/32、H3 18/26、正文 14/22、辅助 12/18。

### 11.4 卡片

- 圆角 16px（主）/ 12px（控件）。
- 阴影：`0 1px 2px rgba(15,23,42,.04), 0 8px 24px rgba(15,23,42,.06)`；hover 阴影 `0 12px 32px rgba(15,23,42,.10)`。
- 卡片内 Padding 24px；分组间距 16px。
- 边框 `1px solid var(--color-line-soft)`。

### 11.5 表格

- 行高 48px；hover 用 `--color-brand-soft`。
- 表头：12px / 600 字重 / `--color-text-tertiary`。
- 分页器：`10/20/50` 切换。
- 状态 Tag：圆形胶囊 `border-radius: 999px`，颜色 `--color-brand-soft` + `--color-brand`。
- 表头配置抽屉：localStorage 持久化。

### 11.6 按钮

- 主按钮：圆角 10、`padding: 6 16`、背景 `--color-brand`、hover 加深、禁用态 `opacity: 0.5`。
- 次按钮：白底 + 1px 边框 `--color-line`。
- 文字按钮：用于 Step / Tag 选择。
- **禁止**：渐变按钮、3D 阴影按钮、emoji 按钮。
- AI 操作用文字 + 简笔 SVG 图标，全站克制。

### 11.7 图表（ECharts）

- 主色 `--color-brand`；辅色 `--color-accent-mint`；警示 `#C58A26`；危险 `#B04343`。
- 折线 / 柱形：`smooth:true`、`symbol: 'circle', 6`，网格 `color-line-soft`。
- 漏斗：`sort: 'descending'`，标签右内白字，块间 4px gap。
- 雷达：6 维固定顺序，0-100。
- 饼图：`radius: ['58%','78%']` + 内圈白底显示总数。
- 图表卡片固定高度（折线 280 / 漏斗 320 / 雷达 360）。

### 11.8 表单

- 标签在控件上方，左对齐，13 / 500。
- 必填项标 `*`，`--color-danger`。
- 输入框高度 36，圆角 8，hover/focus 边框 `--color-brand`，focus 加 4px Soft 阴影。
- 日期 `DatePicker.RangePicker`，不直接放 `<input>`。
- 表单用 `SectionCard` 分块，标题 `extra` 放「AI 重新生成」。

### 11.9 步骤条

- `StepShell`：当前步骤品牌色高亮；已完成步骤 ✓；未到达灰色。
- 步骤间 2px 圆角连线 `--color-line`。
- 切换：Framer Motion `AnimatePresence` 渐入 + 8px Y 位移。

### 11.10 AI 状态动效

- `AiThinkingOverlay`：全屏半透蒙层 + 居中卡片。
- 中心 SVG 同心圆呼吸 + 三段文案轮播：
  1. `正在解析自然语言…`
  2. `正在推理标签维度…`
  3. `正在生成结构化字段…`
- 报告生成时进度环 0→100，时长 1.4–2.0s。

### 11.11 空 / 加载 / 错误

- 空状态：SVG 同心圆 + 抽象线条（**不用 emoji**）+ 主文案 + 弱文案 + 主按钮。
- 加载：表格骨架 6 行。
- 错误：红色 toast + 卡片内描述 + 「重试」按钮。

### 11.12 Landing Page

- 背景深色 `#0B1410` + SVG 节点动画（圆 + 连线 + 呼吸）。
- 标题：`Manrope 700` 大字，主标题渐变 白 → 鼠尾草绿。
- 单一 CTA：「开启秒聘」圆角胶囊按钮，绿 → 透明描边 hover。
- 顶部 logo + 中英切换 + 登录；不堆功能介绍文案。

### 11.13 Framer Motion 限定使用范围（v1.1.1 收口）

| 场景 | 是否使用 | 备选 |
|---|---|---|
| AI 思考蒙层呼吸动画 | ✅ | – |
| Step 间切换 | ✅ | – |
| KpiCard / 卡片 hover 微动 | ✅（轻量） | CSS transform |
| 表格行 / 按钮 / 表单 / 路由切换 | ❌ | CSS transition |
| 弹窗 / Drawer | ❌ | AntD 自带 |

---

## 12. 分阶段开发计划

> **v1.1 关键变更**：
> - Phase 2 拆成 **2A 枚举+schema / 2B Job API / 2C Candidate+Dashboard API**。
> - **Phase 3 强制包含 Design System 完整落地**（不是空骨架），Phase 11 只做精修。
> - 设计语言在 Phase 3 已经定稿，Phase 4/5/6/7/8/9 所有 page 必须复用设计系统，不允许重定义 token。

### Phase 0｜项目初始化

- 产出：`backend/` Maven 骨架；`frontend/` Vite+React+TS 骨架；根 `README.md`；一键 `start.sh`。
- 验证：后端 `/actuator/health` 200；`curl http://localhost:8080/api/v1/demo/health` 也存在占位端点返回 200；前端空白首屏可启动。
- 回滚：删目录即可。

### Phase 1｜后端基础框架

- 产出：`R` / `PageR` 信封、`BizException` + `GlobalExceptionHandler`、`CorsConfig`、`OpenApiConfig`、`JacksonConfig`；所有 enum 类的 **`code → label` 双字段**（前端从 enum 拉映射）。
- 验证：Swagger UI `/swagger-ui` 可访问；任意 Controller 返回 `R.ok(...)`。

### Phase 2A｜枚举 + Entity + schema.sql + data.sql

- 产出：§7 全部枚举类（**code 用英文大写下划线**）；7 张表 Entity；`db/schema.sql` + `db/data.sql`（5 条示例岗位、3 条候选人、2 条面试）。
- 验证：`mvn test` 启动 H2 自动建表成功；`SELECT * FROM miaopin_job` 返回 5 行；`status` 列实际值是 `IN_PROGRESS`（**英文 code，不是中文**）。

### Phase 2B｜Job 基础 API

- 产出：`/api/v1/jobs/*` 完整 CRUD + 筛选 + 分页 + 软删 + 批量 + 状态 + dropdown。
- 验证：`curl /api/v1/jobs?recruitType=SOCIAL_RECRUITMENT` 返回正确过滤结果。

### Phase 2C｜Candidate + Dashboard 基础 API

- 产出：`/api/v1/candidates/*` CRUD（含评估入口 `/api/v1/candidates/{id}/evaluation` 雏形，**v1.0 的 `/start-evaluation` 改为 `/evaluation`**）；`/api/v1/dashboard/*` 4 接口（mock 数据走 §10 固定的「第一版是否 mock」列）。
- 验证：`GET /api/v1/dashboard/summary` 返回 6 张 KPI（值固定 mock）；筛选条件 `startDate/endDate` 参数被正确接收。

### Phase 3｜前端基础框架 + **Design System 完整落地**

**v1.1 关键**：本阶段不只是「空白骨架」，必须把 §11 的设计系统完整落地。

- 产出：
  - Vite + AntD 主题 token；`tokens.css` + `tokens.ts`（双源同步）。
  - `design-system/` 模块：`antd-theme.ts`、通用组件（`SectionCard` / `KpiCard` / `EmptyState` / `StepShell` / `AiThinkingOverlay` / `TableColumnSetting`）、`icons/index.tsx`（自绘 SVG）、`motion/variants.ts`、enums 映射表（English code → 中文 label）。
  - `i18n/{zh.ts, en.ts}` + `useLocale` hook + 语言切换 UI。
  - `ConsoleLayout` + `PublicLayout`；Landing Page **黑绿科技首屏**完整实现（节点动画、Manrope 大标题、CTA 胶囊按钮）。
  - Vite `proxy: { '/api': 'http://localhost:8080' }`，避免跨域。
  - react-query / Zustand / ECharts / Framer Motion（仅 motion 预设）/ dayjs / zod 全部装好。
- 验证：`/app/dashboard` 看到 Layout 骨架 + 「Demo Data」占位；Landing Page 黑绿科技首屏展示到位；token 在 DevTools 中可见；6 个 design-system 组件可用 Storybook 或 Demo 页验证。

### Phase 4｜Dashboard 接入

- 后端：`/api/v1/dashboard/*` 4 接口（数据按 §10 mock 路径）。
- 前端：`DashboardPage`：6 张 KPI 卡 + 折线 + 饼图 + 漏斗 + 部门进度条；统一走 Design System 组件。
- 验证：在 H2 加一条 `status='IN_PROGRESS'` 的岗位，dashboard 数字 +1。

### Phase 5｜岗位管理

- 后端：jobs CRUD + 批量 + 状态修改 + dropdown（沿用 Phase 2B）。
- 前端：`JobListPage` + `JobFormPage`（手动），状态 / 类别 / 类型通过 enum 映射显示中文 label。
- 验证：手动创建岗位全流程；筛选 / 分页 / 表头配置可用。

### Phase 6｜AI 创建岗位流程

- 后端：`AiService` 抽象 + `MockAiService`；实现 `/api/v1/ai/jobs/*` 5 接口；保存入口走 `/api/v1/jobs`。
- 前端：`JobAiCreatePage` 三步（`StepShell` + `TagGroupSelector` + `CustomTagDialog` + `JobFormFields` + `AiThinkingOverlay`）。
- 验证：输入「HRBP」→ 出 SKILL/EXPERIENCE/GENERAL 三组标签 → 加自定义 → 出表单 → 保存 → 列表出现 HRBP。

### Phase 7｜候选人管理 + 简历导入

- 后端：`/api/v1/candidates/*` 完整（CRUD / 批量 / 移入人才池）；`/api/v1/resumes/upload`（multipart）落盘 `~/.miaopin/upload/`；`parsed_text` 注入示例 mock。
- 前端：`CandidateListPage` + `ResumeImportDialog`；PDF/DOCX 校验、5MB / 50 上限。
- 验证：上传文件后候选人出现；简历路径正确落盘。

### Phase 8｜AI 候选人评估报告

- 后端：评估入口 `/api/v1/candidates/{id}/evaluation`；`/api/v1/ai/reports/{id}` 含 `radar_json` / `analysis_json` / `model_version='mock-v1'`；分数 `seedRandom(candidateId ^ jobId)`。
- 前端：`AiReportPage` + `ReportRadarChart`（ECharts）+ 评分卡 + 下载 / 分享占位；状态栏展示 `model_version`。
- 验证：上传简历 + 启动评估 1.5s 后报告显示；雷达 6 维分可复现。

### Phase 9｜面试管理 + 人才池

- 后端：`/api/v1/interviews/*` + `/api/v1/talent-pool/*` 全部接口。
- 前端：`InterviewPage` + `TalentPoolPage`，共享 `TableColumnSetting`；更新 status / entry_status 时回流 dashboard。
- 验证：候选人 → 安排一面（`round='FIRST_ROUND'`）→ status='DONE' → 移入人才池（`pool_status='IN_POOL'`）；入职 `entry_status='ONBOARDED'` 后 dashboard 完成率刷新。

### Phase 10｜全链路联调

- 端到端 demo flow：Landing Page 「开启秒聘」→ Dashboard → 创建岗位（AI）→ 上传候选人简历 → 触发 evaluation → 拉 AI 报告 → 安排面试 → 移入人才池 → Dashboard 数据回流。
- 验证：Playwright 录制 60s demo 或人工按 PRD §10 验收清单逐条过；§10.6 端到端用例全部成立。

### Phase 11｜UI 精修与体验优化

**v1.1 关键**：Phase 3 已经完成 Design System；本阶段 **只做精修**，禁止重建风格。

- 产出：动效与过渡统一、空 / 加载 / 错误态统一、Loading skeleton、Step 动效微调、错误降级文案、表头配置默认值优化、文档与一键启动脚本。
- 验证：UI 走查清单勾选；Lighthouse Performance ≥ 90；新引入的颜色 / 圆角必须对照 §11 表格 diff，**不允许新增风格变量**。

---

## 13. 每阶段验收标准

| 阶段 | 输入 | 产出 | 验收标准（DoD） | 验证方式 |
|---|---|---|---|---|
| Phase 0 | – | `backend/` `frontend/` `start.sh` | 后端 `/actuator/health` 200；`/api/v1/demo/health` 200；前端 `npm run dev` 启动；`./start.sh` 一键起双端 | curl + 浏览器 + shell |
| Phase 1 | Phase 0 | R/PageR 信封 + 异常 + CORS + Swagger + enum 类（无 schema） | Swagger UI 可访问；`/api/v1/demo/health` 返回 `R.ok("ok")` | 浏览器 + curl |
| Phase 2A | Phase 1 | §7 全部 enum Java 类 + 7 张表 Entity + `schema.sql` + `data.sql` | `mvn test` 启动 H2 自动建表；`SELECT * FROM miaopin_job` 返回 5 行；`status` 列是 `IN_PROGRESS` 等英文 code | 单元测试 + H2 console |
| Phase 2B | Phase 2A | `/api/v1/jobs/*` 8 个接口 | `GET /api/v1/jobs?recruitType=SOCIAL_RECRUITMENT` 过滤正确；`PATCH /{id}/status` 改状态成功；软删不出现在列表 | curl + 集成测试 |
| Phase 2C | Phase 2A | `/api/v1/candidates/*` 7 个接口 + `/api/v1/dashboard/*` 4 个接口 | `GET /api/v1/dashboard/summary` 返回 6 张 KPI（mock 固定值）；`/candidates/{id}/evaluation` 返回 reportId | curl |
| Phase 3 | Phase 2C | 完整 Design System（§11 全部 token + 6 个公共组件 + Landing Page + Layouts） | Landing Page 黑绿首屏展示；token 在 DevTools 可见；6 个 design-system 组件在 Demo 页可用；Vite proxy 通；`/app/dashboard` Layout 骨架可见 | 浏览器 DevTools + 走查 |
| Phase 4 | Phase 3 | `DashboardPage` 真实接入 §10 mock 数据 | 6 张 KpiCard + 折线 + 饼图 + 漏斗 + 部门条全显示；H2 改 1 条岗位后 KPI 数 +1 | 浏览器 + curl |
| Phase 5 | Phase 4 | `JobListPage` + `JobFormPage` | 手动创建岗位全流程；状态/类别/类型中文 label 正确；筛选 / 分页 / 表头配置可用 | 浏览器走查 |
| Phase 6 | Phase 5 | `AiService` 抽象 + `MockAiService` + `JobAiCreatePage` 三步 + `/api/v1/ai/jobs/*` | 输入「HRBP」→ 3 组标签 → 加自定义 → 出表单 → 保存 → 列表出现 HRBP | 浏览器 + curl |
| Phase 7 | Phase 6 | `CandidateListPage` + `ResumeImportDialog` + `/api/v1/candidates/*` + `/api/v1/resumes/upload` | 上传 PDF/DOCX 后候选人出现；5MB / 50 上限生效；非 PDF/DOCX 报错 | 浏览器 + curl |
| Phase 8 | Phase 7 | `AiReportPage` + `/api/v1/candidates/{id}/evaluation` + `/api/v1/ai/reports/*` | 上传 + 评估 1.5s 后报告显示；雷达 6 维分数可复现；`model_version='mock-v1'` 可见 | 浏览器 + curl |
| Phase 9 | Phase 8 | `InterviewPage` + `TalentPoolPage` + `/api/v1/interviews/*` + `/api/v1/talent-pool/*` | 候选人 → 安排一面 → DONE → 移入人才池（IN_POOL）→ 入职 ONBOARDED 后 dashboard 完成率刷新 | 浏览器 + curl |
| Phase 10 | Phase 9 | 端到端 demo flow | Playwright 60s demo 通过；PRD §10 验收清单全部 ✓；§10.6 端到端用例全部成立 | Playwright + 走查 |
| Phase 11 | Phase 10 | UI 精修 + 一键启动文档 | Lighthouse Performance ≥ 90；UI 走查清单全勾；无新增颜色 / 圆角变量 | Lighthouse + 走查 |

---

## 14. 风险与待确认项

### 14.1 风险登记

| 类别 | 风险项 | 等级 | 触发条件 | 应对策略 | 阶段 |
|---|---|---|---|---|---|
| 技术 | Java 21 虚拟线程与 JPA / Hikari 兼容性 | 中 | Phase 1 启动失败或事务异常 | 切回平台线程 `spring.threads.virtual.enabled=false` | Phase 1 |
| 技术 | ECharts 包体积（~700KB）影响首屏 | 中 | Lighthouse 性能 < 90 | Phase 11 拆 chunk + 按需 import `echarts/core` | Phase 11 |
| 技术 | AntD 5 + Vite 5 CSS-in-JS 性能 | 低 | Dashboard 渲染卡顿 | 评估 cssinjs `hashPriority: 'high'` | Phase 11 |
| 技术 | Vite proxy 5MB 上传限制 | 中 | Phase 7 上传 > 5MB 失败 | dev 阶段手动调高 `server.proxy.configure` bodyLimit | Phase 7 |
| 范围 | Dashboard 真实 SQL 聚合数据量大时慢 | 中 | mock 数据替换真实 1w+ 行后 | P1 阶段加物化视图或 Redis 缓存 | P1 |
| 范围 | 简历文件落本地路径不便于多实例部署 | 中 | 部署到多 pod | P1 切换 S3/MinIO | P1 |
| 时间 | Phase 6 AI 三步 + 标签分组可能超时 | 中 | 单步 prompt > 4k 行 | Phase 6 拆 6A 标签推理 + 6B 表单生成 | Phase 6 |
| 集成 | 第三方平台同步合规风险 | 高 | 误接 Boss/智联真实接口 | 明确不做；如要 P2 评估合同与数据来源 | P2 |
| 集成 | 真实 AI 接口敏感数据外发 | 高 | 误启用真实 LLM | 强制 Mock；接入真实前先脱敏 | P1 |
| 安全 | 简历文件明文落盘 | 中 | MVP 阶段不上线 | P1 文件加密 + 访问审计 | P1 |
| 范围 | `recruit_type` 与 PRD 「统招/编招」字段名差异 | 低 | 字段对不上 | §14.2 待确认 #7 解决前用 `recruit_type` | 全程 |

### 14.2 待产品确认清单（来自 PRD §11，本轮处理方式）

| # | 问题 | v1.1.1 处理 |
|---|---|---|
| 1 | Offer 岗位指标口径 | §10.1 固定为「`COUNT(DISTINCT job_id)` WHERE `entry_status='OFFERED'`」 |
| 2 | 招聘完成率口径 | §10.1 固定为「已入职 HC / 总 HC」 |
| 3 | 关键岗位定义 | `miaopin_job.is_key_position = TRUE` |
| 4 | 入职转化率 | §10.1 固定为「ONBOARDED / 已面试 distinct」 |
| 5 | 字段名差异 | 表统一 `recruit_type` |
| 6 | 第三步名称 | 「岗位确认」 |
| 7 | 统招 / 编招 | 暂用 `recruit_type` 替代，P1 视产品决定是否新增字段 |
| 8 | 报告 70% 字段 | `resume_credibility`（简历可信度） |
| 9-11 | 第三方同步 | P2，明确不做 |
| 12 | 模型版本 | §8.5 新增 `model_version` 列；本轮固定 `mock-v1` |
| 13 | 敏感信息脱敏 | P2 |
| 14 | 角色权限 | P1，本轮无登录鉴权 |
| 15 | 多租户 | P2 |

### 14.3 关键技术不决策项（用户/P0 阶段必须确认）

| # | 项 | 建议默认 | 不决策的影响 |
|---|---|---|---|
| A | 本机是否已装 JDK 21 | 是 | 不达标则 Phase 0 启动失败 |
| B | 是否允许引入 Lombok | 是 | 若禁止需 P0 改实体写法 |
| C | 是否允许 AntD 5 + ECharts 5 | 是 | 若禁止需 P0 重选 UI 库 |
| D | 简历文件是否上 Git | 否 | `.gitignore` 排除 `~/.miaopin/upload/` |

---

## 15. 每阶段可复制执行 Prompt

### Phase 0｜项目初始化

```
读取 PRD `ai_miaopin_prd_from_video.md` 与 `PLAN_v1.1.md`（**v1.1.1 是当前生效版本**）。
本阶段不实现业务，只做骨架：
1. 新建 `backend/`（Spring Boot 3.3 + Java 21 + Maven）；
2. 新建 `frontend/`（Vite + React 18 + TypeScript + Ant Design 5）；
3. 根目录加 `README.md` 与 `start.sh` 一键启动脚本；
4. 后端加 `/actuator/health` 与 `/api/v1/demo/health`（占位 R.ok）；
5. Vite 配置 `server.proxy['/api'] → http://localhost:8080`。
要求：可启动可回滚，不引入业务依赖。
```

### Phase 1｜后端基础框架

```
读取 `PLAN_v1.1.md` §4.1、§5、§12 Phase 1。
- 实现 R / PageR / ApiError / BizException / GlobalExceptionHandler
- CorsConfig / OpenApiConfig / JacksonConfig
- 所有 enum 类（见 §7），每个枚举必须同时给出 `code`（英文大写下划线）与 `label`（中文）字段
做到 Swagger UI `/swagger-ui` 可访问；写 `/api/v1/demo/health` 返回 R.ok("ok")。
```

### Phase 2A｜枚举 + Entity + schema.sql + data.sql

```
读取 `PLAN_v1.1.md` §7、§8。
- 实现 §7 全部枚举的 Java enum（含 code + label + 适用模块注释）
- 实现 7 张表的 Entity，字段与 §8 一致
- resources/db/schema.sql（H2 MySQL 方言）、resources/db/data.sql
- application-dev.yml 配置 spring.sql.init.schema-locations / data-locations 自动执行
完成后用 curl 验证 `GET /api/v1/jobs` 返回 5 条；`SELECT status FROM miaopin_job` 全是英文 code（如 IN_PROGRESS）。
```

### Phase 2B｜Job 基础 API

```
读取 `PLAN_v1.1.md` §9.2、§7。
实现 `/api/v1/jobs/*` 8 个接口：列表 / 详情 / 新建 / 更新 / 软删 / 批量软删 / 状态修改 / dropdown。
所有枚举字段在 JSON 里返回英文 code，标签由前端映射。
curl 验证：`GET /api/v1/jobs?recruitType=SOCIAL_RECRUITMENT` 返回正确行；`status` 字段值是 `IN_PROGRESS`。
```

### Phase 2C｜Candidate + Dashboard 基础 API

```
读取 `PLAN_v1.1.md` §9.1、§9.4、§10。
- Candidate 接口 7 个（含 `/api/v1/candidates/{id}/evaluation` 单数名词入口）
- Dashboard 接口 4 个（数据走 §10 mock 路径，写死 6 张 KPI + 漏斗 + 饼图 + 部门）
curl：`GET /api/v1/dashboard/summary` 返回 KPI 总数。
```

### Phase 3｜前端基础框架 + Design System 完整落地

```
读取 `PLAN_v1.1.md` §6、§11。
**本阶段强制落地 Design System**，不允许在业务 page 里自定义颜色 / 圆角 / 阴影 / 动效变体：
1. tokens.css + design-system/tokens.ts（双源同值）
2. design-system/antd-theme.ts
3. design-system/components：SectionCard / KpiCard / EmptyState / StepShell / AiThinkingOverlay / TableColumnSetting
4. design-system/icons/index.tsx（自绘 SVG，禁用 emoji）
5. design-system/motion/variants.ts（Framer Motion 预设，**仅 3 处使用**：AI 蒙层 / Step 切换 / 卡片 hover）
6. enums/map.ts：枚举 English code → 中文 label 映射（与 §7 同源）
7. i18n/{zh.ts, en.ts} + useLocale hook + 语言切换
8. ConsoleLayout + PublicLayout
9. Landing Page 黑绿科技首屏完整版（节点动画 + Manrope 大标题 + 单一 CTA）
10. Vite proxy + react-query / Zustand / ECharts / Framer Motion / dayjs / zod
11. vite.config.ts 配 `server.proxy['/api']`
12. tsconfig.json strict: true
不允许接真实业务接口，仅本地 mock。
```

### Phase 4｜Dashboard 接入

```
读取 `PLAN_v1.1.md` §9.1、§10、§11。
后端：实现 `/api/v1/dashboard/*` 4 接口，数据按 §10 mock 列写死。
前端：DashboardPage：6 张 KpiCard、折线、饼图、漏斗、部门横向条；**所有组件复用 design-system/**，禁止新增颜色或动效变体。
验证：手动在 H2 加一条 status='IN_PROGRESS' 的岗位，dashboard 数字应 +1。
```

### Phase 5｜岗位管理

```
读取 `PLAN_v1.1.md` §9.2、§11。
后端：Phase 2B 已完成，无新增。
前端：JobListPage + JobFormPage（手动），状态 / 类别 / 类型通过 enum 映射展示中文 label；复用 design-system 组件。
```

### Phase 6｜AI 创建岗位流程

```
读取 `PLAN_v1.1.md` §9.3、§11。
后端：实现 AiService 抽象 + MockAiService；
实现 `/api/v1/ai/jobs/*` 5 接口；保存入口走 `/api/v1/jobs`。
前端：JobAiCreatePage 三步：
Step1 输入 → Step2 TagGroupSelector（SKILL/EXPERIENCE/GENERAL 三组）+ CustomTagDialog → Step3 JobFormFields + JD 段落。
使用 design-system/components/StepShell 与 AiThinkingOverlay。
```

### Phase 7｜候选人管理 + 简历导入

```
读取 `PLAN_v1.1.md` §9.4、§9.5、§11。
后端：Candidate 完整接口 + 移入人才池；`/api/v1/resumes/upload`（multipart）落盘 `~/.miaopin/upload/`；parsed_text 写示例。
前端：CandidateListPage + ResumeImportDialog；PDF/DOCX 校验、5MB / 50 上限。
```

### Phase 8｜AI 候选人评估报告

```
读取 `PLAN_v1.1.md` §9.4、§9.6、§11。
后端：
- `POST /api/v1/candidates/{id}/evaluation` 启动评估
- `GET /api/v1/ai/reports/{id}` 含 radar_json / analysis_json / **model_version='mock-v1'**
- 分数 seedRandom(candidateId ^ jobId)
前端：AiReportPage + ReportRadarChart（ECharts）+ 评分卡 + 下载 / 分享占位；状态栏展示 model_version。
```

### Phase 9｜面试管理 + 人才池

```
读取 `PLAN_v1.1.md` §9.7、§9.8、§11。
后端：Interview + TalentPool 完整接口。
前端：InterviewPage / TalentPoolPage，共享 TableColumnSetting；更新 status / entry_status 回流 dashboard。
```

### Phase 10｜全链路联调

```
按 PRD §10 验收清单 + `PLAN_v1.1.md` §10 指标口径 + §10.6 端到端用例核对：
landing → 创建岗位（AI）→ 上传简历 → 触发 evaluation → 拉报告（含 model_version）→ 安排一面（FIRST_ROUND）
→ 移入人才池（IN_POOL）→ dashboard 入职数（ONBOARDED）+1 + 关键岗位完成率刷新。
修任何发现的口径不一致。
```

### Phase 11｜UI 精修与体验优化

```
读取 `PLAN_v1.1.md` §11、§12 Phase 11、§14。
**Phase 3 已完成 Design System，本阶段只做精修，禁止重建风格或新增颜色变量**。
统一动效 / Loading skeleton / 空错误态文案微调；
新增颜色 / 圆角 / 阴影必须对照 §11 表格 diff，禁止越界；
压缩包大小、移除 console.log；
更新 README + 一张产品截图。
```

---

## 附录 A：枚举 Java/TS 模板

Java 模板（所有枚举必须支持 `of(code)` / `getCode()` / `getLabel()`）：

```java
public enum JobStatusEnum {
  DRAFT("DRAFT", "草稿"),
  IN_PROGRESS("IN_PROGRESS", "进行中"),
  PAUSED("PAUSED", "暂停"),
  CLOSED("CLOSED", "已关闭"),
  FINISHED("FINISHED", "已完成");

  private final String code;
  private final String label;
  JobStatusEnum(String code, String label) { this.code = code; this.label = label; }

  public static JobStatusEnum of(String code) {
    for (JobStatusEnum v : values()) if (v.code.equals(code)) return v;
    throw new BizException("UNKNOWN_STATUS", "未知状态: " + code);
  }
}
```

TypeScript 模板（`enums/map.ts`）：

```ts
export const JobStatusLabel: Record<string, string> = {
  DRAFT: '草稿',
  IN_PROGRESS: '进行中',
  PAUSED: '暂停',
  CLOSED: '已关闭',
  FINISHED: '已完成',
};
export const labelOf = (code: string | undefined | null) =>
  code == null ? '—' : (JobStatusLabel[code] ?? code);
```

---

## 附录 B：Mock AI 返回样例

`POST /api/v1/ai/jobs/analyze-description`，请求：`{"text":"HRBP"}`，响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "tagsByGroup": {
      "SKILL":      ["招聘管理","员工关系","绩效管理","薪酬福利","组织发展","人才发展","劳动法规"],
      "EXPERIENCE": ["业务伙伴角色","跨部门协同","组织变革管理","人才梯队建设","员工关系处理"],
      "GENERAL":    ["沟通协调","战略思维","问题解决","影响力","抗压能力","服务意识"]
    },
    "draft": {
      "name": "HRBP",
      "recruitType": "SOCIAL_RECRUITMENT",
      "education": "本科",
      "experience": "5-8年",
      "category": "运营类",
      "salaryMin": 25,
      "salaryMax": 35,
      "salaryMonths": "13-14薪",
      "reason": "新增编制",
      "isKeyPosition": false,
      "hcCount": 1,
      "workType": "FULL_TIME",
      "location": "上海",
      "department": "人力资源部",
      "demandMonth": "2026-06",
      "startDate": "2026-06-30"
    },
    "responsibilities": [
      "依据公司战略搭建并落地人力资源体系，推动组织发展与人才梯队建设；",
      "深入业务，承担招聘、绩效、员工关系等模块的 BP 角色；",
      "为业务负责人提供组织诊断与变革方案；",
      "主导 HR 政策与流程在业务部门的落地与迭代。"
    ],
    "qualifications": [
      "5 年以上 HRBP 经验，熟悉招聘 / 绩效 / 员工关系模块；",
      "本科及以上学历，人力资源 / 管理学相关专业优先；",
      "具备组织诊断、变革推动与跨部门协同能力；",
      "强烈的业务伙伴意识与服务意识。"
    ],
    "confidence": 0.86
  }
}
```

`POST /api/v1/candidates/{id}/evaluation`，响应 `data`：

```json
{
  "reportNo": "REP-20260630-A96C7B",
  "score": 23,
  "grade": "C",
  "conclusion": "NOT_RECOMMEND_YET",
  "matchRate": 67,
  "resumeCredibility": 70,
  "riskLevel": "MID_HIGH",
  "radar": {
    "经验匹配": 30,
    "岗位技能": 80,
    "数据分析能力": 30,
    "团队管理": 70,
    "业务理解": 50,
    "文化匹配": 40
  },
  "analysis": [
    { "title": "经验匹配不足", "detail": "候选人为应届背景，与 5-8 年经验要求存在缺口。" },
    { "title": "技能维度接近", "detail": "已掌握招聘、员工关系、绩效等基础模块。" },
    { "title": "团队管理薄弱", "detail": "简历未体现大型团队管理经历。" }
  ],
  "status": "SUCCESS",
  "modelVersion": "mock-v1"
}
```

---

## 附录 C：CHANGELOG

### v1.1.0 → v1.1.1（当前文件）

| # | 变更 | 影响位置 |
|---|---|---|
| 1 | §3 拆分技术栈为「后端 / 前端」两节，每行新增「备选」+「决策理由」列；明确 **Java 21 / JPA / Lombok / 不使用 ProComponents / 限定 Framer Motion 使用范围** | §3 |
| 2 | §7 从原附录 A 升级为正式章节；枚举表新增 `适用模块` 与 `是否入库` 两列；按「岗位 / 候选人 / AI / 面试入职」分组 | §7 |
| 3 | §10 Dashboard 指标表增强为 7 列（指标名 / 中文展示名 / 来源表 / 统计字段 / 统计逻辑 / 第一版 mock / 真实 SQL），并补 `candidateTrend` + `jobCategoryDistribution` + `departmentProgress` 三表 | §10 |
| 4 | 新增 §13「每阶段验收标准」独立章节，输入 / 产出 / DoD / 验证方式 四列对齐 | §13 |
| 5 | 新增 §14「风险与待确认项」正式章节，含风险登记 / 待产品确认清单 / 关键技术不决策项 三块 | §14 |
| 6 | §11.13 明确 Framer Motion 仅限 3 处使用：AI 蒙层 / Step 切换 / 卡片 hover | §11.13 |
| 7 | 章节序号重排以对齐用户要求 14 节结构（PRD 理解 → MVP → 技术栈 → 架构 → 后端目录 → 前端目录 → 枚举 → 数据库 → API → Dashboard → Design System → 分阶段 → 验收 → 风险） | 全文 |
| 8 | §2 MVP 边界补「全链路演示」「暂不做」中明确「微服务 / Docker / K8s / 消息队列 / 真实支付 / 生产级安全体系」不做 | §2 |

### v1.0 → v1.1.0（上一版）

| # | 变更 | 影响位置 |
|---|---|---|
| 1 | Phase 2 拆为 **2A / 2B / 2C**（枚举+schema → Job API → Candidate+Dashboard API） | §12、§15 |
| 2 | API 路径统一强制 `/api/v1`；候选人评估入口从 `/start-evaluation` 改为 `/evaluation`（单数名词） | §4.3、§9.4 |
| 3 | 枚举入库一律用英文 code（`IN_PROGRESS` / `SOCIAL_RECRUITMENT` 等），中文 label 走前端 `enums/map.ts` | §8、原附录 A、§15 各阶段 Prompt |
| 4 | Dashboard 6 张 KPI + 漏斗 + 饼图 + 部门进度条逐项锁定「来源表 / 统计字段 / mock / 真实 SQL」 | 原 §10 |
| 5 | Design System **前置到 Phase 3**（不再是 Phase 11 才做）；Phase 11 改为只做精修，禁止重建风格 | §4.2、原 §9、§12 Phase 3、Phase 11 |
| 6 | §6.5 新增 `model_version VARCHAR(20)` 列（与原附录 A 注释一致） | 原 §6.5 |
| 7 | Phase 0 验证项加强：除 `/actuator/health` 外加 `/api/v1/demo/health` 占位 + Vite proxy 已配 | 原 §11 Phase 0、§5.2 |
| 8 | Phase 3 Prompt 强制要求双源 token（CSS + TS）、自绘 SVG 图标、tsconfig strict、Vite proxy、react-query / Zustand / ECharts / Framer Motion / dayjs / zod 落地 | 原 §12 Phase 3 |

---

## 附录 D：环境与启动

### D.1 本机依赖

| 工具 | 版本 | 用途 |
|---|---|---|
| JDK | 21 LTS | 后端运行 |
| Maven | 3.9.x | 后端构建 |
| Node.js | ≥ 20.x | 前端构建 |
| pnpm 或 npm | npm ≥ 10 | 前端包管理 |

### D.2 一键启动（`./start.sh`）

```bash
#!/usr/bin/env bash
set -e

# 后端
(cd backend && mvn spring-boot:run &)

# 前端
(cd frontend && npm install && npm run dev &)

wait
```

### D.3 关键 URL

| URL | 说明 |
|---|---|
| `http://localhost:5173` | 前端（Vite dev） |
| `http://localhost:8080/swagger-ui` | Swagger UI |
| `http://localhost:8080/actuator/health` | 后端健康检查 |
| `http://localhost:8080/api/v1/demo/health` | 占位端点 |
| `http://localhost:8080/h2-console` | H2 控制台（dev） |

### D.4 目录速查

```
.
├── PLAN.md
├── PLAN_v1.1.md
├── ai_miaopin_prd_from_video.md
├── ai_miaopin_claude_prompts_md/
├── backend/
├── frontend/
├── start.sh
└── README.md
```

---

> 完。下一步：用 §15 Phase 0 的 Prompt 让 Claude 搭骨架（注意引用 `PLAN_v1.1.md` 即本文件，不要引用 `PLAN.md` v1.0）。
