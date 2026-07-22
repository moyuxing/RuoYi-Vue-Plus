# 多数据库多租户改造开发准备文档

## 1. 目标

本文规划将当前单租户架构改造成“同一套代码、一个管理主库、多个租户业务库”的多数据库多租户模式。

目标模式：

- `master` 管理主库负责租户管理、租户唯一域名、租户数据库连接配置、租户 SnailAI 应用配置、全局管理员、全局配置。
- 每个租户一个业务数据库，承载该租户的用户、角色、菜单授权、业务数据、数据中心、报表、财务、工作流等数据。
- 每个租户一个 SnailAI 应用，共用一套 SnailAI Server，应用维度隔离智能体、知识库、会话、OpenAPI 用户等 AI 数据。
- 请求通过域名确定租户，系统统一恢复租户上下文、切换动态数据源，再执行业务逻辑。
- AI 本地工具和 MCP 工具调用也必须恢复租户上下文，不能默认依赖网页登录态或 Host。

非目标：

- 不采用单库 `tenant_id` 作为主要隔离方式。
- 不要求每个租户独立部署一套应用服务。
- 不要求每个租户独立部署一套 SnailAI Server，除非后续有强合规隔离要求。

## 2. 当前基础

当前项目已有可复用基础：

- 后端已引入 `dynamic-datasource-spring-boot4-starter`。
- `application-dev.yml` / `application-prod.yml` 已使用 `spring.datasource.dynamic`，当前主要启用 `master`。
- `DataBaseHelper` 已基于 `DynamicRoutingDataSource` 读取当前数据源。
- 代码生成模块已有 `@DS` / `@DSTransactional` 使用示例。
- Sa-Token 已统一登录态和权限校验。
- Redis、Redisson、Spring Cache 已集中封装。
- SnailAI 已以 starter 方式接入，当前通过固定 yml 配置连接同一个 SnailAI 应用。
- MCP Server 当前挂载在 `ruoyi-admin` 的 `/mcp`。

当前主要缺口：

- 没有租户注册中心。
- 没有请求级租户上下文。
- 没有租户到数据源的动态路由规则。
- Sa-Token 登录标识没有租户维度。
- Redis 缓存 key 没有租户命名空间。
- SnailAI appId/token 是启动时固定配置，不能按租户切换。
- MCP 工具调用不能天然知道当前租户。
- 异步事件、虚拟线程、定时任务没有租户上下文传播机制。

## 3. 总体架构

### 3.1 数据分层

`master` 管理主库保存：

- 租户基础信息。
- 租户唯一域名。
- 租户数据库连接配置。
- 租户 SnailAI 应用配置。
- 租户状态、套餐、资源限制。
- 全局管理员。
- 全局系统配置。
- 数据源刷新事件、租户创建任务状态。

租户业务库保存：

- `sys_user`、`sys_role`、`sys_menu`、`sys_dept`、`sys_post`、`sys_client` 等系统业务数据。
- `sys_config`、`sys_dict` 等租户级配置。
- `base_*` 基础资料。
- `data_center_*` 数据中心元数据和动态表。
- `finance_*` 财务数据。
- `report_*` 报表元数据和报表定义。
- `flow_*` 工作流数据。
- `sys_oper_log`、`sys_logininfor` 等租户级审计日志。

### 3.2 请求链路

普通 HTTP 请求：

```text
Browser
  -> tenant domain
  -> ruoyi-admin
  -> TenantResolveFilter
  -> TenantContext + DynamicDataSourceContextHolder
  -> Sa-Token check
  -> Controller / Service / Mapper / JdbcTemplate
  -> clear context
```

登录请求：

```text
Browser
  -> tenant domain
  -> resolve tenant from Host
  -> switch tenant datasource
  -> query sys_user / sys_client in tenant DB
  -> build LoginUser with tenantCode and dsKey
  -> Sa-Token login with tenant-aware loginId
```

AI 工具/MCP 请求：

```text
User
  -> tenant domain
  -> tenant SnailAI app
  -> MCP/tool call
  -> ruoyi-admin /mcp or local @Tool
  -> resolve tenant from SnailAI app credential or signed headers
  -> TenantContext + datasource
  -> execute tool
  -> clear context
```

## 4. 核心上下文设计

### 4.1 TenantContext

新增统一租户上下文，建议放在 `ruoyi-common-core` 或独立 `ruoyi-common-tenant` 模块。

上下文字段：

- `tenantCode`：租户业务编码，对外传输、token、缓存、任务、MCP、SnailAI externalId 优先使用。
- `tenantId`：master 内部主键，仅用于数据库关联和内部管理。
- `domain`
- `dsKey`
- `snailAiAppId`
- `source`：`HTTP` / `TOKEN` / `MCP` / `JOB` / `SYSTEM`
- `userId`：可选，AI/MCP 用户级权限需要用。

要求：

- 基于 `ThreadLocal` 保存当前线程上下文。
- 必须提供 `set`、`get`、`require`、`clear`。
- 必须提供 `runAsTenant(tenantCode, runnable/supplier)` 之类的封装，用于异步、任务和系统操作。
- 所有入口必须在 `finally` 中清理上下文。

### 4.2 数据源上下文

使用 dynamic-datasource 的 `DynamicDataSourceContextHolder`。

要求：

- `TenantContext.dsKey` 和 dynamic datasource key 一一对应。
- 设置顺序必须早于事务开启和 Mapper/JdbcTemplate 调用。
- 清理时同时清理 `TenantContext` 和 `DynamicDataSourceContextHolder`。
- 禁止业务代码随意直接切换数据源，统一通过租户路由服务处理。

## 5. 管理主库表设计

### 5.1 tenant

建议表名：`sys_tenant`

核心字段：

- `tenant_id`
- `tenant_code`
- `tenant_name`
- `status`
- `domain`
- `remark`
- `create_time`
- `update_time`

约束：

