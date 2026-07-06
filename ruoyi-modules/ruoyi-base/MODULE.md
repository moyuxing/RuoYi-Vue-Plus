# ruoyi-base 基础资料模块

## 1. 模块概述

`ruoyi-base` 是 RuoYi-Vue-Plus 的基础资料管理模块，位于 `ruoyi-modules/` 下，提供店铺、店铺分组、费用类型、币种、汇率、银行账户六个子模块的完整 CRUD 功能。

### 1.1 技术选型

| 层级 | 技术 |
|------|------|
| 数据库 | PostgreSQL |
| 持久层 | MyBatis-Plus 3.5+，逻辑删除 `@TableLogic` |
| 实体转换 | MapStruct Plus (`@AutoMapper`) |
| 参数校验 | Jakarta Validation（`AddGroup` / `EditGroup` 分组校验） |
| 权限控制 | Sa-Token (`@SaCheckPermission`) |
| 接口文档 | Swagger/Knife4j |
| 前端框架 | Vue 3 + Element Plus + TypeScript |
| 路由方案 | 后端动态菜单 → 前端 `permission.ts` 自动注册 |

### 1.2 包结构

```
ruoyi-base/src/main/java/org/dromara/base/
├── controller/          # REST 控制器（6个）
├── domain/              # 实体类（Entity）
│   ├── bo/              # 业务对象（请求入参）
│   └── vo/              # 视图对象（响应出参）
├── mapper/              # MyBatis Mapper 接口
├── service/             # 服务接口
│   └── impl/            # 服务实现
ruoyi-base/src/main/resources/mapper/base/  # Mapper XML（6个）
```

### 1.3 通用基类字段

所有实体继承 `BaseEntity`，自动包含以下字段：

| 字段 | 类型 | 说明 |
|------|------|------|
| `create_dept` | int8 | 创建部门 |
| `create_by` | int8 | 创建者 |
| `create_time` | timestamp | 创建时间 |
| `update_by` | int8 | 更新者 |
| `update_time` | timestamp | 更新时间 |
| `del_flag` | char | 删除标志（0=正常，1=删除） |

---

## 2. 数据表设计

### 2.1 店铺分组 — `base_store_group`（树形）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| `group_id` | int8 | Y | - | 分组ID（主键） |
| `parent_id` | int8 | N | 0 | 父分组ID |
| `ancestors` | varchar(500) | N | '' | 祖级列表（逗号分隔ID） |
| `group_name` | varchar(100) | Y | - | 分组名称 |
| `group_code` | varchar(50) | Y | - | 分组编码 |
| `status` | char | N | '0' | 状态（0=正常，1=停用） |
| `order_num` | int4 | N | 0 | 显示顺序 |
| `remark` | varchar(500) | N | null | 备注 |

**设计要点**：
- 树形结构通过 `parent_id` + `ancestors` 实现
- 新增子节点时自动计算 `ancestors = parent.ancestors + "," + parentId`
- 变更父节点时级联更新所有子节点的 `ancestors`
- 前端使用 `el-table` 的 `tree-props` + `handleTree()` 构建树形数据

---

### 2.2 店铺 — `base_store`（平表）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| `store_id` | int8 | Y | - | 店铺ID（主键） |
| `store_name` | varchar(100) | Y | - | 店铺名称 |
| `store_code` | varchar(50) | Y | - | 店铺编码 |
| `group_id` | int8 | N | null | 所属分组ID → `base_store_group.group_id` |
| `platform` | varchar(30) | Y | - | 平台（字典 `base_platform`） |
| `store_platform_name` | varchar(100) | N | null | 平台店铺名称 |
| `store_account` | varchar(100) | N | null | 店铺账号 |
| `store_password` | varchar(200) | N | null | 店铺密码 |
| `country` | varchar(50) | N | null | 所在国家/地区 |
| `default_currency` | varchar(10) | N | null | 默认结算币种 |
| `contact_person` | varchar(50) | N | null | 联系人 |
| `contact_phone` | varchar(30) | N | null | 联系电话 |
| `contact_email` | varchar(100) | N | null | 联系邮箱 |
| `settlement_cycle` | varchar(20) | N | null | 结算周期（WEEK / BIWEEK / MONTH） |
| `open_time` | varchar(20) | N | null | 开店时间 |
| `status` | char | N | '0' | 状态（0=正常，1=停用） |
| `order_num` | int4 | N | 0 | 显示顺序 |
| `remark` | varchar(500) | N | null | 备注 |

