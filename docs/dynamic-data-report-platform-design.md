# 动态数据处理与报表平台总体设计方案

## 1. 目标与边界

本方案目标是让系统支持“原始数据进入系统后，运行时动态定义数据处理脚本、报表取数规则、计算逻辑和最终展示样式”，配置发布后立即生效，不需要重新编译后端或重新打包前端。

本阶段不建设嵌入式 AI 能力。外部 agent 工具只作为开发与配置助手：它可以生成脚本、SQL、公式、组件配置、报表样式，再通过系统接口保存到平台。系统本身负责版本管理、安全校验、执行调度、权限隔离、审计追踪和运行时渲染。

核心目标：

- 原始账单、订单、银行流水等多来源数据可动态接入。
- 数据处理逻辑可通过脚本或规则运行时调整。
- 报表取数逻辑可动态配置，支持参数化查询。
- 报表计算逻辑可动态配置，支持指标、维度、汇总、派生字段。
- 报表展示样式可动态配置和发布，发布后立即可访问。
- 所有动态能力必须可审计、可回滚、可限权、可测试。

非目标：

- 不允许普通用户执行任意系统命令。
- 不允许报表 SQL 任意访问数据库所有表。
- 不把外部 agent 作为运行时核心依赖。
- 不用代码生成器生成 Java/Vue 源码后再编译发布作为主要路径。
- 第一版不接入 OCR、图片识别、扫描 PDF 识别能力；但导入链路预留文件解析扩展点。

## 2. 总体架构

系统按“数据接入、数据处理、指标建模、报表定义、渲染发布、执行调度、治理审计”七层设计。

```text
外部数据
  -> 数据接入中心 dataCenter
  -> 数据处理中心 process
  -> 标准数据层 / 明细层 / 汇总层
  -> 指标与语义层 metric
  -> 报表取数中心 dataset
  -> 报表定义中心 report
  -> 动态渲染与发布 render
```

运行时链路：

```text
上传/同步原始数据
  -> 文件解析 / 字段映射 / 导入期脚本
  -> 写入 data_center 原始动态表 RAW
  -> 触发处理任务
  -> 执行处理期脚本或规则
  -> 写入标准层动态表 STD
  -> 报表按数据集取数
  -> 指标公式计算
  -> 渲染模板生成页面/图表/导出文件
```

第一版完整链路：

```text
Excel / CSV / API / 手工数据
  -> dataCenter 导入模板
  -> 导入期脚本 IMPORT_PARSE / IMPORT_MAPPING
  -> RAW 原始动态表
  -> process 数据处理脚本 DATA_PROCESS
  -> STD 标准层动态表
  -> metric 指标口径
  -> report_dataset 数据集
  -> report 报表定义
  -> render 动态组件或高级打包报表
```

## 3. 模块划分

### 3.1 基础资料模块 ruoyi-base

职责：

- 管理店铺、费用类型、币种、汇率、仓库、银行账户、客户、供应商等基础资料。
- 为数据处理和报表计算提供标准维度。
- 作为动态脚本和报表取数的受控引用数据。

怎么做：

- 保留现有 `ruoyi-base` CRUD 模块。
- 扩展客户、供应商、仓库等基础资料。
- 所有基础资料提供稳定业务编码，例如 `store_code`、`currency_code`、`expense_type_code`。
- 动态脚本中不直接写死数据库 ID，优先使用业务编码映射。
- 基础资料查询接口开放给外部 agent，但敏感字段脱敏。

关键表：

- `base_store`
- `base_expense_type`
- `base_currency`
- `base_currency_rate`
- `base_bank_account`
- `base_customer`
- `base_supplier`
- `base_warehouse`

### 3.2 数据接入中心 ruoyi-dataCenter

职责：

- 管理原始数据表、字段、导入配置、清洗前数据。
- 支持 Excel、CSV、API、数据库同步、手工录入等来源。
- 根据元数据动态建表和导入数据。
- 为后续数据处理脚本提供输入表。
- 在导入过程中支持动态脚本，处理复杂 Excel、非固定表头、多 sheet、多区域数据等场景。

怎么做：

