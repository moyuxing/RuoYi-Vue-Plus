-- 修复数据中心字段元数据布尔列类型（PostgreSQL）
-- Java 实体为 Boolean，PostgreSQL 列需使用 boolean，不能使用 smallint。

do $$
begin
    if exists (
        select 1 from information_schema.columns
        where table_schema = 'public'
          and table_name = 'data_center_field_info'
          and column_name = 'is_unique'
          and data_type <> 'boolean'
    ) then
        alter table data_center_field_info alter column is_unique drop default;
        alter table data_center_field_info alter column is_unique type boolean using coalesce(is_unique, 0) <> 0;
    end if;
    alter table data_center_field_info alter column is_unique set default false;

    if exists (
        select 1 from information_schema.columns
        where table_schema = 'public'
          and table_name = 'data_center_field_info'
          and column_name = 'is_show'
          and data_type <> 'boolean'
    ) then
        alter table data_center_field_info alter column is_show drop default;
        alter table data_center_field_info alter column is_show type boolean using coalesce(is_show, 0) <> 0;
    end if;
    alter table data_center_field_info alter column is_show set default true;

    if exists (
        select 1 from information_schema.columns
        where table_schema = 'public'
          and table_name = 'data_center_field_info'
          and column_name = 'is_not_null'
          and data_type <> 'boolean'
    ) then
        alter table data_center_field_info alter column is_not_null drop default;
        alter table data_center_field_info alter column is_not_null type boolean using coalesce(is_not_null, 0) <> 0;
    end if;
    alter table data_center_field_info alter column is_not_null set default false;

    if exists (
        select 1 from information_schema.columns
        where table_schema = 'public'
          and table_name = 'data_center_field_info'
          and column_name = 'sys_identifier'
          and data_type <> 'boolean'
    ) then
        alter table data_center_field_info alter column sys_identifier drop default;
        alter table data_center_field_info alter column sys_identifier type boolean using coalesce(sys_identifier, 0) <> 0;
    end if;
    alter table data_center_field_info alter column sys_identifier set default false;
end $$;
