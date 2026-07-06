-- 修复报表中心 JSON 字符串列类型（PostgreSQL）
-- Java 实体使用 String，列使用 text，避免 MyBatis varchar 参数写入 jsonb 时报类型不匹配。

do $$
begin
    if exists (
        select 1 from information_schema.columns
        where table_schema = 'public'
          and table_name = 'report_definition'
          and column_name = 'render_config'
          and data_type <> 'text'
    ) then
        alter table report_definition alter column render_config drop default;
        alter table report_definition alter column render_config type text using render_config::text;
    end if;
    alter table report_definition alter column render_config set default '{}';

    if exists (
        select 1 from information_schema.columns
        where table_schema = 'public'
          and table_name = 'report_definition'
          and column_name = 'param_schema'
          and data_type <> 'text'
    ) then
        alter table report_definition alter column param_schema drop default;
        alter table report_definition alter column param_schema type text using param_schema::text;
    end if;
    alter table report_definition alter column param_schema set default '[]';

    if exists (
        select 1 from information_schema.columns
        where table_schema = 'public'
          and table_name = 'report_definition'
          and column_name = 'conversation'
          and data_type <> 'text'
    ) then
        alter table report_definition alter column conversation drop default;
        alter table report_definition alter column conversation type text using conversation::text;
    end if;
    alter table report_definition alter column conversation set default '[]';

    if exists (
        select 1 from information_schema.columns
        where table_schema = 'public'
          and table_name = 'report_data_source'
          and column_name = 'join_info'
          and data_type <> 'text'
    ) then
        alter table report_data_source alter column join_info drop default;
        alter table report_data_source alter column join_info type text using join_info::text;
    end if;
end $$;
