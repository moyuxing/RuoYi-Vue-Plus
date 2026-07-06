-- ----------------------------
-- 1、店铺分组表
-- ----------------------------
create table if not exists base_store_group
(
    group_id    int8             not null,
    parent_id   int8             default 0,
    ancestors   varchar(500)     default ''::varchar,
    group_name  varchar(100)     not null,
    group_code  varchar(50)      not null,
    status      char             default '0'::bpchar,
    order_num   int4             default 0,
    remark      varchar(500)     default null::varchar,
    del_flag    char             default '0'::bpchar,
    create_dept int8,
    create_by   int8,
    create_time timestamp,
    update_by   int8,
    update_time timestamp,
    constraint "base_store_group_pk" primary key (group_id)
);

comment on table  base_store_group                 is '店铺分组表';
comment on column base_store_group.group_id        is '分组ID';
comment on column base_store_group.parent_id       is '父分组ID';
comment on column base_store_group.ancestors       is '祖级列表';
comment on column base_store_group.group_name      is '分组名称';
comment on column base_store_group.group_code      is '分组编码';
comment on column base_store_group.status          is '状态（0正常 1停用）';
comment on column base_store_group.order_num       is '显示顺序';
comment on column base_store_group.remark          is '备注';
comment on column base_store_group.del_flag        is '删除标志（0代表存在 1代表删除）';
comment on column base_store_group.create_dept     is '创建部门';
comment on column base_store_group.create_by       is '创建者';
comment on column base_store_group.create_time     is '创建时间';
comment on column base_store_group.update_by       is '更新者';
comment on column base_store_group.update_time     is '更新时间';

-- ----------------------------
-- 2、店铺表
-- ----------------------------
create table if not exists base_store
(
    store_id            int8             not null,
    store_name          varchar(100)     not null,
    store_code          varchar(50)      not null,
    group_id            int8             default null,
    platform            varchar(30)      not null,
    store_platform_name varchar(100)     default null::varchar,
    store_account       varchar(100)     default null::varchar,
    store_password      varchar(200)     default null::varchar,
    country             varchar(50)      default null::varchar,
    default_currency    varchar(10)      default null::varchar,
    contact_person      varchar(50)      default null::varchar,
    contact_phone       varchar(30)      default null::varchar,
    contact_email       varchar(100)     default null::varchar,
    settlement_cycle    varchar(20)      default null::varchar,
    open_time           varchar(20)      default null::varchar,
    status              char             default '0'::bpchar,
    order_num           int4             default 0,
    remark              varchar(500)     default null::varchar,
    del_flag            char             default '0'::bpchar,
    create_dept         int8,
    create_by           int8,
    create_time         timestamp,
    update_by           int8,
    update_time         timestamp,
    constraint "base_store_pk" primary key (store_id)
);

comment on table  base_store                      is '店铺表';
comment on column base_store.store_id             is '店铺ID';
comment on column base_store.store_name           is '店铺名称';
comment on column base_store.store_code           is '店铺编码';
comment on column base_store.group_id             is '所属分组ID';
comment on column base_store.platform             is '平台（字典 base_platform）';
comment on column base_store.store_platform_name  is '平台店铺名称';
comment on column base_store.store_account        is '店铺账号';
comment on column base_store.store_password       is '店铺密码';
comment on column base_store.country              is '所在国家/地区';
comment on column base_store.default_currency     is '默认结算币种';
comment on column base_store.contact_person       is '联系人';
comment on column base_store.contact_phone        is '联系电话';
comment on column base_store.contact_email        is '联系邮箱';
comment on column base_store.settlement_cycle     is '结算周期（WEEK/BIWEEK/MONTH）';
comment on column base_store.open_time            is '开店时间';
comment on column base_store.status               is '状态（0正常 1停用）';
comment on column base_store.order_num            is '显示顺序';
comment on column base_store.remark               is '备注';
comment on column base_store.del_flag             is '删除标志（0代表存在 1代表删除）';
comment on column base_store.create_dept          is '创建部门';
comment on column base_store.create_by            is '创建者';
comment on column base_store.create_time          is '创建时间';
comment on column base_store.update_by            is '更新者';
comment on column base_store.update_time          is '更新时间';

