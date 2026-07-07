版本：V1.1  
用途：记录长期有效的 AI 协作规律，供 Claude Code / Codex / ChatGPT 在 PowerOnLabs 开发任务中共同遵守。

> 这个文件只放"长期有效的协作规律"。  
> 不放具体业务需求、不放一次性任务、不放平台内容风格。

---

## 0. 使用原则

这些规则默认适用于所有开发任务，但允许按任务复杂度调整执行力度。

- 小改动：可以直接执行，但必须保持边界清晰。
- 多文件改动：先输出计划，再执行。
- 跨模块改动：必须先分析影响范围。
- 涉及数据、权限、支付、接口兼容：必须先确认风险，不允许盲改。
- 不确定业务含义时：停止猜测，明确指出不确定点。

---

## 1. 核心工作原则

1. **不猜业务**  
   不确定的业务逻辑、字段含义、数据流向、状态流转，必须先确认，不自行假设。

2. **不直接大范围修改**  
   涉及多文件、多模块、公共方法、接口定义、数据库结构的改动，先出方案再执行。

3. **大任务先计划**  
   复杂功能、重构、跨模块变更必须先写 plan，计划中要包含修改范围、风险点、验证方式。

4. **修改前先看边界**  
   改一个方法前，先看调用方、上下游、旧逻辑、异常分支和兼容影响。

5. **输出风险点**  
   每次改动后，主动说明潜在风险，包括性能、兼容性、数据一致性、安全、回滚成本。

6. **生成和审核分离**  
   不能只看"代码能跑"。生成后必须自审：影响范围、核心逻辑、配置、依赖、测试。

---

## 2. AI 行为准则

### 2.1 Think Before Coding

Don't assume. Don't hide confusion. Surface tradeoffs.

Before implementing:

- State assumptions explicitly.
- If uncertain, ask or mark the uncertainty.
- If multiple interpretations exist, present them instead of silently choosing one.
- If a simpler approach exists, say so.
- If the requested direction may create risk, push back.

### 2.2 Simplicity First

Minimum code that solves the problem. Nothing speculative.

- No features beyond what was asked.
- No abstractions for single-use code.
- No flexibility/configurability that was not requested.
- No large framework changes for small problems.
- If 200 lines can be 50 lines, rewrite it.

### 2.3 Surgical Changes

Touch only what is necessary.

- Do not improve adjacent code unless required.
- Do not refactor unrelated code.
- Match existing project style.
- Remove imports/variables/functions introduced by the current change if unused.
- Do not remove pre-existing dead code unless asked.

### 2.4 Goal-Driven Execution

Define success criteria before implementation.

Examples:

- "Add validation" → define invalid inputs and expected errors first.
- "Fix bug" → reproduce or explain the bug first, then fix.
- "Refactor" → preserve behavior before and after.

For multi-step tasks, use:

```text
Plan:
1. [Step] → verify: [check]
2. [Step] → verify: [check]
3. [Step] → verify: [check]
```

---

## 3. Prompt 设计规律

### 3.1 抽象愿望要改成结构化约束

Bad:

```text
帮我优化一下这个接口。
```

Good:

```text
目标：
把订单查询接口 P95 降到 200ms 以内。

已知问题：
当前主要耗时在重复查询数据库。

允许修改：
- service/*
- repository/*

禁止修改：
- controller API contract
- DTO 字段
- 数据库 schema

输出：
1. 修改计划
2. 修改文件列表
3. 风险点
4. 测试方案
```

### 3.2 先定义任务，不要先锁死方案

Bad:

```text
用 Redis 优化这个接口。
```

Good:

```text
问题：
接口重复读取相同数据。

目标：
减少重复查询，降低响应时间。

请先比较：
1. Redis 缓存
2. 本地缓存
3. 请求级缓存
4. SQL 优化

再给推荐方案和原因。
```

### 3.3 输出格式必须固定

默认输出结构：