- 沿用现有 `data_center_table_info` 和字段元数据能力。
- 每类来源创建一张或多张动态表，例如：
  - `dc_bill_wechat`
  - `dc_bill_alipay`
  - `dc_order_jushuitan`
  - `dc_order_shop_secret`
  - `dc_bank_abc`
  - `dc_bank_ccb`
- 增加数据源类型字段：`FILE`、`API`、`DB_SYNC`、`MANUAL`。
- 增加数据层级字段：`layer_type`，取值为 `RAW`、`ODS`、`STD`、`ADS`、`REPORT`。
- 增加业务域字段：`business_domain`，例如 `ORDER`、`BILL`、`FUND`、`FINANCE`、`INVENTORY`。
- 增加标准语义编码：`semantic_code`，例如 `std_order_detail`、`std_fund_flow`。
- 增加批次号 `batch_no`、期间 `period`、导入时间 `import_time`、来源系统 `source_system`。
- 导入后写入导入日志，记录成功数、失败数、字段映射、原始文件。
- 所有动态表名、字段名必须通过白名单校验，只允许小写字母、数字、下划线。
- 第一版只处理结构化文件和 API 数据，不接 OCR。后续 OCR/PDF 识别统一接入文件解析器扩展点。

关键能力：

- 动态建表。
- 动态字段扩展。
- 文件导入配置。
- 字段映射。
- 批次管理。
- 原始数据查询。
- 原始数据重导和覆盖策略。
- 导入模板版本。
- 导入期脚本执行。
- 导入预览和错误明细。

导入期脚本定位：

```text
复杂 Excel / CSV
  -> 解析成 workbook/sheet/row/cell 上下文
  -> IMPORT_PARSE 脚本选择 sheet、表头、数据区域
  -> IMPORT_MAPPING 脚本输出标准 row map
  -> 写入 RAW 动态表
```

推荐新增表：

- `import_template`
- `import_template_version`
- `import_job`
- `import_job_file`
- `import_error_detail`

### 3.3 数据处理中心 ruoyi-process

职责：

- 保存并执行运行时数据处理脚本和规则。
- 将原始数据转换为标准业务数据。
- 支持预览、测试、版本发布、回滚。
- 支持外部 agent 写入脚本，但执行前必须经过系统校验。

怎么做：

新增独立模块 `ruoyi-process`，不要把复杂脚本能力塞进 `dataCenter` 或 `report`。

处理方式分两类：

- 规则型处理：字段映射、条件过滤、去重、类型转换、固定公式。
- 脚本型处理：复杂清洗、跨表合并、业务判断、特殊平台解析。

脚本按执行阶段分为：

- `IMPORT_PARSE`：导入解析期脚本，处理复杂文件结构。
- `IMPORT_MAPPING`：导入字段映射期脚本，将解析结果映射为 RAW 行。
- `DATA_PROCESS`：入库后处理脚本，将 RAW/ODS 转换为 STD/ADS。
- `REPORT_POST`：报表查询后加工脚本，第一版可预留，不优先实现。

推荐脚本引擎：

- 第一阶段：Groovy 或 Aviator。
- 如果以表达式为主，优先 Aviator，安全面更小。
- 如果确实需要复杂脚本，使用 Groovy 沙箱，禁用文件、网络、反射、类加载、线程等能力。
- Python 不作为第一版在线脚本引擎。后续复杂离线处理可通过独立 Python Worker 执行，不放在 Java 主服务进程内。

处理任务流程：

```text
选择输入表
  -> 选择处理脚本版本
  -> 传入 period/batch_no/store_id 等参数
  -> 创建执行任务
  -> 校验脚本和输入输出表权限
  -> 在事务内执行
  -> 写入目标表
  -> 记录日志、耗时、影响行数
```

关键表：

- `process_script`
- `process_script_version`
- `process_script_binding`
- `process_pipeline`
- `process_pipeline_node`
- `process_job`
- `process_job_log`
- `process_script_test_case`

核心字段：

