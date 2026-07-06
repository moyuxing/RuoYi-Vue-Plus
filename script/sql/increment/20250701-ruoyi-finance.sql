-- ============================================
-- 财务中心板块初始化SQL（PostgreSQL）
-- ============================================

-- 1. 费用解析规则表
create table fin_parse_rule (
    rule_id         int8            not null,
    rule_name       varchar(100)    not null,
    table_id        int8            not null,
    platform        varchar(30)     not null,
    handler_bean    varchar(100)    default null::varchar,
    status          char            default '0'::bpchar,
    order_num       int4            default 0,
    remark          varchar(500)    default null::varchar,
    create_dept     int8,
    create_by       int8,
    create_time     timestamp,
    update_by       int8,
    update_time     timestamp,
    constraint "fin_parse_rule_pk" primary key (rule_id)
);

comment on table  fin_parse_rule                 is '费用解析规则表';
comment on column fin_parse_rule.rule_id         is '规则ID';
comment on column fin_parse_rule.rule_name       is '规则名称';
comment on column fin_parse_rule.table_id        is '关联数据中心表（data_center_table_info.id）';
comment on column fin_parse_rule.platform        is '平台（字典 base_platform）';
comment on column fin_parse_rule.handler_bean   is '自定义处理器Bean名称（配置型为空）';
comment on column fin_parse_rule.status          is '状态（0正常 1停用）';
comment on column fin_parse_rule.order_num       is '显示顺序';
comment on column fin_parse_rule.remark          is '备注';
comment on column fin_parse_rule.create_dept     is '创建部门';
comment on column fin_parse_rule.create_by       is '创建者';
comment on column fin_parse_rule.create_time     is '创建时间';
comment on column fin_parse_rule.update_by       is '更新者';
comment on column fin_parse_rule.update_time     is '更新时间';

create index idx_fin_parse_rule_table_id on fin_parse_rule (table_id);

-- 2. 费用解析规则明细表
create table fin_parse_rule_detail (
    detail_id           int8            not null,
    rule_id             int8            not null,
    expense_type_id     int8            not null,
    date_field          varchar(100)    default null::varchar,
    date_expression     varchar(500)    default null::varchar,
    amount_expression   text            not null,
    currency_field      varchar(100)    default null::varchar,
    condition_json      text            default null,
    order_num           int4            default 0,
    create_time         timestamp       default current_timestamp,
    constraint "fin_parse_rule_detail_pk" primary key (detail_id)
);

comment on table  fin_parse_rule_detail                      is '费用解析规则明细表';
comment on column fin_parse_rule_detail.detail_id             is '明细ID';
comment on column fin_parse_rule_detail.rule_id              is '所属规则ID';
comment on column fin_parse_rule_detail.expense_type_id      is '目标费用类型（base_expense_type.expense_type_id）';
comment on column fin_parse_rule_detail.date_field           is '日期字段名（简单场景）';
comment on column fin_parse_rule_detail.date_expression      is '日期表达式（复杂场景，如字段拼接）';
comment on column fin_parse_rule_detail.amount_expression    is '金额表达式（支持 {字段名} 四则运算）';
comment on column fin_parse_rule_detail.currency_field       is '币种字段名（或常量如CNY）';
comment on column fin_parse_rule_detail.condition_json       is '条件表达式树（JSON，支持AND/OR嵌套）';
comment on column fin_parse_rule_detail.order_num            is '匹配优先级';
comment on column fin_parse_rule_detail.create_time          is '创建时间';

create index idx_fin_parse_rule_detail_rule_id on fin_parse_rule_detail (rule_id);

-- 3. 财务数据明细表
create table fin_expense_detail (
    detail_id           int8            not null,
    expense_type_id     int8            not null,
    occur_date          date            not null,
    amount              numeric(18,2)   not null,
    currency_code       varchar(10)     not null,
    foreign_amount      numeric(18,2)   default null,
    store_id            int8            default null,
    source_table_id     int8            not null,
    source_record_id    int8            not null,
    rule_id             int8            not null,
    remark              varchar(500)    default null::varchar,
    create_dept         int8,
    create_by           int8,
    create_time         timestamp,
    update_by           int8,
    update_time         timestamp,
    constraint "fin_expense_detail_pk" primary key (detail_id)
);