**设计要点**：
- 与平台相关的字段统一加 `store_` 前缀，避免语义歧义
- `platform` 字段对接系统字典 `base_platform`，支持后台动态新增平台类型
- `default_currency` 为冗余存储，避免高频关联查询

---

### 2.3 费用类型 — `base_expense_type`（树形）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| `expense_type_id` | int8 | Y | - | 费用类型ID（主键） |
| `parent_id` | int8 | N | 0 | 父级ID |
| `ancestors` | varchar(500) | N | '' | 祖级列表 |
| `type_name` | varchar(100) | Y | - | 类型名称 |
| `type_code` | varchar(50) | Y | - | 类型编码 |
| `status` | char | N | '0' | 状态（0=正常，1=停用） |
| `order_num` | int4 | N | 0 | 显示顺序 |
| `remark` | varchar(500) | N | null | 备注 |

**设计要点**：
- 树形结构实现方式与店铺分组一致
- 新增/修改时校验同一父节点下 `type_name` 唯一性
- 暂无与其他模块的关联，独立维护

---

### 2.4 币种 — `base_currency`（平表）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| `currency_id` | int8 | Y | - | 币种ID（主键） |
| `currency_code` | varchar(10) | Y | - | 币种编码（如 USD、CNY） |
| `currency_name` | varchar(50) | Y | - | 币种名称（如 美元、人民币） |
| `currency_symbol` | varchar(10) | N | null | 币种符号（如 $、¥） |
| `base_currency` | char | N | '0' | 是否基准币种（0=否，1=是） |
| `status` | char | N | '0' | 状态（0=正常，1=停用） |
| `order_num` | int4 | N | 0 | 显示顺序 |
| `remark` | varchar(500) | N | null | 备注 |

**设计要点**：
- 币种与汇率拆分为两个独立模块，`base_currency` 存储基础信息
- `currency_code` 需保证全局唯一（业务层校验）
- `base_currency` 标识该币种是否为系统的基准币种

---

### 2.5 汇率 — `base_currency_rate`（平表）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| `rate_id` | int8 | Y | - | 汇率ID（主键） |
| `currency_id` | int8 | Y | - | 币种ID → `base_currency.currency_id` |
| `exchange_rate` | numeric(18,6) | Y | - | 汇率值 |
| `effective_start_date` | date | Y | - | 生效开始日期 |
| `effective_end_date` | date | Y | - | 生效结束日期 |
| `rate_source` | varchar(30) | N | null | 来源（MANUAL / API） |
| `status` | char | N | '0' | 状态（0=正常，1=停用） |
| `order_num` | int4 | N | 0 | 显示顺序 |
| `remark` | varchar(500) | N | null | 备注 |

**设计要点**：
- 通过 `currency_id` 外键关联 `base_currency`
- 汇率通过 `effective_start_date ~ effective_end_date` 日期区间生效
- 后端查询时自动关联 `base_currency` 表填充 `currencyCode` / `currencyName`
- `rate_source` 区分手动录入（MANUAL）和 API 自动获取（API）

---

### 2.6 银行账户 — `base_bank_account`（平表）

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| `account_id` | int8 | Y | - | 账户ID（主键） |
| `account_name` | varchar(100) | Y | - | 账户名称 |
| `account_number` | varchar(50) | Y | - | 银行账号 |
| `bank_name` | varchar(100) | Y | - | 开户银行 |
| `branch_name` | varchar(100) | N | null | 支行名称 |
| `currency_code` | varchar(10) | Y | - | 币种 |
| `holder_name` | varchar(100) | Y | - | 开户人/公司名称 |
| `status` | char | N | '0' | 状态（0=正常，1=停用） |
| `order_num` | int4 | N | 0 | 显示顺序 |
| `remark` | varchar(500) | N | null | 备注 |

**设计要点**：
- 精简设计，仅保留银行账户核心字段
- `currency_code` 为冗余存储，关联币种编码

---

## 3. 字典数据

### 3.1 平台类型 — `base_platform`

| 字典值 | 标签 |
|--------|------|
| TAOBAO | 淘宝 |
| JD | 京东 |
| PDD | 拼多多 |
| DOUYIN | 抖音 |
| SHOPEE | Shopee |
| LAZADA | Lazada |
| AMAZON | Amazon |
| SHOPIFY | Shopify |
| OTHER | 其他 |

使用方式：前端 `useDict('base_platform')` → `dict-tag` 组件渲染，后端 `@ExcelDictFormat(dictType = "base_platform")` 导出转换。

---

## 4. 权限体系

所有模块采用统一权限前缀 `base:{module}:{action}`：

