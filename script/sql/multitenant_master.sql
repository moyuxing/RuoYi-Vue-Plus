-- 多数据库多租户 master 管理库表
-- 说明：
-- 1. master 只保存租户、域名、租户数据源、SnailAI 应用等全局管理信息。
-- 2. tenant_code 是对外传输、日志、token、缓存、任务参数使用的租户编码，创建后建议不允许修改。
-- 3. tenant_id 是 master 内部主键，用于表关联。

create table if not exists sys_tenant (
    tenant_id bigint primary key,
    tenant_code varchar(64) not null,
    tenant_name varchar(128) not null,
    domain varchar(255) not null,
    status varchar(32) not null default 'INITING',
    remark varchar(500),
    create_dept bigint,
    create_by bigint,
    create_time timestamp default current_timestamp,
    update_by bigint,
    update_time timestamp default current_timestamp
);

comment on table sys_tenant is '租户主表';
comment on column sys_tenant.tenant_id is '租户内部主键';
comment on column sys_tenant.tenant_code is '租户编码';
comment on column sys_tenant.tenant_name is '租户名称';
comment on column sys_tenant.domain is '租户唯一域名';
comment on column sys_tenant.status is '状态：INITING/ENABLED/DISABLED/FAILED';

create unique index if not exists uk_sys_tenant_code on sys_tenant (tenant_code);
create unique index if not exists uk_sys_tenant_domain on sys_tenant (domain);

create table if not exists sys_tenant_datasource (
    id bigint primary key,
    tenant_id bigint not null,
    tenant_code varchar(64) not null,
    ds_key varchar(128) not null,
    db_type varchar(32) not null default 'postgresql',
    driver_class_name varchar(255) not null,
    jdbc_url varchar(1000) not null,
    username varchar(128) not null,
    password_cipher varchar(500) not null,
    pool_min_idle integer default 0,
    pool_max_size integer default 5,
    lazy boolean default true,
    status varchar(32) not null default 'ENABLED',
    create_dept bigint,
    create_by bigint,
    create_time timestamp default current_timestamp,
    update_by bigint,
    update_time timestamp default current_timestamp
);

comment on table sys_tenant_datasource is '租户数据源配置';
comment on column sys_tenant_datasource.tenant_id is '租户内部主键';
comment on column sys_tenant_datasource.tenant_code is '租户编码';
comment on column sys_tenant_datasource.ds_key is 'dynamic-datasource 数据源 key';
comment on column sys_tenant_datasource.password_cipher is '数据库密码密文';

create unique index if not exists uk_sys_tenant_datasource_ds_key on sys_tenant_datasource (ds_key);
create index if not exists idx_sys_tenant_datasource_tenant_id on sys_tenant_datasource (tenant_id);
create index if not exists idx_sys_tenant_datasource_tenant_code on sys_tenant_datasource (tenant_code);

create table if not exists sys_tenant_snail_ai_app (
    id bigint primary key,
    tenant_id bigint not null,
    tenant_code varchar(64) not null,
    server_base_url varchar(500),
    grpc_host varchar(255),
    grpc_port integer,
    openapi_base_url varchar(500),
    app_id varchar(128) not null,
    app_token_cipher varchar(500) not null,
    template_app_id varchar(128),
    status varchar(32) not null default 'ENABLED',
    create_dept bigint,
    create_by bigint,
    create_time timestamp default current_timestamp,
    update_by bigint,
    update_time timestamp default current_timestamp
);

comment on table sys_tenant_snail_ai_app is '租户 SnailAI 应用配置';
comment on column sys_tenant_snail_ai_app.app_id is 'SnailAI 应用ID';
comment on column sys_tenant_snail_ai_app.app_token_cipher is 'SnailAI 应用 token 密文';

create unique index if not exists uk_sys_tenant_snail_ai_app_app_id on sys_tenant_snail_ai_app (app_id);
create index if not exists idx_sys_tenant_snail_ai_app_tenant_id on sys_tenant_snail_ai_app (tenant_id);

create table if not exists sys_tenant_mcp_credential (
    id bigint primary key,
    tenant_id bigint not null,
    tenant_code varchar(64) not null,
    snail_ai_app_id varchar(128) not null,
    mcp_client_id varchar(128) not null,
    secret_cipher varchar(500) not null,
    status varchar(32) not null default 'ENABLED',
    expire_time timestamp,
    create_dept bigint,
    create_by bigint,
    create_time timestamp default current_timestamp,
    update_by bigint,
    update_time timestamp default current_timestamp
);

comment on table sys_tenant_mcp_credential is '租户 MCP 调用凭证';
comment on column sys_tenant_mcp_credential.secret_cipher is 'MCP 签名密钥密文';

create unique index if not exists uk_sys_tenant_mcp_client on sys_tenant_mcp_credential (mcp_client_id);
create index if not exists idx_sys_tenant_mcp_app_id on sys_tenant_mcp_credential (snail_ai_app_id);
create index if not exists idx_sys_tenant_mcp_tenant_code on sys_tenant_mcp_credential (tenant_code);
create index if not exists idx_sys_tenant_mcp_tenant_id on sys_tenant_mcp_credential (tenant_id);

-- ----------------------------
-- master 管理端菜单与按钮权限
-- ----------------------------
insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type,
     visible, status, perms, icon, active_menu, ext, create_dept, create_by, create_time, update_by, update_time, remark)
values
    (1761400000000000124, '租户管理', 1761400000000000001, 10, 'tenant', 'system/tenant/index', '', 'N', 'Y', 'C',
     '0', '0', 'system:tenant:list', 'peoples', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '租户管理菜单')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    path = excluded.path,
    component = excluded.component,
    perms = excluded.perms,
    icon = excluded.icon,
    update_by = 1761100000000000001,
    update_time = now();

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type,
     visible, status, perms, icon, active_menu, ext, create_dept, create_by, create_time, update_by, update_time, remark)
values
    (1761400000000001066, '租户查询', 1761400000000000124, 1, '#', '', '', 'N', 'Y', 'F', '0', '0',
     'system:tenant:query', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, ''),
    (1761400000000001067, '租户新增', 1761400000000000124, 2, '#', '', '', 'N', 'Y', 'F', '0', '0',
     'system:tenant:add', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, ''),
    (1761400000000001068, '租户修改', 1761400000000000124, 3, '#', '', '', 'N', 'Y', 'F', '0', '0',
     'system:tenant:edit', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, ''),
    (1761400000000001069, '租户删除', 1761400000000000124, 4, '#', '', '', 'N', 'Y', 'F', '0', '0',
     'system:tenant:remove', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, ''),
    (1761400000000001070, '租户导出', 1761400000000000124, 5, '#', '', '', 'N', 'Y', 'F', '0', '0',
     'system:tenant:export', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '')
on conflict (menu_id) do update set
    menu_name = excluded.menu_name,
    parent_id = excluded.parent_id,
    order_num = excluded.order_num,
    perms = excluded.perms,
    update_by = 1761100000000000001,
    update_time = now();

insert into sys_role_menu (role_id, menu_id)
values
    (1761300000000000001, 1761400000000000124),
    (1761300000000000001, 1761400000000001066),
    (1761300000000000001, 1761400000000001067),
    (1761300000000000001, 1761400000000001068),
    (1761300000000000001, 1761400000000001069),
    (1761300000000000001, 1761400000000001070)
on conflict do nothing;
