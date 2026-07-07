# 12｜Phase 9：面试管理 + 人才池

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 backend / frontend 代码

本阶段目标：实现面试管理和人才池模块，并与候选人、AI 报告建立基础关联。

## 后端 API

### Interview

```text
GET    /api/v1/interviews
GET    /api/v1/interviews/{id}
POST   /api/v1/interviews
PUT    /api/v1/interviews/{id}
PATCH  /api/v1/interviews/{id}/status
PATCH  /api/v1/interviews/{id}/onboarding
DELETE /api/v1/interviews/{id}
```

### Talent Pool

```text
GET    /api/v1/talent-pool
POST   /api/v1/talent-pool/from-candidate/{candidateId}
DELETE /api/v1/talent-pool/{id}
```

## 面试管理页面

路径：

```text
/interviews
```

模块：

- 查询区：姓名、岗位名称、面试状态、入职状态
- 表格：姓名、岗位名称、面试轮次、面试时间、面试状态、Offer 入职时间、入职状态、实际入职时间、面试官、操作
- 操作：修改状态、移动人才池、删除

## 人才池页面

路径：

```text
/talent-pool
```

模块：

- 查询区：姓名、岗位、AI 等级
- 表格：姓名、岗位名称、简历查看 / 下载、版本、AI 评估等级、AI 评估报告、入库时间、操作
- 操作：查看报告、移出人才池、查看简历占位

## 关联要求

- 候选人可以移动到人才池。
- 人才池记录要保留 candidateId。
- 人才池可以打开 AI 评估报告。
- 面试记录要关联 candidateId 和 jobId。

## 高颜值要求

- 面试状态时间线要清晰。
- 人才池页面要像“人才资产沉淀”，不是普通列表。
- AI 评估等级入口要明显。
- 状态 Tag 颜色含义统一。
- 表格不要拥挤。

## 禁止事项

- 不要做复杂日历排期。
- 不要接真实邮件 / 短信通知。
- 不要做复杂审批流。
- 不要重写候选人模块。

## 验收标准

- 面试列表可展示和筛选。
- 可创建 / 修改面试状态。
- 可移动候选人到人才池。
- 人才池可展示。
- 人才池可查看 AI 报告。
- 前后端检查通过。

## 输出格式

# Phase 9 面试管理与人才池结果

## 1. 后端 API
## 2. 前端页面
## 3. 模块关联说明
## 4. 如何验证
## 5. 自检结果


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
