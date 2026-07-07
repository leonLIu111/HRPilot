# 05｜Phase 2C：Candidate + Dashboard 基础 API

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 `backend/` 代码

本阶段目标：实现候选人基础 API 和 Dashboard 基础 API。不要实现 AI 评估报告详情，不要写前端。

## A. Candidate API

统一前缀：

```text
/api/v1/candidates
```

### 必须实现

```text
GET    /api/v1/candidates
GET    /api/v1/candidates/{id}
POST   /api/v1/candidates
PUT    /api/v1/candidates/{id}
PATCH  /api/v1/candidates/{id}/status
DELETE /api/v1/candidates/{id}
DELETE /api/v1/candidates/batch
```

查询参数：

- `keyword`：姓名 / 联系方式模糊搜索
- `status`
- `targetJobId`
- `evaluationGrade`
- `pageNum`
- `pageSize`

DTO 至少包括：

- `CandidateQueryRequest`
- `CandidateCreateRequest`
- `CandidateUpdateRequest`
- `CandidateStatusUpdateRequest`
- `CandidateResponse`
- `CandidateDetailResponse`

校验：

- 姓名不能为空。
- 联系方式可以为空，但如果填写要格式基本合理。
- status 必须是合法 code。
- targetJobId 如果不为空，必须存在。

## B. Dashboard API

统一前缀：

```text
/api/v1/dashboard
```

### 必须实现

```text
GET /api/v1/dashboard/overview
GET /api/v1/dashboard/candidate-trend
GET /api/v1/dashboard/job-category
GET /api/v1/dashboard/funnel
GET /api/v1/dashboard/department-progress
```

Dashboard 第一版可以基于初始化数据统计，也可以部分 mock，但必须在代码里标注口径。

### 指标口径

必须按 `PLAN_v1.1.md` 的 Dashboard 指标口径实现。

如果暂时无法真实统计：

- service 方法中明确 `TODO: replace with real SQL when data model is complete`
- response 字段保持稳定，不要后面改结构

## C. 分层要求

Candidate 和 Dashboard 分包清晰：

```text
candidate/
├── controller
├── service
├── repository 或 mapper
├── dto
└── entity

dashboard/
├── controller
├── service
└── dto
```

## 禁止事项

- 不要实现简历上传。
- 不要实现 AI 报告详情。
- 不要实现面试和人才池。
- 不要写前端。
- 不要引入复杂统计框架。

## 验收标准

- Candidate API 可增删改查。
- Candidate 筛选、分页可用。
- Dashboard 五个接口可返回稳定结构。
- Swagger 可查看全部接口。
- Maven 编译通过。

## 输出格式

# Phase 2C Candidate + Dashboard API 结果

## 1. 修改文件列表
## 2. Candidate API 列表
## 3. Dashboard API 列表
## 4. Dashboard 指标口径实现说明
## 5. 示例请求 / 响应
## 6. 编译 / 启动检查
## 7. 未完成但已预留的内容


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