-- ----------------------------
-- 3、费用类型表
-- ----------------------------
create table if not exists base_expense_type
(
    expense_type_id int8             not null,
    parent_id       int8             default 0,
    ancestors       varchar(500)     default ''::varchar,
    type_name       varchar(100)     not null,
    type_code       varchar(50)      not null,
    status          char             default '0'::bpchar,
    order_num       int4             default 0,
    remark          varchar(500)     default null::varchar,
    del_flag        char             default '0'::bpchar,
    create_dept     int8,
    create_by       int8,
    create_time     timestamp,
    update_by       int8,
    update_time     timestamp,
    constraint "base_expense_type_pk" primary key (expense_type_id)
);

comment on table  base_expense_type                    is '费用类型表';
comment on column base_expense_type.expense_type_id    is '费用类型ID';
comment on column base_expense_type.parent_id          is '父级ID';
comment on column base_expense_type.ancestors          is '祖级列表';
comment on column base_expense_type.type_name          is '类型名称';
comment on column base_expense_type.type_code          is '类型编码';
comment on column base_expense_type.status             is '状态（0正常 1停用）';
comment on column base_expense_type.order_num          is '显示顺序';
comment on column base_expense_type.remark             is '备注';
comment on column base_expense_type.del_flag           is '删除标志（0代表存在 1代表删除）';
comment on column base_expense_type.create_dept        is '创建部门';
comment on column base_expense_type.create_by          is '创建者';
comment on column base_expense_type.create_time        is '创建时间';
comment on column base_expense_type.update_by          is '更新者';
comment on column base_expense_type.update_time        is '更新时间';

-- ----------------------------
-- 4、币种表
-- ----------------------------
create table if not exists base_currency
(
    currency_id     int8             not null,
    currency_code   varchar(10)      not null,
    currency_name   varchar(50)      not null,
    currency_symbol varchar(10)      default null::varchar,
    base_currency   char             default '0'::bpchar,
    status          char             default '0'::bpchar,
    order_num       int4             default 0,
    remark          varchar(500)     default null::varchar,
    del_flag        char             default '0'::bpchar,
    create_dept     int8,
    create_by       int8,
    create_time     timestamp,
    update_by       int8,
    update_time     timestamp,
    constraint "base_currency_pk" primary key (currency_id)
);

comment on table  base_currency                  is '币种表';
comment on column base_currency.currency_id      is '币种ID';
comment on column base_currency.currency_code    is '币种编码';
comment on column base_currency.currency_name    is '币种名称';
comment on column base_currency.currency_symbol  is '币种符号';
comment on column base_currency.base_currency    is '是否基准币种（0否 1是）';
comment on column base_currency.status           is '状态（0正常 1停用）';
comment on column base_currency.order_num        is '显示顺序';
comment on column base_currency.remark           is '备注';
comment on column base_currency.del_flag         is '删除标志（0代表存在 1代表删除）';
comment on column base_currency.create_dept      is '创建部门';
comment on column base_currency.create_by        is '创建者';
comment on column base_currency.create_time      is '创建时间';
comment on column base_currency.update_by        is '更新者';
comment on column base_currency.update_time      is '更新时间';

-- ----------------------------
-- 5、汇率表
-- ----------------------------
create table if not exists base_currency_rate
(
    rate_id               int8             not null,
    currency_id           int8             not null,
    exchange_rate         numeric(18,6)    not null,
    effective_start_date  date             not null,
    effective_end_date    date             not null,
    rate_source           varchar(30)      default null::varchar,
    status                char             default '0'::bpchar,
    order_num             int4             default 0,
    remark                varchar(500)     default null::varchar,
    del_flag              char             default '0'::bpchar,
    create_dept           int8,
    create_by             int8,
    create_time           timestamp,
    update_by             int8,
    update_time           timestamp,
    constraint "base_currency_rate_pk" primary key (rate_id)
);

