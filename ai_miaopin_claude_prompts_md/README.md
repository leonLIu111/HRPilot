# AI秒聘 Claude Code 全栈构建提示词 v2

这一版用于根据 `ai_miaopin_prd_from_video.md` 构建「AI秒聘」招聘管理系统 MVP。

## v2 修正点

相比上一版，本版做了这些调整：

1. 增加 `00_fix_plan_to_v1_1.md`，先修正 Claude 的短 Plan。
2. Phase 2 拆成：
   - 2A：领域模型 / 枚举 / 数据库表
   - 2B：Job API
   - 2C：Candidate + Dashboard API
3. API 统一 `/api/v1`。
4. 枚举统一英文 code 入库，中文 label 展示。
5. Dashboard 指标口径前置固定。
6. 高颜值 Design System 前置到 Phase 3。
7. 增加 API 契约专项审查。
8. 每阶段加入更强防跑偏护栏。

## 使用方式

先把这些文件放到项目根目录或单独 prompts 目录。

第一步：

```text
把 00_fix_plan_to_v1_1.md 发给 Claude Code，让它只输出 PLAN_v1.1.md。
```

第二步：

```text
按 17_execution_order.md 顺序，每次只执行一个阶段。
```

第三步：

```text
在 Phase 2C / Phase 6 / Phase 8 后，用 16_api_contract_review_prompt.md 审一次 API 契约。
```

## 重要提醒

不要让 Claude Code 一次性完成多个阶段。

这个项目真正容易翻车的地方不是写不出来，而是：

- 一次性写太多；
- 接口路径乱；
- 枚举口径乱；
- 前端默认模板感；
- AI Mock 和真实 AI 边界不清；
- UI 最后才想起来精修。

所以这套提示词的核心目标是：

```text
收口范围，减少返工，让每一阶段都可验证。
```