- `script_code`：脚本编码。
- `script_type`：`MAPPING`、`EXPRESSION`、`GROOVY`、`SQL_SELECT_INSERT`。
- `script_stage`：`IMPORT_PARSE`、`IMPORT_MAPPING`、`DATA_PROCESS`、`REPORT_POST`。
- `input_table_ids`：允许读取的数据中心表。
- `output_table_id`：允许写入的目标表。
- `script_content`：脚本内容。
- `status`：草稿、待审核、已发布、停用。
- `version_no`：版本号。
- `checksum`：内容摘要，用于审计。

安全限制：

- 脚本只能访问系统提供的上下文对象。
- 脚本不能直接拿到 `JdbcTemplate`。
- 写入目标必须通过平台提供的 `DataWriter`。
- 单次执行设置超时、最大行数、最大内存、最大日志长度。
- 发布前必须通过测试用例或人工审核。

脚本存储与分库执行边界：

- 脚本主存储放数据库，不放代码仓库，也不以服务器文件目录作为主存储。
- 采用每租户一个业务库时，脚本表、脚本版本、绑定、任务、日志都放在当前租户业务库。
- 脚本表不需要为了隔离而额外依赖 `tenant_code`，租户隔离由动态数据源和租户业务库完成。
- 执行脚本前必须已经完成租户库数据源切换，禁止在无租户业务库上下文时执行。
- master 只保存全局模板脚本，不保存租户正在运行的脚本实例。
- 平台模板脚本不能直接执行，必须复制成租户自己的脚本副本后再绑定输入输出表。
- 已发布版本不可修改，只能新增版本再发布。

`process_script_binding` 用于约束脚本可读写资源：

```text
version_id
alias
table_id
access_type: READ / WRITE
```

脚本中只能通过受控上下文读写绑定别名：

```groovy
ctx.read("raw_orders")
ctx.write("std_order_detail", rows)
ctx.param("period")
```

执行器内部在当前租户业务库内根据 `version_id + alias` 反查绑定表，禁止脚本传入任意表名。

### 3.4 标准数据层 ruoyi-finance / ruoyi-domain-data

职责：

- 承载处理后的稳定业务数据。
- 把不同来源的数据统一为标准模型。
- 为报表、财务、对账、经营分析提供干净数据。

建议建设几类标准表：

- 订单明细：`biz_order_detail`
- 账单明细：`biz_bill_detail`
- 资金流水：`biz_fund_flow`
- 财务费用明细：`fin_expense_detail`
- 库存流水：`biz_inventory_flow`
- 应收应付：`fin_receivable_payable`

怎么做：

- 现有 `ruoyi-finance` 继续负责财务解析和费用明细。
- 将 `FinParseExecutorServiceImpl` 的“规则拼 SQL”升级为受控规则执行器。
- 处理脚本输出先进入标准明细表，再由财务规则归集到费用、收入、成本等口径。
- 标准数据层第一版不强制新增硬编码 Java 模块。
- 标准数据表可以继续使用 `dataCenter` 动态表承载，通过元数据标记为 `STD`。
- 标准表结构尽量稳定，字段不足时通过扩展 JSON 字段或动态字段保留原始信息。

标准层动态表设计原则：

```text
动态表 = 物理数据载体
标准模型 = 受控业务语义
```

也就是说，`std_order_detail`、`std_bill_detail`、`std_fund_flow` 可以是动态建表出来的物理表，但必须在标准模型注册中心登记业务语义。

推荐新增：

- `standard_model`
- `standard_model_field`

`standard_model` 引用 `data_center_table_info`：

```text
model_code
model_name
table_id
layer_type = STD
business_domain
status
version_no
```

`standard_model_field` 引用字段元数据：

```text
model_code
field_id
semantic_role: AMOUNT / DATE / STORE / CURRENCY / CUSTOMER / ORDER_NO
required
measure_type
dimension_type
```

需要硬编码模块的场景：

- 有复杂业务动作，例如结算、核销、审批、库存锁定。
- 数据结构长期稳定，并且需要强类型领域服务。
- 需要对外提供固定业务接口。

只服务于数据处理、指标和报表的标准数据，优先用动态表和标准模型注册中心实现。

### 3.5 指标与语义层 ruoyi-metric

职责：

