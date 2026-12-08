# Pet-Life 宠物生活服务平台

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-17-orange">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.2.9-brightgreen">
  <img alt="LangChain4j" src="https://img.shields.io/badge/LangChain4j-1.2.0--beta8-blue">
</p>

一个面向宠物主的一站式宠物生活服务后端，覆盖 **宠物档案、寄养预订、酒店景区出行、宠物商城、AI 问诊助手** 五大业务域。采用 Spring Boot 3 + Java 17 构建，以多模块 Maven 工程组织，内置 JWT 鉴权、Redis 缓存与分布式锁、RabbitMQ 异步消息、MinIO 对象存储、XXL-Job 分布式调度等基础能力。

---

## 一、核心能力

### 1. 宠物档案与健康管理

- 宠物基础档案维护（品种、年龄、体重、绝育状态等）
- 健康记录：免疫接种、驱虫计划、就诊病历、成长记录
- 宠物政策与养宠规范管理

### 2. 宠物寄养

- **地图选址**：集成高德地图，按可视区域、寄养类型（个人/机构）、宠物类型、价格区间、评分、接单量多维筛选，详见 [`MAP_FEATURE_README.md`](./MAP_FEATURE_README.md)
- **寄养服务**：服务套餐、附加服务项、房态库存管理
- **交易链路**：下单、优惠券抵扣、支付回调、订单消息流转
- **互动评价**：收藏、评价、寄养沟通消息

### 3. 酒店与景区出行

- 酒店房型与房态库存（`RoomType` / `RoomInventory`）管理
- 景区服务与出行商品预订
- 基于 Lua 脚本的库存校验与扣减，保障高并发下不超卖

### 4. 宠物商城

- 商品与 SKU 多规格体系、品牌与分类管理
- 购物车、下单、订单状态机、售后退款
- **秒杀场景**：Redis + Lua 原子扣减库存，配合限流脚本防止超卖与击穿
- 商品评价、评论点赞与回复、浏览历史、个性化推荐

### 5. AI 宠物助手

- 基于 **LangChain4j** 对接大模型，提供宠物养护问答
- **SSE 流式输出**：`SseEmitter` / `Flux` 逐字返回，首字延迟低
- 对话记忆（`memoryId` 隔离会话）与 RAG 检索增强
- 敏感词过滤，保障内容合规

### 6. 平台基础能力

| 能力 | 实现方式 |
| --- | --- |
| 鉴权 | JWT（`jjwt`）+ 角色权限，登录记录审计 |
| 限流 | AOP + Redis Lua 令牌桶（`@RateLimit`） |
| 日志 | AOP 统一请求/操作日志，分级输出 |
| 实时通信 | WebSocket 客服会话 + SSE 服务端推送 |
| 文件存储 | MinIO 对象存储，支持分片上传 |
| 异步解耦 | RabbitMQ 处理支付、订单等异步消息 |
| 定时任务 | XXL-Job 分布式调度 + 系统监控任务 |
| 全局异常 | `@RestControllerAdvice` 统一异常与错误码 |

---

## 二、技术栈

| 分类 | 组件 | 版本 |
| --- | --- | --- |
| 运行时 | Java | 17 |
| 框架 | Spring Boot | 3.2.9 |
| 微服务 | Spring Cloud Alibaba | 2023.0.1.2 |
| 持久层 | MyBatis-Plus | 3.5.7 |
| 连接池 | Druid | 1.2.16 |
| 缓存/锁 | Redis + Redisson | 3.23.5 |
| 消息队列 | RabbitMQ | — |
| 对象存储 | MinIO | 8.5.7 |
| AI | LangChain4j（OpenAI Starter / Easy-RAG / Reactor） | 1.2.0-beta8 |
| 接口文档 | Knife4j（OpenAPI 3） | 4.4.0 |
| 鉴权 | JJWT | 0.11.5 |
| 工具库 | Hutool / Lombok / Commons | 5.8.28 / 1.18.30 |
| 调度 | XXL-Job | — |

---

## 三、项目结构

