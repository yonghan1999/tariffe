# Tariffe Platform - 虚拟商品供应平台

企业级话费充值平台，支持 2000 QPS、99.95% 可用性。

## 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Java | 21 LTS | 虚拟线程性能优化 |
| Spring Boot | 3.2+ | 原生支持GraalVM |
| PostgreSQL | 16 | ACID完整性、JSONB支持 |
| Redis | 7.2 Cluster | 高可用、Lua脚本原子操作 |
| Kafka | 3.6 | 顺序保证、高吞吐 |
| MyBatis-Plus | 3.5.5 | ORM框架 |

## 项目结构

```
tariffe-platform/
├── pom.xml                          # 父POM
├── docker-compose.yml              # 开发环境
├── prometheus.yml                  # Prometheus配置
├── db/
│   └── init.sql                    # 数据库初始化脚本
├── tariffe-common/                 # 公共模块
│   ├── tariffe-common-core/        # 核心工具类、常量、枚举、异常
│   ├── tariffe-common-security/    # 签名、加密、验证组件
│   ├── tariffe-common-database/    # BaseEntity、MyBatis配置
│   ├── tariffe-common-redis/       # Redis配置、分布式锁
│   ├── tariffe-common-kafka/       # Kafka配置、消息封装
│   └── tariffe-common-api/         # API接口定义、DTO
├── tariffe-gateway/                # API网关服务 (待开发)
├── tariffe-order/                  # 订单服务 (待开发)
├── tariffe-account/                # 账户服务 (待开发)
├── tariffe-merchant/               # 商户服务 (待开发)
├── tariffe-route/                  # 路由服务 (待开发)
├── tariffe-channel/                # 渠道服务 (待开发)
├── tariffe-callback/               # 回调服务 (待开发)
├── tariffe-reconcile/              # 对账服务 (待开发)
└── tariffe-notify/                 # 通知服务 (待开发)
```

## 快速开始

### 1. 启动开发环境

```bash
# 启动所有基础设施服务
docker-compose up -d

# 查看服务状态
docker-compose ps
```

服务访问地址：
- PostgreSQL: `localhost:5432` (user: tariffe, password: tariffe123)
- Redis: `localhost:6379`
- Kafka: `localhost:9092`
- Kafka UI: `http://localhost:9000`
- Redis Commander: `http://localhost:8081`
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000` (admin/admin123)

### 2. 构建项目

```bash
# 安装依赖并构建
./mvnw clean install

# 仅编译
./mvnw compile

# 运行测试
./mvnw test

# 代码格式检查
./mvnw spotless:check

# 代码格式化
./mvnw spotless:apply

# 覆盖率检查
./mvnw jacoco:check
```

### 3. 初始化数据库

```bash
# 方式1: 使用Docker自动初始化 (推荐)
# 数据库会在容器启动时自动执行 init.sql

# 方式2: 手动执行
psql -h localhost -U tariffe -d tariffe_order -f db/init.sql
```

## 核心设计

### 三态余额模型

```
available_balance  # 可用余额（可消费）
frozen_balance     # 冻结余额（订单处理中）
pending_balance    # 待结算余额（已消费待清算）
```

### 订单状态流转

```
CREATED → PENDING → PROCESSING → SUCCESS
              ↓           ↓
           FAILED    TIMEOUT
```

### 多层幂等防护

1. Redis分布式锁（第一层）
2. 数据库唯一约束（第二层）
3. 状态机校验（第三层）

### 熔断降级策略

```
CLOSED → 连续5次失败 → OPEN
OPEN → 60秒后 → HALF_OPEN
HALF_OPEN → 成功 → CLOSED
HALF_OPEN → 失败 → OPEN
```

## 开发规范

### TDD开发流程

```
1. 编写测试用例（Red - 测试失败）
   ↓
2. 编写实现代码（Green - 测试通过）
   ↓
3. 重构优化（Refactor）
   ↓
4. 提交代码
```

### 测试命名规范

```java
// 格式: should_[期望结果]_when_[条件]
@Test
void should_throw_exception_when_balance_insufficient() { }

@Test
void should_freeze_successfully_when_balance_sufficient() { }
```

### 覆盖率要求

| 模块 | 覆盖率要求 |
|------|-----------|
| tariffe-common-core | ≥90% |
| tariffe-common-security | ≥90% |
| tariffe-common-database | ≥85% |
| tariffe-common-redis | ≥85% |
| tariffe-common-kafka | ≥85% |
| tariffe-common-api | ≥90% |

## API接口规范

### 统一请求格式

```json
{
  "merchantOrderNo": "M202502120001",
  "phoneNumber": "13800138000",
  "amount": "50.00",
  "callbackUrl": "https://merchant.example.com/callback",
  "timestamp": 1707705600000,
  "sign": "signature"
}
```

### 统一响应格式

```json
{
  "code": "0000",
  "message": "成功",
  "data": {
    "orderNo": "TF2025021212345678",
    "merchantOrderNo": "M202502120001",
    "status": "CREATED",
    "createTime": "2025-02-12T12:34:56"
  }
}
```

### 错误码定义

| 错误码 | 描述 |
|--------|------|
| 0000 | 成功 |
| 1001 | 参数错误 |
| 1002 | 签名错误 |
| 1003 | 时间戳过期 |
| 2001 | 商户不存在 |
| 2003 | 余额不足 |
| 3001 | 订单不存在 |
| 3002 | 订单已处理 |
| 4001 | 渠道不可用 |
| 5000 | 系统错误 |

## 里程碑

| 阶段 | 里程碑 | 状态 |
|------|--------|------|
| Phase 1 | 基础设施层 (Common模块) | ✅ 进行中 |
| Phase 2 | 核心服务层 (Order/Account) | 待开始 |
| Phase 3 | 路由渠道层 (Route/Channel) | 待开始 |
| Phase 4 | 扩展服务层 (Callback/Reconcile) | 待开始 |
| Phase 5 | 网关集成 (Gateway/Notify) | 待开始 |

## 许可证

Copyright © 2025 Tariffe Platform
