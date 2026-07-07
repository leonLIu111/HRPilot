# 06｜Phase 3：前端高颜值 Design System + Layout

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 `frontend/` 代码

本阶段目标：先建立高颜值前端基础框架和 Design System，再做业务页面。不要直接开始写 Dashboard 业务数据。

## 核心要求

这个项目不是普通后台管理系统。目标视觉是：

```text
高端 AI 招聘 SaaS
浅色专业后台
绿色品牌主色
大圆角卡片
柔和阴影
清晰数据层级
克制 AI 感
```

不要：

- 默认 Ant Design 模板感
- 灰扑扑 CMS 后台
- 暗黑科技后台
- 满屏渐变
- 花哨但不可读
- 把 UI 精修拖到 Phase 11 才做

## 技术要求

按 PLAN_v1.1 执行，默认：

- React + Vite + TypeScript
- Ant Design 5
- React Router
- Axios
- ECharts 或 Recharts
- Framer Motion 仅用于轻动效

## 目录结构

整理为：

```text
src/
├── api
│   ├── client.ts
│   └── types.ts
├── assets
├── components
│   ├── common
│   ├── layout
│   ├── charts
│   └── ai
├── pages
│   ├── LandingPage
│   ├── DashboardPage
│   ├── JobManagementPage
│   ├── CandidateManagementPage
│   ├── InterviewManagementPage
│   ├── TalentPoolPage
│   └── HelpCenterPage
├── routes
├── styles
│   ├── tokens.css
│   ├── global.css
│   └── antdTheme.ts
├── types
└── utils
```

## 必须建立的 Design Tokens

在 `tokens.css` 或等效文件中定义：

### Colors

- `--color-brand-50`
- `--color-brand-100`
- `--color-brand-500`
- `--color-brand-600`
- `--color-bg-page`
- `--color-bg-card`
- `--color-text-primary`
- `--color-text-secondary`
- `--color-border-soft`
- `--color-danger`
- `--color-warning`
- `--color-success`

建议品牌方向：浅绿色 / 青绿色，不要刺眼荧光绿。

### Radius

- `--radius-sm`
- `--radius-md`
- `--radius-lg`
- `--radius-xl`

### Shadow

- `--shadow-card`
- `--shadow-elevated`

### Spacing

基础间距统一，不要每个页面随便写。

## Ant Design Theme

必须配置：

- 主色
- 圆角
- 字体
- Button
- Card
- Table
- Form
- Tag
- Modal

要求：AntD 是基础组件，不是视觉终点。必须通过 token 和组件封装做出产品感。

## 必须实现的基础页面

### LandingPage

- 黑绿科技感但克制
- 大标题：AI 秒聘
- 副标题：让招聘流程从“人工筛选”变成“AI 辅助推进”
- CTA：开启秒聘
- 点击进入 `/dashboard`

Landing 可以比后台更有科技感，但不要像廉价 AI 官网。

### 后台 Layout

- 左侧 Sidebar
- 顶部 Header
- 内容区域 PageContainer
- 当前路由高亮
- 用户信息区域
- 顶部可以有产品名、搜索入口、帮助入口

菜单：

- 数据中心
- 岗位管理
- 候选人管理
- 面试管理
- 人才池
- 帮助中心

### 占位页

每个页面先放高质量占位，不要空白。

## 必须实现的通用组件

- `AppLayout`
- `Sidebar`
- `TopHeader`
- `PageContainer`
- `SectionHeader`
- `GlassCard` 或 `SoftCard`
- `PrimaryButton`
- `EmptyState`
- `LoadingState`
- `ErrorState`
- `AiThinkingIndicator`
- `StatusTag`

## API Client

实现 Axios 封装：

- baseURL：`/api/v1`
- 统一解包 `ApiResponse`
- 统一错误提示
- 超时配置

不要在页面里直接裸写 axios。

## 禁止事项

- 不要实现 Dashboard 真实业务。
- 不要写 Job/Candidate 业务页面。
- 不要使用默认 AntD Layout 直接糊出来。
- 不要把样式全部写 inline。
- 不要引入多个 UI 框架。

## 验收标准

- 首页到后台路由可走通。
- 后台 Layout 高颜值，不像默认模板。
- Design Tokens 已建立。
- AntD Theme 已配置。
- API client 已封装。
- 占位页面风格统一。
- `npm run build` 通过。

## 输出格式

# Phase 3 前端 Design System + Layout 结果

## 1. 修改文件列表
## 2. 页面结构
## 3. Design Tokens
## 4. AntD Theme 配置
## 5. 通用组件
## 6. 路由结构
## 7. 启动 / build 检查
## 8. 视觉自检

视觉自检必须回答：

- 是否还有默认 AntD 模板感？
- 是否像高端 AI 招聘 SaaS？
- 是否留白足够？
- 是否主色统一？
- 是否适合继续扩展业务页面？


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
