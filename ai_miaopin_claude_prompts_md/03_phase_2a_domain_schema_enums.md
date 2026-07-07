# 03｜Phase 2A：领域模型、枚举、数据库表

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 `backend/` 代码

本阶段目标：只建立后端领域模型、枚举、数据库 schema 和初始化数据。不要写业务 API。

## 任务范围

实现：

1. 统一枚举定义
2. Entity
3. Repository / Mapper 基础接口
4. `schema.sql`
5. `data.sql`
6. H2 控制台配置，如项目允许

## 核心表

必须覆盖：

1. `job`
2. `job_ai_tag`
3. `candidate`
4. `resume_file`
5. `ai_evaluation_report`
6. `interview`
7. `talent_pool_record`

可选：

8. `dashboard_metric_snapshot`

## 枚举要求

数据库只存英文 code，前端展示中文 label。

请至少定义这些枚举：

### JobStatus

- `DRAFT`：草稿
- `RECRUITING`：招聘中
- `PAUSED`：已暂停
- `CLOSED`：已关闭

### RecruitmentType

- `SOCIAL_RECRUITMENT`：社招
- `CAMPUS_RECRUITMENT`：校招
- `INTERNAL_TRANSFER`：内部转岗

### JobCategory

- `TECH`：技术
- `PRODUCT`：产品
- `DESIGN`：设计
- `MARKETING`：市场
- `SALES`：销售
- `HR`：人力资源
- `OPERATION`：运营
- `OTHER`：其他

### AiTagType

- `SKILL`：技能维度
- `EXPERIENCE`：经验维度
- `COMPETENCY`：通用能力

### CandidateStatus

- `NEW`：新导入
- `EVALUATING`：评估中
- `EVALUATED`：已评估
- `INTERVIEWING`：面试中
- `OFFERED`：已发 Offer
- `HIRED`：已入职
- `REJECTED`：已淘汰
- `TALENT_POOL`：已入库

### AiEvaluationGrade

- `A`：A 级推荐
- `B`：B 级可面试
- `C`：C 级待观察
- `D`：D 级不推荐

### InterviewStatus

- `PENDING`：待安排
- `SCHEDULED`：已安排
- `PASSED`：已通过
- `FAILED`：未通过
- `CANCELLED`：已取消

### OnboardingStatus

- `NOT_STARTED`：未开始
- `OFFER_SENT`：Offer 已发
- `ACCEPTED`：已接受
- `ONBOARDED`：已入职
- `DECLINED`：已拒绝

## 表设计要求

每张表必须有：

- `id`
- `created_at`
- `updated_at`
- `deleted`

如果使用 JPA，请处理好字段命名与枚举存储。
如果使用 MyBatis Plus，请配置逻辑删除字段。

## 数据初始化要求

`data.sql` 至少插入：

- 5 个岗位
- 8 个候选人
- 3 个简历文件记录
- 5 个 AI 评估报告
- 5 个面试记录
- 3 个人才池记录
- 若干 job_ai_tag

数据要能支撑后续 Dashboard 展示，不要全是空数据。

## 禁止事项

- 不要实现 Controller。
- 不要实现复杂业务 Service。
- 不要写前端代码。
- 不要接真实 AI。
- 不要把中文 label 入库。

## 验收标准

- 后端能启动并初始化 H2 数据。
- 表结构正确。
- 初始化数据可查。
- 枚举入库为英文 code。
- Maven 编译通过。

## 输出格式

# Phase 2A 领域模型与数据库结果

## 1. 修改文件列表
## 2. 枚举清单
## 3. 数据库表清单
## 4. 初始化数据说明
## 5. H2 访问方式
## 6. 编译 / 启动检查
## 7. 待确认字段


---

# 通用执行护栏

执行前请先复述你理解的本阶段目标，然后再改代码。

必须遵守：

1. 只做本阶段范围，不要顺手做下一阶段。
2. 不要引入不必要依赖。
3. 不要大规模重构无关代码。
4. 不要删除已有可运行功能。
5. 后端必须保持 Controller / Service / Repository(or Mapper) / DTO / Entity 分层。
6. Controller 不写业务逻辑。
7. Entity 不直接暴露给前端。
8. 枚举入库统一使用英文 code，前端展示中文 label。
9. 前端不要把 API、状态、样式全部塞进页面组件。
10. AI 功能先 Mock，但必须保留 service 接口，方便后续替换真实 AI。
11. 如果 PRD 不明确，使用合理默认值实现，并在输出中标记「待确认」。
12. 每阶段完成后必须输出：
    - 修改文件列表
    - 核心实现说明
    - 如何启动
    - 如何验证
    - 存在问题
    - 下一阶段建议
13. 最后必须运行必要检查：
    - 后端：Maven 编译 / 测试 / 启动检查
    - 前端：TypeScript 检查 / build 检查