- 把业务指标从报表里抽离出来，形成可复用指标。
- 统一收入、成本、毛利、退款率、平台费用、回款金额等口径。
- 避免每张报表重复写不同 SQL 和公式。
- 明确定义“业务数字怎么算”，不负责页面展示，也不直接代表某张报表的数据查询。

怎么做：

新增 `ruoyi-metric` 模块。

指标分三类：

- 原子指标：直接聚合字段，例如销售额、订单数、费用金额。
- 派生指标：公式计算，例如毛利 = 销售额 - 成本 - 费用。
- 复合指标：多个数据集组合，例如回款率 = 已回款金额 / 应收金额。

关键表：

- `metric_definition`
- `metric_dimension`
- `metric_formula`
- `metric_dataset_mapping`

核心字段：

- `metric_code`
- `metric_name`
- `metric_type`
- `formula_expr`
- `aggregate_type`
- `default_format`
- `dimension_codes`
- `permission_key`

执行方式：

- 报表取数时选择指标和维度。
- 系统根据指标定义生成安全查询计划。
- 派生指标在查询结果上用公式引擎计算。

与 `ruoyi-report-dataset` 的区别：

```text
ruoyi-metric          负责“指标怎么算”
ruoyi-report-dataset 负责“从哪里取、取哪些字段、返回什么结果集”
ruoyi-report         负责“怎么展示成报表页面”
```

示例：

```text
metric:
  sales_amount = SUM(pay_amount)
  gross_profit = sales_amount - cost_amount - platform_fee

dataset:
  shop_month_profit_ds
  参数：startMonth, endMonth, storeIds
  返回：month, store_name, sales_amount, gross_profit

report:
  店铺月度利润看板
  顶部指标卡 + 趋势图 + 明细表
```

### 3.6 报表取数中心 ruoyi-report-dataset

职责：

- 管理报表数据集。
- 支持动态 SQL、指标查询、接口查询、脚本后处理。
- 提供参数化、安全、可预览的数据输出。
- 为报表提供一个或多个可复用查询结果集。

怎么做：

在现有 `ruoyi-report` 下扩展数据集能力，或拆成 `ruoyi-report-dataset`。

数据集类型：

- `SQL`：受控 SQL。
- `METRIC`：基于指标语义层生成查询。
- `API`：调用内部业务接口。
- `SCRIPT`：查询后脚本加工。
- `COMPOSITE`：多个数据集合并。

关键表：

- `report_dataset`
- `report_dataset_param`
- `report_dataset_field`
- `report_dataset_permission`
- `report_dataset_version`

怎么执行：

- SQL 必须使用命名参数绑定，不允许字符串替换。
- SQL AST 校验只允许 `SELECT`。
- 表名必须在授权表清单内。
- 字段必须在授权字段清单内。
- 自动追加分页、最大行数、超时。
- 支持数据预览，预览只返回前 N 行。

需要改造现有代码：

- `ReportQueryServiceImpl`：从字符串替换改成 `NamedParameterJdbcTemplate`。
- `ReportSqlGuard`：从关键字正则升级为 SQL AST 校验。
- `ReportDefinition`：不要只保存一段 `query_sql`，改为引用一个或多个数据集。

与 `ruoyi-report` 的边界：

- `report_dataset` 保存取数逻辑、参数、返回字段、权限、分页和排序。
- `report` 保存报表名称、筛选器布局、组件布局、字段展示、样式、发布版本。
- 报表通过 `report_dataset_ref` 引用数据集，不在报表定义里重复维护复杂 SQL 和指标口径。

### 3.7 报表定义中心 ruoyi-report

职责：

- 管理报表本体：名称、分类、参数、数据集、指标、布局、权限、发布状态。
- 支持报表版本、草稿、预览、发布、回滚。
- 负责把一个或多个数据集组织成可访问、可发布、可回滚的报表页面。

怎么做：

扩展现有 `ruoyi-report`。

报表定义拆成几部分：

- 报表基本信息。
- 参数定义。
- 数据集引用。
- 字段映射。
- 指标计算。
- 布局配置。
- 渲染模板。
- 权限配置。
- 版本发布记录。

报表渲染模式：

