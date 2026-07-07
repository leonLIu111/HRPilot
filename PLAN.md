# AI秒聘 全栈开发 Plan v1.0

> 状态：Phase 0 即将开始
> 技术栈：Java 21 + Spring Boot 3 + Spring Data JPA + H2/MySQL / React 18 + Vite + TypeScript + Ant Design 5
> 单一原则：单体全栈 MVP，先跑通接口与产品链路；AI、简历解析、第三方同步全部先 Mock。

---

## 0. 阅读路径

- PRD：`ai_miaopin_prd_from_video.md`
- Phase Prompt：`ai_miaopin_claude_prompts_md/0X_phase_*.md`（旧版，仅作背景）
- 当前 Plan：`PLAN.md`（本文件）

---

## 1. PRD 理解摘要

AI秒聘 是面向招聘团队的「AI 招聘管理系统」，不是 ATS，也不是简历库，而是把以下链路串成一套工作流：

```
岗位创建 → AI 标签推理 → AI 生成 JD → 候选人导入 → AI 评估报告
→ 面试管理 → 人才池沉淀 → 招聘看板
```

视频里拆出 12 个核心页面：官网首页、数据中心、岗位管理、AI 创建岗位三步、候选人管理、简历导入、AI 评估报告、面试管理、人才池等。视觉风格：白底后台 + 浅绿色主色 + 圆角卡片 + 柔和阴影 + 大面积留白；Landing Page 使用黑绿科技背景。

关键流程三条：

1. **AI 创建岗位**：自然语言 → AI 标签（技能 / 经验 / 通用能力 三组）→ AI 自动填充结构化字段 → 生成职责 + 任职资格 → 保存。
2. **简历评估**：上传 PDF/DOCX → mock 解析 → AI 评分 / 等级 / 风险 / 雷达 → 生成报告号 → 入候选人 / 人才池。
3. **数据回流**：岗位新增、候选人入库、面试状态变化 → 数据中心指标更新。

PRD 中标注「待确认」的字段（Offer 口径、完成率口径、统招 / 编招字段名等）在 Plan 中先以 PRD 当前表述落地，文末单独列出「待产品确认」清单，本轮不阻塞开发。

---

## 2. MVP 边界

### P0｜必做（必须演示完整）

- 官网首页：标题 + 副标题 + 「开启秒聘」 + 「登录」 + 中英文切换 UI 占位。
- 后台 Layout：左侧导航（数据中心 / 岗位 / 候选人 / 面试 / 人才池）、顶部页面标题、用户卡。
- 数据中心：6 张 KPI 卡 + 候选人趋势折线 + 岗位类别分布饼图 + 招聘漏斗 + 部门完成率横向条。
- 岗位管理列表：筛选（岗位名/类型/类别/状态）、CRUD、批量删除、状态修改、表头配置（localStorage）、分页。
- AI 创建岗位三步流程：自然语言 → 标签分组 + 自定义标签 → 自动填充表单 + JD。
- 候选人管理：筛选、CRUD、批量 AI 评估（mock 异步）、批量删除、导入（目标岗位 + 文件）、表头配置。
- 简历导入：拖拽上传 PDF/DOCX（本地存放路径即可），批量执行 Mock AI 评估。
- AI 评估报告：评分 / 等级 / 结论 / 匹配度 / 风险 / 雷达图 / 匹配分析 / 下载 / 分享按钮（占位实现）。
- 面试管理：CRUD、状态流转、轮次记录、Offer + 入职信息。
- 人才池：CRUD、移入移出。
- 全局：表头配置、筛选、分页、查询、重置、空状态、加载状态、错误状态。

### P1｜第二阶段

- 真实 AI：替换 Mock，接 OpenAI / Claude / 国内大模型 API（接口形态完全保留）。
- 真实简历解析：Apache PDFBox + Apache Tika。
- AI 报告 PDF 下载 / 分享链接（短 token）。
- 看板指标 SQL 聚合真实数据。
- 批量 AI 评估 + 进度条。
- 日志 / 异常监控 / 接口审计。

### 暂不做（明确排除）

- 第三方招聘平台（Boss 直聘 / 智联 / 猎聘）真实同步。
- 浏览器插件。
- 复杂权限系统（管理员 / HR / 面试官 / 只读）。
- 多租户。
- Excel 导出。
- 完整 i18n 文案（仅前台支持切换占位）。
- Docker / K8s / 微服务 / 监控告警。

---

## 3. 总体架构

### 3.1 后端架构

```
HTTP 请求
   ↓
Controller（REST + @Valid + OpenAPI 注解）
   ↓
Service（业务编排、事务边界、Mock 能力注入）
   ↓
Repository（Spring Data JPA）
   ↓
Entity ↔ H2（dev）/ MySQL 8（prod，一行 dialect 切换）
```

- 统一响应 `R<T> = { code, message, data, traceId }`
- 全局异常处理 `@RestControllerAdvice`，业务异常 `BizException`
- 实体与 DTO 完全分离（请求 `XxxReq` / 响应 `XxxResp`），Repository 只返回 Entity，Service 完成映射。
- 文件存储仅保留 `filePath` + `fileName` + `fileSize`，PDF 文本走 mock；切换到真实解析只换 Service 实现。
- AI 能力抽象为 `AiService` 接口，`MockAiService` 实现先跑通。

### 3.2 前端架构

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

- 主题：AntD `ConfigProvider` + 自定义 `theme.ts` token（颜色 + 圆角 + 字体）。
- 状态：Zustand 维护全局「当前用户、表头配置、Mock AI 开关」。
- 数据：React Query（@tanstack/react-query）做接口缓存、Loading、Error 统一。
- 路由守卫：console 路由可读 `/app/*` 占位登录（无真实鉴权）。

### 3.3 前后端交互

- 协议：REST + JSON
- 基础路径：`/api/v1`
- 统一信封：`{ code:0, message:"ok", data:..., traceId }`
- 列表分页：`{ list, total, page, pageSize }`
- 时间格式：ISO-8601（`yyyy-MM-dd'T'HH:mm:ss`），Jackson `JavaTimeModule`。
- CORS：本地 dev 默认 `http://localhost:5173`。