comment on table  fin_expense_detail                       is '财务数据明细表';
comment on column fin_expense_detail.detail_id             is '明细ID';
comment on column fin_expense_detail.expense_type_id       is '费用类型（base_expense_type.expense_type_id）';
comment on column fin_expense_detail.occur_date            is '发生日期';
comment on column fin_expense_detail.amount                is '金额（本币）';
comment on column fin_expense_detail.currency_code         is '币种编码';
comment on column fin_expense_detail.foreign_amount        is '外币金额';
comment on column fin_expense_detail.store_id              is '店铺ID（base_store.store_id）';
comment on column fin_expense_detail.source_table_id       is '源数据表（data_center_table_info.id）';
comment on column fin_expense_detail.source_record_id      is '源数据记录ID（动态表id）';
comment on column fin_expense_detail.rule_id               is '解析规则ID（fin_parse_rule.rule_id）';
comment on column fin_expense_detail.remark                is '备注';
comment on column fin_expense_detail.create_dept           is '创建部门';
comment on column fin_expense_detail.create_by             is '创建者';
comment on column fin_expense_detail.create_time           is '创建时间';
comment on column fin_expense_detail.update_by             is '更新者';
comment on column fin_expense_detail.update_time           is '更新时间';

create index idx_fin_expense_detail_type      on fin_expense_detail (expense_type_id);
create index idx_fin_expense_detail_date      on fin_expense_detail (occur_date);
create index idx_fin_expense_detail_source    on fin_expense_detail (source_table_id, source_record_id);
create index idx_fin_expense_detail_rule      on fin_expense_detail (rule_id);
create index idx_fin_expense_detail_store     on fin_expense_detail (store_id);

-- ============================================
-- 菜单数据（finance 权限）
-- ============================================
-- 财务中心目录
-- 使用固定 Snowflake ID 范围: 1761960000000000000+
INSERT INTO sys_menu VALUES (1761960000000000001, '财务中心', 0, 8, 'finance', '', '', 'N', 'Y', 'M', '0', '0', '', 'money', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '财务中心目录');

-- 解析规则管理
INSERT INTO sys_menu VALUES (1761960000000000010, '解析规则', 1761960000000000001, 1, 'parseRule', 'finance/parseRule/index', '', 'N', 'Y', 'C', '0', '0', 'finance:parseRule:list', 'list', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '解析规则菜单');

-- 执行解析按钮
INSERT INTO sys_menu VALUES (1761960000000000011, '执行解析', 1761960000000000010, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'finance:parseRule:execute', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '执行解析按钮');
INSERT INTO sys_menu VALUES (1761960000000000012, '解析规则新增', 1761960000000000010, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'finance:parseRule:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '解析规则新增按钮');
INSERT INTO sys_menu VALUES (1761960000000000013, '解析规则修改', 1761960000000000010, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'finance:parseRule:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '解析规则修改按钮');
INSERT INTO sys_menu VALUES (1761960000000000014, '解析规则删除', 1761960000000000010, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'finance:parseRule:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '解析规则删除按钮');
INSERT INTO sys_menu VALUES (1761960000000000015, '解析规则查询', 1761960000000000010, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'finance:parseRule:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '解析规则查询按钮');

-- 财务明细管理
INSERT INTO sys_menu VALUES (1761960000000000020, '财务明细', 1761960000000000001, 2, 'expenseDetail', 'finance/expenseDetail/index', '', 'N', 'Y', 'C', '0', '0', 'finance:expenseDetail:list', 'money', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '财务明细菜单');
INSERT INTO sys_menu VALUES (1761960000000000021, '财务明细查询', 1761960000000000020, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'finance:expenseDetail:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '财务明细查询按钮');
INSERT INTO sys_menu VALUES (1761960000000000022, '财务明细导出', 1761960000000000020, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'finance:expenseDetail:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '财务明细导出按钮');