- `tenant_code` 唯一。
- `domain` 唯一。
- 停用租户禁止登录、禁止刷新 token、禁止 MCP 调用。

说明：

- 当前方案不设计一个租户多个域名。
- `domain` 就是该租户唯一访问域名。
- 不引入独立域名表，降低路由、安全校验和运营复杂度。

### 5.2 tenant_datasource

建议表名：`sys_tenant_datasource`

核心字段：

- `id`
- `tenant_id`
- `tenant_code`
- `ds_key`
- `db_type`
- `driver_class_name`
- `jdbc_url`
- `username`
- `password_cipher`
- `pool_min_idle`
- `pool_max_size`
- `lazy`
- `status`

要求：

- 数据库密码必须加密保存，不能明文。
- `tenant_code` 全局唯一，作为对外传输、日志、任务参数、缓存前缀的主要租户标识。
- `ds_key` 全局唯一，建议由 `tenant_code` 派生，例如 `tenant_acme`。
- 默认连接池配置必须比当前全局 Hikari 更保守，避免租户多时连接数过高。

### 5.3 tenant_snail_ai_app

建议表名：`sys_tenant_snail_ai_app`

核心字段：

- `id`
- `tenant_id`
- `tenant_code`
- `server_base_url`
- `grpc_host`
- `grpc_port`
- `openapi_base_url`
- `app_id`
- `app_token_cipher`
- `template_app_id`
- `status`

用途：

- 一个租户绑定一个 SnailAI 应用。
- 创建租户时自动创建 SnailAI 应用。
- yml 中的默认 SnailAI app 只作为模板或 fallback，不作为所有租户运行配置。

### 5.4 tenant_mcp_credential

建议表名：`sys_tenant_mcp_credential`

核心字段：

- `id`
- `tenant_id`
- `tenant_code`
- `snail_ai_app_id`
- `mcp_client_id`
- `secret_cipher`
- `status`
- `expire_time`

用途：

- MCP 调用本地服务时，基于 appId/clientId/签名恢复租户上下文。
- 不信任 MCP 请求中裸传的 `tenantCode`。

## 6. 启动与数据源加载

### 6.1 启动流程

启动时只从 yml 读取 `master` 数据源。

启动后执行：

1. 查询 `master.sys_tenant` 和 `master.sys_tenant_datasource`。
2. 过滤启用租户。
3. 解密数据库连接密码。
4. 注册到 `DynamicRoutingDataSource`。
5. 缓存 `domain -> tenantCode`、`tenantCode -> dsKey`、`snailAiAppId -> tenantCode` 映射。

### 6.2 运行时刷新

必须预留运行时刷新能力：

- 新增租户后动态 `addDataSource`。
- 禁用租户后拒绝新请求，延迟移除数据源。
- 修改数据库连接配置后刷新数据源。
- 集群部署时通过 Redis topic 或消息队列通知所有节点刷新。

短期可先做“修改后重启”，但服务接口和表结构要按动态刷新设计。

### 6.3 连接池约束

风险：

- 当前配置 `minIdle: 10`、`maxPoolSize: 20` 不适合大量租户。
- 100 个租户会产生 1000 个以上空闲连接。

建议：

- 租户库默认 `minIdle: 0` 或 `1`。
- `maxPoolSize` 按套餐配置，例如 3、5、10。
- 支持 lazy data source。
- 定期检测长时间未使用租户连接池。

## 7. 域名租户解析

### 7.1 解析规则

优先级：

1. 反向代理设置的可信 Host，例如 `X-Forwarded-Host`，仅在可信代理 IP 下使用。
2. `Host` 请求头。
3. 本地开发 fallback，例如 `localhost` 映射默认租户。

安全要求：

- 防止 Host Header 伪造。
- 生产环境必须配置可信代理。
- 未绑定域名直接拒绝请求。

### 7.2 Filter/Interceptor 顺序

租户解析必须早于：

- Sa-Token 权限校验。
- `@Transactional` 事务开启。
- Mapper/JdbcTemplate 调用。
- Spring Cache 使用。

建议：

- 新增 `TenantResolveFilter`，order 在 Sa-Token 业务鉴权前。
- 对静态资源、actuator、公开健康检查可跳过。
- 对登录、注册、验证码等接口仍要解析租户，因为这些接口也访问租户库。

## 8. Sa-Token 改造

### 8.1 改造目的

Sa-Token 改造不是为了切数据库，而是为了登录身份租户隔离。

当前 `LoginUser.getLoginId()` 类似：

```text
userType:userId
```

多租户多库后，不同租户可能都有相同 `userId`。对外可读性和排查效率优先，因此建议改为：

```text
userType:tenantCode:userId
```

否则以下能力会串租户：

- 并发登录控制。
- 踢人/强退。
- 在线用户列表。
- token session。
- 当前用户身份判断。
- 权限缓存。

说明：

- `tenantCode` 是业务编码，日志、token、缓存、MCP、SnailAI externalId 中更容易识别。
- `tenantId` 是内部数据库主键，不适合作为跨系统传输标识。
- 即使使用 `tenantCode`，也不能信任前端裸传值，必须由域名解析、token 或签名凭证校验后得到。
- 如果未来允许修改 `tenantCode`，必须按“租户编码变更流程”同步 token 失效、缓存迁移、SnailAI externalId 策略和任务参数；更建议创建后不允许修改。

### 8.2 LoginUser 字段

`LoginUser` 增加：

- `tenantCode`
- `tenantId`
- `tenantDomain`
- `dsKey`

登录成功后写入 Sa-Token session，并写入 login extra。

### 8.3 请求校验

`SecurityConfig` 当前校验 token 和 `clientid`。多租户后增加：

- 当前请求域名解析出的 `tenantCode` 必须等于 token 中的 `tenantCode`。
- token 中的 `dsKey` 必须存在且启用。
- 租户状态必须正常。

### 8.4 登录失败计数

当前 key：

```text
pwd_err_cnt:{username}
```

改为：