### 3.4 AI Mock 策略

- `AiService` 接口定义 4 个方法：
  - `analyzeJobDescription(text)` → `JobAiDraft`
  - `generateTags(text)` → `TagsByGroup`
  - `fillJobForm(text, tags)` → `JobAiDraft`
  - `evaluateCandidate(candidateId)` → `AiEvaluationReport`
- `MockAiService` 使用关键词词典 + 模板拼装，固定 seed 保证演示一致。
- 评估分数取 `seedRandom(candidateId ^ jobId)`，确保同一对候选人-岗位分数稳定。
- 简历文本 mock：`resume_file.parsed_text` 注入 5 份示例，覆盖 HRBP / 跨境电商 / 前端 / 数据 / 产品。

---

## 4. 技术栈选择

### 4.1 后端技术栈

| 类目 | 选型 | 备注 |
|---|---|---|
| 语言 | Java 21 | Spring Boot 3.x 官方推荐 LTS |
| 框架 | Spring Boot 3.3.x | web / validation / data-jpa |
| 构建 | Maven 3.9.x | 单模块 |
| 持久化 | Spring Data JPA | 实体即表，省 mapper |
| DB dev | H2 (file mode + MySQL 兼容方言) | `MODE=MySQL` |
| DB prod | MySQL 8（预留） | 切 profile 即可 |
| 连接池 | HikariCP（默认） | |
| 工具 | Lombok | |
| API 文档 | springdoc-openapi 2.x | Swagger UI `/swagger-ui` |
| 工具 | MapStruct 1.5 | Entity ↔ DTO |
| 测试 | JUnit 5 + MockMvc | 业务包测试，不强覆盖率 |

为什么选 JPA 不选 MyBatis Plus：

- MVP 阶段表少、查询简单，JPA `JpaRepository` 一行方法签名就能搞定；CRUD 零模板。
- Entity 上加 `@Table(name="job")` 与 `@Column` 后字段映射直观，便于前端 TypeScript 类型同步。
- 复杂 SQL 也可写 `@Query(nativeQuery=true)`，迁 MySQL 不痛。
- 切换 MySQL 只需 `spring.datasource.url` + `spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect`，H2 留作 dev。

### 4.2 前端技术栈

| 类目 | 选型 | 备注 |
|---|---|---|
| 语言 | TypeScript 5 | strict |
| 框架 | React 18 + Vite 5 | |
| 路由 | React Router v6 | |
| UI | Ant Design 5 + ProComponents | 主题覆盖 |
| 状态 | Zustand | 轻 |
| 数据缓存 | @tanstack/react-query | |
| HTTP | Axios + 拦截器 | |
| 图表 | ECharts 5 (`echarts-for-react`) | 漏斗 / 雷达 / 折线 |
| 动效 | Framer Motion | AI 思考、Step 切换 |
| 时间 | dayjs | |
| 校验 | zod | 入参 |
| 拖拽上传 | antd `Upload` | 够用 |

### 4.3 为什么不选 X

- 不选 MyBatis Plus → 见上。
- 不选 Element Plus → 用户已指定 React + AntD。
- 不选 Tailwind → AntD token 已控全局，免冲突。
- 不选 Recharts → 漏斗/雷达 ECharts 更稳。
- 不选 Redux → 数据流简单，Zustand 足够。

---

## 5. 项目目录结构

### 5.1 backend 目录

```
backend/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/miaopin/
    │   │   ├── MiaopinApplication.java
    │   │   ├── common/
    │   │   │   ├── api/R.java
    │   │   │   ├── api/PageR.java
    │   │   │   ├── api/ApiError.java
    │   │   │   ├── exception/BizException.java
    │   │   │   ├── exception/GlobalExceptionHandler.java
    │   │   │   ├── enums/JobStatusEnum.java
    │   │   │   ├── enums/RecruitTypeEnum.java
    │   │   │   ├── enums/CandidateInterviewStatusEnum.java
    │   │   │   ├── enums/AiGradeEnum.java
    │   │   │   └── util/IdGenerator.java
    │   │   ├── config/
    │   │   │   ├── CorsConfig.java
    │   │   │   ├── OpenApiConfig.java
    │   │   │   └── JacksonConfig.java
    │   │   ├── ai/
    │   │   │   ├── AiService.java
    │   │   │   ├── MockAiService.java
    │   │   │   ├── AiMockSeed.java
    │   │   │   └── dto/JobAiDraft.java
    │   │   ├── modules/
    │   │   │   ├── dashboard/
    │   │   │   │   ├── controller/DashboardController.java
    │   │   │   │   ├── service/DashboardService.java
    │   │   │   │   └── dto/SummaryResp.java
    │   │   │   ├── job/
    │   │   │   │   ├── controller/JobController.java
    │   │   │   │   ├── service/JobService.java
    │   │   │   │   ├── service/impl/JobServiceImpl.java
    │   │   │   │   ├── repository/JobRepository.java
    │   │   │   │   ├── entity/Job.java
    │   │   │   │   ├── entity/JobAiTag.java
    │   │   │   │   ├── repository/JobAiTagRepository.java
    │   │   │   │   └── dto/{JobReq, JobResp, JobQuery, JobAiDraftReq}
    │   │   │   ├── candidate/
    │   │   │   │   ├── ...
    │   │   │   ├── resume/
    │   │   │   │   ├── ...
    │   │   │   ├── aireport/
    │   │   │   │   ├── ...
    │   │   │   ├── interview/
    │   │   │   │   ├── ...
    │   │   │   └── talentpool/
    │   │   │       ├── ...
    │   └── resources/
    │       ├── application.yml
    │       ├── application-dev.yml
    │       ├── application-prod.yml
    │       └── seed/data.json（启动加载）
    └── test/
        └── java/com/miaopin/modules/job/JobServiceTest.java
```