comment on table  base_currency_rate                       is '汇率表';
comment on column base_currency_rate.rate_id               is '汇率ID';
comment on column base_currency_rate.currency_id           is '币种ID';
comment on column base_currency_rate.exchange_rate         is '汇率值';
comment on column base_currency_rate.effective_start_date  is '生效开始日期';
comment on column base_currency_rate.effective_end_date    is '生效结束日期';
comment on column base_currency_rate.rate_source           is '来源（MANUAL/API）';
comment on column base_currency_rate.status                is '状态（0正常 1停用）';
comment on column base_currency_rate.order_num             is '显示顺序';
comment on column base_currency_rate.remark                is '备注';
comment on column base_currency_rate.del_flag              is '删除标志（0代表存在 1代表删除）';
comment on column base_currency_rate.create_dept           is '创建部门';
comment on column base_currency_rate.create_by             is '创建者';
comment on column base_currency_rate.create_time           is '创建时间';
comment on column base_currency_rate.update_by             is '更新者';
comment on column base_currency_rate.update_time           is '更新时间';

-- ----------------------------
-- 6、银行账户表
-- ----------------------------
create table if not exists base_bank_account
(
    account_id     int8             not null,
    account_name   varchar(100)     not null,
    account_number varchar(50)      not null,
    bank_name      varchar(100)     not null,
    branch_name    varchar(100)     default null::varchar,
    currency_code  varchar(10)      not null,
    holder_name    varchar(100)     not null,
    status         char             default '0'::bpchar,
    order_num      int4             default 0,
    remark         varchar(500)     default null::varchar,
    del_flag       char             default '0'::bpchar,
    create_dept    int8,
    create_by      int8,
    create_time    timestamp,
    update_by      int8,
    update_time    timestamp,
    constraint "base_bank_account_pk" primary key (account_id)
);

comment on table  base_bank_account                  is '银行账户表';
comment on column base_bank_account.account_id       is '账户ID';
comment on column base_bank_account.account_name     is '账户名称';
comment on column base_bank_account.account_number   is '银行账号';
comment on column base_bank_account.bank_name        is '开户银行';
comment on column base_bank_account.branch_name      is '支行名称';
comment on column base_bank_account.currency_code    is '币种';
comment on column base_bank_account.holder_name      is '开户人/公司名称';
comment on column base_bank_account.status           is '状态（0正常 1停用）';
comment on column base_bank_account.order_num        is '显示顺序';
comment on column base_bank_account.remark           is '备注';
comment on column base_bank_account.del_flag         is '删除标志（0代表存在 1代表删除）';
comment on column base_bank_account.create_dept      is '创建部门';
comment on column base_bank_account.create_by        is '创建者';
comment on column base_bank_account.create_time      is '创建时间';
comment on column base_bank_account.update_by        is '更新者';
comment on column base_bank_account.update_time      is '更新时间';