```text
tenant:{tenantCode}:pwd_err_cnt:{username}
```

否则不同租户同名用户会互相锁定。

## 9. Redis 与缓存隔离

### 9.1 必须租户隔离的缓存

当前 `CacheNames` 中至少这些要加租户维度：

- `SYS_CONFIG`
- `SYS_DICT`
- `SYS_DICT_TYPE`
- `SYS_CLIENT`
- `SYS_USER_NAME`
- `SYS_NICKNAME`
- `SYS_DEPT`
- `SYS_ROLE_CUSTOM`
- `SYS_DEPT_AND_CHILD`
- `ONLINE_TOKEN_KEY`
- `PWD_ERR_CNT_KEY`
- workflow category cache
- report preview cache
- captcha、短信验证码、社交登录 state，视业务入口决定是否加租户。

### 9.2 推荐实现

两层策略：

- Redisson 全局 `keyPrefix` 保留系统级前缀，例如环境隔离。
- 应用缓存 key 增加租户前缀，例如 `tenant:{tenantCode}:sys_config`。

Spring Cache 需要改造 cache name 或 key 生成策略：

- 租户级 cache 自动拼接租户。
- 全局 cache 显式标注不拼接租户。

### 9.3 本地缓存风险

`PlusSaTokenDao` 有 Caffeine 本地缓存。多租户后 key 本身必须包含租户维度，否则本地缓存也会串。

## 10. SnailAI 多租户方案

### 10.1 隔离级别

采用中等隔离：

- 一套 SnailAI Server。
- 每个租户一个 SnailAI 应用。
- 每个租户独立 appId/token。
- 每个租户的智能体、知识库、会话、OpenAPI 用户按应用隔离。

### 10.2 租户创建时自动创建 SnailAI 应用

租户创建流程：

1. master 创建租户记录。
2. 创建租户业务数据库。
3. 初始化租户库表结构和默认管理员。
4. 调用 SnailAI 管理接口创建新应用。
5. 从模板应用复制默认智能体、工具、提示词、基础知识库配置。
6. 保存新应用的 `appId`、`token` 到 master。
7. 注册动态数据源。
8. 发布数据源刷新事件。

### 10.3 默认模板应用

yml 中当前固定的 `snail-ai.app-id/token` 不应继续作为所有租户运行配置。

建议定位：

- 开发环境 fallback。
- 创建新租户时的模板应用。
- 系统初始化时的默认模板来源。

### 10.4 OpenAPI 用户 externalId

当前注册 SnailAI 用户时：

```text
externalId = userId
```

多租户后改为：

```text
externalId = tenantCode:userId
```

避免不同租户相同 userId 在 SnailAI 侧冲突。

### 10.5 客户端改造

当前 `OpenApiUserClient` 是单例，可能基于启动配置固定 appId/token。

需要确认 starter 是否支持运行时传 app 凭证：

- 如果支持：封装 `TenantSnailAiClient`，每次调用从 `TenantContext` 取 appId/token。
- 如果不支持：绕过固定 Bean，自定义 OpenAPI HTTP/gRPC client，按请求设置 app 凭证。
- 聊天网关 `/snail-chat` 也必须按租户应用切换，不能只改 `/snail-ai/user/register`。

验收标准：

- A 租户聊天不会出现在 B 租户 SnailAI 应用下。
- A 租户智能体列表不包含 B 租户智能体。
- A/B 租户同 userId 注册 OpenAPI 用户不冲突。

## 11. MCP 多租户方案

### 11.1 问题

AI 调用 MCP 工具时，工具执行链路不是普通网页登录请求。

不能假设：

- MCP 工具有原始租户域名。
- MCP 工具有当前浏览器 token。
- MCP 工具有正确数据源 ThreadLocal。

### 11.2 推荐识别方式

使用 SnailAI app 凭证恢复租户：

- master 中维护 `snailAiAppId -> tenantCode`。
- MCP 请求带 `X-SnailAI-App-Id`、`X-MCP-Client-Id`、`X-Timestamp`、`X-Signature`。
- 服务端校验签名后反查租户。
- 不信任裸传 `tenantCode`。

如果 SnailAI MCP 客户端支持自定义 headers，优先使用 headers。

### 11.3 MCP 入口改造

在 `/mcp` 入口增加前置处理：

1. 读取 appId/clientId/signature。
2. 校验签名和时间窗口。
3. 反查租户。
4. 设置 `TenantContext`。
5. 设置动态数据源。
6. 执行工具。
7. 清理上下文。

### 11.4 用户级权限

如果 MCP 工具需要按当前用户权限执行，还需要传：

- `tenantCode`
- `userId`
- `snailAiUserId` 或 OpenAPI user externalId
- 可选短期授权 token

最低要求：

- 工具按租户隔离数据。

增强要求：

- 工具按租户 + 用户权限隔离数据。

### 11.5 现有工具影响

现有 `BusinessAiTools` 和 `ReportTools` 会访问业务服务、`JdbcTemplate`、动态表、报表 SQL。

要求：

- 所有工具执行前必须有 `TenantContext`。
- 工具内部不自行解析 Host。
- 工具不直接使用前端 token。
- 报表 SQL 工具必须走当前租户数据源，并限制可访问表。

## 12. 异步、事件、线程上下文

### 12.1 风险点

当前存在：

- `SysLoginInfoServiceImpl.recordLoginInfo`：`@Async @EventListener`
- `SysOperLogServiceImpl.recordOper`：`@Async @EventListener`
- `SysLoginService.buildLoginUser`：`ThreadUtils.virtualInvokeAll`
- `SysOssServiceImpl`：`ThreadUtils.virtualSubmitAll`
- Push/SSE/WebSocket 批量发送：`ThreadUtils.virtualInvokeAll`
- Workflow side effect listeners
- SnailJob 任务
- `ScheduledExecutorService`

这些都可能丢失 `ThreadLocal` 租户上下文。

### 12.2 改造要求

