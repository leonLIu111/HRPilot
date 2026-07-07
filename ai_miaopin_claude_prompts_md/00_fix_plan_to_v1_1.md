# 00｜先修正 Claude 的 PLAN：输出 PLAN_v1.1.md

你是资深 Java 后端 + React 前端全栈架构师。现在不要写代码，只修正开发计划。

请读取：

- `ai_miaopin_prd_from_video.md`
- 当前 Claude 输出的 `PLAN.md` 或阶段计划文档

目标：输出一份可真正执行的 `PLAN_v1.1.md`。

## 必须修正的问题

### 1. Phase 2 必须拆细

原来的 Phase 2 如果同时做表、Entity、API、Dashboard、Candidate，会让 Claude Code 一次写太多文件，后面不好审。

请拆成：

- Phase 2A：领域模型 / 枚举 / schema.sql / data.sql / Entity / Repository
- Phase 2B：Job 模块基础 API
- Phase 2C：Candidate + Dashboard 基础 API

每个阶段都必须有明确输入、输出、验收标准。

### 2. API 路径统一

统一使用 `/api/v1` 前缀。

建议路径：

- Dashboard：`/api/v1/dashboard/*`
- Job：`/api/v1/jobs/*`
- AI 岗位创建：`/api/v1/ai/jobs/*`
- Candidate：`/api/v1/candidates/*`
- Resume：`/api/v1/resumes/*`
- AI 报告：`/api/v1/ai/reports/*`
- Candidate 评估：`/api/v1/candidates/{id}/evaluation`
- Interview：`/api/v1/interviews/*`
- Talent Pool：`/api/v1/talent-pool/*`

不要同一个功能出现两套路由。

### 3. 枚举必须标准化

数据库只存英文 code，前端展示中文 label。

示例：

| 枚举 | DB code | 中文展示 |
|---|---|---|
| 招聘状态 | `RECRUITING` | 招聘中 |
| 招聘状态 | `PAUSED` | 已暂停 |
| 招聘类型 | `SOCIAL_RECRUITMENT` | 社招 |
| 招聘类型 | `CAMPUS_RECRUITMENT` | 校招 |
| 面试状态 | `PENDING` | 待安排 |
| 面试状态 | `PASSED` | 已通过 |
| AI等级 | `A` | A 级推荐 |

要求输出完整枚举表：

- enum name
- code
- label
- 适用模块
- 是否入库

### 4. Dashboard 指标口径固定

每个指标必须说明：

- 指标名
- 中文展示名
- 来源表
- 统计字段
- 统计逻辑
- 第一版是否 mock
- 后续真实 SQL 口径

必须覆盖：

- 人才库总数
- 参与面试人数
- offer 岗位数
- 入职数
- 招聘完成率
- 关键岗位完成率
- 到岗率
- 入职转化率

### 5. Design System 前置

高颜值不是 Phase 11 才补。

必须在 Phase 3 先建立：

- color tokens
- typography
- spacing
- radius
- shadow
- button style
- card style
- table style
- form style
- empty/loading/error state
- AI analyzing state

Phase 11 只做精修，不做风格重建。

### 6. 后端技术选择必须收口

请在 `PLAN_v1.1.md` 里明确：

- Java 版本：Java 17 或 21，二选一并说明
- Spring Boot 版本范围
- Maven
- ORM：MyBatis Plus 或 Spring Data JPA，二选一并说明
- H2 用于 MVP，本地可快速启动；schema 兼容后续 MySQL
- OpenAPI/Swagger
- Lombok 是否使用

不要两套方案并列不决。

### 7. 前端技术选择必须收口

请在 `PLAN_v1.1.md` 里明确：

- React + Vite + TypeScript
- Ant Design 5
- ProComponents 是否使用，以及用在哪些页面
- ECharts 或 Recharts，二选一并说明
- React Router
- Axios
- Framer Motion 是否使用，只用于哪些动效

### 8. MVP 边界必须写清楚

P0 必做：

- Landing Page
- Dashboard
- 岗位管理
- AI 创建岗位三步流程
- 候选人管理
- 简历导入 mock
- AI 评估报告 mock
- 面试管理
- 人才池
- 全链路演示

P1 后做：

- 登录权限
- 真实 AI 接入
- 真实简历解析
- 真实第三方招聘平台同步
- 文件持久化存储
- 审计日志
- 复杂角色权限

暂不做：

- 微服务
- Docker/K8s
- 消息队列
- 真实支付/商业化
- 生产级安全体系

## 输出要求

请输出完整 `PLAN_v1.1.md`，结构如下：

# AI秒聘全栈开发计划 PLAN_v1.1

## 1. PRD 理解摘要
## 2. MVP 边界
## 3. 技术栈最终选择
## 4. 总体架构
## 5. 后端目录结构
## 6. 前端目录结构
## 7. 枚举与状态模型
## 8. 数据库表设计
## 9. API 契约总览
## 10. Dashboard 指标口径
## 11. 前端 Design System 规范
## 12. 分阶段开发计划
## 13. 每阶段验收标准
## 14. 风险与待确认项

注意：不要写代码，只输出计划。