- `DYNAMIC_COMPONENT`：动态组件式报表，使用 JSON 组件协议，无需前端发版。
- `BUNDLED_APP`：高级打包式报表，开发者构建前端产物后上传发布。
- `SANDBOX_SCRIPT`：动态脚本式报表，可预留，第一版不作为主路径。

关键表：

- `report_definition`
- `report_version`
- `report_param`
- `report_dataset_ref`
- `report_component`
- `report_publish_log`
- `report_user_favorite`
- `report_app`
- `report_app_version`

报表生命周期：

```text
草稿
  -> 保存配置
  -> 数据预览
  -> 样式预览
  -> 校验
  -> 发布
  -> 线上访问
  -> 回滚或停用
```

### 3.8 动态渲染中心 ruoyi-render / plus-ui

职责：

- 根据报表定义动态生成页面。
- 支持表格、图表、指标卡、筛选器、明细弹窗、导出按钮。
- 发布后前端不需要重新打包。
- 同时兼容动态组件式报表和高级打包式报表。

推荐方案：

第一版支持两种渲染模式：

- 普通报表：`DYNAMIC_COMPONENT`，通过组件 JSON 协议动态渲染。
- 高级报表：`BUNDLED_APP`，开发者打包编译后上传产物，通过 iframe 或独立运行时加载。

普通报表不要把用户写的 Vue SFC 直接作为主方案。更稳的方式是定义一套报表组件 JSON 协议，由前端动态渲染。

组件协议示例：

```json
{
  "type": "dashboard",
  "layout": [
    {
      "type": "metric-card",
      "dataset": "sales_summary",
      "field": "amount",
      "title": "销售额"
    },
    {
      "type": "line-chart",
      "dataset": "sales_trend",
      "x": "date",
      "y": "amount"
    },
    {
      "type": "data-table",
      "dataset": "order_detail",
      "columns": ["order_no", "store_name", "amount"]
    }
  ]
}
```

前端怎么做：

- 新增通用动态报表页 `views/report/runtime/index.vue`。
- 根据路由参数 `reportId` 加载报表定义。
- 根据组件 JSON 渲染 Element Plus 表格、ECharts 图表、筛选器和指标卡。
- 样式只允许主题变量、布局参数和组件属性。
- 新增统一报表入口 `views/report/view/index.vue`，根据 `render_mode` 分发到动态组件运行时或 iframe 高级报表运行时。

高级打包式报表：

```text
开发者编写 Vue/React/Vanilla 前端项目
  -> npm build
  -> 上传 dist 或 CI 构建产物
  -> 解析 manifest
  -> 生成 report_app_version
  -> 预览
  -> 发布
  -> iframe 加载线上版本
```

高级报表 manifest 示例：

```json
{
  "entry": "index.html",
  "assets": ["assets/index.js", "assets/index.css"],
  "datasets": ["summary", "detail"],
  "runtimeApiVersion": "1.0.0"
}
```

高级报表与后端通信：

- `plus-ui` 使用正式登录 token。
- `render-runtime` 或 iframe 报表使用短期 `report ticket`。
- ticket 绑定 `tenantCode`、`userId`、`reportId`、`versionId`、允许访问的数据集和过期时间。
- 高级报表只能调用报表运行时接口，不能直接调用系统管理接口。

现有 `ReportVueCodeServiceImpl` 的定位：

- 可保留为高级预览能力。
- 不建议作为普通报表发布主通道。
- 内存缓存要改为 Redis 或数据库版本缓存。
- CDN 依赖要改为本地静态资源或构建好的安全运行时。

限制：

- 动态组件式不支持任意 JavaScript。
- 高级打包式必须 iframe 或独立域名隔离。
- 高级报表不能拿主系统长期 token。
- 报表数据统一走 `report_dataset` 和 `ReportRuntimeQueryService`。
- 单报表组件数、数据集行数、图表点位、导出规模都要有限制。

### 3.9 调度与任务模块 ruoyi-job

职责：

- 定时拉取外部数据。
- 定时执行数据处理脚本。
- 定时生成报表缓存或快照。
- 支持失败重试、补偿、日志查询。