新增上下文传播机制：

- `TenantAwareRunnable`
- `TenantAwareSupplier`
- `TenantTaskDecorator`
- `TenantContextSnapshot`

事件对象增加租户字段：

- `tenantCode`
- `dsKey`

异步事件监听时使用事件中的租户信息恢复上下文。

### 12.3 日志事件

`OperLogEvent`、`LoginInfoEvent` 需要增加租户字段。

否则 `@Async` 插入日志时可能写入 master 或默认租户库。

## 13. 事务边界

### 13.1 基本规则

- 业务请求只允许操作一个租户业务库。
- 一个事务内不允许跨租户库。
- master 和租户库的跨库操作需要拆成补偿式流程，不做普通本地事务。

### 13.2 租户创建事务

租户创建是跨资源流程，不应依赖一个数据库事务保证全部成功。

建议使用状态机：

```text
CREATED_MASTER
DB_CREATED
DB_INITIALIZED
SNAIL_AI_CREATED
DATASOURCE_REGISTERED
ACTIVE
FAILED
```

失败后支持重试和补偿。

### 13.3 dynamic-datasource 事务

已有 `@DSTransactional` 用例在代码生成模块。

要求：

- 常规租户业务使用普通 `@Transactional`，前提是数据源上下文已经设置。
- 跨数据源场景必须显式评估是否能用 `@DSTransactional`，默认不允许业务跨租户。

## 14. JdbcTemplate 与动态 SQL 模块

### 14.1 影响模块

直接使用 `JdbcTemplate` 的模块：

- `ruoyi-dataCenter`
- `ruoyi-report`
- `ruoyi-finance`

这些模块会执行：

- 动态建表。
- 动态加字段。
- 动态删表。
- `information_schema` 查询。
- 报表 SQL 查询。
- 财务解析 SQL 更新。

### 14.2 改造要求

- `JdbcTemplate` 必须注入动态数据源代理，而不是固定 master。
- 执行前必须已有 `TenantContext` 和 dsKey。
- 动态表只创建在租户业务库。
- 报表 `information_schema` 查询只查当前租户库。
- 禁止 AI 报表 SQL 跨库访问。
- 数据中心动态表名仍需严格白名单校验。

### 14.3 验收

- A 租户创建动态表后，B 租户库不存在该表。
- A 租户报表查询不能读取 B 租户动态表。
- `report_executeQuery` 在两个租户同表名不同数据时返回各自数据。

## 15. 系统模块改造

### 15.1 sys_user / sys_role / sys_menu / sys_dept / sys_client

建议放入租户业务库。

理由：

- 每个租户有自己的用户、角色、菜单授权、部门结构、客户端策略。
- 登录时需要先切租户库再查用户。

注意：

- `clientid` 当前由前端 env 固定传递，后续可以仍作为客户端类型，但 `sys_client` 应从当前租户库读取。
- 全局管理员不应混入租户业务用户表，应在 master 中单独管理。

### 15.2 菜单

两种方案：

- 每个租户复制一份菜单数据，灵活但升级时要同步。
- master 管理菜单模板，租户库保存授权关系，复杂但菜单升级集中。

建议第一阶段采用复制菜单模板到租户库，降低改造难度。

### 15.3 参数和字典

`sys_config`、`sys_dict` 默认放租户库。

全局配置放 master，避免租户配置影响全局行为。

## 16. 业务模块改造确认

### 16.1 ruoyi-base

数据归属：租户业务库。

包含：

- 店铺。
- 店铺分组。
- 币种。
- 汇率。
- 费用类型。
- 银行账户。

要求：

- 不需要在表中额外加 `tenant_id` 作为主隔离。
- 所有 CRUD 依赖租户数据源。
- AI tools 调用这些服务时必须恢复租户上下文。

### 16.2 ruoyi-dataCenter

数据归属：租户业务库。

要求：

- 元数据表和动态上传表都在租户库。
- 动态 DDL 必须只作用当前租户库。
- 导入、删除、字段变更都要在当前租户上下文内执行。

风险：

- `JdbcTemplate` 使用频繁，必须验证实际拿到动态数据源连接。

### 16.3 ruoyi-finance

数据归属：租户业务库。

要求：

- 解析规则、费用明细、执行结果都在租户库。
- 财务解析通过 `JdbcTemplate.update` 执行时必须在当前租户库。
- SnailJob 或 AI 触发解析时必须带租户上下文。

### 16.4 ruoyi-report

数据归属：租户业务库。

要求：

- 报表定义、数据源元数据、收藏、预览缓存按租户隔离。
- AI 生成报表和执行查询必须恢复租户上下文。
- 预览 URL 不能泄露跨租户访问能力。

### 16.5 ruoyi-workflow

数据归属：租户业务库。

现有 workflow SQL 中已有部分 `tenant_id` 字段，但多数据库模式下主隔离仍是数据库。

要求：

- 流程定义、流程实例、任务、历史任务按租户库隔离。
- 事件监听和消息推送必须传递租户上下文。
- 如果第三方 workflow 引擎内部有 tenantId 概念，保留但不能替代数据源隔离。

### 16.6 ruoyi-ai

数据归属：

- 业务工具执行结果归租户库。
- SnailAI 应用配置归 master。

要求：

- `SnailAiController` 注册 OpenAPI 用户时按当前租户 app 调用。
- `BusinessAiTools` 执行前必须有租户上下文。
- 固定 `OpenApiUserClient` 需要替换或封装为租户感知客户端。

### 16.7 ruoyi-job

数据归属：任务执行时由任务参数确定租户。

要求：

- 每个任务参数必须包含 `tenantCode` 或可反查租户的信息。
- 任务执行入口使用 `runAsTenant` 包裹。
- 不允许任务在无租户上下文下访问租户业务表。

### 16.8 ruoyi-gen

数据归属：

- 代码生成自身元数据可放 master 或当前租户库，需要产品决策。
- 业务表导入/预览必须明确目标数据源。

