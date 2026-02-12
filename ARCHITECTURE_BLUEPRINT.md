# 虚拟商品供应平台（话费充值平台）
## 企业级架构开发蓝图 v2.0

**文档版本**: 2.0
**编制日期**: 2025-02-12
**更新日期**: 2025-02-12
**编制人**: AI 首席架构师
**目标 QPS**: 2000
**目标可用性**: 99.95%

---

## 目录

1. [系统总体架构设计](#1-系统总体架构设计)
2. [模块拆分方案](#2-模块拆分方案)
3. [领域模型设计](#3-领域模型设计)
4. [数据库设计原则](#4-数据库设计原则)
5. [关键技术难点识别](#5-关键技术难点识别)
6. [幂等与一致性设计方案](#6-幂等与一致性设计方案)
7. [路由算法策略设计](#7-路由算法策略设计)
8. [风险评估](#8-风险评估)
9. [交付里程碑设计](#9-交付里程碑设计)
10. [代码生成顺序规划](#10-代码生成顺序规划)
11. [测试策略设计](#11-测试策略设计)
12. [验收标准](#12-验收标准)
13. [关键安全设计补充](#13-关键安全设计补充)
14. [附录](#附录)

---

## 1. 系统总体架构设计

### 1.1 架构分层

```
┌─────────────────────────────────────────────────────────────────┐
│                        接入层 (Gateway Layer)                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐           │
│  │  API Gateway │  │  Load Balance│  │  Rate Limiter│           │
│  └──────────────┘  └──────────────┘  └──────────────┘           │
└─────────────────────────────────────────────────────────────────┘
                                │
┌─────────────────────────────────────────────────────────────────┐
│                        应用层 (Application Layer)                │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌───────────┐ │
│  │ 订单服务    │ │ 路由服务    │ │  回调服务   │ │ 对账服务  │ │
│  │ Order SVC   │ │  Route SVC  │ │ Callback SVC│ │ Reconcile │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └───────────┘ │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌───────────┐ │
│  │ 商户服务    │ │ 渠道服务    │ │ 账户服务    │ │ 通知服务  │ │
│  │ Merchant SVC│ │ Channel SVC │ │  Account SVC│ │ Notify SVC│ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └───────────┘ │
└─────────────────────────────────────────────────────────────────┘
                                │
┌─────────────────────────────────────────────────────────────────┐
│                        领域层 (Domain Layer)                     │
│  ┌─────────────────────────────────────────────────────────┐    │
│  │              订单域 | 路由域 | 账户域 | 商户域           │    │
│  └─────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────┘
                                │
┌─────────────────────────────────────────────────────────────────┐
│                        基础设施层 (Infrastructure)               │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐          │
│  │PostgreSQL│ │  Redis   │ │  Kafka   │ │ PostgreSQL│          │
│  │ (Primary)│ │ (Cluster)│ │ (Cluster)│ │  (Standby)│          │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘          │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2 部署架构

```
                    ┌─────────────────┐
                    │   CDN / WAF     │
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
        ┌────────────┤   SLB / ALB    ├────────────┐
        │            └────────┬────────┘            │
        │                     │                     │
   ┌────▼────┐         ┌──────▼──────┐        ┌────▼────┐
   │ Node 1  │         │   Node 2    │        │ Node 3  │
   │Gateway  │◄────────►│  Gateway   │◄───────►│Gateway  │
   └────┬────┘         └──────┬──────┘        └────┬────┘
        │                     │                     │
        │          ┌──────────┴──────────┐         │
        │          │   Service Mesh      │         │
        │          │   (Istio/Linkerd)   │         │
        │          └──────────┬──────────┘         │
        │                     │                     │
   ┌────▼────┐    ┌──────────▼──────────┐   ┌────▼────┐
   │Order SVC│    │     Core Services    │   │Account  │
   │+ Route  │    │  (Merchant/Channel)  │   │SVC      │
   └────┬────┘    └──────────┬──────────┘   └─────────┘
        │                     │
   ┌────▼─────────────────────▼────┐
   │         Message Queue          │
   │      (Kafka Cluster)           │
   └────────────────────────────────┘
        │
   ┌────▼────────────────────────────▼────┐
   │      Data Layer (HA Architecture)     │
   │  PostgreSQL Primary-Standby + Redis    │
   └───────────────────────────────────────┘
```

### 1.3 技术栈锁定

| 层级 | 技术选型 | 版本 | 选型理由 |
|------|---------|------|----------|
| 应用语言 | Java | 21 LTS | 虚拟线程性能优化、Record模式、Pattern Matching |
| 应用框架 | Spring Boot | 3.2+ | 原生支持GraalVM、Observability集成 |
| 数据库 | PostgreSQL | 16 | ACID完整性、JSONB支持、强一致性 |
| 缓存 | Redis | 7.2 Cluster | 高可用、Lua脚本原子操作 |
| 消息队列 | Kafka | 3.6 | 顺序保证、高吞吐、持久化 |
| 对象存储 | MinIO | Latest | S3兼容、自托管可控 |
| 服务注册 | Nacos | 2.3 | 服务发现+配置中心一体化 |
| API网关 | Spring Cloud Gateway | 4.1 | 响应式编程、与生态一致 |
| 链路追踪 | Micrometer Tracing | 1.2 | 与Spring Boot原生集成 |
| 监控 | Prometheus + Grafana | Latest | 标准监控方案 |
| 日志 | ELK Stack | 8.x | 企业级日志中心 |

---

## 2. 模块拆分方案

### 2.1 服务拆分策略

基于 **DDD（领域驱动设计）** + **业务边界清晰性** 原则，拆分为以下服务：

```
tariffe-platform/
├── tariffe-gateway/              # API 网关服务
│   ├── 功能: 统一接入、认证鉴权、限流熔断、协议转换
│   ├── 端口: 8080/8443
│   └── QPS目标: 5000+
│
├── tariffe-order/                 # 订单核心服务
│   ├── 功能: 订单创建、状态流转、幂等控制、订单查询
│   ├── 数据库: tariffe_order
│   └── QPS目标: 2000
│
├── tariffe-route/                 # 路由决策服务
│   ├── 功能: 智能路由、渠道选择、降级切换、成本计算
│   ├── 数据库: tariffe_route
│   └── QPS目标: 2000
│
├── tariffe-channel/               # 渠道接入服务
│   ├── 功能: 渠道对接、指令下发、状态同步、渠道健康
│   ├── 数据库: tariffe_channel
│   └── 对接渠道数: 10+
│
├── tariffe-callback/              # 回调处理服务
│   ├── 功能: 异步回调、重试机制、回调对账
│   ├── 数据库: tariffe_callback
│   └── QPS目标: 1000
│
├── tariffe-account/               # 账户资金服务
│   ├── 功能: 账户管理、资金冻结/解冻、流水记录
│   ├── 数据库: tariffe_account
│   └── 一致性: 强一致性
│
├── tariffe-merchant/               # 商户管理服务
│   ├── 功能: 商户接入、密钥管理、配置管理
│   ├── 数据库: tariffe_merchant
│   └── 安全等级: 最高
│
├── tariffe-reconcile/             # 对账清算服务
│   ├── 功能: T+1对账、差异处理、报表生成
│   ├── 数据库: tariffe_reconcile
│   └── 执行频率: 每日凌晨
│
├── tariffe-notify/                # 通知服务
│   ├── 功能: 商户通知、站内信、邮件/短信
│   ├── 数据库: tariffe_notify
│   └── QPS目标: 500
│
├── tariffe-common/                 # 公共模块
│   ├── tariffe-common-core/       # 核心工具类、常量、异常
│   ├── tariffe-common-security/   # 安全组件（签名、加密）
│   ├── tariffe-common-redis/      # Redis组件
│   ├── tariffe-common-database/   # 数据库组件
│   ├── tariffe-common-kafka/      # Kafka组件
│   └── tariffe-common-api/        # API接口定义
│
└── tariffe-infrastructure/        # 基础设施
    ├── tariffe-config/            # 配置中心
    └── tariffe-monitor/          # 监控配置
```

### 2.2 模块职责定义

#### 2.2.1 Gateway 模块
- **职责**: 统一入口、流量控制、安全防护
- **核心接口**:
  - `POST /api/v1/recharge` - 充值发起
  - `POST /api/v1/query` - 订单查询
  - `POST /api/v1/callback` - 回调接收
- **非功能性要求**:
  - 签名验证（HMAC-SHA256）
  - IP白名单
  - 限流策略（令牌桶）

#### 2.2.2 Order 模块
- **职责**: 订单生命周期管理
- **状态机定义**:
  ```
  CREATED → PENDING → PROCESSING → SUCCESS
                ↓           ↓
              FAILED    TIMEOUT
  ```
- **幂等设计**: 基于商户订单号 + 商户ID

#### 2.2.3 Route 模块
- **职责**: 智能路由决策
- **路由策略**:
  1. 成本优先（最低采购价）
  2. 成功率优先（历史成功率最高）
  3. 速度优先（平均响应最短）
  4. 负载均衡（渠道负载分散）
- **降级策略**: 主渠道失败自动切换备用渠道

#### 2.2.4 Channel 模块
- **职责**: 第三方渠道对接
- **设计模式**: 策略模式 + 工厂模式
- **渠道接口统一**:
  ```java
  interface ChannelProcessor {
      ChannelResult process(ChannelRequest request);
      ChannelResult query(String channelId);
  }
  ```

#### 2.2.5 Account 模块
- **职责**: 资金管理
- **账户类型**:
  - 可用余额
  - 冻结余额
  - 待结算余额
- **资金操作**:
  - `freeze(amount)` - 冻结
  - `unfreeze(amount)` - 解冻
  - `deduct(amount)` - 扣款
  - `refund(amount)` - 退款

---

## 3. 领域模型设计

### 3.1 核心领域模型

```mermaid
classDiagram
    class Merchant {
        +Long id
        +String merchantCode
        +String merchantName
        +String apiKey
        +String secretKey
        +MerchantStatus status
        +BigDecimal balance
        +Set~IpWhitelist~ ipWhitelist
        +notifyUrl
    }

    class Order {
        +Long id
        +String orderNo        # 平台订单号
        +String merchantOrderNo # 商户订单号
        +Long merchantId
        +String phoneNumber
        +BigDecimal amount
        +OrderStatus status
        +String channelId
        +LocalDateTime createTime
        +LocalDateTime completeTime
        +String idempotentKey
    }

    class Channel {
        +Long id
        +String channelCode
        +String channelName
        +ChannelType type
        +ChannelStatus status
        +BigDecimal costPrice   # 采购价
        +BigDecimal sellPrice   # 销售价
        +BigDecimal priority    # 优先级
        +Integer weight         # 权重
        +BigDecimal successRate # 成功率
        +Integer avgResponseTime
    }

    class AccountBalance {
        +Long id
        +Long accountId
        +BigDecimal availableBalance
        +BigDecimal frozenBalance
        +BigDecimal pendingBalance
        +Long version
    }

    class AccountFreeze {
        +Long id
        +String freezeNo
        +Long accountId
        +String relatedOrderNo
        +BigDecimal freezeAmount
        +FreezeStatus status
        +LocalDateTime freezeTime
    }

    class AccountTransaction {
        +Long id
        +String transactionNo
        +Long accountId
        +TransactionType type
        +BigDecimal amount
        +BigDecimal beforeBalance
        +BigDecimal afterBalance
        +String relatedOrderNo
    }

    class CallbackTask {
        +Long id
        +String taskNo
        +String orderNo
        +String notifyUrl
        +CallbackStatus status
        +Integer retryCount
        +LocalDateTime nextRetryTime
    }

    Merchant "1" --> "N" Order
    Channel "1" --> "N" Order
    Merchant "1" --> "1" AccountBalance
    AccountBalance "1" --> "N" AccountFreeze
    AccountBalance "1" --> "N" AccountTransaction
    Order "1" --> "1" CallbackTask
```

### 3.2 值对象设计

```java
// 手机号值对象
public record PhoneNumber(String number) {
    public PhoneNumber {
        if (!isValid(number)) {
            throw new IllegalArgumentException("Invalid phone number");
        }
    }
}

// 金额值对象
public record Money(BigDecimal amount, Currency currency) {
    public Money {
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }
}

// 订单号值对象
public record OrderNo(String value) {
    private static final String PREFIX = "TF";
    private static final AtomicLong SEQUENCE = new AtomicLong(0);

    public static OrderNo generate() {
        String timestamp = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        long seq = SEQUENCE.getAndIncrement() % 10000;
        return new OrderNo(PREFIX + timestamp + String.format("%04d", seq));
    }
}
```

### 3.3 聚合根定义

**订单聚合**:
- 聚合根: `Order`
- 实体: `OrderItem`, `OrderStatusLog`
- 值对象: `PhoneNumber`, `Money`, `OrderNo`
- 领域事件: `OrderCreatedEvent`, `OrderCompletedEvent`, `OrderFailedEvent`

**账户聚合**:
- 聚合根: `AccountBalance`
- 实体: `AccountFreeze`, `AccountTransaction`
- 值对象: `Money`, `TransactionNo`
- 领域事件: `AccountFrozenEvent`, `AccountDeductedEvent`, `AccountRefundedEvent`

---

## 4. 数据库设计原则

### 4.1 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 表名 | 小写下划线, `tb_` 前缀 | `tb_order`, `tb_merchant` |
| 字段名 | 小写下划线 | `order_no`, `phone_number` |
| 索引名 | `idx_表名_字段` | `idx_tb_order_merchant_no` |
| 唯一索引 | `uk_表名_字段` | `uk_tb_order_merchant_no` |
| 外键 | `fk_表名_字段` | `fk_tb_order_merchant_id` |

### 4.2 通用字段设计

每个表必须包含以下字段：

```sql
CREATE TABLE template (
    id              BIGSERIAL PRIMARY KEY,
    created_at      TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(64),
    updated_by      VARCHAR(64),
    is_deleted      CHAR(1) NOT NULL DEFAULT '0',
    version         INTEGER NOT NULL DEFAULT 0
);
```

### 4.3 核心表结构

#### 4.3.1 订单表 (tb_order)

```sql
CREATE TABLE tb_order (
    id                  BIGSERIAL PRIMARY KEY,
    order_no            VARCHAR(32) NOT NULL,
    merchant_order_no   VARCHAR(64) NOT NULL,
    merchant_id         BIGINT NOT NULL,
    channel_id          BIGINT,
    phone_number        VARCHAR(20) NOT NULL,
    face_value          DECIMAL(10,2) NOT NULL,
    sell_amount         DECIMAL(10,2) NOT NULL,
    cost_amount         DECIMAL(10,2),
    status              VARCHAR(20) NOT NULL,
    error_code          VARCHAR(32),
    error_message       VARCHAR(512),
    channel_order_no    VARCHAR(64),
    idempotent_key      VARCHAR(128) NOT NULL,
    request_ip          VARCHAR(64),
    callback_url        VARCHAR(512),
    complete_time       TIMESTAMP(6),
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             INTEGER NOT NULL DEFAULT 0,
    is_deleted          CHAR(1) NOT NULL DEFAULT '0',

    CONSTRAINT uk_order_merchant_no UNIQUE (merchant_id, merchant_order_no),
    CONSTRAINT uk_order_no UNIQUE (order_no)
) PARTITION BY RANGE (created_at);

-- 创建月度分区
CREATE TABLE tb_order_202502 PARTITION OF tb_order
    FOR VALUES FROM ('2025-02-01') TO ('2025-03-01');

-- 索引
CREATE INDEX idx_order_merchant_id ON tb_order(merchant_id);
CREATE INDEX idx_order_status ON tb_order(status);
CREATE INDEX idx_order_created_at ON tb_order(created_at);
CREATE INDEX idx_order_phone ON tb_order(phone_number);
CREATE INDEX idx_order_channel_id ON tb_order(channel_id);
```

#### 4.3.2 商户表 (tb_merchant)

```sql
CREATE TABLE tb_merchant (
    id                  BIGSERIAL PRIMARY KEY,
    merchant_code       VARCHAR(32) NOT NULL UNIQUE,
    merchant_name       VARCHAR(128) NOT NULL,
    contact_name        VARCHAR(64),
    contact_phone       VARCHAR(20),
    contact_email       VARCHAR(128),
    api_key             VARCHAR(64) NOT NULL UNIQUE,
    secret_key          VARCHAR(128) NOT NULL,
    notify_url          VARCHAR(512),
    status              VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    credit_limit        DECIMAL(15,2) DEFAULT 0,
    settlement_type     VARCHAR(20) NOT NULL,
    rate_limit          INTEGER DEFAULT 100,
    ip_whitelist        TEXT,
    callback_retry      INTEGER DEFAULT 3,
    callback_timeout    INTEGER DEFAULT 30,
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          VARCHAR(64),
    version             INTEGER NOT NULL DEFAULT 0,
    is_deleted          CHAR(1) NOT NULL DEFAULT '0'
);
```

#### 4.3.3 渠道表 (tb_channel)

```sql
CREATE TABLE tb_channel (
    id                  BIGSERIAL PRIMARY KEY,
    channel_code        VARCHAR(32) NOT NULL UNIQUE,
    channel_name        VARCHAR(128) NOT NULL,
    channel_type        VARCHAR(20) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    priority            INTEGER NOT NULL DEFAULT 0,
    weight              INTEGER NOT NULL DEFAULT 100,
    cost_price          DECIMAL(10,2) NOT NULL,
    min_face_value      DECIMAL(10,2),
    max_face_value      DECIMAL(10,2),
    supported_operators VARCHAR(100),
    daily_limit         INTEGER,
    monthly_limit       INTEGER,
    timeout_seconds     INTEGER DEFAULT 30,
    retry_supported     CHAR(1) DEFAULT '1',
    callback_url        VARCHAR(512),
    config_data         JSONB,
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             INTEGER NOT NULL DEFAULT 0,
    is_deleted          CHAR(1) NOT NULL DEFAULT '0'
);
```

#### 4.3.4 账户余额表 (tb_account_balance)

```sql
-- 账户余额表（核心）
CREATE TABLE tb_account_balance (
    id                  BIGSERIAL PRIMARY KEY,
    account_id          BIGINT NOT NULL UNIQUE,

    -- 三态余额模型
    available_balance   DECIMAL(15,2) NOT NULL DEFAULT 0,  -- 可用余额
    frozen_balance      DECIMAL(15,2) NOT NULL DEFAULT 0,  -- 冻结余额
    pending_balance     DECIMAL(15,2) NOT NULL DEFAULT 0,  -- 待结算余额

    -- 总额度
    credit_limit        DECIMAL(15,2) NOT NULL DEFAULT 0,  -- 授信额度
    total_balance       DECIMAL(15,2) NOT NULL DEFAULT 0,  -- 总余额 = 可用+冻结+待结算

    -- 并发控制
    version             INTEGER NOT NULL DEFAULT 0,        -- 乐观锁版本号
    last_update_time    TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    account_status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT chk_account_balance CHECK (
        available_balance >= 0 AND
        frozen_balance >= 0 AND
        pending_balance >= 0
    )
);

-- 冻结记录表（每笔冻结都有记录）
CREATE TABLE tb_account_freeze (
    id                  BIGSERIAL PRIMARY KEY,
    freeze_no           VARCHAR(32) NOT NULL UNIQUE,     -- 冻结单号
    account_id          BIGINT NOT NULL,
    related_order_no    VARCHAR(32) NOT NULL,             -- 关联订单号

    freeze_amount       DECIMAL(15,2) NOT NULL,            -- 冻结金额
    deducted_amount     DECIMAL(15,2) NOT NULL DEFAULT 0, -- 已扣减金额
    refund_amount       DECIMAL(15,2) NOT NULL DEFAULT 0, -- 已退款金额

    freeze_status       VARCHAR(20) NOT NULL,             -- FROZEN/DEDUCTED/REFUNDED/PARTIAL_REFUND

    freeze_time         TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deduct_time         TIMESTAMP(6),                     -- 扣减时间
    refund_time         TIMESTAMP(6),                     -- 退款时间

    version             INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT uk_freeze_order UNIQUE (related_order_no)
);

CREATE INDEX idx_freeze_account ON tb_account_freeze(account_id);
CREATE INDEX idx_freeze_status ON tb_account_freeze(freeze_status);
```

#### 4.3.5 账户流水表 (tb_account_transaction)

```sql
CREATE TABLE tb_account_transaction (
    id                  BIGSERIAL PRIMARY KEY,
    transaction_no      VARCHAR(32) NOT NULL UNIQUE,
    account_id          BIGINT NOT NULL,
    transaction_type    VARCHAR(20) NOT NULL,
    -- 类型: FREEZE, UNFREEZE, DEDUCT, REFUND, RECHARGE, WITHDRAW

    amount              DECIMAL(15,2) NOT NULL,
    direction           VARCHAR(10) NOT NULL,  -- IN/OUT
    before_balance      DECIMAL(15,2) NOT NULL,
    after_balance       DECIMAL(15,2) NOT NULL,

    related_order_no    VARCHAR(32),
    related_freeze_no   VARCHAR(32),

    remark              VARCHAR(512),
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    operator            VARCHAR(64),
    operator_type       VARCHAR(20)  -- SYSTEM/MERCHANT/ADMIN
);

CREATE INDEX idx_trans_account ON tb_account_transaction(account_id);
CREATE INDEX idx_trans_order ON tb_account_transaction(related_order_no);
CREATE INDEX idx_trans_time ON tb_account_transaction(created_at);
```

#### 4.3.6 订单状态日志表 (tb_order_status_log)

```sql
-- 订单状态变更日志表（审计追踪）
CREATE TABLE tb_order_status_log (
    id              BIGSERIAL PRIMARY KEY,
    order_id        BIGINT NOT NULL,
    order_no        VARCHAR(32) NOT NULL,
    from_status     VARCHAR(20) NOT NULL,
    to_status       VARCHAR(20) NOT NULL,
    operator        VARCHAR(64),
    remark          VARCHAR(512),
    change_time     TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    client_ip       VARCHAR(64),
    user_agent      VARCHAR(512),

    CONSTRAINT uk_log_order_time UNIQUE (order_id, change_time)
);

CREATE INDEX idx_status_log_order ON tb_order_status_log(order_id);
CREATE INDEX idx_status_log_no ON tb_order_status_log(order_no);
CREATE INDEX idx_status_log_time ON tb_order_status_log(change_time);
```

#### 4.3.7 回调任务表 (tb_callback_task)

```sql
-- 回调任务表
CREATE TABLE tb_callback_task (
    id                  BIGSERIAL PRIMARY KEY,
    task_no             VARCHAR(32) NOT NULL UNIQUE,
    order_id            BIGINT NOT NULL,
    order_no            VARCHAR(32) NOT NULL,
    merchant_id         BIGINT NOT NULL,
    merchant_order_no   VARCHAR(64) NOT NULL,

    -- 回调目标
    notify_url          VARCHAR(512) NOT NULL,
    callback_method     VARCHAR(10) NOT NULL DEFAULT 'POST',
    callback_content    JSONB NOT NULL,

    -- 回调状态
    callback_status     VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count         INTEGER NOT NULL DEFAULT 0,
    max_retry           INTEGER NOT NULL DEFAULT 5,
    next_retry_time     TIMESTAMP(6),

    -- 执行信息
    last_response_code  INTEGER,
    last_response_body  TEXT,
    last_error          VARCHAR(512),

    -- 优先级（0-9，数字越大优先级越高）
    priority            INTEGER NOT NULL DEFAULT 5,

    -- 死信处理
    dead_letter         CHAR(1) NOT NULL DEFAULT '0',
    dead_letter_time    TIMESTAMP(6),
    handled             CHAR(1) NOT NULL DEFAULT '0',

    -- 时间字段
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at        TIMESTAMP(6),

    version             INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT uk_callback_order UNIQUE (order_id)
);

-- 索引
CREATE INDEX idx_callback_status ON tb_callback_task(callback_status);
CREATE INDEX idx_callback_next_retry ON tb_callback_task(next_retry_time);
CREATE INDEX idx_callback_merchant ON tb_callback_task(merchant_id);
CREATE INDEX idx_callback_priority ON tb_callback_task(priority, next_retry_time);
CREATE INDEX idx_callback_dead ON tb_callback_task(dead_letter, handled);
```

#### 4.3.8 对账表 (tb_reconcile)

```sql
CREATE TABLE tb_reconcile (
    id                  BIGSERIAL PRIMARY KEY,
    reconcile_date      DATE NOT NULL,
    channel_code        VARCHAR(32) NOT NULL,
    total_count         INTEGER NOT NULL DEFAULT 0,
    success_count       INTEGER NOT NULL DEFAULT 0,
    fail_count          INTEGER NOT NULL DEFAULT 0,
    total_amount        DECIMAL(15,2) NOT NULL DEFAULT 0,
    cost_amount         DECIMAL(15,2) NOT NULL DEFAULT 0,
    profit_amount       DECIMAL(15,2) NOT NULL DEFAULT 0,
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    file_path           VARCHAR(512),
    error_message       TEXT,
    started_at          TIMESTAMP(6),
    completed_at        TIMESTAMP(6),
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version             INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT uk_reconcile_date_channel UNIQUE (reconcile_date, channel_code)
);

CREATE INDEX idx_reconcile_date ON tb_reconcile(reconcile_date);
CREATE INDEX idx_reconcile_status ON tb_reconcile(status);
```

#### 4.3.9 对账明细表 (tb_reconcile_detail)

```sql
CREATE TABLE tb_reconcile_detail (
    id                  BIGSERIAL PRIMARY KEY,
    reconcile_id        BIGINT NOT NULL,
    order_no            VARCHAR(32) NOT NULL,
    channel_order_no    VARCHAR(64),
    amount              DECIMAL(10,2) NOT NULL,
    platform_status     VARCHAR(20),
    channel_status      VARCHAR(20),
    is_matched          CHAR(1) NOT NULL,
    diff_type           VARCHAR(20),
    created_at          TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_reconcile_detail_rid ON tb_reconcile_detail(reconcile_id);
CREATE INDEX idx_reconcile_detail_order ON tb_reconcile_detail(order_no);
```

### 4.4 分库分表策略

**订单表分表**:
- 分片键: `merchant_id`
- 分表数量: 16 张表
- 分表命名: `tb_order_0000` ~ `tb_order_0015`
- 分表算法: `merchant_id % 16`

**历史数据归档**:
- 归档周期: 6 个月
- 归档表: `tb_order_archive`
- 归档策略: 定时任务迁移

---

## 5. 关键技术难点识别

### 5.1 并发处理难点

**问题**: 高并发下订单创建性能

**解决方案**:
1. **批量处理**: 使用虚拟线程 + 批量插入
2. **缓存前置**: Redis 预热商户信息、渠道配置
3. **异步处理**: 订单创建后异步处理充值逻辑
4. **连接池优化**: HikariCP 配置优化

```java
// 虚拟线程配置
spring.threads.virtual.enabled=true
spring.datasource.hikari.maximum-pool-size=20
```

### 5.2 分布式事务难点

**问题**: 订单创建 + 资金扣款 + 渠道扣款的原子性

**解决方案**: **Saga 模式** + **本地消息表**

```
正向流程:
Order Created → Account Frozen → Channel Deducted → Order Completed

补偿流程:
Order Failed → Channel Refund → Account Unfreeze → Order Cancelled
```

### 5.3 路由决策难点

**问题**: 多维度路由策略（成本、成功率、速度）

**解决方案**:
1. **规则引擎**: 动态路由规则配置
2. **实时统计**: Redis 存储渠道实时指标
3. **权重算法**: 综合评分公式

```
score = (1 / cost) * 0.3 + successRate * 0.4 + (1 / avgTime) * 0.3
```

### 5.4 回调可靠性难点

**问题**: 商户接收失败导致通知丢失

**解决方案**:
1. **本地消息表**: 持久化回调记录
2. **指数退避重试**: 1min, 2min, 4min, 8min, 16min
3. **死信队列**: 超过最大重试次数进入死信
4. **主动查询**: 提供商户查询接口

### 5.5 渠道对接难点

**问题**: 各渠道接口差异大

**解决方案**:
1. **适配器模式**: 统一内部接口
2. **配置化**: 渠道路径、参数配置化
3. **抽象层**: 定义统一的 ChannelProcessor 接口

---

## 6. 幂等与一致性设计方案

### 6.1 幂等设计

#### 6.1.1 幂等键设计

```
idempotent_key = MD5(merchantId + merchantOrderNo + amount + phoneNumber)
```

#### 6.1.2 幂等实现方案

**方案一: 数据库唯一约束**

```sql
ALTER TABLE tb_order ADD CONSTRAINT uk_idempotent
UNIQUE (merchant_id, idempotent_key);
```

**方案二: Redis 分布式锁**

```java
public boolean tryLock(String idempotentKey, long expireSeconds) {
    String key = "idempotent:" + idempotentKey;
    return redisTemplate.opsForValue()
        .setIfAbsent(key, "1", expireSeconds, TimeUnit.SECONDS);
}
```

**方案三: 令牌机制**

```java
// 1. 客户端先申请令牌
String token = generateToken();

// 2. 携带令牌发起请求
POST /api/v1/recharge?token=xxx
```

#### 6.1.3 幂等处理流程

```
┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐
│ Request │ ──▶ │  Check  │ ──▶ │ Process │ ──▶ │ Return  │
└─────────┘     └─────────┘     └─────────┘     └─────────┘
                     │
                     ▼
              ┌─────────┐
              │  Cache  │ ◀── Key Exist?
              │   Hit   │
              └─────────┘
                     │
                     ▼
              ┌─────────┐
              │ Return  │
              │ Cached  │
              │ Result  │
              └─────────┘
```

### 6.2 资金冻结与最终扣减完整流程

#### 6.2.1 资金状态机设计

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           账户资金状态流转                              │
└─────────────────────────────────────────────────────────────────────────┘

   可用余额                    冻结余额                   待结算余额
      │                          │                          │
      │ ┌──────────────────┐     │ ┌──────────────────┐     │
      │ │  1. 创建订单     │────▶│ │  预冻结资金      │     │
      │ │     freeze()    │     │ └──────────────────┘     │
      │ └──────────────────┘     │                          │
      │                          │ ┌──────────────────┐     │
      │                          │ │ 2. 渠道确认      │     │
      │                          │ │    confirm()     │────▶│
      │                          │ └──────────────────┘     │
      │                          │                          │
      │ ◀─────────────────────── │ ┌──────────────────┐     │
      │ │  4. 渠道失败退款  │     │ │ 3. 扣减冻结      │     │
      │ │     unfreeze()   │     │ │    deduct()      │     │
      │ └──────────────────┘     │ └──────────────────┘     │
                                                          │
                               可用余额 ◀───────────────────┤
                                       5. 清算完成           │
                                       settle()              │
```

#### 6.2.2 资金操作核心代码

```java
/**
 * 账户资金服务 - 核心资金操作
 *
 * 设计原则：
 * 1. 所有余额变更必须通过事务
 * 2. 使用乐观锁防止并发问题
 * 3. 冻结记录与余额变更同步
 * 4. 操作原子性由数据库保证
 */
@Service
@Slf4j
public class AccountFundService {

    private final AccountBalanceMapper balanceMapper;
    private final AccountFreezeMapper freezeMapper;
    private final AccountTransactionMapper transactionMapper;
    private final StringRedisTemplate redisTemplate;

    private static final int MAX_RETRY_TIMES = 3;
    private static final String LOCK_PREFIX = "account:lock:";

    /**
     * 冻结资金 - 订单创建时调用
     */
    @Transactional(rollbackFor = Exception.class)
    public FreezeResult freeze(Long accountId, String orderNo, BigDecimal amount) {
        validateAmount(amount);
        String freezeNo = generateFreezeNo();

        int retryCount = 0;
        while (retryCount < MAX_RETRY_TIMES) {
            try {
                AccountBalance balance = balanceMapper.selectByIdForUpdate(accountId);
                if (balance == null) {
                    throw new AccountNotFoundException(accountId);
                }

                if (balance.getAvailableBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException(
                        balance.getAvailableBalance(), amount);
                }

                int rows = balanceMapper.freezeBalance(
                    accountId, balance.getVersion(), amount);

                if (rows == 0) {
                    retryCount++;
                    Thread.sleep(10);
                    continue;
                }

                AccountFreeze freeze = AccountFreeze.builder()
                    .freezeNo(freezeNo)
                    .accountId(accountId)
                    .relatedOrderNo(orderNo)
                    .freezeAmount(amount)
                    .freezeStatus(FreezeStatus.FROZEN)
                    .build();
                freezeMapper.insert(freeze);

                recordTransaction(accountId, TransactionType.FREEZE, amount,
                    balance.getAvailableBalance(),
                    balance.getAvailableBalance().subtract(amount),
                    orderNo, "资金冻结");

                return FreezeResult.success(freezeNo);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new FundOperationException("冻结操作被中断", e);
            }
        }

        throw new OptimisticLockFailureException("冻结资金失败：并发冲突过多");
    }

    /**
     * 扣减冻结资金 - 充值成功时调用
     */
    @Transactional(rollbackFor = Exception.class)
    public void deductFrozen(String orderNo) {
        AccountFreeze freeze = freezeMapper.selectByOrderNo(orderNo);
        if (freeze == null) {
            throw new FreezeRecordNotFoundException(orderNo);
        }

        if (freeze.getFreezeStatus() != FreezeStatus.FROZEN) {
            throw new FreezeStatusException("冻结记录状态异常: " + freeze.getFreezeStatus());
        }

        String idempotentKey = "deduct:" + orderNo;
        if (!redisTemplate.opsForValue().setIfAbsent(idempotentKey, "1",
                Duration.ofMinutes(10))) {
            log.info("重复扣减请求，已忽略: orderNo={}", orderNo);
            return;
        }

        int retryCount = 0;
        while (retryCount < MAX_RETRY_TIMES) {
            try {
                AccountBalance balance = balanceMapper.selectByIdForUpdate(freeze.getAccountId());

                int rows = balanceMapper.deductFrozen(
                    freeze.getAccountId(), balance.getVersion(), freeze.getFreezeAmount());

                if (rows == 0) {
                    retryCount++;
                    Thread.sleep(10);
                    continue;
                }

                freezeMapper.updateStatus(freeze.getId(), FreezeStatus.DEDUCTED, new Date());

                recordTransaction(freeze.getAccountId(), TransactionType.DEDUCT,
                    freeze.getFreezeAmount(),
                    balance.getFrozenBalance(),
                    balance.getFrozenBalance().subtract(freeze.getFreezeAmount()),
                    orderNo, "冻结资金扣减");
                return;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new FundOperationException("扣减操作被中断", e);
            }
        }

        throw new OptimisticLockFailureException("扣减冻结资金失败：并发冲突过多");
    }

    /**
     * 解冻退款 - 充值失败时调用
     */
    @Transactional(rollbackFor = Exception.class)
    public void unfreeze(String orderNo, String reason) {
        AccountFreeze freeze = freezeMapper.selectByOrderNo(orderNo);
        if (freeze == null) {
            throw new FreezeRecordNotFoundException(orderNo);
        }

        if (freeze.getFreezeStatus() != FreezeStatus.FROZEN) {
            throw new FreezeStatusException("冻结记录状态异常: " + freeze.getFreezeStatus());
        }

        String idempotentKey = "unfreeze:" + orderNo;
        if (!redisTemplate.opsForValue().setIfAbsent(idempotentKey, "1",
                Duration.ofMinutes(10))) {
            log.info("重复退款请求，已忽略: orderNo={}", orderNo);
            return;
        }

        int retryCount = 0;
        while (retryCount < MAX_RETRY_TIMES) {
            try {
                AccountBalance balance = balanceMapper.selectByIdForUpdate(freeze.getAccountId());

                int rows = balanceMapper.unfreeze(
                    freeze.getAccountId(), balance.getVersion(), freeze.getFreezeAmount());

                if (rows == 0) {
                    retryCount++;
                    Thread.sleep(10);
                    continue;
                }

                freezeMapper.updateStatus(freeze.getId(), FreezeStatus.REFUNDED, new Date());

                recordTransaction(freeze.getAccountId(), TransactionType.REFUND,
                    freeze.getFreezeAmount(),
                    balance.getFrozenBalance(),
                    balance.getFrozenBalance().subtract(freeze.getFreezeAmount()),
                    orderNo, reason);
                return;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new FundOperationException("解冻操作被中断", e);
            }
        }

        throw new OptimisticLockFailureException("解冻资金失败：并发冲突过多");
    }

    private String generateFreezeNo() {
        return "FZ" + LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
            String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
```

#### 6.2.3 数据库SQL实现

```sql
-- 冻结资金（乐观锁）
UPDATE tb_account_balance
SET available_balance = available_balance - #{amount},
    frozen_balance = frozen_balance + #{amount},
    version = version + 1,
    last_update_time = CURRENT_TIMESTAMP
WHERE id = #{accountId}
  AND version = #{version}
  AND available_balance >= #{amount};

-- 扣减冻结资金
UPDATE tb_account_balance
SET frozen_balance = frozen_balance - #{amount},
    pending_balance = pending_balance + #{amount},
    version = version + 1,
    last_update_time = CURRENT_TIMESTAMP
WHERE id = #{accountId}
  AND version = #{version}
  AND frozen_balance >= #{amount};

-- 解冻退款
UPDATE tb_account_balance
SET frozen_balance = frozen_balance - #{amount},
    available_balance = available_balance + #{amount},
    version = version + 1,
    last_update_time = CURRENT_TIMESTAMP
WHERE id = #{accountId}
  AND version = #{version}
  AND frozen_balance >= #{amount};
```

### 6.3 订单状态非法跳转防护

#### 6.3.1 状态流转矩阵

```java
/**
 * 订单状态枚举 - 严格状态控制
 */
@Getter
@AllArgsConstructor
public enum OrderStatus {

    CREATED("已创建", 1),
    PENDING("待处理", 2),
    PROCESSING("处理中", 3),
    SUCCESS("成功", 4),
    FAILED("失败", 5),
    TIMEOUT("超时", 6),
    CANCELLED("已取消", 7);

    private final String desc;
    private final int level;

    /**
     * 状态流转矩阵
     */
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITION_MATRIX = Map.of(
        CREATED, Set.of(PENDING, FAILED, CANCELLED),
        PENDING, Set.of(PROCESSING, FAILED, TIMEOUT),
        PROCESSING, Set.of(SUCCESS, FAILED, TIMEOUT),
        TIMEOUT, Set.of(PROCESSING, FAILED),
        SUCCESS, Set.of(),
        FAILED, Set.of(),
        CANCELLED, Set.of()
    );

    public boolean canTransitionTo(OrderStatus target) {
        Set<OrderStatus> allowedTargets = TRANSITION_MATRIX.get(this);
        return allowedTargets != null && allowedTargets.contains(target);
    }

    public boolean isFinalStatus() {
        return this == SUCCESS || this == FAILED || this == CANCELLED;
    }

    public boolean isFailureStatus() {
        return this == FAILED || this == CANCELLED;
    }

    public boolean isRetryable() {
        return this == TIMEOUT || this == PENDING;
    }
}
```

#### 6.3.2 状态变更服务

```java
/**
 * 订单状态机服务
 */
@Service
@Slf4j
public class OrderStateMachineService {

    private final OrderMapper orderMapper;
    private final OrderStatusLogMapper statusLogMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final StringRedisTemplate redisTemplate;

    private static final String STATUS_LOCK_PREFIX = "order:status:lock:";
    private static final Duration LOCK_EXPIRE_TIME = Duration.ofSeconds(30);

    /**
     * 状态变更 - 核心方法
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean changeStatus(String orderNo,
                                 OrderStatus targetStatus,
                                 String operator,
                                 String remark) {

        String lockKey = STATUS_LOCK_PREFIX + orderNo;
        Boolean locked = redisTemplate.opsForValue()
            .setIfAbsent(lockKey, operator, LOCK_EXPIRE_TIME);

        if (!Boolean.TRUE.equals(locked)) {
            throw new ConcurrentStatusChangeException("订单状态正在被修改，请稍后重试");
        }

        try {
            Order order = orderMapper.selectByOrderNoForUpdate(orderNo);
            if (order == null) {
                throw new OrderNotFoundException(orderNo);
            }

            OrderStatus currentStatus = order.getStatus();

            if (currentStatus == targetStatus) {
                return true;
            }

            if (!currentStatus.canTransitionTo(targetStatus)) {
                throw new IllegalStatusTransitionException(
                    orderNo, currentStatus, targetStatus);
            }

            if (currentStatus.isFinalStatus()) {
                throw new OrderInFinalStatusException(orderNo, currentStatus);
            }

            int rows = orderMapper.updateStatus(
                order.getId(), currentStatus, targetStatus, order.getVersion());

            if (rows == 0) {
                throw new OptimisticLockFailureException("订单状态更新失败：数据已被修改");
            }

            recordStatusLog(order, currentStatus, targetStatus, operator, remark);
            publishStatusChangeEvent(order, currentStatus, targetStatus);

            return true;

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    private void recordStatusLog(Order order, OrderStatus fromStatus,
                                  OrderStatus toStatus, String operator, String remark) {
        OrderStatusLog log = OrderStatusLog.builder()
            .orderId(order.getId())
            .orderNo(order.getOrderNo())
            .fromStatus(fromStatus)
            .toStatus(toStatus)
            .operator(operator)
            .remark(remark)
            .changeTime(LocalDateTime.now())
            .build();
        statusLogMapper.insert(log);
    }

    private void publishStatusChangeEvent(Order order, OrderStatus fromStatus, OrderStatus toStatus) {
        OrderStatusChangedEvent event = OrderStatusChangedEvent.builder()
            .orderNo(order.getOrderNo())
            .merchantId(order.getMerchantId())
            .fromStatus(fromStatus)
            .toStatus(toStatus)
            .phoneNumber(order.getPhoneNumber())
            .amount(order.getSellAmount())
            .eventTime(LocalDateTime.now())
            .build();
        eventPublisher.publishEvent(event);
    }
}
```

#### 6.3.3 订单Mapper关键SQL

```sql
-- 查询订单（带锁）
SELECT * FROM tb_order
WHERE order_no = #{orderNo}
FOR UPDATE;

-- 更新订单状态（乐观锁 + 状态校验）
UPDATE tb_order
SET status = #{toStatus},
    error_code = #{errorCode},
    error_message = #{errorMessage},
    updated_at = CURRENT_TIMESTAMP,
    version = version + 1
WHERE id = #{orderId}
  AND version = #{version}
  AND status = #{fromStatus};
```

### 6.4 重复扣款防护设计

#### 6.4.1 重复扣款风险分析

| 风险场景 | 原因 | 防护措施 |
|---------|------|----------|
| 并发创建订单 | 重复请求 | 幂等键唯一约束 |
| 重复扣款 | 代码bug/异常 | 扣款状态机 + 幂等 |
| 冻结后重复扣减 | 状态未及时更新 | 冻结状态检查 |
| 退款后重复退款 | 回调重试 | 退款幂等键 |
| 渠道重复扣款 | 渠道侧问题 | 请求签名 + 防重 |

#### 6.4.2 冻结状态机

```java
/**
 * 冻结资金状态机
 */
@Getter
@AllArgsConstructor
public enum FreezeStatus {

    FROZEN("已冻结", 1),
    DEDUCTED("已扣减", 2),
    REFUNDED("已退款", 3),
    PARTIAL_REFUND("部分退款", 4);

    private final String desc;
    private final int level;

    private static final Map<FreezeStatus, Set<FreezeStatus>> TRANSITIONS = Map.of(
        FROZEN, Set.of(DEDUCTED, REFUNDED, PARTIAL_REFUND),
        DEDUCTED, Set.of(PARTIAL_REFUND),
        REFUNDED, Set.of(),
        PARTIAL_REFUND, Set.of()
    );

    public boolean canTransitionTo(FreezeStatus target) {
        Set<FreezeStatus> allowed = TRANSITIONS.get(this);
        return allowed != null && allowed.contains(target);
    }

    public boolean isFinal() {
        return this == REFUNDED || this == PARTIAL_REFUND;
    }

    public boolean isDeducted() {
        return this == DEDUCTED || this == PARTIAL_REFUND;
    }
}
```

#### 6.4.3 扣款幂等服务

```java
/**
 * 扣款幂等管理器
 *
 * 多层幂等保障：
 * 1. Redis 分布式锁（第一层）
 * 2. 数据库唯一约束（第二层）
 * 3. 状态机校验（第三层）
 */
@Component
@Slf4j
public class DeductionIdempotentManager {

    private final StringRedisTemplate redisTemplate;
    private final AccountFreezeMapper freezeMapper;

    private static final String IDEMPOTENT_PREFIX = "deduct:idempotent:";
    private static final Duration LOCK_EXPIRE = Duration.ofMinutes(10);

    public IdempotentResult tryLock(String orderNo, String operation) {
        String idempotentKey = IDEMPOTENT_PREFIX + operation + ":" + orderNo;

        String existing = redisTemplate.opsForValue().get(idempotentKey);
        if (existing != null) {
            return IdempotentResult.alreadyExecuted();
        }

        Boolean locked = redisTemplate.opsForValue()
            .setIfAbsent(idempotentKey, "1", LOCK_EXPIRE);

        if (!Boolean.TRUE.equals(locked)) {
            return IdempotentResult.inProgress();
        }

        AccountFreeze freeze = freezeMapper.selectByOrderNo(orderNo);
        if (freeze != null) {
            if (operation.equals("deduct") && freeze.getFreezeStatus() == FreezeStatus.DEDUCTED) {
                redisTemplate.delete(idempotentKey);
                return IdempotentResult.alreadyExecuted();
            }
            if (operation.equals("refund") && freeze.getFreezeStatus() == FreezeStatus.REFUNDED) {
                redisTemplate.delete(idempotentKey);
                return IdempotentResult.alreadyExecuted();
            }
        }

        return IdempotentResult.success(idempotentKey);
    }

    public void release(String lockKey) {
        if (lockKey != null) {
            redisTemplate.delete(lockKey);
        }
    }

    public void markCompleted(String orderNo, String operation) {
        String idempotentKey = IDEMPOTENT_PREFIX + operation + ":" + orderNo;
        redisTemplate.opsForValue().set(idempotentKey, "1", Duration.ofHours(24));
    }

    @Data
    @Builder
    public static class IdempotentResult {
        private final boolean success;
        private final boolean alreadyExecuted;
        private final boolean inProgress;
        private final String lockKey;

        public static IdempotentResult success(String lockKey) {
            return IdempotentResult.builder()
                .success(true).alreadyExecuted(false)
                .inProgress(false).lockKey(lockKey).build();
        }

        public static IdempotentResult alreadyExecuted() {
            return IdempotentResult.builder()
                .success(false).alreadyExecuted(true)
                .inProgress(false).build();
        }

        public static IdempotentResult inProgress() {
            return IdempotentResult.builder()
                .success(false).alreadyExecuted(false)
                .inProgress(true).build();
        }
    }
}
```

#### 6.4.4 安全扣款服务

```java
/**
 * 安全扣款服务
 */
@Service
@Slf4j
public class SafeDeductionService {

    private final AccountFundService fundService;
    private final DeductionIdempotentManager idempotentManager;
    private final AccountFreezeMapper freezeMapper;

    @Transactional(rollbackFor = Exception.class)
    public DeductionResult safeDeduct(String orderNo) {
        String lockKey = null;

        try {
            IdempotentResult idempotentResult = idempotentManager.tryLock(orderNo, "deduct");

            if (idempotentResult.isAlreadyExecuted()) {
                return DeductionResult.alreadyDeducted();
            }

            if (idempotentResult.isInProgress()) {
                return DeductionResult.inProgress();
            }

            lockKey = idempotentResult.getLockKey();

            AccountFreeze freeze = freezeMapper.selectByOrderNoForUpdate(orderNo);
            if (freeze == null) {
                throw new FreezeRecordNotFoundException(orderNo);
            }

            if (freeze.getFreezeStatus() == FreezeStatus.DEDUCTED) {
                idempotentManager.markCompleted(orderNo, "deduct");
                return DeductionResult.alreadyDeducted();
            }

            if (freeze.getFreezeStatus() != FreezeStatus.FROZEN) {
                throw new FreezeStatusException(
                    "冻结状态异常，无法扣减: " + freeze.getFreezeStatus());
            }

            fundService.deductFrozen(orderNo);
            idempotentManager.markCompleted(orderNo, "deduct");

            return DeductionResult.success();

        } catch (Exception e) {
            log.error("安全扣减失败: orderNo={}", orderNo, e);
            throw new DeductionException("安全扣减失败", e);
        } finally {
            if (lockKey != null) {
                idempotentManager.release(lockKey);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public RefundResult safeRefund(String orderNo, String reason) {
        String lockKey = null;

        try {
            IdempotentResult idempotentResult = idempotentManager.tryLock(orderNo, "refund");

            if (idempotentResult.isAlreadyExecuted()) {
                return RefundResult.alreadyRefunded();
            }

            if (idempotentResult.isInProgress()) {
                return RefundResult.inProgress();
            }

            lockKey = idempotentResult.getLockKey();

            AccountFreeze freeze = freezeMapper.selectByOrderNoForUpdate(orderNo);
            if (freeze == null) {
                throw new FreezeRecordNotFoundException(orderNo);
            }

            if (freeze.getFreezeStatus() == FreezeStatus.REFUNDED) {
                idempotentManager.markCompleted(orderNo, "refund");
                return RefundResult.alreadyRefunded();
            }

            if (freeze.getFreezeStatus() != FreezeStatus.FROZEN) {
                throw new FreezeStatusException(
                    "冻结状态异常，无法退款: " + freeze.getFreezeStatus());
            }

            fundService.unfreeze(orderNo, reason);
            idempotentManager.markCompleted(orderNo, "refund");

            return RefundResult.success();

        } catch (Exception e) {
            log.error("安全退款失败: orderNo={}", orderNo, e);
            throw new RefundException("安全退款失败", e);
        } finally {
            if (lockKey != null) {
                idempotentManager.release(lockKey);
            }
        }
    }
}
```

### 6.5 一致性设计方案

#### 6.5.1 账户一致性

**乐观锁实现**:

```sql
UPDATE tb_account_balance
SET available_balance = available_balance - #{amount},
    version = version + 1
WHERE id = #{accountId}
  AND version = #{version}
  AND available_balance >= #{amount};
```

**Redis Lua 原子扣款**:

```lua
local balance = redis.call('GET', KEYS[1])
if tonumber(balance) >= tonumber(ARGV[1]) then
    redis.call('DECRBY', KEYS[1], ARGV[1])
    return 1
else
    return 0
end
```

#### 6.5.2 最终一致性保障

**消息发送确认**:

```java
@Transactional
public void createOrder(Order order) {
    orderMapper.insert(order);

    messageMapper.insert(Message.builder()
        .payload(JSON.toJSONString(order))
        .topic("order-created")
        .status(MessageStatus.PENDING)
        .build());
}

@Scheduled(fixedDelay = 1000)
public void scanAndSend() {
    List<Message> messages = messageMapper.selectPendingMessages(100);
    messages.forEach(msg -> {
        kafkaTemplate.send(msg.getTopic(), msg.getPayload());
        messageMapper.updateStatus(msg.getId(), MessageStatus.SENT);
    });
}
```

---

## 7. 路由算法策略设计

### 7.1 路由决策流程

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   收到请求   │ ──▶ │  参数解析   │ ──▶ │  规则匹配   │
└─────────────┘     └─────────────┘     └─────────────┘
                                              │
                                              ▼
                                        ┌─────────────┐
                                        │ 候选渠道筛选 │
                                        │ (状态/余额)  │
                                        └─────────────┘
                                              │
                                              ▼
                                        ┌─────────────┐
                                        │  评分计算   │
                                        └─────────────┘
                                              │
                                              ▼
                                        ┌─────────────┐
                                        │  权重选择   │
                                        └─────────────┘
                                              │
                                              ▼
                                        ┌─────────────┐
                                        │  返回结果   │
                                        └─────────────┘
```

### 7.2 路由算法实现

#### 7.2.1 综合评分算法

```java
public class ChannelScorer {

    public double calculateScore(ChannelMetric metric, RouteStrategy strategy) {
        return switch (strategy) {
            case COST_PRIORITY -> calculateCostScore(metric);
            case SUCCESS_RATE_PRIORITY -> calculateSuccessRateScore(metric);
            case SPEED_PRIORITY -> calculateSpeedScore(metric);
            case BALANCED -> calculateBalancedScore(metric);
        };
    }

    private double calculateBalancedScore(ChannelMetric metric) {
        double costScore = normalize(1.0 / metric.getCostPrice(), 0.01, 1.0);
        double successScore = metric.getSuccessRate() / 100.0;
        double speedScore = normalize(1.0 / metric.getAvgResponseTime(), 0.01, 1.0);

        return costScore * 0.3 + successScore * 0.4 + speedScore * 0.3;
    }

    private double normalize(double value, double min, double max) {
        return (value - min) / (max - min);
    }
}
```

#### 7.2.2 加权随机算法

```java
public class WeightedRandomSelector {

    public Channel select(List<Channel> channels) {
        int totalWeight = channels.stream()
            .mapToInt(Channel::getWeight)
            .sum();

        int random = ThreadLocalRandom.current().nextInt(totalWeight);
        int current = 0;

        for (Channel channel : channels) {
            current += channel.getWeight();
            if (random < current) {
                return channel;
            }
        }

        return channels.get(channels.size() - 1);
    }
}
```

#### 7.2.3 规则引擎配置

```yaml
route_rules:
  - name: "移动号码_小额_优先成功"
    condition: "operator == 'MOBILE' and amount < 50"
    strategy: "SUCCESS_RATE_PRIORITY"
    channels: ["channel_a", "channel_b"]

  - name: "联通号码_大额_优先成本"
    condition: "operator == 'UNICOM' and amount >= 100"
    strategy: "COST_PRIORITY"
    channels: ["channel_c"]
```

### 7.3 渠道健康度管理

```java
@Component
public class ChannelHealthManager {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String HEALTH_KEY_PREFIX = "channel:health:";

    public void recordSuccess(String channelId, long responseTime) {
        String key = HEALTH_KEY_PREFIX + channelId;
        redisTemplate.opsForHash().increment(key, "success", 1);
        redisTemplate.opsForHash().increment(key, "total", 1);
        updateAvgResponseTime(key, responseTime);
    }

    public void recordFailure(String channelId, String errorCode) {
        String key = HEALTH_KEY_PREFIX + channelId;
        redisTemplate.opsForHash().increment(key, "fail", 1);
        redisTemplate.opsForHash().increment(key, "total", 1);
        redisTemplate.opsForHash().increment(key, "consecutiveFailures", 1);
        checkCircuitBreak(channelId);
    }

    public double getSuccessRate(String channelId) {
        String key = HEALTH_KEY_PREFIX + channelId;
        Object total = redisTemplate.opsForHash().get(key, "total");
        Object fail = redisTemplate.opsForHash().get(key, "fail");

        if (total == null || ((Integer) total) == 0) {
            return 1.0;
        }

        return 1.0 - ((Integer) fail) / ((Integer) total);
    }

    public boolean isAvailable(String channelId) {
        CircuitState state = getCircuitState(channelId);
        if (state == CircuitState.OPEN) {
            return false;
        }

        double successRate = getSuccessRate(channelId);
        if (successRate < 0.8) {
            return false;
        }

        int consecutiveFailures = getConsecutiveFailures(channelId);
        return consecutiveFailures < 5;
    }

    public int getHealthScore(String channelId) {
        double successRate = getSuccessRate(channelId);
        long avgResponseTime = getAvgResponseTime(channelId);
        int consecutiveFailures = getConsecutiveFailures(channelId);

        int successScore = (int) (successRate * 40);
        int responseScore = Math.max(0, Math.min(30,
            30 - (int) ((avgResponseTime - 500) / 150.0)));
        int stabilityScore = Math.max(0, 30 - consecutiveFailures * 5);

        return successScore + responseScore + stabilityScore;
    }
}
```

### 7.4 熔断降级策略

```java
@Component
public class ChannelCircuitBreaker {

    private final Map<String, CircuitBreakerState> states = new ConcurrentHashMap<>();

    public boolean allowRequest(String channelId) {
        CircuitBreakerState state = states.computeIfAbsent(
            channelId, k -> new CircuitBreakerState());
        return state.allowRequest();
    }

    public void recordSuccess(String channelId) {
        CircuitBreakerState state = states.get(channelId);
        if (state != null) {
            state.recordSuccess();
        }
    }

    public void recordFailure(String channelId) {
        CircuitBreakerState state = states.get(channelId);
        if (state != null) {
            state.recordFailure();
        }
    }

    static class CircuitBreakerState {
        private static final int FAILURE_THRESHOLD = 5;
        private static final long TIMEOUT_MS = 60000;

        private int failureCount = 0;
        private long lastFailureTime = 0;
        private State state = State.CLOSED;

        enum State { CLOSED, OPEN, HALF_OPEN }

        synchronized boolean allowRequest() {
            if (state == State.OPEN) {
                if (System.currentTimeMillis() - lastFailureTime > TIMEOUT_MS) {
                    state = State.HALF_OPEN;
                    return true;
                }
                return false;
            }
            return true;
        }

        synchronized void recordSuccess() {
            failureCount = 0;
            if (state == State.HALF_OPEN) {
                state = State.CLOSED;
            }
        }

        synchronized void recordFailure() {
            failureCount++;
            lastFailureTime = System.currentTimeMillis();
            if (failureCount >= FAILURE_THRESHOLD) {
                state = State.OPEN;
            }
        }
    }

    public enum CircuitState {
        CLOSED, OPEN, HALF_OPEN
    }
}
```

### 7.5 渠道自动切换处理器

```java
/**
 * 渠道故障自动切换处理器
 */
@Component
@Slf4j
public class ChannelFailoverHandler {

    private final ChannelHealthManager healthManager;
    private final RouteService routeService;
    private final OrderService orderService;

    @Async("channelFailoverExecutor")
    public FailoverResult handleChannelFailure(String failedChannelId, String orderNo) {
        CircuitState circuitState = healthManager.getCircuitState(failedChannelId);
        if (circuitState == CircuitState.OPEN) {
            return FailoverResult.alreadyHandled();
        }

        Order order = orderService.getByOrderNo(orderNo);
        if (order == null) {
            return FailoverResult.notFound();
        }

        if (!order.getStatus().isRetryable()) {
            return FailoverResult.notRetryable();
        }

        List<String> excludeChannels = List.of(failedChannelId);
        String newChannelId = routeService.selectAlternativeChannel(
            order.getMerchantId(),
            order.getPhoneNumber(),
            order.getSellAmount(),
            excludeChannels
        );

        if (newChannelId == null) {
            orderService.changeStatus(orderNo, OrderStatus.FAILED, "SYSTEM", "无可用渠道");
            return FailoverResult.noAlternative();
        }

        boolean success = routeService.switchChannel(orderNo, failedChannelId, newChannelId);
        return success ? FailoverResult.success(newChannelId) : FailoverResult.failed();
    }

    @Scheduled(cron = "0 */5 * * * ?")
    public int processFailedOrders() {
        List<Order> orders = orderService.selectTimeoutOrders(Duration.ofMinutes(10));

        int successCount = 0;
        for (Order order : orders) {
            String channelId = order.getChannelId();
            if (channelId != null &&
                healthManager.getCircuitState(channelId) == CircuitState.OPEN) {
                if (handleChannelFailure(channelId, order.getOrderNo()).isSuccess()) {
                    successCount++;
                }
            }
        }
        return successCount;
    }
}
```

---

## 8. 风险评估

### 8.1 技术风险

| 风险项 | 风险等级 | 影响 | 应对措施 |
|--------|---------|------|----------|
| 数据库连接耗尽 | 高 | 服务不可用 | 连接池监控、熔断、降级 |
| Redis 故障 | 高 | 缓存失效、锁失效 | Redis哨兵、降级方案 |
| Kafka 消息堆积 | 中 | 回调延迟 | 消费者扩容、监控告警 |
| 渠道接口变更 | 中 | 充值失败 | 版本管理、兼容层 |
| 并发导致的数据不一致 | 高 | 资金损失 | 乐观锁、分布式事务 |
| 签名被破解 | 高 | 资金损失 | 密钥定期轮换、IP白名单 |
| 重复扣款 | 严重 | 资金损失 | 多层幂等机制 |
| 冻结资金异常 | 高 | 资金损失 | 三态余额模型 + 状态机 |

### 8.2 业务风险

| 风险项 | 风险等级 | 影响 | 应对措施 |
|--------|---------|------|----------|
| 重复充值 | 高 | 资金损失 | 幂等设计、订单去重 |
| 恶意刷单 | 中 | 资金损失 | 限流、黑名单、风控 |
| 渠道涨价 | 低 | 利润下降 | 多渠道备份、动态调价 |
| 对账差异 | 高 | 资金损失 | 每日对账、异常处理 |
| 回调丢失 | 高 | 通知失败 | 重试机制、对账兜底 |

### 8.3 运维风险

| 风险项 | 风险等级 | 影响 | 应对措施 |
|--------|---------|------|----------|
| 部署失败 | 中 | 服务中断 | 蓝绿部署、回滚机制 |
| 配置错误 | 高 | 业务异常 | 配置中心、灰度发布 |
| 监控缺失 | 中 | 问题发现延迟 | 全链路监控、告警 |
| 数据备份失败 | 高 | 数据丢失 | 定期备份、备份验证 |

---

## 9. 交付里程碑设计

### 9.1 里程碑总览

| 阶段 | 里程碑 | 交付物 | 工期 |
|------|--------|--------|------|
| M0 | 项目启动 | 架构文档、环境准备 | 1周 |
| M1 | 基础框架 | 项目骨架、公共模块 | 1周 |
| M2 | 核心功能 | 订单服务、账户服务 | 2周 |
| M3 | 路由渠道 | 路由服务、渠道适配 | 2周 |
| M4 | 回调对账 | 回调服务、对账服务 | 1周 |
| M5 | 网关集成 | API网关、安全组件 | 1周 |
| M6 | 测试验证 | 单元测试、集成测试 | 1周 |
| M7 | 压测优化 | 性能测试、优化 | 1周 |
| M8 | 部署上线 | 生产部署、监控 | 1周 |

**总工期**: 约 10-11 周

### 9.2 M0: 项目启动 (Week 1)

**目标**: 完成项目架构设计、环境搭建

**交付物**:
- [x] 架构设计文档 (本蓝图)
- [ ] 项目目录结构
- [ ] Maven 父项目配置
- [ ] 数据库设计文档
- [ ] 接口定义文档
- [ ] 开发环境搭建

**验收标准**:
- 所有文档评审通过
- 开发环境可用
- 数据库创建完成

### 9.3 M1: 基础框架 (Week 2)

**目标**: 完成项目骨架和公共模块

**交付物**:
- [ ] Maven 多模块项目结构
- [ ] Spring Boot 基础配置
- [ ] 公共核心模块
- [ ] 安全组件
- [ ] Redis 组件
- [ ] 数据库组件
- [ ] Kafka 组件
- [ ] 统一异常处理
- [ ] 统一响应格式
- [ ] 日志配置

**验收标准**:
- 项目可正常启动
- 公共模块单元测试覆盖率 > 80%
- 代码审查通过

### 9.4 M2: 核心功能 (Week 3-4)

**目标**: 实现订单和账户核心服务

**交付物**:

**订单服务**:
- [ ] 订单创建接口
- [ ] 订单查询接口
- [ ] 订单状态机
- [ ] 幂等控制
- [ ] 订单 DAO 层

**账户服务**:
- [ ] 账户查询
- [ ] 资金冻结
- [ ] 资金解冻
- [ ] 资金扣款
- [ ] 账户流水
- [ ] 乐观锁控制

**数据库**:
- [ ] 订单表及索引
- [ ] 账户表及索引
- [ ] 流水表及索引

**验收标准**:
- 核心接口单元测试通过
- 幂等验证通过
- 并发测试通过 (100 QPS)

### 9.5 M3: 路由渠道 (Week 5-6)

**目标**: 实现路由服务和渠道适配

**验收标准**:
- 路由算法验证正确
- 支持多渠道切换
- 熔断机制验证通过

### 9.6 M4: 回调对账 (Week 7)

**目标**: 实现回调处理和对账服务

**验收标准**:
- 回调重试验证通过
- 对账任务验证正确
- 差异检测准确

### 9.7 M5: 网关集成 (Week 8)

**目标**: 实现 API 网关和安全组件

**验收标准**:
- 安全测试通过
- 限流验证通过
- 网关性能测试通过

### 9.8 M6: 测试验证 (Week 9)

**目标**: 完成全面测试

**验收标准**:
- 单元测试覆盖率达标
- 所有测试用例通过
- 无 P0 级 bug

### 9.9 M7: 压测优化 (Week 10)

**目标**: 性能优化达标

**验收标准**:
- 压测达标 2000 QPS
- P99 延迟 < 100ms
- CPU 使用率 < 70%

### 9.10 M8: 部署上线 (Week 11)

**目标**: 生产环境部署

**验收标准**:
- 生产环境部署成功
- 监控告警配置完成
- 灰度发布验证通过

---

## 10. 代码生成顺序规划

### 10.1 生成顺序原则

1. **自底向上**: 公共模块 → 基础服务 → 业务服务 → 网关
2. **依赖优先**: 被依赖的模块先生成
3. **核心优先**: 核心业务模块先生成
4. **测试驱动**: 每个模块生成后立即编写测试

### 10.2 详细生成顺序

```
Phase 1: 基础设施 (Common 模块)
├── Step 1.1: tariffe-common-core
│   ├── 常量定义
│   ├── 枚举定义
│   ├── 异常定义
│   └── 工具类
│
├── Step 1.2: tariffe-common-security
│   ├── 签名工具
│   ├── 加密工具
│   └── 验证组件
│
├── Step 1.3: tariffe-common-database
│   ├── BaseEntity
│   ├── MyBatis 配置
│   └── 分布式锁组件
│
├── Step 1.4: tariffe-common-redis
│   ├── Redis 配置
│   ├── 缓存注解
│   └── 分布式锁
│
└── Step 1.5: tariffe-common-kafka
    ├── Kafka 配置
    ├── 消息封装
    └── 消费者模板

Phase 2: 核心服务
├── Step 2.1: tariffe-account
│   ├── 实体定义
│   ├── DAO 层
│   ├── Service 层
│   └── Controller 层
│
└── Step 2.2: tariffe-order
    ├── 实体定义
    ├── DAO 层
    ├── Service 层
    └── Controller 层

Phase 3: 路由渠道
├── Step 3.1: tariffe-merchant
├── Step 3.2: tariffe-channel
└── Step 3.3: tariffe-route

Phase 4: 扩展服务
├── Step 4.1: tariffe-callback
└── Step 4.2: tariffe-reconcile

Phase 5: 网关集成
└── Step 5.1: tariffe-gateway

Phase 6: 配置部署
├── Step 6.1: 数据库脚本
├── Step 6.2: Docker 配置
└── Step 6.3: K8s 配置
```

---

## 11. 测试策略设计

### 11.1 测试金字塔

```
        ┌──────────┐
        │  E2E测试 │  10%
        │   (5%)   │
        ├──────────┤
        │ 集成测试 │  30%
        │  (20%)   │
        ├──────────┤
        │ 单元测试 │  60%
        │  (75%)   │
        └──────────┘
```

### 11.2 单元测试策略

**覆盖率要求**: 80%

**重点测试区域**:
- 领域模型逻辑
- 路由算法
- 状态机转换
- 金额计算
- 幂等逻辑
- 资金冻结扣减逻辑

### 11.3 集成测试策略

**测试范围**:
- 服务间协作
- 数据库操作
- Redis 操作
- Kafka 消息

### 11.4 压力测试策略

**工具**: JMeter / K6

**测试场景**:

| 场景 | 并发 | 持续时间 | 目标 |
|------|------|---------|------|
| 订单创建 | 500 | 10min | 成功率 > 99% |
| 订单查询 | 1000 | 10min | P99 < 50ms |
| 混合场景 | 2000 | 30min | 成功率 > 99% |

### 11.5 安全测试策略

| 测试项 | 方法 | 工具 |
|--------|------|------|
| SQL 注入 | 自动化扫描 | SQLMap |
| XSS | 自动化扫描 | OWASP ZAP |
| 签名伪造 | 手工测试 | Postman |
| 重放攻击 | 手工测试 | 自定义脚本 |
| DDoS | 压力测试 | JMeter |

---

## 12. 验收标准

### 12.1 功能验收

| 序号 | 功能 | 验收标准 |
|------|------|----------|
| 1 | 订单创建 | 支持2000 QPS，成功率>99% |
| 2 | 订单查询 | 按订单号/商户单号查询，响应<100ms |
| 3 | 路由决策 | 支持多策略，决策耗时<50ms |
| 4 | 渠道切换 | 主渠道故障自动切换<5s |
| 5 | 回调通知 | 支持重试，最终一致性保证 |
| 6 | 对账处理 | T+1对账准确率100% |
| 7 | 资金管理 | 余额变动原子性保证 |
| 8 | 幂等控制 | 重复请求返回相同结果 |
| 9 | 资金冻结 | 三态余额模型正确流转 |
| 10 | 防重复扣款 | 多层幂等保障有效 |

### 12.2 性能验收

| 指标 | 目标值 | 测量方法 |
|------|--------|----------|
| QPS | ≥ 2000 | 压力测试 |
| P50 延迟 | < 50ms | APM 监控 |
| P99 延迟 | < 100ms | APM 监控 |
| 可用性 | ≥ 99.95% | 监控统计 |
| 并发用户 | ≥ 1000 | 压力测试 |

### 12.3 安全验收

| 检查项 | 标准 |
|--------|------|
| 接口签名 | HMAC-SHA256，时间戳<5min |
| IP 白名单 | 严格校验 |
| SQL 注入 | 无漏洞 |
| 敏感信息 | 加密存储 |
| 日志脱敏 | 手机号脱敏 |

### 12.4 代码质量验收

| 指标 | 标准 |
|------|------|
| 单元测试覆盖率 | ≥ 80% |
| 代码规范检查 | 0 error |
| SonarQube 评分 | A 级 |
| 代码审查 | 通过 |

### 12.5 文档验收

| 文档 | 状态 |
|------|------|
| 架构设计文档 | 完成 |
| 数据库设计文档 | 完成 |
| API 接口文档 | 完成 |
| 部署文档 | 完成 |
| 运维手册 | 完成 |

---

## 13. 关键安全设计补充

### 13.1 回调丢失补偿设计

#### 13.1.1 回调丢失场景分析

| 场景 | 原因 | 概率 |
|------|------|------|
| 商户服务器宕机 | 维护/故障 | 中 |
| 网络抖动 | 丢包/延迟 | 高 |
| 商户返回5xx | 内部错误 | 中 |
| 商户超时 | 处理慢 | 低 |
| 回调程序bug | 未正常返回 | 低 |

#### 13.1.2 回调可靠性架构

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          回调可靠性保障机制                           │
└─────────────────────────────────────────────────────────────────────────┘

                       ┌─────────────┐
                       │  订单完成   │
                       └──────┬──────┘
                              │
                              ▼
                       ┌─────────────┐
                       │  创建回调   │
                       │  任务记录   │
                       └──────┬──────┘
                              │
                              ▼
    ┌─────────────────────────────────────────────────────────┐
    │                    回调任务队列                          │
    └─────────────────────────────────────────────────────────┘
                              │
                              ▼
                       ┌─────────────┐
                       │ 回调消费者  │
                       └──────┬──────┘
                              │
                ┌─────────────┴─────────────┐
                │                           │
                ▼                           ▼
          ┌──────────┐              ┌──────────┐
          │ 发送回调 │              │ 记录日志 │
          └────┬─────┘              └────┬─────┘
               │                          │
               ▼                          │
    ┌─────────────────────┐              │
    │   HTTP POST         │              │
    │   → 商户服务器      │              │
    └──────────┬──────────┘              │
               │                          │
       ┌───────┴───────┐                  │
       │               │                  │
   成功 ▼           失败 ▼                │
  ┌──────┐       ┌──────────┐             │
  │标记完成│       │指数退避  │             │
  └──────┘       │重试队列  │             │
                └─────┬────┘             │
                      │                  │
        ┌─────────────┴─────────────┐     │
        │   重试次数 < 最大次数?    │     │
        └─────────────┬─────────────┘     │
              是 │              │ 否        │
                ▼               ▼          │
          ┌──────────┐    ┌──────────┐     │
          │ 继续重试  │    │ 死信队列 │     │
          └──────────┘    │ + 告警   │     │
                          └──────────┘     │
                                            │
                                            ▼
                                    ┌──────────┐
                                    │ 对账补偿 │
                                    │ (兜底)   │
                                    └──────────┘
```

#### 13.1.3 回调服务实现

```java
@Service
@Slf4j
public class CallbackService {

    private static final int[] RETRY_DELAYS = {1, 2, 4, 8, 16}; // 指数退避：分钟

    /**
     * 创建回调任务
     */
    @Transactional(rollbackFor = Exception.class)
    public void createCallbackTask(String orderNo, Map<String, Object> content) {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new OrderNotFoundException(orderNo);
        }

        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        String notifyUrl = order.getCallbackUrl();
        if (StringUtils.isEmpty(notifyUrl)) {
            notifyUrl = merchant.getNotifyUrl();
        }

        if (StringUtils.isEmpty(notifyUrl)) {
            log.warn("商户未配置回调地址: merchantId={}, orderNo={}",
                order.getMerchantId(), orderNo);
            return;
        }

        CallbackTask task = CallbackTask.builder()
            .taskNo(generateTaskNo())
            .orderId(order.getId())
            .orderNo(orderNo)
            .merchantId(order.getMerchantId())
            .merchantOrderNo(order.getMerchantOrderNo())
            .notifyUrl(notifyUrl)
            .callbackContent(JsonUtil.toJson(content))
            .callbackStatus(CallbackStatus.PENDING)
            .retryCount(0)
            .maxRetry(merchant.getCallbackRetry())
            .nextRetryTime(LocalDateTime.now())
            .priority(calculatePriority(order))
            .build();

        callbackTaskMapper.insert(task);
    }

    /**
     * 执行回调发送
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean executeCallback(Long taskId) {
        CallbackTask task = callbackTaskMapper.selectById(taskId);
        if (task == null) {
            return false;
        }

        String lockKey = "callback:lock:" + task.getTaskNo();
        Boolean locked = redisTemplate.opsForValue()
            .setIfAbsent(lockKey, "1", Duration.ofMinutes(5));

        if (!Boolean.TRUE.equals(locked)) {
            return false;
        }

        try {
            if (task.getCallbackStatus() == CallbackStatus.SUCCESS) {
                return true;
            }

            CallbackRequest request = buildRequest(task);
            CallbackResponse response = sendHttpRequest(task.getNotifyUrl(), request);

            return handleResponse(task, response);

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    /**
     * 处理失败（重试或死信）
     */
    private boolean handleFailure(CallbackTask task, String errorMessage) {
        int retryCount = task.getRetryCount() + 1;
        int maxRetry = task.getMaxRetry();

        if (retryCount <= maxRetry) {
            int delayMinutes = RETRY_DELAYS[Math.min(retryCount - 1, RETRY_DELAYS.length - 1)];
            LocalDateTime nextRetryTime = LocalDateTime.now().plusMinutes(delayMinutes);

            callbackTaskMapper.updateRetry(
                task.getId(), retryCount, nextRetryTime, errorMessage);

            return false;
        } else {
            callbackTaskMapper.markDeadLetter(
                task.getId(), errorMessage, LocalDateTime.now());

            publishDeadLetterEvent(task);
            return false;
        }
    }

    /**
     * 对账补偿（兜底方案）
     */
    @Scheduled(cron = "0 0 */2 * * ?")
    public int reconcileCallbacks() {
        List<CallbackTask> tasks = callbackTaskMapper.selectPendingCompensation();

        int successCount = 0;
        for (CallbackTask task : tasks) {
            try {
                if (executeCallback(task.getId())) {
                    successCount++;
                }
            } catch (Exception e) {
                log.error("对账补偿失败: taskNo={}", task.getTaskNo(), e);
            }
        }
        return successCount;
    }

    /**
     * 主动查询补偿
     */
    public void compensateOnQuery(String orderNo) {
        CallbackTask task = callbackTaskMapper.selectByOrderNo(orderNo);
        if (task != null && task.getCallbackStatus() != CallbackStatus.SUCCESS) {
            executeCallback(task.getId());
        }
    }
}
```

### 13.2 监控告警补充

#### 13.2.1 关键监控指标

| 指标名称 | 计算方式 | 告警阈值 |
|---------|---------|----------|
| 冻结资金异常 | frozen_balance > available_balance | > 0 |
| 重复扣款检测 | 同订单多次扣款操作 | > 0 |
| 回调失败率 | 失败数/总数 | > 10% |
| 死信队列积压 | dead_letter=1且handled=0 | > 100 |
| 渠道熔断数 | OPEN状态渠道数 | > 2 |
| 扣款超时 | 扣款耗时 > 5s | > 10/min |

#### 13.2.2 告警规则配置

```yaml
alert_rules:
  - name: 资金安全告警
    rules:
      - alert: 冻结资金异常
        expr: account_frozen_balance_gt_available > 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "冻结资金异常"

      - alert: 重复扣款检测
        expr: duplicate_deduction_count > 0
        for: 1m
        labels:
          severity: critical
        annotations:
          summary: "检测到重复扣款"

  - name: 回调监控告警
    rules:
      - alert: 回调失败率过高
        expr: callback_failure_rate > 0.1
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "回调失败率超过10%"

      - alert: 死信队列积压
        expr: callback_dead_letter_count > 100
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "回调死信队列积压"

  - name: 渠道监控告警
    rules:
      - alert: 渠道熔断
        expr: channel_circuit_open_count > 2
        for: 1m
        labels:
          severity: warning
        annotations:
          summary: "多个渠道熔断"
```

---

## 附录 A: 接口规范

### A.1 请求响应格式

**统一请求格式**:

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

**统一响应格式**:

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

### A.2 错误码定义

| 错误码 | 描述 | 处理建议 |
|--------|------|----------|
| 0000 | 成功 | - |
| 1001 | 参数错误 | 检查请求参数 |
| 1002 | 签名错误 | 检查签名算法 |
| 1003 | 时间戳过期 | 同步服务器时间 |
| 2001 | 商户不存在 | 检查商户配置 |
| 2002 | 商户余额不足 | 充值账户 |
| 3001 | 订单不存在 | 检查订单号 |
| 3002 | 订单已处理 | 无需重复提交 |
| 4001 | 渠道不可用 | 稍后重试 |
| 4002 | 充值失败 | 查询订单状态 |
| 5000 | 系统错误 | 联系技术支持 |

---

## 附录 B: 配置模板

### B.1 application.yml

```yaml
spring:
  application:
    name: tariffe-order
  profiles:
    active: ${ENV:dev}

  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:5432/tariffe_order
    username: ${DB_USER:tariffe}
    password: ${DB_PASSWORD:tariffe123}
    hikari:
      maximum-pool-size: 50
      minimum-idle: 10
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000

  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: 6379
      password: ${REDIS_PASSWORD:}
      lettuce:
        pool:
          max-active: 50
          max-idle: 20
          min-idle: 5

  kafka:
    bootstrap-servers: ${KAFKA_SERVERS:localhost:9092}
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.apache.kafka.common.serialization.StringSerializer
      acks: all
      retries: 3
    consumer:
      group-id: tariffe-order-group
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      enable-auto-commit: false

server:
  port: 8081
  tomcat:
    threads:
      max: 500
      min-spare: 50

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true

logging:
  level:
    root: INFO
    com.tariffe: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
```

---

## 附录 C: 监控指标

### C.1 核心监控指标

| 分类 | 指标 | 说明 |
|------|------|------|
| 业务 | order_create_total | 订单创建总数 |
| 业务 | order_success_rate | 订单成功率 |
| 业务 | channel_success_rate | 渠道成功率 |
| 业务 | recharge_amount_total | 充值金额总量 |
| 技术 | api_request_duration | API 请求耗时 |
| 技术 | api_request_total | API 请求总数 |
| 技术 | callback_retry_total | 回调重试次数 |
| 系统 | jvm_memory_used | JVM 内存使用 |
| 系统 | db_connection_active | 数据库活跃连接 |
| 系统 | redis_command_duration | Redis 命令耗时 |

### C.2 告警规则

| 指标 | 条件 | 级别 |
|------|------|------|
| order_success_rate | < 95% | P1 |
| api_request_duration_p99 | > 500ms | P2 |
| db_connection_active_usage | > 80% | P2 |
| callback_failure_total | > 100/min | P3 |
| jvm_memory_usage | > 85% | P3 |

---

## 附录 D: 数据库容量规划

### D.1 存储估算

| 表名 | 日增量 | 年增量 | 3年预估 |
|------|--------|--------|---------|
| tb_order | 50万条 | 1.8亿条 | 5.4亿条 |
| tb_account_transaction | 100万条 | 3.6亿条 | 10.8亿条 |
| tb_callback_task | 50万条 | 1.8亿条 | 5.4亿条 |
| tb_reconcile_detail | 50万条 | 1.8亿条 | 5.4亿条 |

**存储估算**: 约 2TB / 年

### D.2 性能优化建议

1. **分区策略**: 按月分区
2. **索引优化**: 覆盖索引
3. **归档策略**: 6个月热数据，6个月冷数据
4. **读写分离**: 1主2从架构

---

**文档结束**

本文档为虚拟商品供应平台（话费充值平台）的完整架构蓝图（v2.0），涵盖了从系统设计到验收的完整流程。

**v2.0 更新内容**：
1. 新增资金冻结与最终扣减完整流程设计
2. 新增订单状态非法跳转防护设计
3. 新增通道连续失败自动处理设计
4. 新增回调丢失补偿设计
5. 新增重复扣款防护设计
6. 新增三态余额模型设计
7. 新增冻结状态机设计
8. 新增多层幂等机制设计

所有技术决策均已明确，可直接作为开发执行依据。