| 模块 | 权限前缀 |
|------|----------|
| 店铺分组 | `base:storeGroup` |
| 店铺 | `base:store` |
| 费用类型 | `base:expenseType` |
| 币种 | `base:currency` |
| 汇率 | `base:currencyRate` |
| 银行账户 | `base:bankAccount` |

每个模块包含 5 种操作权限：`list` / `query` / `add` / `edit` / `remove` / `export`。

---

## 5. 接口清单

### 5.1 平表模块（店铺 / 币种 / 汇率 / 银行账户）

| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | `/base/{module}/list` | `base:{module}:list` | 分页列表 |
| POST | `/base/{module}/export` | `base:{module}:export` | 导出 Excel |
| GET | `/base/{module}/{id}` | `base:{module}:query` | 查询详情 |
| POST | `/base/{module}` | `base:{module}:add` | 新增 |
| PUT | `/base/{module}` | `base:{module}:edit` | 修改 |
| DELETE | `/base/{module}/{ids}` | `base:{module}:remove` | 批量删除 |

### 5.2 树形模块（店铺分组 / 费用类型）

除上述接口外，额外提供：

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/base/{module}/tree` | 返回树形数据（前端 `el-tree-select` 使用） |

---

## 6. 前端文件结构

```
plus-ui/src/
├── api/base/
│   ├── store/index.ts + types.ts        # 店铺 API
│   ├── storeGroup/index.ts + types.ts   # 店铺分组 API
│   ├── expenseType/index.ts + types.ts  # 费用类型 API
│   ├── currency/index.ts + types.ts     # 币种 API
│   ├── currencyRate/index.ts + types.ts # 汇率 API
│   └── bankAccount/index.ts + types.ts  # 银行账户 API
├── views/base/
│   ├── store/index.vue                  # 店铺页面（平表 CRUD）
│   ├── storeGroup/index.vue             # 店铺分组页面（树形 CRUD）
│   ├── expenseType/index.vue            # 费用类型页面（树形 CRUD）
│   ├── currency/index.vue               # 币种页面（平表 CRUD）
│   ├── currencyRate/index.vue           # 汇率页面（平表 CRUD + 币种下拉选择）
│   └── bankAccount/index.vue            # 银行账户页面（平表 CRUD）
```

路由由后端菜单动态生成，无需手动注册。菜单路径与页面文件对应关系：

| 菜单路径 | 页面文件 |
|----------|----------|
| `base/storeGroup/index` | `views/base/storeGroup/index.vue` |
| `base/store/index` | `views/base/store/index.vue` |
| `base/expenseType/index` | `views/base/expenseType/index.vue` |
| `base/currency/index` | `views/base/currency/index.vue` |
| `base/currencyRate/index` | `views/base/currencyRate/index.vue` |
| `base/bankAccount/index` | `views/base/bankAccount/index.vue` |

---

## 7. 设计约定

1. **字段命名**：店铺表平台相关字段统一使用 `store_` 前缀（如 `store_platform_name`、`store_account`）
2. **平台信息**：通过系统字典 `sys_dict_type` 管理，支持后台动态增删平台类型
3. **树形结构**：统一使用 `parent_id` + `ancestors` + `children` 模式，参考 `SysDept` 实现
4. **币种汇率分离**：币种（`base_currency`）和汇率（`base_currency_rate`）独立存储，通过 `currency_id` 关联
5. **状态值**：统一使用 `0`=正常/启用，`1`=停用/禁用（对接 `sys_normal_disable` 字典）
6. **逻辑删除**：所有表通过 `del_flag` 字段实现逻辑删除，MyBatis-Plus `@TableLogic` 自动过滤
7. **Excel 导出**：VO 层通过 `@ExcelProperty` 和 `@ExcelDictFormat` 注解自动转换导出
8. **路由自动注册**：前端路由由后端菜单表 `sys_menu` 动态生成，菜单的 `component` 字段指向 Vue 页面路径

---

## 8. 变更记录

| 日期 | 变更内容 | 说明 |
|------|----------|------|
| 2025-07-01 | 初始版本 | 6 个模块完整 CRUD + 前端页面全部完成 |
| 2025-07-01 | SQL 脚本兼容 PostgreSQL | 建表语句全部转换为 PostgreSQL 语法（int8/timestamp/comment on），`sysdate()` 替换为 `now()` |
| 2025-07-01 | SQL 存放规范统一 | SQL 文件统一移至 `script/sql/increment/`，命名格式 `{YYYYMMDD}-{功能}.sql` |