要求：

- 当前已有 `@DS("#dataName")`，多租户后不能让普通租户任意选择其他租户数据源。
- 数据源列表接口只允许全局管理员使用。

## 17. OSS、文件、消息推送

### 17.1 OSS

当前 OSS 配置可存库并缓存。

多租户方案：

- 租户级 OSS 配置放租户库，缓存加租户前缀。
- 全局默认 OSS 放 master。
- 对象 key 建议加租户前缀，例如 `tenant/{tenantCode}/...`。

### 17.2 文件上传

要求：

- 上传路径或 object key 加租户维度。
- 文件下载时校验当前租户权限。

### 17.3 SSE/WebSocket

要求：

- 连接建立时从 token 获取租户并保存到 session。
- Redis 发布消息的 topic 或 payload 带租户。
- 推送时只推当前租户用户。

## 18. 前端与网关

### 18.1 前端请求

域名模式下，前端不需要也不应随意传 `tenantCode`。

继续传：

- `Authorization`
- `clientid`

后端通过域名和 token 校验租户一致。

### 18.2 Chat iframe

`views/ai/chat/index.vue` 当前拼 `/snail-chat`。

要求：

- `/snail-chat` 必须走当前租户 SnailAI app。
- iframe URL 里的 token/clientid 不足以代表 SnailAI app，需要后端网关按租户路由。

### 18.3 管理后台

需要新增全局管理端能力：

- 租户列表。
- 租户域名管理。
- 租户数据库配置。
- 租户 SnailAI 应用配置。
- 创建租户向导。
- 数据源刷新。
- 租户初始化状态查看。

这些页面只对全局管理员开放。

## 19. 安全要求

- master 中所有数据库密码、SnailAI token、MCP secret 必须加密保存。
- 租户解析不信任用户传入的裸 `tenantCode`。
- token 中的租户必须和当前域名解析租户一致。
- MCP 请求必须签名。
- SnailAI app token 不返回前端。
- 普通租户管理员不能查看数据源连接信息。
- 数据源刷新、租户创建、租户禁用只允许全局管理员操作。

## 20. 数据库迁移与版本管理

多库后必须有租户库迁移机制。

要求：

- master 记录当前系统版本。
- 每个租户记录当前 schema 版本。
- 启动或发布时可检测未升级租户。
- 提供批量升级脚本或迁移服务。
- 单个租户升级失败不能影响其他租户。

建议：

- 第一阶段使用项目现有 SQL 脚本封装批量执行。
- 后续引入 Flyway/Liquibase 做 master 和 tenant 两套迁移路径。

## 21. 开发阶段拆分

### 阶段 1：基础设施

- 新增 master 租户表。
- 新增 `TenantContext`。
- 新增租户解析 Filter。
- 新增动态数据源加载和刷新服务。
- 新增租户缓存 key 策略。
- Sa-Token 登录态增加租户字段。

验收：

- 两个域名访问同一套后端，能路由到两个不同租户库。
- 登录、菜单、用户信息均来自对应租户库。

### 阶段 2：系统模块

- 改造登录、注册、验证码、权限、在线用户。
- 改造 `sys_config`、`sys_dict`、`sys_client` 缓存。
- 改造操作日志、登录日志异步事件。

验收：

- A/B 租户同用户名互不影响。
- A/B 租户同 userId 的 token 不冲突。
- 在线用户和登录失败次数不串。

### 阶段 3：业务模块

- 验证 base、dataCenter、finance、report、workflow 全部走租户数据源。
- 专项测试 `JdbcTemplate` 模块。
- 动态表、报表 SQL、财务解析专项隔离测试。

验收：

- A 租户创建动态表、报表、费用规则不影响 B。

### 阶段 4：SnailAI

- master 管理租户 SnailAI app。
- 创建租户时创建 SnailAI 应用。
- 实现 `TenantSnailAiClient`。
- 改造 `/snail-ai/user/register` 和 `/snail-chat`。

验收：

- 每个租户使用独立 SnailAI 应用。
- 模板应用只用于复制默认配置，不承载所有租户运行流量。

### 阶段 5：MCP 与 AI Tools

- MCP 入口支持 app 凭证签名。
- MCP 调用恢复租户上下文。
- BusinessAiTools、ReportTools 在租户上下文下执行。

验收：

- SnailAI A 应用调用 MCP 只能访问 A 租户数据。
- SnailAI B 应用调用同一工具只能访问 B 租户数据。

### 阶段 6：任务、推送、运维

- SnailJob 参数带租户。
- SSE/WebSocket 消息带租户。
- OSS 文件 key 加租户维度。
- 实现租户库迁移工具。

验收：

- 后台任务、消息推送、文件访问均不串租户。

## 22. 工程模块确认矩阵

这一节按当前工程目录确认改造范围。开发时每个模块都必须回答三个问题：

- 当前逻辑访问的是 `master`，还是当前租户业务库。
- 当前逻辑是否会跨线程、跨事件、跨外部系统调用。
- 当前逻辑的缓存、文件、token、消息是否带租户维度。

### 22.1 ruoyi-admin

定位：应用入口、HTTP 过滤链、登录注册、验证码、监听器、MCP Server 挂载、配置文件。

必须改造：

- 新增租户解析 Filter，按域名解析租户，顺序早于 Sa-Token 鉴权、事务、Controller。
- 登录、注册、验证码接口也必须先解析租户，因为这些接口会访问租户库的用户、客户端、参数配置。
- `/mcp` 入口增加租户凭证校验，不能依赖普通浏览器 token。
- `/snail-chat` 和 `/api/snail/chat/**` 网关必须按当前租户 SnailAI app 路由。
- 用户登录成功、退出、踢人、替换登录等监听器记录在线用户时，缓存对象必须包含 `tenantCode`。
- `application-dev.yml`、`application-prod.yml` 中 `master` 仍只作为管理库，不再承载所有业务表。