怎么做：

- 复用现有 SnailJob。
- 任务参数必须包含可定位租户业务库的信息，以及 `period`、`batchNo`、`scriptVersionId`。
- 执行前恢复租户上下文并切换到对应租户业务库。
- 无法定位租户业务库的业务任务直接拒绝执行。

任务类型：

- 数据同步任务。
- 文件导入后处理任务。
- 数据清洗任务。
- 财务解析任务。
- 报表快照任务。
- 报表订阅发送任务。

### 3.10 权限与安全模块 common-security

职责：

- 控制谁能看数据、改脚本、发布报表、执行任务。
- 防止动态 SQL 和脚本越权。

怎么做：

权限分层：

- 数据表权限：可读哪些动态表、标准表。
- 字段权限：敏感字段可见、脱敏、不可见。
- 脚本权限：创建、编辑、测试、发布、执行。
- 报表权限：查看、编辑、发布、导出。
- 任务权限：手动执行、重跑、停止。

安全策略：

- 外部 agent 写入配置时使用专用 API token。
- API token 只授予配置写入权限，不授予系统管理权限。
- 脚本发布需要人工审核或管理员审批。
- SQL 查询必须经过 AST 校验和表字段白名单。
- 所有执行操作写审计日志。

### 3.11 审计与版本治理模块 ruoyi-governance

职责：

- 记录配置变更、脚本发布、报表发布、执行历史。
- 支持版本对比、回滚、问题追踪。

怎么做：

每类动态资产都做版本化：

- 数据表结构版本。
- 处理脚本版本。
- 数据集版本。
- 指标版本。
- 报表版本。
- 渲染模板版本。

审计内容：

- 谁改的。
- 改了什么。
- 什么时候发布。
- 执行了哪些数据。
- 影响了多少行。
- 是否失败。
- 失败原因。

## 4. 外部 agent 接入方式

外部 agent 不直接连数据库，不直接改文件，不直接部署服务。

推荐同时提供 OpenAPI 和 MCP，但定位不同：

```text
OpenAPI 是系统正式能力边界
MCP 是给外部 agent 使用的工具适配层
```

推荐架构：

```text
外部 agent
  -> MCP 工具服务
  -> 调用系统 OpenAPI
  -> ruoyi 后端业务服务
  -> 租户库 / 动态表 / 脚本 / 报表定义
```

禁止 MCP 直接连数据库或绕过后端业务接口写表。

它通过系统提供的 OpenAPI 做这些事：

- 查询基础资料。
- 查询数据中心表结构。
- 创建或更新数据处理脚本草稿。
- 创建或更新数据集草稿。
- 创建或更新指标草稿。
- 创建或更新报表草稿。
- 发起预览执行。
- 提交发布申请。

推荐 API：

- `GET /agent/schema/tables`
- `GET /agent/schema/tables/{tableId}`
- `POST /agent/process/scripts/draft`
- `POST /agent/report/datasets/draft`
- `POST /agent/report/definitions/draft`
- `POST /agent/report/preview`
- `POST /agent/publish/request`

所有 agent 写入内容都进入草稿，不直接发布生产版本。

MCP 工具示例：

- `list_data_tables`
- `get_table_schema`
- `create_import_script_draft`
- `create_process_script_draft`
- `test_process_script`
- `create_report_dataset_draft`
- `create_report_definition_draft`
- `preview_report`
- `submit_publish_request`

外部 agent / MCP 认证：

- OpenAPI 使用专用 agent API token。
- MCP 使用 `clientId + timestamp + signature` 反查可访问的租户业务库。
- 不信任裸传的租户标识。
- 后端恢复租户上下文并切换数据源后再执行业务服务。

## 5. 关键执行引擎设计

### 5.1 脚本执行器

输入：

- 脚本版本 ID。
- 输入表。
- 参数。
- 批次号。
- 当前租户上下文。

输出：

- 目标表写入结果。
- 处理日志。
- 错误明细。
- 影响行数。

执行限制：

- 最大执行时间。
- 最大读取行数。
- 最大写入行数。
- 最大日志大小。
- 禁止文件、网络、线程、反射。

