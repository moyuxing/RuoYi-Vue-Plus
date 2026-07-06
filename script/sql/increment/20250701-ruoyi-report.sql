-- ============================================
-- 报表中心板块初始化SQL（PostgreSQL）
-- ============================================

-- 1. 报表定义表
create table report_definition (
    id              int8            not null,
    name            varchar(200)    not null,
    description     text            default null,
    source_type     varchar(50)     not null,
    query_sql       text            not null,
    render_config   text            default '{}',
    param_schema    text            default '[]',
    conversation    text            default '[]',
    chart_type      varchar(50)     default 'TABLE',
    status          char            default '0'::bpchar,
    remark          varchar(500)    default null::varchar,
    create_dept     int8,
    create_by       int8,
    create_time     timestamp,
    update_by       int8,
    update_time     timestamp,
    constraint "report_definition_pk" primary key (id)
);

comment on table  report_definition                 is '报表定义表';
comment on column report_definition.id              is '主键';
comment on column report_definition.name            is '报表名称';
comment on column report_definition.description     is '报表描述';
comment on column report_definition.source_type     is '数据源类型（FINANCE/DATA_CENTER）';
comment on column report_definition.query_sql       is 'AI生成的查询SQL';
comment on column report_definition.render_config   is '渲染配置JSON（columns/chart/layout等）';
comment on column report_definition.param_schema    is '参数定义JSON（用户可调整的筛选条件）';
comment on column report_definition.conversation    is '对话历史JSON（用于AI继续迭代）';
comment on column report_definition.chart_type      is '图表类型（TABLE/BAR/LINE/PIE/MIXED）';
comment on column report_definition.status          is '状态（0正常 1停用）';
comment on column report_definition.remark          is '备注';
comment on column report_definition.create_dept     is '创建部门';
comment on column report_definition.create_by       is '创建者';
comment on column report_definition.create_time     is '创建时间';
comment on column report_definition.update_by       is '更新者';
comment on column report_definition.update_time     is '更新时间';

-- 2. 数据源元数据表
create table report_data_source (
    id              bigserial       primary key,
    table_name      varchar(100)    not null,
    table_alias     varchar(200)    not null,
    field_name      varchar(100)    not null,
    field_alias     varchar(200)    not null,
    field_type      varchar(50)     not null,
    is_dimension    boolean         default false,
    is_metric       boolean         default false,
    join_info       text            default null,
    sort_order      int4            default 0,
    create_time     timestamp       default current_timestamp,
    update_time     timestamp       default current_timestamp
);

comment on table  report_data_source                  is '数据源元数据表';
comment on column report_data_source.id               is '主键';
comment on column report_data_source.table_name       is '数据库表名';
comment on column report_data_source.table_alias      is '中文表名';
comment on column report_data_source.field_name       is '数据库字段名';
comment on column report_data_source.field_alias      is '中文字段名';
comment on column report_data_source.field_type       is '字段类型';
comment on column report_data_source.is_dimension     is '是否可作维度（分组字段）';
comment on column report_data_source.is_metric        is '是否可作指标（聚合字段）';
comment on column report_data_source.join_info        is '关联信息JSON（join_table/join_on等）';
comment on column report_data_source.sort_order       is '排序号';
comment on column report_data_source.create_time      is '创建时间';
comment on column report_data_source.update_time      is '更新时间';

create index idx_report_ds_table on report_data_source (table_name);

