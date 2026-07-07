# 10｜Phase 7：候选人管理 + 简历导入 Mock

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 backend / frontend 代码

本阶段目标：实现候选人列表、简历导入、触发 Mock AI 评估。不要实现完整评估报告详情，那是下一阶段。

## 后端 API

### Candidate

```text
GET    /api/v1/candidates
GET    /api/v1/candidates/{id}
POST   /api/v1/candidates
PUT    /api/v1/candidates/{id}
PATCH  /api/v1/candidates/{id}/status
DELETE /api/v1/candidates/{id}
DELETE /api/v1/candidates/batch
```

如 Phase 2C 已实现，只允许补齐，不要重复造一套。

### Resume Import

```text
POST /api/v1/resumes/import
```

要求：

- 接收 `targetJobId`
- 接收一个或多个 `MultipartFile`
- 校验 PDF / DOCX
- 校验单文件最大 5MB
- 最多 50 个文件
- 第一版不做真实解析，只保存文件元信息并创建候选人 mock 记录

### Trigger Evaluation

```text
POST /api/v1/candidates/{id}/evaluation
```

第一版：创建或更新 Mock AI 评估摘要，不返回完整报告详情。

## 前端页面

路径：

```text
/candidates
```

模块：

### 1. 第三方同步提示卡

展示：Boss直聘 / 智联招聘 / 猎聘等来源说明。

必须说明：当前 Demo 仅做 mock，不接真实平台。

### 2. 查询区

- 姓名 / 手机 / 邮箱 keyword
- 面试状态 / 候选人状态
- 目标岗位
- AI 评估等级
- 查询
- 重置

### 3. 候选人表格

字段：

- 姓名
- 当前状态
- 目标岗位
- 求职岗位
- 简历附件
- 版本
- 联系方式
- AI 评估等级
- AI 评估结论
- 操作

操作：

- 查看报告
- 执行评估
- 安排面试，占位或简单创建
- 移动到人才池，占位或后续实现
- 删除

### 4. 导入简历弹窗

- 目标岗位下拉，必填
- 文件上传区域
- 文件格式提示
- 上传并执行 AI 评估
- 上传进度 / 评估中状态

## 高颜值要求

- 上传区域要有产品感，不要原始 input。
- AI 等级 Tag 颜色统一。
- 第三方同步提示卡像功能说明，不像警告条。
- 表格信息密度高，但不要压迫。
- 空状态要引导“导入第一份简历”。

## 禁止事项

- 不要做真实文件解析。
- 不要接真实招聘平台。
- 不要实现完整评估报告详情页。
- 不要把文件存储做复杂。
- 不要忽略文件类型和大小校验。

## 验收标准

- 候选人列表可展示。
- 查询 / 重置 / 分页可用。
- 导入弹窗可用。
- 未选目标岗位不能上传。
- 非 PDF / DOCX 拒绝。
- 上传后候选人出现在列表。
- 可触发 Mock AI 评估。
- 前后端检查通过。

## 输出格式

# Phase 7 候选人管理与简历导入结果

## 1. 后端 API
## 2. 前端页面
## 3. 简历导入流程
## 4. Mock AI 评估触发方式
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