```
pet-life/
├── pom.xml                      # 父 POM：统一依赖与版本管理
├── Dockerfile                   # 容器化构建
├── pl-life/                     # 核心业务模块
│   └── src/main/
│       ├── java/com/petlife/
│       │   ├── base/            # 基础设施：AOP、配置、异常、任务、工具
│       │   └── life/
│       │       ├── back/        # 管理端接口（寄养、商城）
│       │       └── front/       # 用户端接口，按业务域分包
│       │           ├── ai/      # AI 问答
│       │           ├── board/   # 实时消息推送（SSE）
│       │           ├── chat/    # 在线客服会话
│       │           ├── file/    # 文件上传（MinIO）
│       │           ├── foster/  # 宠物寄养
│       │           ├── likes/   # 点赞
│       │           ├── payment/ # 支付与消息回调
│       │           ├── pet/     # 宠物档案与健康
│       │           ├── shop/    # 宠物商城
│       │           └── travel/  # 酒店与景区出行
│       └── resources/
│           ├── application.yml  # 主配置
│           ├── mapper/          # MyBatis XML
│           ├── *.lua            # 库存扣减、限流、秒杀等原子脚本
│           └── templates/       # 邮件与消息模板
├── db_docs/                     # 56 张表的字段说明文档
├── frontend-example/            # 前端对接示例（分片上传、寄养地图）
├── MAP_FEATURE_README.md        # 寄养地图功能设计说明
└── java编码规范.md               # 团队编码规范
```

---

## 四、快速开始

### 环境要求

| 依赖 | 版本/说明 |
| --- | --- |
| JDK | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |
| Redis | 6.0+（支持集群，见 `redis-cluster-setup-guide.md`） |
| RabbitMQ | 3.x |
| MinIO | 可选，文件上传功能需要 |
| XXL-Job | 可选，分布式调度需要 |

### 1. 初始化数据库

表结构说明见 [`db_docs/`](./db_docs) 目录，按业务域分文件描述字段与含义，可据此建表。

### 2. 配置外部依赖

`pl-life/src/main/resources/application.yml` 中的连接信息需替换为你自己的环境。**生产环境建议改用环境变量注入，不要将明文凭据提交至仓库**：

```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST}:${DB_PORT}/${DB_NAME}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  data:
    redis:
      host: ${REDIS_HOST}
      port: 6379
  rabbitmq:
    host: ${MQ_HOST}
    port: 5672
```

### 3. 构建与运行

```bash
# 编译打包
mvn clean package -DskipTests

# 启动
java -jar pl-life/target/*.jar
```

服务默认监听 **8085** 端口。

### 4. 接口文档

启动后访问 Knife4j 在线文档：

```
http://localhost:8085/doc.html
```

---

## 五、部署

```bash
# 构建镜像
docker build -t pet-life:latest .

# 运行容器
docker run -d --name pet-life -p 8085:8085 pet-life:latest
```

镜像已配置 `Asia/Shanghai` 时区、UTF-8 编码、容器内存感知（`MaxRAMPercentage=75`）与字体路径，适配云效流水线产物路径 `pl-life/target/*.jar`。

---

## 六、设计要点

- **库存一致性**：秒杀与寄养房态均通过 Lua 脚本在 Redis 侧原子执行「校验 + 扣减」，避免并发超卖；提供库存重建脚本用于对账修复。
- **分层解耦**：`base` 承载横切关注点，`front` / `back` 按端隔离，业务域内部再分 `controller / service / mapper / domain`，边界清晰。
- **AI 流式体验**：WebFlux + Reactor 支撑 SSE 流式返回，避免长连接阻塞 Servlet 线程池。
- **异步削峰**：支付结果、订单状态变更走 RabbitMQ，主链路不阻塞。

---

## 七、相关文档

| 文档 | 说明 |
| --- | --- |
| [`MAP_FEATURE_README.md`](./MAP_FEATURE_README.md) | 寄养地图展示与智能筛选设计 |
| [`db_docs/`](./db_docs) | 数据库表结构与字段说明 |
| [`knife4j.md`](./knife4j.md) | Knife4j 与 Spring Boot 版本适配 |
| [`redis-cluster-setup-guide.md`](./redis-cluster-setup-guide.md) | Redis 集群搭建指引 |
| [`java编码规范.md`](./java编码规范.md) | 团队编码规范 |

---

## 许可证

本仓库暂未声明开源许可证。如需对外开源，建议补充 `LICENSE` 文件（如 MIT、Apache-2.0）。