### 5.2 frontend 目录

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
    ├── styles/
    │   ├── reset.css
    │   ├── tokens.css
    │   └── fonts.css
    ├── router/index.tsx
    ├── layouts/
    │   ├── PublicLayout.tsx
    │   └── ConsoleLayout.tsx
    ├── theme/
    │   └── antd-theme.ts
    ├── pages/
    │   ├── landing/LandingPage.tsx
    │   ├── dashboard/DashboardPage.tsx
    │   ├── job/
    │   │   ├── JobListPage.tsx
    │   │   ├── JobAiCreatePage.tsx
    │   │   └── JobFormPage.tsx
    │   ├── candidate/
    │   │   ├── CandidateListPage.tsx
    │   │   ├── ResumeImportDialog.tsx
    │   │   └── CandidateAssignJobDialog.tsx
    │   ├── report/AiReportPage.tsx
    │   ├── interview/InterviewPage.tsx
    │   └── talentpool/TalentPoolPage.tsx
    ├── components/
    │   ├── KpiCard.tsx
    │   ├── SectionCard.tsx
    │   ├── StepShell.tsx
    │   ├── AiThinkingOverlay.tsx
    │   ├── ReportRadarChart.tsx
    │   ├── EmptyState.tsx
    │   ├── TableColumnSetting.tsx
    │   ├── TagGroupSelector.tsx
    │   ├── CustomTagDialog.tsx
    │   └── JobFormFields.tsx
    ├── services/
    │   ├── http.ts
    │   ├── api/dashboard.ts
    │   ├── api/job.ts
    │   ├── api/candidate.ts
    │   ├── api/ai.ts
    │   ├── api/interview.ts
    │   └── api/talentPool.ts
    ├── stores/
    │   ├── useUserStore.ts
    │   └── useTableConfigStore.ts
    ├── types/
    │   ├── domain.ts
    │   └── enums.ts
    ├── mocks/
    │   ├── mockResumeTexts.ts
    │   └── mockAiEngine.ts
    └── utils/
        ├── format.ts
        └── traceId.ts