验收：

- A/B 两个域名访问同一 `ruoyi-admin` 实例，登录、菜单、用户信息来自不同业务库。
- 未知域名拒绝访问租户接口。
- 管理主域名只能进入全局租户管理能力，不应误切到某个租户业务库。

### 22.2 ruoyi-api

定位：跨模块 API、事件模型、共享 VO/DTO。

必须改造：

- `LoginUser` 增加 `tenantCode`、`tenantId`、`dsKey` 等字段。
- 异步事件、工作流事件、登录事件、操作日志事件等跨线程对象必须显式携带 `tenantCode`。
- 共享 DTO 不应只靠当前线程获取租户；一旦对象会离开当前请求线程，就必须写入租户字段。
- 对外 API 返回对象避免暴露 master 中的数据库连接、SnailAI token、MCP secret。

验收：

- 任意 `@Async`、事件监听、SnailJob、MCP 工具入口拿到事件/参数后，都能恢复租户上下文。

### 22.3 ruoyi-common-core

定位：基础常量、上下文、线程工具、通用异常和工具类。

必须改造：

- 新增 `TenantContext`，保存 `tenantCode`、`tenantId`、`domain`、`dsKey`、`snailAiAppId`、`source`、可选 `userId`。
- 提供 `set`、`get`、`clear`、`runWithTenant`、`supplyWithTenant` 这类统一 API。
- `ThreadUtils.virtualInvokeAll`、`virtualSubmitAll` 提供租户上下文包装，避免虚拟线程丢失 ThreadLocal。
- 租户缺失、租户停用、租户域名不存在、租户数据源不可用要有明确异常码。

验收：

- 请求结束后 `TenantContext` 一定清理。
- 虚拟线程里访问业务 Service 时能拿到调用方租户。
- 无租户上下文访问租户业务表时应失败，而不是落到 `master` 或默认租户。

### 22.4 ruoyi-common-web

定位：Web MVC 配置、拦截器、请求工具。

必须改造：

- 域名解析要正确处理反向代理场景，优先使用可信网关传入的 `X-Forwarded-Host` 或配置化 Header。
- 本地开发提供显式 fallback，例如 `localhost -> defaultTenant`，不能在生产环境默认兜底。
- 请求耗时、日志链路可带 `tenantCode`，便于排查串租户问题。

验收：

- Nginx 转发后仍能按原始域名识别租户。
- 生产环境无域名绑定时拒绝请求。

### 22.5 ruoyi-common-security 与 ruoyi-common-satoken

定位：认证、授权、token 校验、Sa-Token 持久化。

必须改造：

- Sa-Token `loginId` 从 `userType:userId` 改为 `userType:tenantCode:userId`。
- `LoginHelper.login()` 写入 token session 时必须保存租户信息。
- `SecurityConfig` 校验当前域名解析租户与 token 内租户一致。
- `SaPermissionImpl.resolveUserId()` 不能再按第一个冒号后全部解析为 userId，需要按新结构解析。
- `PlusSaTokenDao` 的 Redis/Caffeine key 依赖 Sa-Token key，只要 loginId/token 结构带租户即可隔离；需要专项确认本地缓存不复用旧 key。
- 登录失败次数 key 改为 `tenant:{tenantCode}:pwd_err_cnt:{username}`。

验收：

- A/B 租户存在相同 `userId` 时，踢人、续期、权限查询、在线用户列表不互相影响。
- A 租户 token 拿到 B 租户域名下访问时被拒绝。

### 22.6 ruoyi-common-mybatis

定位：MyBatis-Plus、动态数据源、数据权限。

必须改造：

- 复用当前 `dynamic-datasource-spring-boot4-starter`，数据源 key 由租户路由服务统一生成。
- 租户请求进入 Mapper 前必须已经完成 `DynamicDataSourceContextHolder.push(dsKey)`。
- 数据权限拦截器继续处理部门/角色维度，不承担租户隔离职责；租户隔离由数据源隔离完成。
- 禁止业务代码直接 `@DS("master")` 访问管理库，只有租户管理服务可访问 master。
- `@DS("#dataName")` 这类动态表达式必须做白名单，普通租户不能选择其他租户数据源。

验收：

- Mapper、MyBatis 分页、数据权限 SQL 都在当前租户库执行。
- 事务开启后不能再切换到另一个租户库。

### 22.7 ruoyi-common-redis

定位：Redis 工具、Spring Cache、限流、防重复提交、本地一级缓存。

必须改造：

- 区分全局缓存和租户缓存。全局缓存保留原 key，租户缓存自动加 `tenant:{tenantCode}:` 前缀。
- `PlusSpringCacheManager` 或统一 KeyGenerator 需要支持租户前缀。
- `RedisUtils` 直接调用场景需要梳理，不能只改 `@Cacheable`。
- 验证码、短信、邮箱、社交登录 state、重复提交、限流 key 按入口判断是否需要租户维度。
- 在线用户、配置、字典、部门、角色、自定义权限、OSS 配置必须带租户维度。

验收：

- A/B 租户相同配置 key、字典类型、用户名、验证码不会互相覆盖。
- 清理 A 租户缓存不影响 B 租户缓存。

### 22.8 ruoyi-common-ai 与 ruoyi-ai

定位：SnailAI starter 接入、OpenAPI 用户注册、AI 本地工具。

必须改造：

- yml 中的 `snail-ai.app-id/token` 改为模板应用或全局默认，不作为所有租户运行凭证。
- 新增 `TenantSnailAiClient` 或等价封装，每次调用从 `TenantContext` 查 master 中的租户 appId/token。
- 如果 SnailAI starter 只支持启动时固定 app，需要绕开固定 Bean，改为按请求构建或池化租户客户端。
- `SnailAiController` 注册 OpenAPI 用户时，`externalId` 使用 `tenantCode:userId`。
- `BusinessAiTools` 执行前要求存在租户上下文；没有上下文直接拒绝。