-- ----------------------------
-- 字典数据：平台类型
-- ----------------------------
INSERT INTO sys_dict_type VALUES (1762000000000000001, '平台', 'base_platform', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '店铺平台类型');
INSERT INTO sys_dict_data VALUES (1762100000000000001, 0, '淘宝',     'TAOBAO',   'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '淘宝平台');
INSERT INTO sys_dict_data VALUES (1762100000000000002, 1, '京东',     'JD',       'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '京东平台');
INSERT INTO sys_dict_data VALUES (1762100000000000003, 2, '拼多多',   'PDD',      'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '拼多多平台');
INSERT INTO sys_dict_data VALUES (1762100000000000004, 3, '抖音',     'DOUYIN',   'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '抖音平台');
INSERT INTO sys_dict_data VALUES (1762100000000000005, 4, 'Shopee',   'SHOPEE',   'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, 'Shopee平台');
INSERT INTO sys_dict_data VALUES (1762100000000000006, 5, 'Lazada',   'LAZADA',   'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, 'Lazada平台');
INSERT INTO sys_dict_data VALUES (1762100000000000007, 6, 'Amazon',   'AMAZON',   'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, 'Amazon平台');
INSERT INTO sys_dict_data VALUES (1762100000000000008, 7, 'Shopify',  'SHOPIFY',  'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, 'Shopify平台');
INSERT INTO sys_dict_data VALUES (1762100000000000009, 8, '其他',     'OTHER',    'base_platform', '', 'default', 'N', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '其他平台');

-- ----------------------------
-- 菜单数据：基础资料
-- ----------------------------
INSERT INTO sys_menu VALUES (1761800000000000001, '基础资料', 0, 7, 'base', '', '', 'N', 'Y', 'M', '0', '0', '', 'documentation', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '基础资料菜单');

-- 店铺分组菜单
INSERT INTO sys_menu VALUES (1761800000000000010, '店铺分组', 1761800000000000001, 1, 'storeGroup', 'base/storeGroup/index', '', 'N', 'Y', 'C', '0', '0', 'base:storeGroup:list', 'tree-table', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '店铺分组菜单');
INSERT INTO sys_menu VALUES (1761800000000000011, '店铺分组查询', 1761800000000000010, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:storeGroup:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000012, '店铺分组新增', 1761800000000000010, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:storeGroup:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000013, '店铺分组修改', 1761800000000000010, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:storeGroup:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000014, '店铺分组删除', 1761800000000000010, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:storeGroup:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000015, '店铺分组导出', 1761800000000000010, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:storeGroup:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');

-- 店铺菜单
INSERT INTO sys_menu VALUES (1761800000000000020, '店铺', 1761800000000000001, 2, 'store', 'base/store/index', '', 'N', 'Y', 'C', '0', '0', 'base:store:list', 'guide', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '店铺菜单');
INSERT INTO sys_menu VALUES (1761800000000000021, '店铺查询', 1761800000000000020, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:store:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000022, '店铺新增', 1761800000000000020, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:store:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000023, '店铺修改', 1761800000000000020, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:store:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000024, '店铺删除', 1761800000000000020, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:store:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000025, '店铺导出', 1761800000000000020, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:store:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');

-- 费用类型菜单
INSERT INTO sys_menu VALUES (1761800000000000030, '费用类型', 1761800000000000001, 3, 'expenseType', 'base/expenseType/index', '', 'N', 'Y', 'C', '0', '0', 'base:expenseType:list', 'tree-table', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '费用类型菜单');
INSERT INTO sys_menu VALUES (1761800000000000031, '费用类型查询', 1761800000000000030, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:expenseType:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000032, '费用类型新增', 1761800000000000030, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:expenseType:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000033, '费用类型修改', 1761800000000000030, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:expenseType:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000034, '费用类型删除', 1761800000000000030, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:expenseType:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000035, '费用类型导出', 1761800000000000030, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:expenseType:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');

-- 币种菜单
INSERT INTO sys_menu VALUES (1761800000000000040, '币种', 1761800000000000001, 4, 'currency', 'base/currency/index', '', 'N', 'Y', 'C', '0', '0', 'base:currency:list', 'money', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '币种菜单');
INSERT INTO sys_menu VALUES (1761800000000000041, '币种查询', 1761800000000000040, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currency:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000042, '币种新增', 1761800000000000040, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currency:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000043, '币种修改', 1761800000000000040, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currency:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000044, '币种删除', 1761800000000000040, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currency:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000045, '币种导出', 1761800000000000040, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currency:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');

-- 汇率菜单
INSERT INTO sys_menu VALUES (1761800000000000050, '汇率', 1761800000000000001, 5, 'rate', 'base/currencyRate/index', '', 'N', 'Y', 'C', '0', '0', 'base:currencyRate:list', 'chart', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '汇率菜单');
INSERT INTO sys_menu VALUES (1761800000000000051, '汇率查询', 1761800000000000050, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currencyRate:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000052, '汇率新增', 1761800000000000050, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currencyRate:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000053, '汇率修改', 1761800000000000050, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currencyRate:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000054, '汇率删除', 1761800000000000050, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currencyRate:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000055, '汇率导出', 1761800000000000050, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:currencyRate:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');

-- 银行账户菜单
INSERT INTO sys_menu VALUES (1761800000000000060, '银行账户', 1761800000000000001, 6, 'bankAccount', 'base/bankAccount/index', '', 'N', 'Y', 'C', '0', '0', 'base:bankAccount:list', 'bank-card', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '银行账户菜单');
INSERT INTO sys_menu VALUES (1761800000000000061, '银行账户查询', 1761800000000000060, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:bankAccount:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000062, '银行账户新增', 1761800000000000060, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:bankAccount:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000063, '银行账户修改', 1761800000000000060, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:bankAccount:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000064, '银行账户删除', 1761800000000000060, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:bankAccount:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761800000000000065, '银行账户导出', 1761800000000000060, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'base:bankAccount:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
