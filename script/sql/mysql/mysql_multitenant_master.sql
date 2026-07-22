-- RuoYiAI multi-tenant master initialization script (MySQL).
-- master saves tenant registry, tenant datasource, SnailAI app and MCP credential metadata.

SET NAMES utf8mb4;

create table if not exists sys_tenant (
    tenant_id bigint not null comment '租户内部主键',
    tenant_code varchar(64) not null comment '租户编码',
    tenant_name varchar(128) not null comment '租户名称',
    domain varchar(255) not null comment '租户唯一域名',
    status varchar(32) not null default 'INITING' comment '状态：INITING/ENABLED/DISABLED/FAILED',
    remark varchar(500) default null comment '备注',
    create_dept bigint default null comment '创建部门',
    create_by bigint default null comment '创建者',
    create_time datetime default current_timestamp comment '创建时间',
    update_by bigint default null comment '更新者',
    update_time datetime default current_timestamp on update current_timestamp comment '更新时间',
    primary key (tenant_id),
    unique key uk_sys_tenant_code (tenant_code),
    unique key uk_sys_tenant_domain (domain)
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci comment='租户主表';

create table if not exists sys_tenant_datasource (
    id bigint not null comment '主键',
    tenant_id bigint not null comment '租户内部主键',
    tenant_code varchar(64) not null comment '租户编码',
    ds_key varchar(128) not null comment 'dynamic-datasource 数据源 key',
    db_type varchar(32) not null default 'mysql' comment '数据库类型',
    driver_class_name varchar(255) not null comment 'JDBC 驱动',
    jdbc_url varchar(1000) not null comment 'JDBC URL',
    username varchar(128) not null comment '数据库用户名',
    password_cipher varchar(500) not null comment '数据库密码密文',
    pool_min_idle int default 0 comment '连接池最小空闲',
    pool_max_size int default 5 comment '连接池最大连接',
    lazy tinyint(1) default 1 comment '是否懒加载',
    status varchar(32) not null default 'ENABLED' comment '状态',
    create_dept bigint default null comment '创建部门',
    create_by bigint default null comment '创建者',
    create_time datetime default current_timestamp comment '创建时间',
    update_by bigint default null comment '更新者',
    update_time datetime default current_timestamp on update current_timestamp comment '更新时间',
    primary key (id),
    unique key uk_sys_tenant_datasource_ds_key (ds_key),
    key idx_sys_tenant_datasource_tenant_id (tenant_id),
    key idx_sys_tenant_datasource_tenant_code (tenant_code)
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci comment='租户数据源配置';

create table if not exists sys_tenant_snail_ai_app (
    id bigint not null comment '主键',
    tenant_id bigint not null comment '租户内部主键',
    tenant_code varchar(64) not null comment '租户编码',
    server_base_url varchar(500) default null comment 'SnailAI Server 地址',
    grpc_host varchar(255) default null comment 'gRPC 主机',
    grpc_port int default null comment 'gRPC 端口',
    openapi_base_url varchar(500) default null comment 'OpenAPI 地址',
    app_id varchar(128) not null comment 'SnailAI 应用ID',
    app_token_cipher varchar(500) not null comment 'SnailAI 应用 token 密文',
    template_app_id varchar(128) default null comment '模板应用ID',
    status varchar(32) not null default 'ENABLED' comment '状态',
    create_dept bigint default null comment '创建部门',
    create_by bigint default null comment '创建者',
    create_time datetime default current_timestamp comment '创建时间',
    update_by bigint default null comment '更新者',
    update_time datetime default current_timestamp on update current_timestamp comment '更新时间',
    primary key (id),
    unique key uk_sys_tenant_snail_ai_app_app_id (app_id),
    key idx_sys_tenant_snail_ai_app_tenant_id (tenant_id)
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci comment='租户 SnailAI 应用配置';

create table if not exists sys_tenant_mcp_credential (
    id bigint not null comment '主键',
    tenant_id bigint not null comment '租户内部主键',
    tenant_code varchar(64) not null comment '租户编码',
    snail_ai_app_id varchar(128) not null comment 'SnailAI 应用ID',
    mcp_client_id varchar(128) not null comment 'MCP client id',
    secret_cipher varchar(500) not null comment 'MCP 签名密钥密文',
    status varchar(32) not null default 'ENABLED' comment '状态',
    expire_time datetime default null comment '过期时间',
    create_dept bigint default null comment '创建部门',
    create_by bigint default null comment '创建者',
    create_time datetime default current_timestamp comment '创建时间',
    update_by bigint default null comment '更新者',
    update_time datetime default current_timestamp on update current_timestamp comment '更新时间',
    primary key (id),
    unique key uk_sys_tenant_mcp_client (mcp_client_id),
    key idx_sys_tenant_mcp_app_id (snail_ai_app_id),
    key idx_sys_tenant_mcp_tenant_code (tenant_code),
    key idx_sys_tenant_mcp_tenant_id (tenant_id)
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci comment='租户 MCP 调用凭证';

insert into sys_menu
    (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type,
     visible, status, perms, icon, active_menu, ext, create_dept, create_by, create_time, update_by, update_time, remark)
values
    (1761400000000000124, '租户管理', 1761400000000000001, 10, 'tenant', 'system/tenant/index', '', 'N', 'Y', 'C',
     '0', '0', 'system:tenant:list', 'peoples', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '租户管理菜单')
on duplicate key update
    menu_name = values(menu_name),
    parent_id = values(parent_id),
    order_num = values(order_num),
    path = values(path),
    component = values(component),
    perms = values(perms),
    icon = values(icon),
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
on duplicate key update
    menu_name = values(menu_name),
    parent_id = values(parent_id),
    order_num = values(order_num),
    perms = values(perms),
    update_by = 1761100000000000001,
    update_time = now();

insert ignore into sys_role_menu (role_id, menu_id)
values
    (1761300000000000001, 1761400000000000124),
    (1761300000000000001, 1761400000000001066),
    (1761300000000000001, 1761400000000001067),
    (1761300000000000001, 1761400000000001068),
    (1761300000000000001, 1761400000000001069),
    (1761300000000000001, 1761400000000001070);
