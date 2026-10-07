# Cloud-Mall 云商城

基于 **Spring Cloud 微服务架构**的电商抢购系统，支持限时秒杀、购物商城、余额支付等核心电商能力。

## ✨ 功能特性

- **限时抢购**：商品设置抢购开始时间，前端实时倒计时，到点开抢、先到先得、抢完即止
- **购物商城**：商品浏览、分类、搜索、下单购买
- **余额支付**：账户余额 + 模拟支付，下单前校验余额、事务扣减
- **余额钱包**：余额查询、充值/消费明细，管理员可对指定用户加减余额
- **商品管理**：管理端发布商品、设置抢购标记与开始时间、上下架
- **用户体系**：注册登录、JWT 双 Token 鉴权、RBAC 权限控制
- **AI 客服**：基于大模型的智能客服，支持流式问答

## 🏗️ 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端框架 | Java 17、Spring Boot 3.5、Spring Cloud |
| 微服务组件 | Spring Cloud Alibaba（Nacos 注册/配置）、OpenFeign |
| 数据存储 | MySQL、Redis、RabbitMQ |
| 前端 | Vue 3、Vite、Element Plus、Ant Design Vue |
| 其他 | MyBatis、Knife4j、JWT、LangChain4j |

## 📁 项目结构

```
Cloud-Mall
├── MallSystem-Backend            # 后端微服务
│   ├── rs-gateway                # 网关（鉴权、路由）
│   ├── rs-service
│   │   ├── rs-user               # 用户服务（注册登录、余额、联系人）
│   │   ├── rs-ticket             # 车票服务（保留）
│   │   ├── rs-order              # 订单服务
│   │   ├── rs-mall               # 商城服务（商品、抢购、余额）
│   │   └── rs-assistant          # AI 客服服务
│   ├── rs-api                    # Feign 接口定义
│   └── rs-util                   # 公共模块
└── MallSystem-Frontend           # 前端
    ├── rs-user-web               # 用户端（Vue 3）
    └── rs-admin-web              # 管理端（Vue 3 + Element Plus）
```

## 🚀 快速启动

### 1. 环境要求

- JDK 17
- MySQL 8.0+
- Redis 6.0+
- RabbitMQ 3.x
- Nacos 2.x
- Node.js 18+ / pnpm

### 2. 启动中间件

依次启动 MySQL、Redis、RabbitMQ、Nacos。

### 3. 启动后端

按顺序启动：`gateway → user → ticket → order → mall → assistant`，或运行：

```bash
scripts/start-services.bat
```

### 4. 启动前端

```bash
cd MallSystem-Frontend/rs-user-web   && pnpm dev   # 用户端 http://localhost:5173
cd MallSystem-Frontend/rs-admin-web  && pnpm dev   # 管理端 http://localhost:5174
```

### 5. 默认账号

| 端 | 地址 | 账号 |
| --- | --- | --- |
| 用户端 | http://localhost:5173 | `testuser01` / `Test@123456` |
| 管理端 | http://localhost:5174 | `admin` / `admin` |

## 📄 许可证

[MIT](LICENSE)
