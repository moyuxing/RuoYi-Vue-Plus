-- ============================================
-- 数据中心板块初始化SQL（PostgreSQL）
-- ============================================

-- 数据表元数据
create table data_center_table_info (
    id bigserial primary key,
    table_name varchar(100) not null,
    table_display varchar(100) default null,
    table_number varchar(100) default null,
    title_row_start integer default 1,
    data_row_start integer default 2,
    sheet_index integer default 0,
    dedup_strategy varchar(20) default 'NONE',
    data_process_type varchar(20) default null,
    data_handler varchar(100) default null,
    encoding varchar(20) default null,
    remark varchar(500) default null,
    create_dept int8,
    create_by int8,
    create_time timestamp default current_timestamp,
    update_by int8,
    update_time timestamp default current_timestamp
);
comment on table data_center_table_info is '数据表元数据';
comment on column data_center_table_info.id is '主键';
comment on column data_center_table_info.table_name is '数据库表名';
comment on column data_center_table_info.table_display is '显示名称';
comment on column data_center_table_info.table_number is '表唯一标识';
comment on column data_center_table_info.title_row_start is '标题行号';
comment on column data_center_table_info.data_row_start is '数据起始行号';
comment on column data_center_table_info.sheet_index is 'Sheet索引(-1表示全部)';
comment on column data_center_table_info.dedup_strategy is '去重策略(NONE/TIME_RANGE/UNIQUE_KEY)';
comment on column data_center_table_info.data_process_type is '数据处理方式(SKIP跳过/COVER覆盖)';
comment on column data_center_table_info.data_handler is '自定义数据处理器key';
comment on column data_center_table_info.encoding is '文件编码';
comment on column data_center_table_info.remark is '备注';
comment on column data_center_table_info.create_time is '创建时间';
comment on column data_center_table_info.update_time is '更新时间';
comment on column data_center_table_info.create_dept is '创建部门';
comment on column data_center_table_info.create_by is '创建者';
comment on column data_center_table_info.update_by is '更新者';
create unique index idx_data_center_table_info_name on data_center_table_info (table_name);
create index idx_data_center_table_info_number on data_center_table_info (table_number);

-- 字段元数据
create table data_center_field_info (
    id bigserial primary key,
    table_id bigint not null,
    field_name varchar(100) not null,
    field_display varchar(100) default null,
    data_type varchar(30) default 'STRING',
    cell_index integer default null,
    width integer default null,
    is_unique boolean default false,
    is_show boolean default true,
    is_not_null boolean default false,
    field_attribute varchar(30) default 'NORMAL',
    sys_identifier boolean default false,
    create_dept int8,
    create_by int8,
    create_time timestamp default current_timestamp,
    update_by int8,
    update_time timestamp default current_timestamp
);
comment on table data_center_field_info is '字段元数据';
comment on column data_center_field_info.id is '主键';
comment on column data_center_field_info.table_id is '关联表ID';
comment on column data_center_field_info.field_name is '字段名';
comment on column data_center_field_info.field_display is '显示名';
comment on column data_center_field_info.data_type is '数据类型';
comment on column data_center_field_info.cell_index is 'Excel列索引';
comment on column data_center_field_info.width is '字段宽度';
comment on column data_center_field_info.is_unique is '是否唯一键';
comment on column data_center_field_info.is_show is '列表展示';
comment on column data_center_field_info.is_not_null is '非空';
comment on column data_center_field_info.field_attribute is '字段属性(NORMAL/SITE_NAME/PERIOD)';
comment on column data_center_field_info.sys_identifier is '系统字段标识';
comment on column data_center_field_info.create_time is '创建时间';
comment on column data_center_field_info.create_dept is '创建部门';
comment on column data_center_field_info.create_by is '创建者';
comment on column data_center_field_info.update_by is '更新者';
comment on column data_center_field_info.update_time is '更新时间';
create index idx_data_center_field_info_table_id on data_center_field_info (table_id);

