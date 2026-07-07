# 04｜Phase 2B：Job 模块基础 API

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 `backend/` 代码

本阶段目标：只实现岗位管理 Job 模块的后端 API。不要做 Candidate、Dashboard、前端页面。

## API 前缀

统一使用：

```text
/api/v1/jobs
```

## 必须实现的 API

### 1. 分页查询岗位

```text
GET /api/v1/jobs
```

查询参数：

- `keyword`：岗位名称模糊搜索
- `recruitmentType`：招聘类型 code
- `jobCategory`：岗位类别 code
- `status`：岗位状态 code
- `pageNum`
- `pageSize`

返回分页结构。

### 2. 查看岗位详情

```text
GET /api/v1/jobs/{id}
```

返回岗位详情 + AI 标签列表。

### 3. 创建岗位

```text
POST /api/v1/jobs
```

请求体至少包含：

- `title`
- `recruitmentType`
- `jobCategory`
- `status`
- `department`
- `headcount`
- `salaryMin`
- `salaryMax`
- `jobDescription`
- `jobRequirement`
- `tags`

### 4. 更新岗位

```text
PUT /api/v1/jobs/{id}
```

### 5. 修改岗位状态

```text
PATCH /api/v1/jobs/{id}/status
```

请求：

```json
{
  "status": "RECRUITING"
}
```

### 6. 删除岗位

```text
DELETE /api/v1/jobs/{id}
```

使用逻辑删除。

### 7. 批量删除岗位

```text
DELETE /api/v1/jobs/batch
```

请求：

```json
{
  "ids": [1, 2, 3]
}
```

## 分层要求

必须有：

```text
job/
├── controller
├── service
├── repository 或 mapper
├── dto
├── entity
└── converter 或 assembler（如需要）
```

DTO 至少包括：

- `JobQueryRequest`
- `JobCreateRequest`
- `JobUpdateRequest`
- `JobStatusUpdateRequest`
- `JobResponse`
- `JobDetailResponse`

## 校验要求

- 岗位名称不能为空。
- 招聘人数必须大于 0。
- salaryMin <= salaryMax。
- 枚举 code 不合法时返回参数错误。
- 删除不存在 id 时返回业务异常。

## 禁止事项

- 不要实现 AI 创建岗位。
- 不要实现 Candidate。
- 不要实现 Dashboard。
- 不要写前端。
- 不要把 Entity 直接作为 response。

## 验收标准

- API 可在 Swagger 中看到。
- 分页查询可用。
- 筛选可用。
- 创建岗位后可查询到。
- 修改状态可用。
- 删除为逻辑删除。
- Maven 编译通过。

## 输出格式

# Phase 2B Job API 结果

## 1. 修改文件列表
## 2. API 列表
## 3. DTO 说明
## 4. 校验规则
## 5. 示例请求 / 响应
## 6. Swagger 验证方式
## 7. 编译 / 启动检查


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
