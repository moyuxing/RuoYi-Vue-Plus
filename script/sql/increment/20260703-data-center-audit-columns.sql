-- 补齐数据中心元数据表的 BaseEntity 审计字段（PostgreSQL）
-- 已执行 20250701-data-center.sql 的环境可直接执行本脚本。

alter table if exists data_center_table_info
    add column if not exists create_dept int8,
    add column if not exists create_by int8,
    add column if not exists create_time timestamp default current_timestamp,
    add column if not exists update_by int8,
    add column if not exists update_time timestamp default current_timestamp;

comment on column data_center_table_info.create_dept is '创建部门';
comment on column data_center_table_info.create_by is '创建者';
comment on column data_center_table_info.create_time is '创建时间';
comment on column data_center_table_info.update_by is '更新者';
comment on column data_center_table_info.update_time is '更新时间';

alter table if exists data_center_field_info
    add column if not exists create_dept int8,
    add column if not exists create_by int8,
    add column if not exists create_time timestamp default current_timestamp,
    add column if not exists update_by int8,
    add column if not exists update_time timestamp default current_timestamp;

comment on column data_center_field_info.create_dept is '创建部门';
comment on column data_center_field_info.create_by is '创建者';
comment on column data_center_field_info.create_time is '创建时间';
comment on column data_center_field_info.update_by is '更新者';
comment on column data_center_field_info.update_time is '更新时间';

alter table if exists data_center_table_log
    add column if not exists create_dept int8,
    add column if not exists create_by int8,
    add column if not exists create_time timestamp default current_timestamp,
    add column if not exists update_by int8,
    add column if not exists update_time timestamp default current_timestamp;

comment on column data_center_table_log.create_dept is '创建部门';
comment on column data_center_table_log.create_by is '创建者';
comment on column data_center_table_log.create_time is '创建时间';
comment on column data_center_table_log.update_by is '更新者';
comment on column data_center_table_log.update_time is '更新时间';