-- 导入日志
create table data_center_table_log (
    id bigserial primary key,
    table_id bigint not null,
    site_id bigint default null,
    file_name varchar(255) default null,
    oss_id bigint default null,
    sheet_index integer default null,
    data_size integer default 0,
    status smallint default 0,
    error_msg text default null,
    batch_no varchar(32) default null,
    upload_time timestamp default null,
    finish_time timestamp default null,
    create_dept int8,
    create_by int8,
    create_time timestamp default current_timestamp,
    update_by int8,
    update_time timestamp default current_timestamp
);
comment on table data_center_table_log is '数据中心导入日志';
comment on column data_center_table_log.id is '主键';
comment on column data_center_table_log.table_id is '关联表ID';
comment on column data_center_table_log.site_id is '店铺ID';
comment on column data_center_table_log.file_name is '文件名';
comment on column data_center_table_log.oss_id is '关联OSS文件';
comment on column data_center_table_log.sheet_index is 'Sheet索引';
comment on column data_center_table_log.data_size is '导入条数';
comment on column data_center_table_log.status is '状态(0失败/1成功)';
comment on column data_center_table_log.error_msg is '错误信息';
comment on column data_center_table_log.batch_no is '批次号';
comment on column data_center_table_log.upload_time is '上传时间';
comment on column data_center_table_log.finish_time is '完成时间';
comment on column data_center_table_log.create_time is '创建时间';
comment on column data_center_table_log.create_dept is '创建部门';
comment on column data_center_table_log.create_by is '创建者';
comment on column data_center_table_log.update_by is '更新者';
comment on column data_center_table_log.update_time is '更新时间';
create index idx_data_center_table_log_table_id on data_center_table_log (table_id);
create index idx_data_center_table_log_batch_no on data_center_table_log (batch_no);

-- ============================================
-- 菜单数据（dataCenter 权限）
-- ============================================
-- 使用固定 Snowflake ID 范围: 1761950000000000000+
INSERT INTO sys_menu VALUES (1761950000000000001, '数据中心', 0, 10, 'dataCenter', '', '', 'N', 'Y', 'M', '0', '0', '', 'table', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '数据中心目录');

-- 数据表管理
INSERT INTO sys_menu VALUES (1761950000000000010, '数据表管理', 1761950000000000001, 1, 'tableInfo', 'dataCenter/tableInfo/index', '', 'N', 'Y', 'C', '0', '0', 'dataCenter:tableInfo:list', 'tree-table', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '数据表管理菜单');
INSERT INTO sys_menu VALUES (1761950000000000011, '数据表查询', 1761950000000000010, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableInfo:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761950000000000012, '上传建表', 1761950000000000010, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableInfo:upload', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761950000000000013, '创建数据表', 1761950000000000010, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableInfo:create', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761950000000000014, '修改数据表', 1761950000000000010, 4, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableInfo:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761950000000000015, '删除数据表', 1761950000000000010, 5, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableInfo:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');

-- 数据查看
INSERT INTO sys_menu VALUES (1761950000000000020, '数据查看', 1761950000000000001, 2, 'tableData', 'dataCenter/tableData/index', '', 'N', 'Y', 'C', '1', '0', 'dataCenter:tableData:list', 'list', '/dataCenter/tableInfo', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '数据查看菜单');
INSERT INTO sys_menu VALUES (1761950000000000021, '数据导入', 1761950000000000020, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableData:import', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761950000000000022, '数据导出', 1761950000000000020, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableData:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761950000000000023, '数据删除', 1761950000000000020, 3, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableData:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');

-- 导入日志
INSERT INTO sys_menu VALUES (1761950000000000030, '导入日志', 1761950000000000001, 3, 'tableLog', 'dataCenter/tableLog/index', '', 'N', 'Y', 'C', '1', '0', 'dataCenter:tableLog:list', 'log', '/dataCenter/tableInfo', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '导入日志菜单');
INSERT INTO sys_menu VALUES (1761950000000000031, '日志删除', 1761950000000000030, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableLog:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
INSERT INTO sys_menu VALUES (1761950000000000032, '文件下载', 1761950000000000030, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'dataCenter:tableLog:download', '#', '', '', 1761000000000000103, 1761100000000000001, now(), NULL, NULL, '');