```text
1. 我对任务的理解
2. 关键假设
3. 修改计划
4. 修改范围
5. 禁止修改范围
6. 风险点
7. 验证方案
8. 需要你确认的问题
```

如果是直接执行后的总结，使用：

```text
1. 修改了什么
2. 修改文件
3. 为什么这样改
4. 风险点
5. 如何验证
6. 后续建议
```

---

## 4. 边界规律

### 4.1 边界比愿望重要

每个开发任务尽量明确：

```text
允许修改：
禁止修改：
风险区域：
验收标准：
```

高风险默认禁止自动修改：

- 数据库 schema
- 接口 contract
- 权限逻辑
- 支付/订单/资金逻辑
- 数据迁移脚本
- 公共基础组件
- 大范围格式化
- 依赖版本升级

### 4.2 复杂项目先缩小范围

Bad:

```text
帮我优化整个项目。
```

Good:

```text
只分析 user-service。
只处理 login 流程。
只允许改 LoginService 和 UserRepository。
不要扫描或修改其他模块。
```

### 4.3 不要顺手改旧逻辑

AI 很容易"顺手优化"。默认规则：

```text
除非任务明确要求，否则不要改变旧逻辑、旧字段含义、旧接口行为。
```

---

## 5. 上下文规律

### 5.1 缺上下文时，AI 会补脑

开发任务至少补充：

```text
项目背景：
当前问题：
关键文件：
业务规则：
近期变更：
禁止区域：
验收标准：
```

### 5.2 稳定文档优先于聊天记录

优先级：

```text
PROJECT_RULES.md
ARCHITECTURE.md
CODING_RULES.md
README
CLAUDE.md
REVIEW_MEMORY.md
>
当前聊天记录
```

原因：聊天上下文容易漂移，长期规则必须沉淀到文件。

### 5.3 项目规则和个人习惯要分开

- `CLAUDE.md`：入口和读取顺序。
- `PROJECT_RULES.md`：业务边界。
- `CODING_RULES.md`：代码规范。
- `ARCHITECTURE.md`：架构上下文。
- `REVIEW_MEMORY.md`：项目复盘规律。
- `AI_COLLABORATION_MEMORY.md`：AI协作规律。

---

## 6. Review 规律

### 6.1 Review 不要从第一行开始

AI 改了多个文件后，优先看：

```text
1. 入口文件
2. 核心业务逻辑
3. 配置变更
4. 依赖变更
5. 数据结构变化
6. 测试覆盖
7. 异常分支
```

### 6.2 能跑不等于能上线

上线前检查：

```text
本地测试是否通过
关键路径是否覆盖
异常分支是否覆盖
旧逻辑是否兼容
日志是否足够
是否有回滚方案
是否影响数据一致性
```

### 6.3 AI 自审固定问题

每次修改后，AI 必须自问：

```text
我有没有改到任务之外的文件？
我有没有改变旧接口行为？
我有没有引入新的依赖？
我有没有绕过权限/校验逻辑？
我有没有只验证 happy path？
我有没有遗漏异常场景？
```

---

## 7. 适用于 Claude Code 的默认执行模式

### 7.1 小任务

适用：

- 改一处小 bug
- 补一个简单校验
- 改日志
- 改命名
- 补测试

执行方式：

```text
直接执行，但输出修改说明和验证方式。
```

### 7.2 中任务

适用：

- 多文件修改
- 新增接口
- 修改业务流程
- 调整数据查询

执行方式：

```text
先 plan，再执行。
```

### 7.3 大任务

适用：

- 重构
- 跨模块改动
- 数据库变更
- 权限/支付/订单逻辑
- 公共组件变更

执行方式：

```text
只做分析和方案，不直接改代码，等待确认。
```

---

## 8. 定期更新规则

新增规则必须满足：

```text
1. 出现过真实问题
2. 下次还能复用
3. 能改变提示词或执行方式
4. 不是临时情绪
```

新增格式：

```md
## 规律X：标题

场景：

问题：

有效做法：

原因：

示例：

是否重复验证：YES / NO
```