Groovy 与系统结合：

- Groovy 只作为受控脚本语言，不开放完整 JVM 能力。
- 脚本运行在 `GroovyProcessExecutor` 内。
- 执行器只向脚本暴露 `ctx`、`params`、安全工具函数。
- `ctx.read(alias)` 和 `ctx.write(alias, rows)` 必须经过脚本绑定校验。
- 同一 `version_id + checksum` 可编译缓存，提高执行效率。
- 发布前执行语法校验、安全校验和测试用例。

第一版优先支持逐行映射脚本：

```groovy
return [
  order_no: row.order_no,
  store_code: row.shop_code,
  amount: toDecimal(row.pay_amount),
  occur_date: parseDate(row.pay_time),
  source_record_id: row.id
]
```

后续再支持批处理脚本：

```groovy
def rows = ctx.read("raw_bank_flow", [period: params.period])
rows.each { row ->
  ctx.write("std_fund_flow", [[
    occur_date: row.trade_time,
    amount: toDecimal(row.amount),
    remark: row.summary,
    source_record_id: row.id
  ]])
}
```

### 5.2 SQL 执行器

输入：

- 数据集版本。
- 命名参数。
- 当前用户权限。

处理：

- 参数类型校验。
- SQL AST 校验。
- 表字段授权校验。
- 自动分页和 limit。
- 超时控制。

输出：

- 字段元数据。
- 数据行。
- 总行数。
- 查询耗时。

### 5.3 公式执行器

输入：

- 指标公式。
- 查询结果上下文。

处理：

- 函数白名单。
- 字段白名单。
- 空值处理。
- 数字精度处理。

输出：

- 派生指标值。
- 格式化结果。

### 5.4 渲染执行器

输入：

- 报表版本。
- 参数。
- 数据集结果。
- 组件 JSON 或安全模板。

输出：

- 动态页面。
- 图表配置。
- 导出文件。

报表运行时认证：

```text
plus-ui 已登录
  -> 请求 /report/runtime/ticket
  -> 后端校验报表权限
  -> 签发短期 report ticket
  -> iframe / render-runtime 使用 ticket 查询数据
```

ticket 绑定：

- `tenantCode`
- `userId`
- `reportId`
- `versionId`
- `allowedDatasetIds`
- `expireTime`
- `nonce`

## 6. 数据库设计概要

新增模块表建议按以下前缀：

- `process_*`：数据处理中心。
- `metric_*`：指标中心。
- `report_dataset_*`：报表数据集。
- `report_*`：报表定义和发布。
- `governance_*`：审计和版本治理。
- `standard_*`：标准模型注册中心。
- `import_*`：导入模板和导入任务。

最小落地表：

- `import_template`
- `import_template_version`
- `import_job`
- `process_script`
- `process_script_version`
- `process_script_binding`
- `process_job`
- `standard_model`
- `standard_model_field`
- `report_dataset`
- `report_dataset_version`
- `metric_definition`
- `report_definition`
- `report_version`
- `report_publish_log`
- `governance_audit_log`

## 7. 与现有模块的改造关系

### ruoyi-dataCenter

- 保留动态建表、导入、查询能力。
- 增加数据源类型、批次、字段映射版本。
- 增加处理任务触发入口。
- 增加导入模板版本和导入期脚本能力。
- 增加 `layer_type`、`business_domain`、`semantic_code`，支持 RAW/STD/ADS 分层。

### ruoyi-finance

- 保留财务费用明细和解析规则。
- 将复杂规则逐步迁移到 `ruoyi-process`。
- 财务解析结果进入标准财务表。

### ruoyi-report

- 从“SQL + Vue 代码”升级为“数据集 + 指标 + 组件协议 + 发布版本”。
- 修复参数替换和 SQL 防护。
- 增加版本、发布、回滚、权限。
- 增加 `render_mode`，兼容动态组件式和高级打包式报表。

### plus-ui

- 新增动态报表运行页。
- 新增统一报表入口页，根据渲染模式分发。
- 新增高级报表 iframe 运行容器。
- 新增数据处理脚本管理页。
- 新增导入模板和导入任务页面。
- 新增数据集设计页。
- 新增指标管理页。
- 新增报表设计页。
- 新增执行日志页。