验收：

- 创建租户时自动创建 SnailAI 应用，并复制默认模板配置。
- A 租户智能体、知识库、会话、OpenAPI 用户不会出现在 B 租户应用。
- AI 工具调用业务 Service 时访问的是当前租户业务库。

### 22.9 ruoyi-common-mcp 与 MCP 工具

定位：MCP Server、MCP Client、工具调用模板。

必须改造：

- `/mcp` 入口增加 `X-SnailAI-App-Id`、`X-MCP-Client-Id`、`X-Timestamp`、`X-Signature` 校验。
- master 维护 `snailAiAppId/clientId -> tenantCode` 映射。
- 签名通过后设置 `TenantContext` 和动态数据源，再进入 Tool 方法。
- MCP Client 调外部 Server 后如果要写入本地业务库，也必须带当前租户上下文。
- `DemoTools` 这类无业务数据工具可不切租户；访问业务服务的工具必须强制租户上下文。

验收：

- SnailAI A 应用调 `/mcp` 只能恢复 A 租户。
- 伪造 `tenantCode` 参数但签名 appId 属于 B 租户时，只能按 B 租户执行或直接拒绝。
- 报表、数据中心、财务类工具不能跨租户读写。

### 22.10 ruoyi-common-job 与 ruoyi-job

定位：SnailJob 客户端、任务执行器。

必须改造：

- 每个业务任务参数必须包含 `tenantCode` 或可反查租户的信息。
- 任务执行器进入业务逻辑前恢复 `TenantContext` 和动态数据源。
- 任务日志如果写租户库，需要带租户；如果写 SnailJob Server，payload 中也要保留租户用于排查。
- 广播、分片、MapReduce 任务的每个分片都要传递租户。

验收：

- 无租户参数的业务任务拒绝执行。
- A 租户任务不会扫描或处理 B 租户数据。

### 22.11 ruoyi-common-oss 与文件能力

定位：OSS 客户端、上传下载、文件元数据。

必须改造：

- `sys_oss`、`sys_oss_config` 建议放租户库；平台级默认 OSS 模板放 master。
- `OssFactory` 获取默认配置时必须按租户读取。
- OSS object key 增加 `tenant/{tenantCode}/` 前缀。
- 文件下载接口按当前租户校验文件元数据归属。

验收：

- A 租户默认 OSS 配置变更不影响 B 租户。
- 知道 B 租户文件 key 时，A 租户也不能通过下载接口读取。

### 22.12 ruoyi-common-push、mqtt、mail、sms、social

定位：消息推送、WebSocket/SSE、MQTT、邮件、短信、第三方登录。

必须改造：

- WebSocket/SSE 连接建立时保存 `tenantCode`，推送 topic 或 payload 带租户。
- Redis 发布订阅消息带租户，消费者只推给同租户会话。
- 邮件、短信配置如果租户可自定义，则从租户库读取；平台默认模板放 master。
- 社交登录 state、回调域名、绑定用户都要按租户处理。
- MQTT topic 建议加租户前缀，避免客户端跨租户订阅。

验收：

- A 租户消息不会推送给 B 租户在线用户。
- A/B 租户可配置不同短信、邮件、社交登录参数。

### 22.13 ruoyi-system

定位：用户、角色、菜单、部门、参数、字典、客户端、日志、OSS 管理。

必须改造：

- `sys_user`、`sys_role`、`sys_menu`、`sys_dept`、`sys_client`、`sys_config`、`sys_dict` 放租户库。
- 全局管理员、租户列表、租户数据源、租户 SnailAI app、全局配置放 master，建议新建独立 master 管理服务。
- `SysOperLogServiceImpl.recordOper`、`SysLoginInfoServiceImpl.recordLoginInfo` 是异步事件，事件必须携带租户。
- 在线用户列表按租户过滤；全局管理员可跨租户查看但必须显式选择租户。
- `DeptExcelConverter` 这类本地缓存必须加租户维度。

验收：

- A/B 租户同用户名、同角色名、同部门名、同菜单权限标识不互相影响。
- 操作日志和登录日志写入当前租户库。

### 22.14 ruoyi-base、ruoyi-dataCenter、ruoyi-finance、ruoyi-report、ruoyi-workflow

定位：核心业务数据。

必须改造：

- 全部默认访问当前租户业务库。
- `ruoyi-dataCenter` 动态 DDL、导入、字段变更只作用当前租户库。
- `ruoyi-finance` 解析规则、费用明细、执行 SQL 只作用当前租户库。
- `ruoyi-report` 报表 SQL、`information_schema`、预览沙箱、AI 生成报表都按租户隔离。
- `ruoyi-workflow` 流程定义、实例、任务、事件监听按租户库隔离。

验收：

- A 租户创建动态表、报表、财务规则、流程定义，B 租户完全不可见。
- 同名动态表在 A/B 租户库中可以各自存在并返回不同数据。

### 22.15 ruoyi-gen

定位：代码生成、数据源选择、表结构读取。

必须改造：

- 代码生成元数据归属需要产品决策：放 master 便于平台统一管理，放租户库便于租户自助。
- 普通租户只能读取当前租户库结构。
- 现有 `@DS("#dataName")` 必须限制在允许的数据源集合内，不能让租户传入其他租户 dsKey。

验收：

- 普通租户无法通过代码生成读取 master 或其他租户库表结构。

### 22.16 ruoyi-extend

定位：监控、SnailAI Server、SnailJob Server 等扩展服务。

必须改造：

- `ruoyi-monitor-admin` 如果展示应用状态，需要支持按租户维度查看业务健康，但自身数据可保持平台级。
- `ruoyi-snailai-server` 作为共享 SnailAI Server 时，必须确认应用维度隔离能力完整可用。
- `ruoyi-snailjob-server` 如果任务由平台统一管理，需要保留租户字段，避免任务和日志混在一起无法审计。

验收：

