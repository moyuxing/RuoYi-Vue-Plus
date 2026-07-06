-- ============================================
-- 报表看板首页 增量SQL（PostgreSQL）
-- ============================================

-- 1. 用户常用报表收藏表
create table report_user_favorite (
    id              bigserial       primary key,
    user_id         int8            not null,
    report_id       int8            not null,
    create_time     timestamp       default current_timestamp
);

comment on table  report_user_favorite                  is '用户报表收藏表';
comment on column report_user_favorite.id               is '主键';
comment on column report_user_favorite.user_id          is '用户ID';
comment on column report_user_favorite.report_id        is '报表定义ID';
comment on column report_user_favorite.create_time      is '创建时间';

create index idx_rpt_fav_user   on report_user_favorite (user_id);
create index idx_rpt_fav_report on report_user_favorite (report_id);
alter table  report_user_favorite add constraint uk_user_report unique (user_id, report_id);

-- 2. 报表看板首页菜单 (C)
-- 使用固定 Snowflake ID，parent_id 直接引用报表中心: 1761900000000000001
INSERT INTO sys_menu VALUES (1761900000000000002, '报表看板', 1761900000000000001, 0, 'dashboard', 'report/dashboard/index', '', 'N', 'Y', 'C', '0', '0', 'report:dashboard:query', 'dashboard', '', '', null, null, now(), null, null, '报表看板首页');

-- 3. 更新排序（让看板排在第一位）
UPDATE sys_menu SET order_num = 0 WHERE menu_id = 1761900000000000002;
UPDATE sys_menu SET order_num = 1 WHERE menu_id = 1761900000000000010;
UPDATE sys_menu SET order_num = 2 WHERE menu_id = 1761900000000000020;