```

---

## 6. 数据库设计

> 全部表前缀 `miaopin_`（dev 环境 H2 file，prod 直接换 MySQL）。
> 枚举字段以 VARCHAR 存储，前端后端各有 enum 映射表，避免 DB 层 enum 迁移痛点。

### 6.1 `miaopin_job` 岗位

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK AUTO | Y | 主键 |
| name | VARCHAR(100) | Y | 岗位名称 |
| recruit_type | VARCHAR(20) | Y | 招聘类型 |
| education | VARCHAR(20) | N | 学历要求 |
| experience | VARCHAR(20) | N | 经验要求 |
| category | VARCHAR(50) | Y | 岗位类别 |
| salary_min | INT | Y | 薪资下限 K |
| salary_max | INT | Y | 薪资上限 K |
| salary_months | VARCHAR(20) | N | 薪资结构 |
| reason | VARCHAR(50) | Y | 招聘原因 |
| level | VARCHAR(20) | N | 岗位职级 |
| is_key_position | BOOLEAN | Y | 是否关键岗位 |
| hc_count | INT | Y | HC 人数 |
| priority | VARCHAR(20) | N | 优先级 |
| status | VARCHAR(20) | Y | 招聘状态 |
| work_type | VARCHAR(20) | Y | 工作形式 |
| location | VARCHAR(100) | Y | 工作地点 |
| department | VARCHAR(100) | Y | 需求部门 |
| demand_month | VARCHAR(10) | Y | 需求月份 yyyy-MM |
| direct_leader | VARCHAR(50) | N | 直接上级 |
| recruiter | VARCHAR(50) | N | 招聘 HR |
| hrbp_owner | VARCHAR(50) | N | 归属 HRBP |
| start_date | DATE | Y | 启动日期 |
| latest_arrival_date | DATE | N | 最晚到岗 |
| actual_finish_date | DATE | N | 实际完成 |
| description | TEXT | Y | 岗位描述 |
| remark | VARCHAR(500) | N | 备注 |
| created_at | TIMESTAMP | Y | 创建时间 |
| updated_at | TIMESTAMP | Y | 更新时间 |
| is_deleted | BOOLEAN | Y | 软删 |

### 6.2 `miaopin_job_ai_tag` 岗位 AI 标签

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | 主键 |
| job_id | BIGINT FK | Y | 关联 job.id |
| group_type | VARCHAR(20) | Y | skill / experience / general |
| tag_name | VARCHAR(50) | Y | 标签名 |
| source | VARCHAR(20) | Y | ai / manual / custom |
| confidence | DECIMAL(3,2) | N | AI 置信度 0-1 |
| created_at | TIMESTAMP | Y | |

索引：`(job_id, group_type)`；约束：`UNIQUE(job_id, group_type, tag_name)`。

### 6.3 `miaopin_candidate` 候选人

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | 主键 |
| name | VARCHAR(50) | Y | 姓名 |
| source | VARCHAR(20) | Y | import / boss / zhilian / liepin / ai_pool |
| target_job_id | BIGINT FK | N | 目标岗位 |
| applied_job_name | VARCHAR(100) | N | 求职岗位 |
| latest_resume_id | BIGINT | N | 最新简历 |
| resume_version | INT | Y | 简历版本 |
| contact | VARCHAR(100) | N | 联系方式 |
| interview_status | VARCHAR(20) | Y | 待筛选/待评估/评估中/一面/二面/三面/Offer/已入职/已淘汰 |
| pool_status | VARCHAR(20) | Y | in_pool / not_in_pool |
| grade | VARCHAR(2) | N | AI 评估等级 A/B/C/D |
| created_at | TIMESTAMP | Y | |
| updated_at | TIMESTAMP | Y | |
| is_deleted | BOOLEAN | Y | |

### 6.4 `miaopin_resume_file` 简历文件

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| candidate_id | BIGINT FK | Y | |
| file_name | VARCHAR(200) | Y | 原文件名 |
| file_path | VARCHAR(500) | Y | 本地路径 |
| file_size | BIGINT | Y | 字节 |
| file_type | VARCHAR(10) | Y | pdf / docx |
| parsed_text | TEXT | N | mock 解析文本 |
| upload_time | TIMESTAMP | Y | |

### 6.5 `miaopin_ai_evaluation_report` AI 评估报告

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| report_no | VARCHAR(40) UNIQUE | Y | REP-yyyyMMdd-XXXXXX |
| candidate_id | BIGINT FK | Y | |
| job_id | BIGINT FK | Y | |
| score | INT | Y | 0-100 |
| grade | VARCHAR(2) | Y | A/B/C/D |
| conclusion | VARCHAR(50) | Y | 推荐结论 |
| match_rate | INT | Y | 0-100 |
| resume_credibility | INT | Y | 0-100 |
| risk_level | VARCHAR(10) | Y | 低/中低/中/中高/高 |
| radar_json | TEXT | Y | 6 维雷达 JSON |
| analysis_json | TEXT | Y | 匹配分析 JSON |
| status | VARCHAR(20) | Y | 未评估/评估中/评估成功/评估失败 |
| created_at | TIMESTAMP | Y | |

### 6.6 `miaopin_interview` 面试

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| candidate_id | BIGINT FK | Y | |
| job_id | BIGINT FK | Y | |
| round | VARCHAR(20) | Y | 一面/二面/三面/... |
| interview_time | DATETIME | Y | |
| status | VARCHAR(20) | Y | 待安排/进行中/已完成/已淘汰 |
| offer_join_date | DATE | N | Offer 入职时间 |
| entry_status | VARCHAR(20) | N | 未 Offer / 已 Offer / 待入职 / 已入职 / 放弃入职 |
| actual_join_date | DATE | N | 实际入职时间 |
| interviewer | VARCHAR(50) | N | |
| created_at / updated_at | TIMESTAMP | Y | |

### 6.7 `miaopin_talent_pool` 人才池

| 字段 | 类型 | 是否必填 | 说明 |
|---|---|---|---|
| id | BIGINT PK | Y | |
| candidate_id | BIGINT UNIQUE | Y | 一候选人一条 |
| source | VARCHAR(20) | Y | candidate / interview / ai_pool |
| entered_at | TIMESTAMP | Y | 入库时间 |
| remark | VARCHAR(500) | N | |

### 6.8 `dashboard_metric`

不建表。Dashboard 数据由 SQL 聚合 `miaopin_job`、`miaopin_candidate`、`miaopin_interview` 实时计算；如未来要缓存，加一层 Redis 或物化视图。

---

## 7. API 契约设计

> 全部接口统一前缀 `/api/v1`，统一响应信封 `R<T>` 与分页信封 `PageR<T>`。
> Request 字段命名 camelCase，Jackson 自动映射。

### 7.1 Dashboard

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| GET | `/dashboard/summary` | `?startDate=&endDate=` | `SummaryResp` | 6 张 KPI + 趋势 |
| GET | `/dashboard/funnel` | `?startDate=&endDate=` | `FunnelResp` | 投递→入职漏斗 |
| GET | `/dashboard/job-category-distribution` | `?startDate=&endDate=` | `CategoryDistResp` | 岗位类别饼图 |
| GET | `/dashboard/department-progress` | `?startDate=&endDate=` | `List<DepartmentProgressResp>` | 部门完成率 |

### 7.2 Job 岗位管理

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| GET | `/jobs` | `JobQuery(name,recruitType,category,status,page,pageSize)` | `PageR<JobResp>` | 列表 + 筛选 |
| GET | `/jobs/{id}` | – | `JobResp` | 详情含 tags |
| POST | `/jobs` | `JobReq` | `JobResp` | 新建（手动） |
| PUT | `/jobs/{id}` | `JobReq` | `JobResp` | 更新 |
| DELETE | `/jobs/{id}` | – | `R<Void>` | 软删 |
| POST | `/jobs/batch-delete` | `BatchIdsReq` | `R<Void>` | 批量软删 |
| PATCH | `/jobs/{id}/status` | `{status}` | `R<Void>` | 修改招聘状态 |
| GET | `/jobs/dropdown` | – | `List<DropdownItem>` | 求职岗位下拉 |

### 7.3 AI Job Creation

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| POST | `/ai/jobs/analyze-description` | `{text}` | `JobAiDraft` | 描述分析 |
| POST | `/ai/jobs/generate-tags` | `{text}` | `TagsByGroup` | 单出标签 |
| POST | `/ai/jobs/fill-form` | `{text, selectedTags}` | `JobAiDraft` | 出结构化字段 |
| POST | `/ai/jobs/generate-jd` | `{jobId}` | `{responsibilities, qualifications}` | 出职责/资格 |
| POST | `/ai/jobs/save` | `JobReq` | `JobResp` | AI 链路最后保存 |

### 7.4 Candidate 候选人

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| GET | `/candidates` | `CandidateQuery(name,interviewStatus,jobId,page,pageSize)` | `PageR<CandidateResp>` | |
| GET | `/candidates/{id}` | – | `CandidateResp` | |
| POST | `/candidates/batch-delete` | `BatchIdsReq` | `R<Void>` | |
| POST | `/candidates/move-to-pool` | `BatchIdsReq` | `R<Integer>` | 移入人才池 |
| POST | `/candidates/{id}/assign-job` | `{jobId}` | `R<Void>` | 指定目标岗位 |
| POST | `/candidates/{id}/start-evaluation` | – | `{reportId}` | 启动评估 |
| POST | `/candidates/batch-evaluate` | `BatchIdsReq` | `{reportIds}` | 批量评估 |

### 7.5 Resume Import

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| POST | `/resumes/upload` | multipart `files[]` + `jobId` | `List<ResumeUploadResp>` | 上传，绑定目标岗位 |
| GET | `/resumes/{id}` | – | `ResumeResp` | 详情 |
| GET | `/resumes/{id}/download` | – | binary stream | 下载（mock：返回 mock 文本） |

### 7.6 AI Evaluation Report

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| GET | `/ai/reports/{id}` | – | `AiReportResp` | 报告详情 |
| GET | `/ai/reports` | `?candidateId=&jobId=&page=` | `PageR<AiReportResp>` | 列表 |
| GET | `/ai/reports/{id}/download` | – | binary stream | 下载 PDF（mock：返回 JSON） |
| POST | `/ai/reports/{id}/share` | `{ttlHours}` | `{shareToken, expireAt}` | 生成分享 token |

### 7.7 Interview 面试

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| GET | `/interviews` | `InterviewQuery(name,jobName,status,page,pageSize)` | `PageR<InterviewResp>` | |
| GET | `/interviews/{id}` | – | `InterviewResp` | |
| POST | `/interviews` | `InterviewReq` | `InterviewResp` | |
| PUT | `/interviews/{id}` | `InterviewReq` | `InterviewResp` | |
| PATCH | `/interviews/{id}/status` | `{status}` | `R<Void>` | 改状态 |
| PATCH | `/interviews/{id}/entry` | `{entryStatus, actualJoinDate, offerJoinDate}` | `R<Void>` | 入职信息 |
| POST | `/interviews/batch-delete` | `BatchIdsReq` | `R<Void>` | |

### 7.8 Talent Pool

| Method | Path | Request | Response | 说明 |
|---|---|---|---|---|
| GET | `/talent-pool` | `TalentPoolQuery(name,jobId,grade,page,pageSize)` | `PageR<TalentPoolResp>` | |
| POST | `/talent-pool/add` | `{candidateId}` | `R<Void>` | 单条入库 |
| DELETE | `/talent-pool/{candidateId}` | – | `R<Void>` | 出库 |
| POST | `/talent-pool/batch-delete` | `BatchIdsReq` | `R<Void>` | |

### 7.9 通用 DTO 定义（节选）

```java
public class R<T> {
  private int code;          // 0 成功
  private String message;    // ok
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

## 8. 前端页面拆分

### 8.1 路由表

| Path | 组件 | Layout | 说明 |
|---|---|---|---|
| `/` | `LandingPage` | `PublicLayout` | 官网首页 |
| `/login` | `LoginPage`（占位） | `PublicLayout` | 仅 UI |
| `/app/dashboard` | `DashboardPage` | `ConsoleLayout` | 数据中心 |
| `/app/jobs` | `JobListPage` | `ConsoleLayout` | 岗位列表 |
| `/app/jobs/new` | `JobFormPage` | `ConsoleLayout` | 手动创建 |
| `/app/jobs/ai-create` | `JobAiCreatePage` | `ConsoleLayout` | AI 三步创建 |
| `/app/jobs/:id/edit` | `JobFormPage` | `ConsoleLayout` | 编辑 |
| `/app/candidates` | `CandidateListPage` | `ConsoleLayout` | 候选人 |
| `/app/candidates/import` | `ResumeImportDialog` | 弹窗 | 简历导入 |
| `/app/reports/:id` | `AiReportPage` | `ConsoleLayout` | AI 报告 |
| `/app/interviews` | `InterviewPage` | `ConsoleLayout` | 面试 |
| `/app/talent-pool` | `TalentPoolPage` | `ConsoleLayout` | 人才池 |

### 8.2 关键组件

| 组件 | 责任 |
|---|---|
| `ConsoleLayout` | 左侧导航 + 顶部 + 用户卡 + 路由 outlet |
| `SectionCard` | 通用卡片外壳（圆角 + 阴影 + 标题 + extra） |
| `KpiCard` | 数据中心 KPI 卡（数字 + 趋势 + 图标） |
| `StepShell` | AI 三步 / 简历导入步骤条外壳 |
| `AiThinkingOverlay` | AI 推理 Loading + 动效 |
| `TagGroupSelector` | 标签分组选择（skill/exp/general） |
| `CustomTagDialog` | 自定义标签弹窗 |
| `JobFormFields` | 通用岗位表单 |
| `ReportRadarChart` | ECharts 雷达图 |
| `TableColumnSetting` | 表头配置抽屉 |
| `EmptyState` | 空 / 错误 / 加载三态 |

### 8.3 公共约定

- 所有列表必须支持查询、重置、分页（10/20/50）、表头配置。
- 所有异步操作必须呈现 loading、empty、error 三态。
- 所有 AI 调用必须经过 `services/api/ai.ts`，不在组件里硬编码。

---

## 9. 高颜值 UI 设计规范

### 9.1 视觉方向

**soft editorial premium**。融合 Notion 的克制、Figma 的精确、与招聘垂类的「专业温和」。不学 Material 糖果色，不学 Linear 暗黑，不学 Element 默认蓝。整体调性是「白纸上的绿色微光」：白底为主，鼠尾草绿做点缀、温暖阴影做深度、大量留白做呼吸。

Landing Page 走另一条路径：**黑绿科技**：深色底 `#0B1410` + 绿色节点连线动画 + 大字标题 + 单一主按钮。

### 9.2 颜色 Token

```css
:root {
  --color-bg-page:        #F7F9F7;   /* 页面底 */
  --color-bg-surface:     #FFFFFF;   /* 卡片表面 */
  --color-bg-elevated:    #FBFCFB;
  --color-line:           #E5EBE7;   /* 分割线 */
  --color-line-soft:      #F0F4F1;

  --color-brand:          #2E7D5B;   /* 深绿，主按钮 */
  --color-brand-hover:    #246B4D;
  --color-brand-soft:     #E6F4EC;   /* 浅绿背景，高亮当前菜单 */
  --color-brand-active:   #D2EBDE;

  --color-accent-mint:    #6FBE9D;   /* 圆点 / 图表第二色 */
  --color-success:        #2E7D5B;
  --color-warning:        #C58A26;
  --color-danger:         #B04343;

  --color-text-primary:   #0F172A;
  --color-text-secondary: #4B5563;
  --color-text-tertiary:  #98A2B3;
  --color-text-on-brand:  #FFFFFF;
}
```

AntD `theme.token` 同步：colorPrimary=`#2E7D5B`，colorBgLayout=`#F7F9F7`，borderRadius=`12`，borderRadiusLG=`16`，fontFamily=`'Inter','PingFang SC', sans-serif`。

### 9.3 字体

- Display / 数字：`Manrope`（600/700），用于 KPI 数字、报告标题。
- Body / UI：`Inter`（400/500/600），中文 PingFang SC / 思源黑体 回退。
- 数字使用 `font-feature-settings: 'tnum';`，保证 KPI 与表格数字对齐。
- 标题层级：H1 32/40、H2 24/32、H3 18/26、正文 14/22、辅助 12/18。

### 9.4 卡片

- 圆角 16px（主）/ 12px（控件）。
- 阴影：`0 1px 2px rgba(15,23,42,.04), 0 8px 24px rgba(15,23,42,.06)`；hover 加深到 `0 12px 32px rgba(15,23,42,.10)`。
- 卡片内 Padding 24px；分组间距 16px。
- 边框 `1px solid var(--color-line-soft)`，弱化分割感。

### 9.5 表格

- 行高 48px；hover 用 `--color-brand-soft`，不是默认灰。
- 表头：`color-text-tertiary` 12px 字 + 600 字重；底色透明。
- 分页器：右下角简洁风格，提供 `10/20/50` 切换。
- 表头配置抽屉：开关按钮可隐藏字段，状态存 localStorage。
- 状态 Tag：圆形胶囊，`border-radius: 999px`，颜色走 `--color-brand-soft`+`--color-brand`。

### 9.6 按钮

- 主按钮：圆角 10，padding `6 16`，背景 `--color-brand`，hover 加深；禁用态透明度 0.5。
- 次按钮：白底 + 1px 边框 `--color-line`。
- 文字按钮：用于 Step / Tag 选择。
- 不要用渐变按钮；不要用 3D 阴影按钮。
- AI 操作按钮可以在文案前缀 `✨` 或简笔图标，全站克制。

### 9.7 图表（ECharts）

- 主色 `--color-brand`；辅色 `--color-accent-mint`；警示 `#C58A26`；危险 `#B04343`。
- 折线 / 柱形：`smooth:true`、`symbol: 'circle', 6`，网格线 `color-line-soft`。
- 漏斗：`sort: 'descending'`，标签右内白字，块间留 4px gap。
- 雷达：背景透明；轴线 `color-line`；最大最小值固定 0/100；6 维顺序固定。
- 饼图：`radius: ['58%','78%']` + 内圈白底显示总数。
- 图表卡片固定高度（折线 280、漏斗 320、雷达 360），不撑爆页面。

### 9.8 表单

- 标签在控件上方，左对齐，字号 13，字重 500。
- 必填项标 `*`，颜色 `--color-danger`。
- 输入框高度 36，圆角 8，hover 边框 `--color-brand`，focus 边框 + 4px Soft 阴影。
- 日期选择用 `DatePicker.RangePicker`，不直接放 `<input>`。
- 表单分块用 `SectionCard` 包裹，标题右侧 `extra` 加「AI 重新生成」按钮。

### 9.9 步骤条

- AI 创建岗位三步：`StepShell` 组件。
- 当前步骤品牌色高亮；已完成步骤显示 ✓；未到达步骤灰色。
- 步骤之间 2px 圆角连线 `--color-line`。
- 切换使用 Framer Motion `AnimatePresence` 渐入 + 8px Y 位移。

### 9.10 AI 状态动效

- `AiThinkingOverlay`：全屏半透蒙层 + 居中卡片。
- 中心 SVG 同心圆呼吸动画 + 三段文案轮播：
  1. `正在解析自然语言…`
  2. `正在推理标签维度…`
  3. `正在生成结构化字段…`
- 报告生成时显示进度环，从 0 长到 100。
- 动效时长 1.4–2.0s，符合「秒聘」感受。

### 9.11 空 / 加载 / 错误

- 空状态：插画位（SVG 同心圆 + 抽象线条，不使用 emoji）+ 主文案 + 弱文案 + 主按钮。
- 加载：骨架屏优先于 spinner；表格骨架 6 行。
- 错误：顶部红色 toast + 卡片内错误描述 + 「重试」按钮，不裸抛异常。

### 9.12 Landing Page

- 背景：深色 `#0B1410`，叠 SVG 节点动画（圆 + 连线 + 缓慢呼吸）。
- 标题：超大 `Manrope 700`，主标题用渐变白 → 鼠尾草绿；副标题灰白。
- 单一 CTA：「开启秒聘」圆角胶囊按钮，绿 → 透明描边 hover。
- 顶部 logo + 中英切换 + 登录；不堆功能介绍文案。

---

## 10. 分阶段开发计划

### Phase 0｜项目初始化

- 产出：`backend/` Maven 项目骨架；`frontend/` Vite+React+TS 骨架；根目录 `README.md`。
- 验证：`mvn -pl backend spring-boot:run` 启动并访问 `/actuator/health` 200；`npm -C frontend run dev` 打开首页占位。
- 回滚：删目录即可。

### Phase 1｜后端基础框架

- 产出：`R` / `PageR` 信封、`BizException` + `GlobalExceptionHandler`、`CorsConfig`、`OpenApiConfig`、`JacksonConfig`、枚举常量类；统一包结构。
- 验证：Swagger UI `/swagger-ui` 可访问；任意 Controller 返回 `R.ok(...)`。

### Phase 2｜数据库表与基础 API

- 产出：7 张表 + Repository + 实体 + DTO；`/jobs` 完整 CRUD 含分页筛选；H2 启动自动建表，`data/seed.json` 注入 5 个示例岗位。
- 验证：`curl /api/v1/jobs` 返回 5 条数据。

### Phase 3｜前端基础框架 + 高颜值 Layout

- 产出：Vite + AntD 主题 token、`ConsoleLayout`、`PublicLayout`、空 / 错误 / 加载三态组件、表头配置 store、i18n 占位切换。
- 验证：访问 `/app/dashboard` 看到布局骨架 + 「Demo Data」字样；Landing Page 黑绿风格首屏。

### Phase 4｜Dashboard

- 后端：`/dashboard/*` 4 个接口（SQL 聚合 mock）。
- 前端：`DashboardPage` 接入：6 张 KPI 卡 + 折线 + 饼图 + 漏斗 + 部门进度条。
- 验证：新增岗位后 `/jobs` 出现且 dashboard 数字 +1。

### Phase 5｜岗位管理

- 后端：完整 jobs CRUD + 批量 + 状态修改 + dropdown。
- 前端：`JobListPage` + `JobFormPage`（手动）。
- 验证：手动创建岗位全流程；筛选 / 分页 / 表头配置可用。

### Phase 6｜AI 创建岗位流程

- 后端：`/ai/jobs/*` 4 接口 + `MockAiService`；接入 `AiService` 抽象。
- 前端：`JobAiCreatePage` 三步、`StepShell`、`TagGroupSelector`、`CustomTagDialog`、`JobFormFields`、`AiThinkingOverlay`。
- 验证：输入「HRBP」→ 出标签三组 → 加自定义 → 出表单 → 保存 → 列表出现 HRBP。

### Phase 7｜候选人管理 + 简历导入

- 后端：`/candidates`、`/resumes/upload`（本地落盘到 `~/.miaopin/upload/`）、mock 简历文本注入。
- 前端：`CandidateListPage` + `ResumeImportDialog`；PDF/DOCX 类型校验、5MB / 50 文件限制、批量上传 UI。
- 验证：上传文件后候选人出现；记录简历路径。

### Phase 8｜AI 候选人评估报告

- 后端：`/candidates/{id}/start-evaluation`、`/ai/reports/{id}`（含 radar/analysis JSON）。
- 前端：`AiReportPage` + 雷达图 + 评分卡 + 下载 / 分享占位按钮。
- 验证：上传简历 + 启动评估 1.5s 后报告显示，雷达 6 维分数一致可复现。

### Phase 9｜面试管理 + 人才池

- 后端：`/interviews`、`/talent-pool` 全部接口。
- 前端：`InterviewPage`、`TalentPoolPage`，共享 `TableColumnSetting`。
- 验证：候选人 → 安排一面 → 状态一面 → 移入人才池；入职状态变化后 dashboard 完成率刷新。

### Phase 10｜全链路联调

- 产出：从 Landing Page 「开启秒聘」→ Dashboard → 创建岗位（AI）→ 上传候选人简历 → AI 报告 → 安排面试 → 入人才池 → Dashboard 数据回流的完整 demo flow。
- 验证：脚本化 Playwright 录制 60s demo；或人工按 PRD §10 验收清单逐条过。

### Phase 11｜UI 精修与体验优化

- 产出：动效与过渡统一、空 / 加载 / 错误态统一、Loading skeleton、Step 动效、错误降级文案、表头配置默认值优化、文档与一键启动脚本。
- 验证：UI 走查清单勾选；Lighthouse Performance ≥ 90。

---

## 11. 每阶段可复制执行 Prompt

> 每个阶段都可直接粘贴给 Claude。`READ` 指向 PRD 与本 Plan 文件。

### Phase 0｜项目初始化

```
读取 PRD `ai_miaopin_prd_from_video.md` 与 `PLAN.md`。
本阶段不实现业务，只做骨架：
1. 新建 `backend/`（Spring Boot 3.3 + Java 21 + Maven）；
2. 新建 `frontend/`（Vite + React 18 + TypeScript + Ant Design 5）；
3. 根目录加 `README.md` 写启动命令；
4. 后端加 `/actuator/health`，前端跑通空白首屏。
要求：可启动可回滚，不引入业务依赖。
```

### Phase 1｜后端基础框架

```
读取 `PLAN.md` §3.1 / §4.1 / §5.1。
实现公共层：
- R / PageR / ApiError
- BizException + GlobalExceptionHandler
- CorsConfig / OpenApiConfig / JacksonConfig
- 枚举常量类（JobStatusEnum / RecruitTypeEnum / CandidateInterviewStatusEnum / AiGradeEnum）
做到 Swagger UI 可访问；写一个 /api/v1/demo/health 返回 R.ok("ok")。
```

### Phase 2｜数据库表与基础 API

```
读取 `PLAN.md` §6。
实现 7 张表对应的 Entity + Repository + DTO；
实现 /api/v1/jobs CRUD + 筛选 + 分页 + 软删 + 批量删除 + 状态修改；
application-dev 用 H2（MySQL 方言），启动按 `data/seed.json` 注入 5 条示例岗位。
完成后用 curl 验证 `GET /api/v1/jobs?page=1&pageSize=5` 返回 5 条。
```

### Phase 3｜前端基础框架 + 高颜值 Layout

```
读取 `PLAN.md` §9、§5.2、§8。
1. Vite + TS + AntD 5；接入自定义 token（颜色 / 圆角 / 字体）；
2. 引入 ECharts、Framer Motion、dayjs、@tanstack/react-query、zustand、zod；
3. 实现 ConsoleLayout 与 PublicLayout；
4. 通用组件 SectionCard / EmptyState / StepShell / AiThinkingOverlay / TableColumnSetting；
5. 表头配置 store + i18n 占位；
6. Landing Page 深色背景 + 节点动画占位（Framer Motion）。
不要接真实业务接口，仅本地 mock。
```

### Phase 4｜Dashboard

```
读取 `PLAN.md` §7.1、§8。
后端：实现 /api/v1/dashboard/* 4 接口，先聚合 mock 数据。
前端：实现 DashboardPage：6 张 KpiCard、折线、饼图、漏斗、部门横向条。
验证：手动在 H2 加一条岗位，dashboard 数字应 +1。
```

### Phase 5｜岗位管理

```
读取 `PLAN.md` §7.2、§8。
后端：完整 JobController / Service / Repository；表头配置暂不存接口。
前端：JobListPage + JobFormPage（手动），全部走接口，不留 mock。
```

### Phase 6｜AI 创建岗位流程

```
读取 `PLAN.md` §7.3、§8。
后端：实现 AiService 抽象 + MockAiService；
实现 /ai/jobs/* 4 接口；保存入口 /ai/jobs/save 走 JobService。
前端：JobAiCreatePage 三步：
Step1 输入 → Step2 TagGroupSelector + CustomTagDialog → Step3 JobFormFields + JD 段落。
StepShell + AiThinkingOverlay 用于加载。
```

### Phase 7｜候选人管理 + 简历导入

```
读取 `PLAN.md` §7.4、§7.5、§8。
后端：Candidate CRUD + 批量 + 移入人才池；
实现 /resumes/upload（multipart）落盘到 ~/.miaopin/upload/；
parsed_text 写入示例 mock 简历文本。
前端：CandidateListPage + ResumeImportDialog；
PDF/DOCX 校验、5MB / 50 上限、批量上传 + 进度。
```

### Phase 8｜AI 候选人评估报告

```
读取 `PLAN.md` §7.6、§8。
后端：/candidates/{id}/start-evaluation、/ai/reports/{id}；
radar_json 6 维、analysis_json 多条；
分数 seedRandom(candidateId ^ jobId)。
前端：AiReportPage，ReportRadarChart（ECharts）+ 评分卡 + 下载/分享占位。
```

### Phase 9｜面试管理 + 人才池

```
读取 `PLAN.md` §7.7、§7.8、§8。
后端：Interview + TalentPool 完整接口。
前端：InterviewPage / TalentPoolPage，共享 TableColumnSetting；
更新状态时回流 dashboard。
```

### Phase 10｜全链路联调

```
按 PRD §10 验收清单逐条核对；从 Landing Page 到 Dashboard 的完整流程不报错；
脚本化一条 curl 链：
landing → 创建岗位（AI）→ 上传简历 → 启动评估 → 拉报告 → 安排一面 → 移入人才池 → dashboard 数据回流。
修任何发现的口径不一致。
```

### Phase 11｜UI 精修与体验优化

```
读取 `PLAN.md` §9。
统一动效（Step / Loading / Empty）；
统一 Loading skeleton；
统一表单分块；
压缩包大小、移除 console.log；
写一键启动脚本（根目录 start.sh）；
更新 README + 一张截图。
```

---

## 附录 A：枚举与常量表

| 枚举 | 取值 |
|---|---|
| JobStatus | 草稿 / 进行中 / 暂停 / 已关闭 / 已完成 |
| RecruitType | 社招 / 校招 / 内推 / 外包 / 实习 |
| WorkType | 全职 / 兼职 / 实习 |
| CandidateInterviewStatus | 待筛选 / 待评估 / 评估中 / 一面 / 二面 / 三面 / Offer / 已入职 / 已淘汰 |
| AiReportStatus | 未评估 / 评估中 / 评估成功 / 评估失败 |
| AiGrade | A / B / C / D |
| AiConclusion | 强烈推荐 / 建议推进 / 谨慎推进 / 暂不建议推进 / 不推荐 |
| RiskLevel | 低 / 中低 / 中 / 中高 / 高 |
| PoolStatus | in_pool / not_in_pool |

---

## 附录 B：Mock AI 返回样例

`POST /api/v1/ai/jobs/analyze-description`，请求：`{"text":"HRBP"}`，响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "tagsByGroup": {
      "skill":      ["招聘管理","员工关系","绩效管理","薪酬福利","组织发展","人才发展","劳动法规"],
      "experience": ["业务伙伴角色","跨部门协同","组织变革管理","人才梯队建设","员工关系处理"],
      "general":    ["沟通协调","战略思维","问题解决","影响力","抗压能力","服务意识"]
    },
    "draft": {
      "name": "HRBP",
      "recruitType": "社招",
      "education": "本科",
      "experience": "5-8年",
      "category": "运营类",
      "salaryMin": 25,
      "salaryMax": 35,
      "salaryMonths": "13-14薪",
      "reason": "新增编制",
      "isKeyPosition": false,
      "hcCount": 1,
      "workType": "全职",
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

`POST /api/v1/candidates/{id}/evaluate`，响应 `data`：

```json
{
  "reportNo": "REP-20260630-A96C7B",
  "score": 23,
  "grade": "C",
  "conclusion": "暂不建议推进",
  "matchRate": 67,
  "resumeCredibility": 70,
  "riskLevel": "中高",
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
  "status": "评估成功"
}
```

---

## 附录 C：待产品确认清单（来自 PRD §11）

| # | 问题 | 决定方式 |
|---|---|---|
| 1 | offer 岗位指标口径 | 默认按「已发出 Offer 的候选人关联岗位数」 |
| 2 | 招聘完成率口径 | 默认「本期 HC 已入职数 / HC 数」 |
| 3 | 关键岗位定义 | 用 `job.is_key_position = true` |
| 4 | 入职转化率 | 默认「已入职 / 已安排面试」 |
| 5 | 字段名差异 | 本轮沿用 PRD 表述，表名统一 `recruit_type` |
| 6 | 第三步名称 | 用「岗位确认」 |
| 7 | 统招 / 编招字段 | 本轮先用 `recruit_type` 替代 |
| 8 | 报告 70% 字段 | 用 `resume_credibility`（简历可信度） |
| 9-11 | 第三方同步 | P2，明确不做 |
| 12 | 模型版本 | 报告 JSON 增加 `model_version` 字段（固定 `"mock-v1"`） |
| 13 | 敏感信息脱敏 | P2 |
| 14 | 角色权限 | P2，本轮无登录鉴权 |
| 15 | 多租户 | P2 |

---

> 完。下一步：用 Phase 0 的 Prompt 让 Claude 搭骨架。
