# 01｜Phase 0：初始化全栈项目

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前项目目录

本阶段目标：创建或整理一个可启动的 Java 后端 + React 前端全栈项目骨架。

## 任务范围

如果当前目录没有项目，请创建：

```text
ai-miaopin/
├── backend/
└── frontend/
```

如果当前目录已有项目，请先判断是否可复用，不要盲目重建。

## 后端初始化要求

使用 `PLAN_v1.1.md` 确认后的技术栈。默认倾向：

- Java 17 或 21
- Spring Boot 3.x
- Maven
- Spring Web
- Spring Validation
- Lombok
- H2 Database
- MyBatis Plus 或 Spring Data JPA，必须按 PLAN_v1.1 执行
- Springdoc OpenAPI / Swagger

只完成基础启动，不写业务模块。

后端必须能：

- Maven 编译通过
- 启动成功
- 提供基础健康检查占位，允许 Phase 1 再完善

## 前端初始化要求

使用：

- React
- Vite
- TypeScript
- Ant Design 5
- React Router
- Axios
- ECharts 或 Recharts，按 PLAN_v1.1 执行
- Framer Motion 可选，按 PLAN_v1.1 执行

只完成基础项目启动，不写业务页面。

## 目录要求

初始化后至少形成：

```text
backend/
├── pom.xml
└── src/main/java/...

frontend/
├── package.json
├── index.html
└── src/
```

## 禁止事项

- 不要实现业务 API。
- 不要做登录权限。
- 不要接真实 AI。
- 不要接 MySQL。
- 不要一次性写 Dashboard / Job / Candidate 页面。
- 不要引入过多 UI 库。

## 验收标准

后端：

- `mvn clean package` 或等效编译命令通过。
- 应用能启动。
- 没有明显依赖冲突。

前端：

- `npm install` 成功。
- `npm run dev` 能启动。
- `npm run build` 能通过。
- TypeScript 无基础错误。

## 输出格式

# Phase 0 初始化结果

## 1. 当前目录判断
## 2. 最终项目结构
## 3. 后端初始化结果
## 4. 前端初始化结果
## 5. 启动命令
## 6. 编译 / build 检查结果
## 7. 未处理问题
## 8. 下一阶段建议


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