- SnailAI Server 上每个租户一个应用，租户禁用后对应应用或调用凭证同步禁用。
- SnailJob Server 上能按租户筛选业务任务和执行记录。

### 22.17 plus-ui

定位：前端后台、登录入口、租户管理界面、SnailAI 聊天入口。

必须改造：

- 前端不需要手动传裸 `tenantCode` 作为可信依据，后端以域名为准。
- 登录页根据当前域名展示租户品牌、租户状态、可用登录方式。
- 全局管理员后台提供租户列表、域名管理、数据源配置、SnailAI 应用配置、创建租户向导。
- 租户管理员后台不展示数据库密码、SnailAI token、MCP secret。
- SnailAI iframe 或聊天入口必须由后端生成当前租户 app 相关访问参数。

验收：

- 同一前端包部署在不同域名下，自动进入不同租户。
- 普通租户管理员无法看到全局租户管理菜单。

## 23. 开发前必须确认的工程决策

这些决策需要在编码前固定，否则后续会反复返工：

| 决策项 | 建议 | 原因 |
| --- | --- | --- |
| 租户识别来源 | 生产环境只信任域名和签名凭证，不信任裸 `tenantCode` | 防止伪造租户 |
| 全局管理入口 | 独立管理域名，例如 `admin.example.com` | 避免全局管理与租户业务入口混用 |
| 租户域名模型 | 一个租户一个唯一域名，直接保存在 `sys_tenant.domain` | 降低路由、安全校验和运营复杂度 |
| 租户传输标识 | 对外使用 `tenantCode`，内部关系表保留 `tenantId` | `tenantCode` 可读、便于排查，`tenantId` 适合外键 |
| 租户业务库类型 | 第一阶段统一 PostgreSQL | 降低动态 SQL、DDL、报表查询兼容成本 |
| 租户库 schema 版本 | master 记录每个租户当前版本 | 支持逐租户升级和失败重试 |
| SnailAI 隔离级别 | 一套 SnailAI Server，每租户一个 app | 满足中等隔离，成本可控 |
| 默认 SnailAI 应用 | 只作为模板应用 | 避免所有租户共享同一个 AI 应用 |
| Sa-Token loginId | `userType:tenantCode:userId` | 防止相同 userId 串登录态，同时便于日志排查 |
| Redis key 策略 | 租户缓存自动加 `tenant:{tenantCode}:` | 防止配置、字典、验证码、登录失败次数串租户 |
| 事务策略 | 单个业务事务只访问一个租户库 | 避免跨库事务复杂度 |
| master 与租户库一致性 | 租户创建使用状态机和补偿任务 | 跨 DB、SnailAI、连接池无法靠本地事务保证 |
| MCP 身份 | appId/clientId/签名反查租户 | AI 调工具时没有可靠网页登录上下文 |
| 连接池容量 | 租户库 `minIdle` 设为 0 或 1，限制总连接数 | 防止租户数增长后连接耗尽 |

## 24. 开发落地顺序检查表

建议按以下顺序开发和验收：

1. master 表结构、租户管理服务、数据库密码加密。
2. `TenantContext`、租户解析 Filter、动态数据源加载与刷新。
3. Sa-Token loginId、LoginUser、SecurityConfig、权限解析。
4. Redis/Spring Cache 租户命名空间。
5. 系统模块登录、用户、角色、菜单、配置、字典、日志。
6. `JdbcTemplate` 专项改造和验证。
7. base/dataCenter/finance/report/workflow 业务模块隔离。
8. SnailAI 每租户 app、模板复制、租户感知客户端。
9. MCP 签名入口、Tool 调用租户恢复、AI 工具权限。
10. SnailJob、异步事件、虚拟线程、SSE/WebSocket、OSS。
11. 租户库迁移工具、运维监控、压测连接池。

每一步都要至少用两个租户验证。只用一个租户测试无法证明不会串库。

## 25. 全局验收清单

必须通过以下场景：

- 两个租户域名同时在线，访问各自用户列表只看到各自用户。
- 两个租户存在相同 `userId`，Sa-Token 登录态不冲突。
- 两个租户存在相同用户名，登录失败锁定互不影响。
- 两个租户缓存字典同 key 不互相覆盖。
- A 租户动态表不会出现在 B 租户库。
- A 租户报表 SQL 查询不到 B 租户数据。
- A 租户 SnailAI 应用注册用户不会出现在 B 应用。
- A 租户 SnailAI 调 MCP 工具只能访问 A 租户库。
- 异步操作日志写入当前租户库。
- SnailJob 任务无租户参数时拒绝访问租户业务表。
- 禁用租户后，登录、刷新 token、MCP 调用全部拒绝。
- 新增租户后，无需修改代码即可初始化租户库、创建 SnailAI 应用、注册数据源。

## 26. 高风险点

- ThreadLocal 上下文在虚拟线程、`@Async`、事件监听、任务中丢失。
- `JdbcTemplate` 如果绑定了固定数据源，会绕过动态路由。
- Sa-Token loginId 不加租户会导致身份串租户。
- Redis key 不加租户会导致配置、字典、登录失败次数串租户。
- SnailAI starter 如果只支持启动时固定 app 配置，需要自定义租户感知客户端。
- MCP 请求如果只传 `tenantCode` 不签名，存在伪造风险。
- 租户创建是跨 DB、SnailAI、动态数据源的复合流程，必须做状态机和重试。

## 27. 待确认问题

- 全局管理员使用独立管理域名，还是在任意租户域名下切换到 master 管理界面。
- `sys_menu` 是每租户复制，还是 master 模板 + 租户授权。
- SnailAI 是否提供应用创建、复制模板应用、配置 MCP headers 的官方接口。
- SnailAI OpenAPI client 是否支持运行时 appId/token。
- 租户业务库是否允许不同数据库类型，还是统一 PostgreSQL。
- 租户数量预期和连接池容量规划。
- 租户库迁移工具选型：现有 SQL 批量执行、Flyway、Liquibase。
