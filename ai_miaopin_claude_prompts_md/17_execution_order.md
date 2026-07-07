# 17｜AI秒聘 Claude Code 执行顺序

不要直接从写代码开始。

## 推荐顺序

```text
00_fix_plan_to_v1_1.md
↓
01_phase_0_project_init.md
↓
02_phase_1_backend_foundation.md
↓
03_phase_2a_domain_schema_enums.md
↓
04_phase_2b_job_api.md
↓
05_phase_2c_candidate_dashboard_api.md
↓
06_phase_3_frontend_design_system_layout.md
↓
07_phase_4_dashboard_integration.md
↓
08_phase_5_job_management.md
↓
09_phase_6_ai_job_creation.md
↓
10_phase_7_candidate_resume_import.md
↓
11_phase_8_ai_evaluation_report.md
↓
12_phase_9_interview_talent_pool.md
↓
13_phase_10_full_chain_integration.md
↓
14_phase_11_ui_polish.md
```

## 建议插入审查点

在这些阶段后插入 `16_api_contract_review_prompt.md`：

```text
Phase 2C 后
Phase 6 后
Phase 8 后
Phase 10 前
```

## 每阶段执行原则

每次只发一个阶段提示词。

不要把多个阶段合并给 Claude Code。

错误示例：

```text
请完成 Phase 2A、2B、2C，并顺便把前端接上。
```

正确示例：

```text
请只执行 Phase 2A：领域模型、枚举、数据库表。
```

## 你审核 Claude 输出时重点看什么

### 后端

- Controller 是否写业务逻辑
- Entity 是否直接返回给前端
- enum 是否中文入库
- API 是否出现第二套路由
- Service 是否过大
- DTO 是否缺失校验

### 前端

- 是否默认 AntD 模板感
- 页面组件是否过大
- API 是否统一封装
- 类型是否 any 滥用
- Loading / Error / Empty 是否缺失
- 表格和表单是否丑

### 产品

- 是否超出 MVP
- 是否误接真实 AI
- 是否误做第三方同步
- 是否把 AI 评估写成最终录用决策

## 一句话原则

```text
先收口计划，再分小阶段执行；后端先稳 API，前端先稳 Design System，最后再联调精修。
```
