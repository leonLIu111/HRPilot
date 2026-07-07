# 02｜Phase 1：Java 后端基础框架

请读取：

- `ai_miaopin_prd_from_video.md`
- `PLAN_v1.1.md`
- 当前 `backend/` 代码

本阶段目标：搭建 AI秒聘 Java 后端基础框架，不实现具体业务 CRUD。

## 任务范围

实现后端公共能力：

1. 标准包结构
2. 统一响应结构
3. 统一分页结构
4. 统一异常处理
5. 参数校验错误处理
6. OpenAPI / Swagger
7. 健康检查接口
8. CORS 配置，方便前端本地联调

## 建议包结构

按实际项目 groupId 调整，但结构必须清晰：

```text
com.leon.aimiaopin
├── common
│   ├── response
│   │   ├── ApiResponse
│   │   └── PageResponse
│   ├── exception
│   │   ├── BusinessException
│   │   ├── ErrorCode
│   │   └── GlobalExceptionHandler
│   └── enums
├── config
├── dashboard
├── job
├── candidate
├── resume
├── evaluation
├── interview
├── talentpool
└── ai
```

## 统一响应结构

所有接口统一返回：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

错误示例：

```json
{
  "code": 40001,
  "message": "参数错误",
  "data": null
}
```

## 统一分页结构

分页返回建议：

```json
{
  "records": [],
  "total": 100,
  "pageNum": 1,
  "pageSize": 10,
  "pages": 10
}
```

## 必须实现的接口

```text
GET /api/v1/health
```

返回：

```json
{
  "status": "UP",
  "service": "ai-miaopin-backend",
  "version": "0.1.0"
}
```

## OpenAPI

启动后必须能访问 Swagger UI 或 OpenAPI JSON。

请在输出里写清楚地址，例如：

```text
http://localhost:8080/swagger-ui/index.html
```

## 禁止事项

- 不要写业务 CRUD。
- 不要建完整数据库表。
- 不要实现登录权限。
- 不要接真实 AI。
- 不要把 Controller 写成业务层。

## 验收标准

- 后端启动成功。
- 健康检查接口可访问。
- Swagger 可访问。
- 参数校验异常能被统一处理。
- 业务异常能被统一处理。
- Maven 编译通过。

## 输出格式

# Phase 1 后端基础框架结果

## 1. 修改文件列表
## 2. 包结构说明
## 3. 统一响应结构
## 4. 统一异常处理
## 5. 健康检查接口
## 6. Swagger 地址
## 7. 编译 / 启动检查
## 8. 未处理问题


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
