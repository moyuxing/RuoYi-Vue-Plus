-- ============================================
-- Business AI chat MVP (PostgreSQL)
-- ============================================

create table if not exists ai_business_conversation (
    id bigserial primary key,
    conversation_id varchar(64) not null,
    title varchar(200) default null,
    status varchar(30) default 'ACTIVE',
    last_message varchar(500) default null,
    snail_open_id varchar(64) default null,
    snail_agent_id int8 default null,
    snail_conversation_id varchar(64) default null,
    create_dept int8,
    create_by int8,
    create_time timestamp default current_timestamp,
    update_by int8,
    update_time timestamp default current_timestamp
);
alter table if exists ai_business_conversation
    add column if not exists snail_open_id varchar(64) default null,
    add column if not exists snail_agent_id int8 default null,
    add column if not exists snail_conversation_id varchar(64) default null;
comment on table ai_business_conversation is '业务AI会话';
comment on column ai_business_conversation.id is '主键';
comment on column ai_business_conversation.conversation_id is '会话业务ID';
comment on column ai_business_conversation.title is '会话标题';
comment on column ai_business_conversation.status is '状态';
comment on column ai_business_conversation.last_message is '最后消息';
comment on column ai_business_conversation.snail_open_id is 'SnailAI OpenAPI 用户ID';
comment on column ai_business_conversation.snail_agent_id is 'SnailAI 智能体ID';
comment on column ai_business_conversation.snail_conversation_id is 'SnailAI 会话ID';
create unique index if not exists idx_ai_business_conversation_cid on ai_business_conversation (conversation_id);
create index if not exists idx_ai_business_conversation_create_by on ai_business_conversation (create_by);
create index if not exists idx_ai_business_conversation_snail on ai_business_conversation (snail_conversation_id);

create table if not exists ai_business_message (
    id bigserial primary key,
    conversation_id varchar(64) not null,
    role varchar(20) not null,
    message_type varchar(30) not null,
    content text default null,
    attachment_id int8 default null,
    action_id int8 default null,
    metadata_json text default null,
    create_dept int8,
    create_by int8,
    create_time timestamp default current_timestamp,
    update_by int8,
    update_time timestamp default current_timestamp
);
comment on table ai_business_message is '业务AI会话消息';
comment on column ai_business_message.conversation_id is '会话业务ID';
comment on column ai_business_message.role is '消息角色：USER/ASSISTANT/SYSTEM';
comment on column ai_business_message.message_type is '消息类型：TEXT/FILE/ACTION';
comment on column ai_business_message.content is '消息正文';
comment on column ai_business_message.attachment_id is '关联附件ID';
comment on column ai_business_message.action_id is '关联动作ID';
comment on column ai_business_message.metadata_json is '消息元数据JSON';
create index if not exists idx_ai_business_message_cid on ai_business_message (conversation_id, create_time);
create index if not exists idx_ai_business_message_attachment on ai_business_message (attachment_id);

create table if not exists ai_business_attachment (
    id bigserial primary key,
    conversation_id varchar(64) not null,
    original_filename varchar(255) not null,
    content_type varchar(100) default null,
    file_size int8 default null,
    storage_path varchar(1000) not null,
    sheet_index integer default null,
    title_row_start integer default 1,
    data_row_start integer default 2,
    parse_status varchar(30) default null,
    field_schema_json text default null,
    suggested_table_name varchar(100) default null,
    suggested_table_display varchar(200) default null,
    table_id int8 default null,
    table_name varchar(100) default null,
    error_msg text default null,
    create_dept int8,
    create_by int8,
    create_time timestamp default current_timestamp,
    update_by int8,
    update_time timestamp default current_timestamp
);
comment on table ai_business_attachment is '业务AI会话附件';
comment on column ai_business_attachment.conversation_id is '会话业务ID';
comment on column ai_business_attachment.original_filename is '原始文件名';
comment on column ai_business_attachment.storage_path is '本地存储路径';
comment on column ai_business_attachment.field_schema_json is '解析字段JSON';
comment on column ai_business_attachment.table_id is '导入后的数据中心表ID';
create index if not exists idx_ai_business_attachment_cid on ai_business_attachment (conversation_id);
create index if not exists idx_ai_business_attachment_table_id on ai_business_attachment (table_id);

create table if not exists ai_business_action (
    id bigserial primary key,
    conversation_id varchar(64) not null,
    attachment_id int8 default null,
    action_type varchar(50) not null,
    status varchar(30) not null,
    request_json text default null,
    result_json text default null,
    table_id int8 default null,
    table_name varchar(100) default null,
    error_msg text default null,
    create_dept int8,
    create_by int8,
    create_time timestamp default current_timestamp,
    update_by int8,
    update_time timestamp default current_timestamp
);
comment on table ai_business_action is '业务AI会话执行动作';
comment on column ai_business_action.conversation_id is '会话业务ID';
comment on column ai_business_action.attachment_id is '附件ID';
comment on column ai_business_action.action_type is '动作类型';
comment on column ai_business_action.status is '执行状态';
comment on column ai_business_action.request_json is '请求JSON';
comment on column ai_business_action.result_json is '结果JSON';
create index if not exists idx_ai_business_action_cid on ai_business_action (conversation_id);
create index if not exists idx_ai_business_action_attachment on ai_business_action (attachment_id);

insert into sys_menu
select 1761970000000000001, '业务AI', 0, 11, 'businessAI', 'ai/businessChat/index', '', 'N', 'Y', 'C', '0', '0', 'ai:businessChat:view', 'message', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, '业务AI对话菜单'
where not exists (select 1 from sys_menu where menu_id = 1761970000000000001 or perms = 'ai:businessChat:view');

insert into sys_menu
select 1761970000000000002, '文件解析', 1761970000000000001, 1, '#', '', '', 'N', 'Y', 'F', '0', '0', 'ai:businessChat:upload', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, ''
where not exists (select 1 from sys_menu where menu_id = 1761970000000000002 or perms = 'ai:businessChat:upload');

insert into sys_menu
select 1761970000000000003, '建表导入', 1761970000000000001, 2, '#', '', '', 'N', 'Y', 'F', '0', '0', 'ai:businessChat:import', '#', '', '', 1761000000000000103, 1761100000000000001, now(), null, null, ''
where not exists (select 1 from sys_menu where menu_id = 1761970000000000003 or perms = 'ai:businessChat:import');
