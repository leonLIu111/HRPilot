# 08｜Phase 5：岗位管理前后端联调

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 backend / frontend 代码

本阶段目标：实现岗位管理完整页面，并联调 Java Job API。

## 后端 API

使用并补齐：

```text
GET    /api/v1/jobs
GET    /api/v1/jobs/{id}
POST   /api/v1/jobs
PUT    /api/v1/jobs/{id}
PATCH  /api/v1/jobs/{id}/status
DELETE /api/v1/jobs/{id}
DELETE /api/v1/jobs/batch
```

不要新增第二套路由。

## 前端页面结构

路径：

```text
/jobs
```

模块：

### 1. 页面标题区

- 标题：岗位管理
- 副标题：统一管理岗位 JD、招聘状态和 AI 标签
- 主按钮：新建岗位

### 2. 查询卡片

字段：

- 岗位名称 keyword
- 招聘类型 recruitmentType
- 岗位类别 jobCategory
- 招聘状态 status
- 查询
- 重置

### 3. 操作区

- 新建岗位下拉
  - 手动创建
  - AI 创建
  - 模板导入
- 批量删除
- 配置表头，占位即可

### 4. 岗位表格

字段：

- 复选框
- 岗位名称
- 招聘类型
- 岗位类别
- 招聘状态
- 招聘人数
- 薪酬范围
- AI 标签数量
- 更新时间
- 操作

操作：

- 查看
- 编辑
- 修改状态
- 删除

## 前端文件建议

```text
src/api/jobApi.ts
src/types/job.ts
src/pages/JobManagementPage/index.tsx
src/components/jobs/JobFilter.tsx
src/components/jobs/JobTable.tsx
src/components/jobs/NewJobDropdown.tsx
src/components/jobs/JobFormModal.tsx
src/components/jobs/JobDetailDrawer.tsx
```

## 高颜值要求

- 查询区是轻卡片，不要像老后台筛选表单。
- 状态使用统一 StatusTag。
- 表格行高舒服，操作按钮克制。
- 新建岗位按钮突出，但不要廉价渐变。
- 空状态要说明“暂无岗位，可通过 AI 创建第一个岗位”。

## 交互要求

- 查询调用后端 API。
- 重置清空筛选并重新请求。
- 分页由后端返回。
- 删除必须二次确认。
- 批量删除必须无选择时禁用。
- 点击 AI 创建跳转 `/jobs/create-ai`。
- 手动创建可以弹出表单并调用 `POST /api/v1/jobs`。
- 模板导入暂时弹出“后续支持”。

## 禁止事项

- 不要在前端伪造岗位数据绕过后端。
- 不要把 enum 中文 label 提交到后端。
- 不要把表格写成一个巨型组件。
- 不要实现 AI 创建流程，那是下一阶段。

## 验收标准

- 岗位列表可展示。
- 查询 / 重置 / 分页可用。
- 新建手动岗位可用。
- 删除 / 批量删除可用。
- 修改状态可用。
- 跳转 AI 创建可用。
- 前后端 build / 编译通过。

## 输出格式

# Phase 5 岗位管理结果

## 1. 后端变更
## 2. 前端变更
## 3. API 联调结果
## 4. 页面交互说明
## 5. 如何验证
## 6. 自检结果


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
