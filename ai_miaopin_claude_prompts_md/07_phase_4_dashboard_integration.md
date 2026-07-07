# 07｜Phase 4：Dashboard 前后端联调

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 backend / frontend 代码

本阶段目标：实现数据中心 Dashboard，从 Java 后端 API 获取真实响应结构，前端不在页面内写死 mock。

## 后端 API

必须使用已有或完善以下接口：

```text
GET /api/v1/dashboard/overview
GET /api/v1/dashboard/candidate-trend
GET /api/v1/dashboard/job-category
GET /api/v1/dashboard/funnel
GET /api/v1/dashboard/department-progress
```

如接口已存在，只允许补齐字段和口径，不要随意改路径。

## Dashboard 页面模块

### 1. 页面标题区

- 标题：数据中心
- 副标题：实时查看招聘流程、候选人转化和关键岗位进度
- 右侧：日期范围筛选 + 刷新按钮

### 2. KPI 卡片区

展示：

- 人才库总数
- 参与面试人数
- Offer 岗位数
- 入职数
- 招聘完成率
- 关键岗位完成率
- 到岗率
- 入职转化率

每张卡片需要：

- 指标名
- 指标值
- 趋势或辅助说明
- 小图标
- 柔和背景层次

### 3. 图表区

- 候选人趋势折线图
- 岗位类别分布图
- 招聘漏斗分析
- 部门岗位招聘完成率

## 前端要求

新增或完善：

```text
src/api/dashboardApi.ts
src/types/dashboard.ts
src/pages/DashboardPage/index.tsx
src/components/dashboard/KpiCard.tsx
src/components/dashboard/ChartCard.tsx
src/components/dashboard/RecruitmentFunnel.tsx
src/components/dashboard/DepartmentProgress.tsx
```

## 状态处理

必须处理：

- Loading
- Empty
- Error
- Refreshing

错误时页面不能白屏。

## 高颜值要求

- Dashboard 必须像 SaaS 数据看板，不是普通后台卡片堆叠。
- 图表颜色与品牌绿色统一，避免大红大紫。
- 卡片有层次，但不要重阴影。
- 图表标题区要精致，有说明文案。
- KPI 数值要有视觉重点。

## 禁止事项

- 不要把 API 数据直接 any 到处传。
- 不要在页面内硬编码大段 mock。
- 不要改已经统一好的 API 前缀。
- 不要新增无关业务功能。

## 验收标准

- 前端从后端 API 获取数据。
- 刷新页面后仍可展示。
- 日期筛选至少能触发重新请求；如果后端暂不处理，标记 TODO。
- Loading / Error / Empty 状态存在。
- `npm run build` 通过。
- 后端编译通过。

## 输出格式

# Phase 4 Dashboard 联调结果

## 1. 后端 API
## 2. 前端页面
## 3. 数据结构
## 4. 视觉效果说明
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
