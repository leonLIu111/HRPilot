# 09｜Phase 6：AI 创建岗位三步流程

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 backend / frontend 代码

本阶段目标：实现「自然语言招聘需求 → AI 标签 → 岗位结构化表单 → 保存岗位」完整流程。

## 后端 API

统一前缀：

```text
/api/v1/ai/jobs
```

### 1. 分析招聘需求

```text
POST /api/v1/ai/jobs/analyze-requirement
```

Request：

```json
{
  "requirementText": "我需要招聘一个 HRBP，负责员工关系、组织发展和业务部门沟通"
}
```

Response：

```json
{
  "suggestedTitle": "HRBP",
  "jobCategory": "HR",
  "recruitmentType": "SOCIAL_RECRUITMENT",
  "confidence": 0.86,
  "tags": [
    { "type": "SKILL", "name": "员工关系", "confidence": 0.91 },
    { "type": "EXPERIENCE", "name": "3-5年HRBP经验", "confidence": 0.84 },
    { "type": "COMPETENCY", "name": "跨部门沟通", "confidence": 0.88 }
  ]
}
```

### 2. 根据标签生成岗位草稿

```text
POST /api/v1/ai/jobs/generate-draft
```

输入：招聘需求 + 选中标签。

输出：岗位结构化表单草稿。

### 3. 保存岗位

复用：

```text
POST /api/v1/jobs
```

## 后端要求

- 新建 `AiJobService` 或等效服务。
- 第一版使用 Mock AI，不接真实大模型。
- AI Mock 不能写在 Controller 里。
- 对 HRBP、Java 后端、产品经理等常见输入，生成相对合理的标签。
- 输入过短时返回低 confidence，但不要直接失败，除非为空。

## 前端页面

路径：

```text
/jobs/create-ai
```

### Step 1：招聘需求描述

- 大输入框
- 示例 chips：HRBP / Java 后端 / 产品经理 / UI 设计师
- 输入为空不能下一步
- 输入过短提示“信息较少，AI 结果可能不稳定”
- 点击“开始 AI 分析”调用后端

### Step 2：AI 标签匹配

- 展示 AI 分析动效
- 标签分组：技能维度 / 经验维度 / 通用能力
- 每个标签可选中 / 取消
- 展示 confidence，但不要太技术化
- 支持添加自定义标签
- 支持上一步 / 下一步

### Step 3：岗位结构化表单

字段：

- 岗位名称
- 招聘类型
- 岗位类别
- 部门
- 招聘人数
- 薪酬范围
- 岗位职责
- 任职资格
- AI 标签

用户可编辑。

保存成功后跳转岗位管理，并能看到新岗位。

## 高颜值要求

- Stepper 要像 AI SaaS 流程，不要普通表单步骤条。
- AI 分析状态使用 `AiThinkingIndicator`，不要普通转圈。
- 标签卡片要精致，有选中态。
- Step 3 表单要分组，不要密密麻麻。
- 页面整体有“AI 正在辅助创建岗位”的产品感。

## 禁止事项

- 不要接真实大模型。
- 不要前端硬编码 AI 返回结果。
- 不要把三步状态写乱。
- 不要把保存岗位逻辑绕过 Job API。
- 不要做权限和审批流。

## 验收标准

- 输入 HRBP 可生成 HR 相关标签。
- 标签可选择 / 取消 / 新增。
- 可生成岗位草稿。
- 草稿可编辑。
- 保存后岗位列表出现新岗位。
- Loading / Error 状态完整。
- 前后端检查通过。

## 输出格式

# Phase 6 AI 创建岗位结果

## 1. 后端 AI Mock API
## 2. 前端三步流程
## 3. 状态管理说明
## 4. 数据流说明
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