-- 3. 预置核心数据源元数据（财务明细表）
INSERT INTO report_data_source (table_name, table_alias, field_name, field_alias, field_type, is_dimension, is_metric, join_info) VALUES
('fin_expense_detail', '财务明细', 'detail_id',       '明细ID',     'BIGINT',  false, false, null),
('fin_expense_detail', '财务明细', 'expense_type_id',  '费用类型ID',  'BIGINT',  true,  false, '{"join_table":"base_expense_type","join_on":"expense_type_id","display_field":"type_name"}'),
('fin_expense_detail', '财务明细', 'occur_date',       '发生日期',    'DATE',    true,  false, null),
('fin_expense_detail', '财务明细', 'amount',           '金额（本币）', 'NUMERIC', false, true,  null),
('fin_expense_detail', '财务明细', 'currency_code',    '币种编码',    'VARCHAR', true,  false, null),
('fin_expense_detail', '财务明细', 'foreign_amount',   '外币金额',    'NUMERIC', false, true,  null),
('fin_expense_detail', '财务明细', 'store_id',         '店铺ID',     'BIGINT',  true,  false, '{"join_table":"base_store","join_on":"store_id","display_field":"store_name"}'),
('fin_expense_detail', '财务明细', 'source_table_id',  '源数据表ID',  'BIGINT',  true,  false, '{"join_table":"data_center_table_info","join_on":"id","display_field":"table_display"}'),
('fin_expense_detail', '财务明细', 'rule_id',          '解析规则ID',  'BIGINT',  true,  false, '{"join_table":"fin_parse_rule","join_on":"rule_id","display_field":"rule_name"}'),
('fin_expense_detail', '财务明细', 'remark',           '备注',       'VARCHAR', false, false, null);

-- 预置核心数据源元数据（基础资料表）
INSERT INTO report_data_source (table_name, table_alias, field_name, field_alias, field_type, is_dimension, is_metric, join_info) VALUES
('base_store',       '店铺',   'store_id',    '店铺ID',    'BIGINT',  true,  false, null),
('base_store',       '店铺',   'store_name',  '店铺名称',   'VARCHAR', true,  false, null),
('base_store',       '店铺',   'platform',    '平台',      'VARCHAR', true,  false, null),
('base_store',       '店铺',   'status',      '状态',      'CHAR',    true,  false, null),
('base_expense_type','费用类型','expense_type_id','费用类型ID','BIGINT', true,  false, null),
('base_expense_type','费用类型','type_name',   '费用类型名称','VARCHAR',true,  false, null),
('base_currency',    '币种',   'currency_id',  '币种ID',   'BIGINT',  true,  false, null),
('base_currency',    '币种',   'currency_code','币种编码',  'VARCHAR', true,  false, null),
('base_currency',    '币种',   'currency_name','币种名称',  'VARCHAR', true,  false, null);

-- ============================================
-- 菜单数据（report 权限）
-- 使用固定 Snowflake ID 范围: 1761900000000000000+
-- ============================================

-- 报表中心目录 (M)
INSERT INTO sys_menu VALUES (1761900000000000001, '报表中心', 0, 9, 'report', null, '', 'N', 'Y', 'M', '0', '0', null, 'chart', '', '', null, null, now(), null, null, '报表中心目录');

-- 报表管理 (C)
INSERT INTO sys_menu VALUES (1761900000000000010, '报表管理', 1761900000000000001, 1, 'definition', 'report/definition/index', '', 'N', 'Y', 'C', '0', '0', 'report:definition:list', 'list', '', '', null, null, now(), null, null, '报表管理菜单');

-- 报表管理按钮 (F)
INSERT INTO sys_menu VALUES (1761900000000000011, '报表查询', 1761900000000000010, 1, '', null, null, 'N', 'Y', 'F', '0', '0', 'report:definition:query', '#', '', '', null, null, now(), null, null, '报表查询按钮');
INSERT INTO sys_menu VALUES (1761900000000000012, '报表删除', 1761900000000000010, 2, '', null, null, 'N', 'Y', 'F', '0', '0', 'report:definition:remove', '#', '', '', null, null, now(), null, null, '报表删除按钮');
INSERT INTO sys_menu VALUES (1761900000000000013, '报表预览', 1761900000000000010, 3, '', null, null, 'N', 'Y', 'F', '0', '0', 'report:definition:preview', '#', '', '', null, null, now(), null, null, '报表预览按钮');

-- 数据源管理 (C)
INSERT INTO sys_menu VALUES (1761900000000000020, '数据源管理', 1761900000000000001, 2, 'dataSource', 'report/dataSource/index', '', 'N', 'Y', 'C', '0', '0', 'report:dataSource:list', 'tree-table', '', '', null, null, now(), null, null, '数据源管理菜单');
