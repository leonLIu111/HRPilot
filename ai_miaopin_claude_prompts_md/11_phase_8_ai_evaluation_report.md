# 11｜Phase 8：AI 候选人评估报告

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 backend / frontend 代码

本阶段目标：实现 AI 候选人评估报告的后端 API 和高颜值前端报告详情。注意：AI 评估只能作为辅助判断。

## 后端 API

统一使用：

```text
/api/v1/ai/reports
```

必须实现：

```text
GET  /api/v1/ai/reports/{id}
GET  /api/v1/candidates/{candidateId}/evaluation-report
POST /api/v1/candidates/{candidateId}/evaluation
POST /api/v1/ai/reports/{id}/download
POST /api/v1/ai/reports/{id}/share
```

下载 / 分享可以 mock，但要返回稳定响应。

## 报告数据结构

报告必须包含：

- 报告编号
- 生成时间
- 候选人信息
- 目标岗位
- 综合评分
- AI 评估等级
- 岗位匹配度
- 简历完整度
- 风险等级
- 胜任力雷达图数据
- 匹配优势
- 风险提示
- 面试建议
- AI 辅助判断免责声明

## 前端入口

从候选人列表点击：

- 查看报告
- 执行评估后查看报告

可以使用 Drawer / Modal / 独立详情页。优先做高颜值 Drawer 或详情页。

## 前端组件建议

```text
src/api/evaluationApi.ts
src/types/evaluation.ts
src/components/reports/AiReportDrawer.tsx
src/components/reports/ReportHeader.tsx
src/components/reports/ScoreSummary.tsx
src/components/reports/CompetencyRadar.tsx
src/components/reports/MatchAnalysis.tsx
src/components/reports/RiskNotice.tsx
```

## 高颜值要求

- 报告页像专业 SaaS 报告，不是普通弹窗文字堆叠。
- 顶部有报告编号、生成时间、下载、分享。
- 综合评分突出。
- 雷达图精致。
- 匹配优势和风险提示分区展示。
- 风险提示像专业分析提醒，不像错误警告。
- AI 免责声明必须清晰但不吓人。

## 合规边界

必须避免：

- 把 AI 分数写成最终录用决定。
- 根据年龄、性别、民族、婚育等敏感属性评价。
- 使用歧视性措辞。
- 输出“必须录用 / 必须淘汰”这种绝对判断。

建议表达：

```text
AI 评估仅作为简历初筛和面试准备参考，最终决策需由招聘团队结合面试表现、岗位需求和合规要求综合判断。
```

## 禁止事项

- 不要接真实大模型。
- 不要实现真实 PDF 下载，可 mock。
- 不要做复杂权限。
- 不要新增无关招聘决策字段。

## 验收标准

- 可以从候选人列表打开报告。
- 报告数据来自后端 API。
- 评分、等级、雷达图、风险提示正常展示。
- 下载 / 分享有反馈。
- AI 辅助判断免责声明可见。
- 前后端检查通过。

## 输出格式

# Phase 8 AI 评估报告结果

## 1. 后端 API
## 2. 前端报告页面
## 3. 报告数据结构
## 4. 风险边界处理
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