## 8. 落地阶段

### 阶段 1：安全取数与报表运行时

- 改造报表查询为命名参数绑定。
- 增加数据集表和数据集版本。
- 增加报表运行页，支持 JSON 组件渲染。
- 建立 SQL 表字段白名单。
- 增加 `render_mode` 基础字段，为高级打包报表预留。

验收：

- 修改报表 SQL 和布局后无需重启后端、无需重新打包前端。
- SQL 参数不会被注入。
- 报表只能查授权表。

### 阶段 2：数据处理脚本中心

- 新增 `ruoyi-process`。
- 支持规则型处理和表达式处理。
- 支持脚本草稿、测试、发布、执行日志。
- 接入数据中心动态表。
- 支持导入期脚本和处理期脚本。
- 支持脚本绑定输入输出动态表。

验收：

- 新增一个平台账单处理脚本后，上传数据即可生成标准明细。
- 修改脚本发布新版本后立即生效。
- 可回滚到旧版本。

### 阶段 3：指标与语义层

- 新增指标定义。
- 报表支持选择指标和维度。
- 支持派生指标公式。
- 新增标准模型注册中心，让 STD 动态表具备稳定业务语义。

验收：

- 多张报表复用同一收入、费用、利润口径。
- 指标口径修改后按版本控制影响范围。

### 阶段 4：高级渲染与发布治理

- 报表发布、回滚、收藏、订阅。
- 高级模板 iframe 沙箱。
- 报表快照和导出。
- 高级打包式报表上传、manifest 解析、版本发布。
- report ticket 认证和报表运行时接口隔离。

验收：

- 报表草稿和线上版本隔离。
- 发布失败不影响线上版本。
- 可查看历史版本并回滚。

### 阶段 5：分库租户与任务治理补强

- 所有执行任务必须能定位目标租户业务库。
- 缓存、日志、文件、任务按租户业务库和租户上下文归属。
- 批量任务、定时任务支持租户业务库定位参数。

验收：

- A 租户脚本、数据集、报表只在 A 租户业务库执行。
- 后台任务无法定位租户业务库时拒绝执行。

## 9. 高风险点

- 动态 SQL 如果只靠关键字正则，仍有绕过风险。
- 用户自定义 Vue/JS 如果直接线上运行，存在 XSS 和越权风险。
- 脚本引擎如果开放 Java 类访问，会变成远程代码执行风险。
- JdbcTemplate 必须走动态数据源代理，不能固定 master。
- 报表和脚本必须版本化，否则问题无法回滚。
- 外部 agent 只能写草稿，不能绕过审核直接发布生产版本。
- 分库场景下如果任务、脚本、数据集执行前没有正确切换数据源，可能误落到 master 或默认库。
- 高级打包报表如果复用主系统 token，会扩大动态前端脚本风险。
- 导入期脚本如果没有模板版本和批次日志，复杂 Excel 解析问题难以追溯。

## 10. 推荐优先级

先做“动态报表运行时”和“安全数据集”，再做“脚本处理中心”。

原因：

- 报表中心现有代码基础最多，最快能跑通端到端效果。
- 数据集安全是后续所有动态能力的地基。
- 脚本处理中心风险更高，需要在 SQL、权限、审计基础稳定后再扩展。

第一批最小闭环：

```text
dataCenter 原始表
  -> report_dataset 参数化 SQL
  -> report_definition 组件 JSON
  -> plus-ui 动态报表页
  -> 发布版本
```

第二批闭环：

```text
Excel / CSV / API
  -> import_template 导入模板
  -> IMPORT_PARSE / IMPORT_MAPPING 导入期脚本
  -> dataCenter RAW 动态表
  -> DATA_PROCESS 处理期脚本
  -> STD 标准层动态表
  -> metric 指标
  -> report_dataset
  -> 动态报表
```

第三批闭环：

```text
高级报表前端项目
  -> 打包编译
  -> 上传产物和 manifest
  -> report_app_version
  -> report ticket
  -> iframe / render-runtime
  -> 统一数据集查询
```
