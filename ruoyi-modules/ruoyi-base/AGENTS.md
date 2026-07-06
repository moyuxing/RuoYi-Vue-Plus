# AGENTS.md — ruoyi-base 开发规范

> **用途**：AI Agent 和开发者在维护、扩展本模块时必须遵守的编码规范。
> **配套文档**：本模块的完整数据表设计、字段说明、接口清单见 [MODULE.md](./MODULE.md)。

---

## 1. 架构分层

> **数据库**：本模块使用 **PostgreSQL**，所有 SQL 脚本必须兼容 PostgreSQL 语法。
> **跨数据库兼容**：Java 代码中 `DataBaseHelper.findInSet()` 已自动处理 PostgreSQL（strpos）/ MySQL（find_in_set）/ Oracle（instr）差异，无需手动适配。

```
controller/     → @RestController, 仅做参数校验、权限、调用 Service
service/        → 接口定义（IBaseXxxService）
service/impl/   → 业务逻辑实现（BaseXxxServiceImpl）
domain/         → 实体类（Entity, extends BaseEntity）
domain/bo/      → 入参对象（BO, @AutoMapper → Entity, Jakarta Validation）
domain/vo/      → 出参对象（VO, @AutoMapper → Entity, @ExcelProperty）
mapper/         → MyBatis Mapper 接口（extends BaseMapperPlus<Entity, Vo>）
```

**严格单向依赖**：Controller → Service → Mapper → Entity。不可反向引用。

---

## 2. 新增模块文件清单

新增一个数据表时，必须创建以下 **8 个文件**：

| # | 文件 | 职责 |
|---|------|------|
| 1 | `domain/XxxEntity.java` | 实体，`@TableName`，extends `BaseEntity` |
| 2 | `domain/bo/XxxBo.java` | 入参，`@AutoMapper(target = Entity)`，Jakarta Validation |
| 3 | `domain/vo/XxxVo.java` | 出参，`@AutoMapper(target = Entity)`，`@ExcelProperty` |
| 4 | `mapper/XxxMapper.java` | Mapper 接口，extends `BaseMapperPlus<Entity, Vo>` |
| 5 | `mapper/base/XxxMapper.xml` | 空 Mapper XML（仅声明 namespace） |
| 6 | `service/IXxxService.java` | Service 接口 |
| 7 | `service/impl/XxxServiceImpl.java` | Service 实现 |
| 8 | `controller/XxxController.java` | REST 控制器 |

**额外**：SQL 建表语句、字典数据、菜单数据追加到 `script/sql/ruoyi-base/ruoyi-base_20250701.sql`。

---

## 3. 平表模块（标准 CRUD）模式

适用于：店铺、币种、汇率、银行账户。

### 3.1 Entity

```java
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_xxx")
public class BaseXxx extends BaseEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "xxx_id")
    private Long xxxId;
    // ... 业务字段 ...
    @TableLogic
    private String delFlag;
}
```

关键约束：
- 主键必须用 `@TableId` 标注
- 必须包含 `@TableLogic private String delFlag`
- 继承 `BaseEntity` 自动获得 `createTime/updateBy` 等审计字段

### 3.2 BO（入参）

```java
@Data
@AutoMapper(target = BaseXxx.class, reverseConvertGenerate = false)
public class BaseXxxBo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "ID不能为空", groups = {EditGroup.class})
    private Long xxxId;

    @NotBlank(message = "名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 100, message = "名称长度不能超过{max}个字符")
    private String xxxName;

    // ... 其他字段 ...

    private Map<String, Object> params = new HashMap<>();
}
```

关键约束：
- `@AutoMapper` 的 `target` 指向 Entity，`reverseConvertGenerate = false`
- 主键字段编辑时必须校验：`@NotNull(groups = EditGroup.class)`
- 必填字段：`@NotBlank(groups = {AddGroup.class, EditGroup.class})`
- 字符串长度：`@Size(min = 0, max = N)`
- 必须包含 `params` 字段

### 3.3 VO（出参）

```java
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = BaseXxx.class)
public class BaseXxxVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "ID")
    private Long xxxId;

    @ExcelProperty(value = "名称")
    private String xxxName;

    // 字典字段导出：
    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    private String status;

    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;
}
```

关键约束：
- 必须加 `@ExcelIgnoreUnannotated`（只有显式标注 `@ExcelProperty` 的字段才导出）
- 状态字段对接 `sys_normal_disable` 字典
- 不要包含 `delFlag`、`params` 等内部字段

### 3.4 Mapper

```java
public interface BaseXxxMapper extends BaseMapperPlus<BaseXxx, BaseXxxVo> {
}
```

配合空 XML：
```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="org.dromara.base.mapper.BaseXxxMapper">
</mapper>
```

### 3.5 Service 接口

```java
public interface IBaseXxxService {
    BaseXxxVo queryById(Long xxxId);
    PageResult<BaseXxxVo> queryPageList(BaseXxxBo bo, PageQuery pageQuery);
    List<BaseXxxVo> queryList(BaseXxxBo bo);
    Boolean insertByBo(BaseXxxBo bo);
    Boolean updateByBo(BaseXxxBo bo);
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
```

### 3.6 ServiceImpl

```java
@RequiredArgsConstructor
@Service
public class BaseXxxServiceImpl implements IBaseXxxService {

    private final BaseXxxMapper baseXxxMapper;

    @Override
    public BaseXxxVo queryById(Long xxxId) {
        return baseXxxMapper.selectVoById(xxxId);
    }

    @Override
    public PageResult<BaseXxxVo> queryPageList(BaseXxxBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<BaseXxx> lqw = buildQueryWrapper(bo);
        Page<BaseXxxVo> page = baseXxxMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<BaseXxxVo> queryList(BaseXxxBo bo) {
        return baseXxxMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<BaseXxx> buildQueryWrapper(BaseXxxBo bo) {
        return Wrappers.<BaseXxx>lambdaQuery()
            .like(StringUtils.isNotBlank(bo.getXxxName()), BaseXxx::getXxxName, bo.getXxxName())
            .eq(StringUtils.isNotBlank(bo.getStatus()), BaseXxx::getStatus, bo.getStatus())
            .orderByAsc(BaseXxx::getOrderNum, BaseXxx::getXxxId);
    }

    @Override
    public Boolean insertByBo(BaseXxxBo bo) {
        BaseXxx add = MapstructUtils.convert(bo, BaseXxx.class);
        boolean flag = baseXxxMapper.insert(add) > 0;
        if (flag) { bo.setXxxId(add.getXxxId()); }
        return flag;
    }

    @Override
    public Boolean updateByBo(BaseXxxBo bo) {
        BaseXxx update = MapstructUtils.convert(bo, BaseXxx.class);
        return baseXxxMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) { /* TODO 业务校验 */ }
        return baseXxxMapper.deleteByIds(ids) > 0;
    }
}
```

关键约束：
- QueryWrapper 中用 `StringUtils.isNotBlank()` 做空值守卫
- 查询条件：精确匹配用 `.eq()`，模糊匹配用 `.like()`
- `MapstructUtils.convert(bo, Entity.class)` 做 BO→Entity 转换
- `selectVoById/selectVoPage/selectVoList` 自动处理 Entity→VO 转换
- 排序推荐 `orderByAsc(OrderNum, Id)`

### 3.7 Controller

```java
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/base/xxx")
public class BaseXxxController extends BaseController {

    private final IBaseXxxService baseXxxService;

    @SaCheckPermission("base:xxx:list")
    @GetMapping("/list")
    public R<PageResult<BaseXxxVo>> list(BaseXxxBo bo, PageQuery pageQuery) { ... }

    @SaCheckPermission("base:xxx:export")
    @Log(title = "XX", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BaseXxxBo bo, HttpServletResponse response) { ... }

    @SaCheckPermission("base:xxx:query")
    @GetMapping("/{xxxId}")
    public R<BaseXxxVo> getInfo(@NotNull @PathVariable("xxxId") Long xxxId) { ... }

    @SaCheckPermission("base:xxx:add")
    @Log(title = "XX", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BaseXxxBo bo) { ... }

    @SaCheckPermission("base:xxx:edit")
    @Log(title = "XX", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BaseXxxBo bo) { ... }

    @SaCheckPermission("base:xxx:remove")
    @Log(title = "XX", businessType = BusinessType.DELETE)
    @DeleteMapping("/{xxxIds}")
    public R<Void> remove(@NotEmpty @PathVariable Long[] xxxIds) { ... }
}
```

关键约束：
- 类级 `@Validated` + 方法级 `@Validated(AddGroup.class/EditGroup.class)` 实现分组校验
- 新增接口必须加 `@RepeatSubmit` 防重复提交
- 每个接口必须有 `@SaCheckPermission`，权限格式 `base:{module}:{action}`
- 每个写操作必须有 `@Log(title = "模块名", businessType = ...)`
- GET 入参不加 `@RequestBody`；POST/PUT 入参加 `@RequestBody`
- 删除路径变量 `{xxxIds}` 支持逗号分隔的批量 ID

---

## 4. 树形模块模式

适用于：店铺分组、费用类型。

在平表模式基础上增加以下特性：

### 4.1 Entity 额外字段

```java
private Long parentId;               // 父节点ID
private String ancestors;            // 祖级列表（逗号分隔）
@TableField(exist = false)
private List<BaseXxx> children = new ArrayList<>();  // 子节点（非DB字段）
```

### 4.2 Service 接口额外方法

```java
List<Tree<Long>> selectTreeList(BaseXxxBo bo);    // 构建树形数据
boolean hasChildByXxxId(Long xxxId);               // 是否存在子节点
boolean checkXxxNameUnique(BaseXxxBo bo);           // 名称唯一性校验
```

### 4.3 insertByBo 树形逻辑

```java
@Override
public Boolean insertByBo(BaseXxxBo bo) {
    BaseXxx add = MapstructUtils.convert(bo, BaseXxx.class);
    if (bo.getParentId() != null && bo.getParentId() != 0) {
        BaseXxx parent = baseXxxMapper.selectById(bo.getParentId());
        if (ObjectUtil.isNull(parent)) {
            throw new ServiceException("父节点不存在");
        }
        if (!SystemConstants.NORMAL.equals(parent.getStatus())) {
            throw new ServiceException("父节点已停用，不允许新增");
        }
        add.setAncestors(parent.getAncestors() + StringUtils.SEPARATOR + bo.getParentId());
    } else {
        add.setAncestors("0");
    }
    return baseXxxMapper.insert(add) > 0;
}
```

### 4.4 updateByBo 树形逻辑（含级联更新子节点）

```java
@Override
@Transactional(rollbackFor = Exception.class)
public Boolean updateByBo(BaseXxxBo bo) {
    BaseXxx update = MapstructUtils.convert(bo, BaseXxx.class);
    BaseXxx old = baseXxxMapper.selectById(update.getXxxId());
    if (ObjectUtil.isNull(old)) {
        throw new ServiceException("节点不存在，无法修改");
    }
    if (!old.getParentId().equals(update.getParentId())) {
        // 父节点变更 → 重新计算 ancestors → 级联更新子节点
        BaseXxx newParent = baseXxxMapper.selectById(update.getParentId());
        if (ObjectUtil.isNotNull(newParent)) {
            String newAncestors = newParent.getAncestors() + StringUtils.SEPARATOR + newParent.getXxxId();
            String oldAncestors = old.getAncestors();
            update.setAncestors(newAncestors);
            updateChildren(update.getXxxId(), newAncestors, oldAncestors);
        }
    } else {
        update.setAncestors(old.getAncestors());
    }
    return baseXxxMapper.updateById(update) > 0;
}

private void updateChildren(Long id, String newAncestors, String oldAncestors) {
    List<BaseXxx> children = baseXxxMapper.lambda()
        .findInSet(id, BaseXxx::getAncestors)
        .list();
    for (BaseXxx child : children) {
        child.setAncestors(StringUtils.replaceOnce(child.getAncestors(), oldAncestors, newAncestors));
    }
    if (CollUtil.isNotEmpty(children)) {
        baseXxxMapper.updateBatchById(children);
    }
}
```

关键约束：
- **必须加 `@Transactional`**：父子节点的 ancestors 更新必须在同一事务
- 使用 `findInSet` 查询所有间接子节点（`FIND_IN_SET` SQL 函数）
- 使用 `StringUtils.replaceOnce` 替换子节点 ancestors 中的旧前缀

### 4.5 buildTreeSelect（前端下拉树）

```java
private List<Tree<Long>> buildTreeSelect(List<BaseXxxVo> list) {
    if (CollUtil.isEmpty(list)) {
        return CollUtil.newArrayList();
    }
    return TreeBuildUtils.buildMultiRoot(
        list,
        BaseXxxVo::getXxxId,
        BaseXxxVo::getParentId,
        (node, treeNode) -> treeNode
            .setId(node.getXxxId())
            .setParentId(node.getParentId())
            .setName(node.getXxxName())
            .setWeight(node.getOrderNum())
            .putExtra("disabled", SystemConstants.DISABLE.equals(node.getStatus()))
    );
}
```

### 4.6 Controller 额外端点

```java
@SaCheckPermission("base:xxx:list")
@GetMapping("/tree")
public R<List<Tree<Long>>> tree(BaseXxxBo bo) {
    return R.ok(baseXxxService.selectTreeList(bo));
}
```

### 4.7 deleteWithValidByIds

```java
@Override
public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
    if (isValid) {
        for (Long id : ids) {
            if (hasChildByXxxId(id)) {
                throw new ServiceException("存在子节点，不允许删除");
            }
        }
    }
    return baseXxxMapper.deleteByIds(ids) > 0;
}
```

---

## 5. 命名规范

| 元素 | 规范 | 示例 |
|------|------|------|
| 表名 | 小写 + 下划线，`base_` 前缀 | `base_store`, `base_currency_rate` |
| Entity 类 | PascalCase，去掉下划线 | `BaseStore`, `BaseCurrencyRate` |
| BO 类 | Entity + `Bo` 后缀 | `BaseStoreBo` |
| VO 类 | Entity + `Vo` 后缀 | `BaseStoreVo` |
| Mapper | Entity + `Mapper` 后缀 | `BaseStoreMapper` |
| Service 接口 | `I` + Entity + `Service` | `IBaseStoreService` |
| ServiceImpl | Entity + `ServiceImpl` | `BaseStoreServiceImpl` |
| Controller | Entity + `Controller` | `BaseStoreController` |
| 主键字段 | `表名简写_id` | `store_id`, `currency_id`, `rate_id` |
| 权限前缀 | `base:{模块名}:{操作}` | `base:store:list`, `base:currency:add` |
| 请求路径 | `/base/{模块名}` | `/base/store`, `/base/currencyRate` |
| 前端 API 目录 | `api/base/{模块名}/` | `api/base/store/` |
| 前端 View 目录 | `views/base/{模块名}/` | `views/base/store/` |

店铺相关字段特殊规范：**平台相关字段统一添加 `store_` 前缀**（如 `store_platform_name`、`store_account`）。

---

## 6. Validation 规范

| 场景 | 注解 | 分组 |
|------|------|------|
| 主键（仅编辑时） | `@NotNull` | `EditGroup.class` |
| 必填字符串 | `@NotBlank` | `{AddGroup.class, EditGroup.class}` |
| 必填数字 | `@NotNull` | `{AddGroup.class, EditGroup.class}` |
| 字符串长度 | `@Size(min=0, max=N)` | 不加分组（全局生效） |

Controller 中的对应：
- 新增：`@Validated(AddGroup.class)`
- 编辑：`@Validated(EditGroup.class)`

---

## 7. 通用约束

1. **不要手写 SQL**：使用 MyBatis-Plus LambdaWrapper，仅复杂查询才写 Mapper XML
2. **不要直接返回 Entity**：全部通过 VO 返回
3. **不暴露 delFlag**：VO 中不要包含 `delFlag` 字段
4. **状态值统一**：`0`=正常/启用，`1`=停用/禁用（对接 `sys_normal_disable` 字典）
5. **平台字段用字典**：`platform` 字段不硬编码，通过 `base_platform` 字典管理
6. **幂等性**：写操作必须加 `@RepeatSubmit`
7. **日志完整性**：每个 Controller 方法加 `@Log`，title 用中文模块名
8. **import**：统一使用 `org.dromara.common.core.utils.StringUtils`（不要用 Apache Commons）
9. **分页**：一律用 `PageQuery.build()` + `selectVoPage()` + `PageResult.build()`
10. **SQL 脚本**：使用 PostgreSQL 语法（见 §7.1），不要写 MySQL 特定语法

### 7.1 PostgreSQL SQL 脚本编写规范

SQL 增量脚本统一存放在 `script/sql/increment/` 目录下，命名格式：`{YYYYMMDD}-{功能描述}.sql`。

示例：`20250701-ruoyi-base.sql`

| MySQL 写法（禁止） | PostgreSQL 正确写法 |
|---|---|
| `bigint(20)` | `int8` |
| `int(4)` | `int4` |
| `datetime` | `timestamp` |
| `char(1)` | `char` |
| `decimal(18,6)` | `numeric(18,6)` |
| `comment '...'`（内联） | 独立的 `comment on table/column ... is '...'` 语句 |
| `engine = innodb` | 删除（PostgreSQL 无此语法） |
| `primary key (id)`（行内） | `constraint "pk_xxx" primary key (id)`（独立约束） |
| `sysdate()` | `now()` |
| `default '0'`（char 类型） | `default '0'::bpchar` |
| `default ''`（varchar 类型） | `default ''::varchar` |
| `default null`（varchar 类型） | `default null::varchar` |

示例：

```sql
create table if not exists base_xxx
(
    xxx_id    int8          not null,
    xxx_name  varchar(100)  not null,
    status    char          default '0'::bpchar,
    order_num int4          default 0,
    remark    varchar(500)  default null::varchar,
    del_flag  char          default '0'::bpchar,
    create_time timestamp,
    constraint "base_xxx_pk" primary key (xxx_id)
);

comment on table  base_xxx            is 'XX表';
comment on column base_xxx.xxx_id     is '主键ID';
comment on column base_xxx.status     is '状态（0正常 1停用）';
```

INSERT 语句使用 `now()` 代替时间戳，不使用列名列表（与项目现有 INSERT 风格一致）。

---

## 8. 前端规范

### 8.1 新增页面文件清单

每个模块需要：
- `src/api/base/{module}/types.ts` — VO / Form / Query 类型定义
- `src/api/base/{module}/index.ts` — API 请求函数
- `src/views/base/{module}/index.vue` — 页面组件

### 8.2 平表页面模板

参考 [BaseCurrency](file://src/views/base/currency/index.vue)（最简平表页面）。

关键要素：
- 搜索区用 `useSearchToggle()` + `useSearchReset()`
- 表格选择用 `useTableSelection<VO>(item => item.xxxId)`
- 对话框用 `useFormDialog()`
- 字典用 `useDict('dictType1', 'dictType2')`
- 状态列用 `<dict-tag :options="sys_normal_disable" :value="scope.row.status" />`
- 导出用 `requestDownload('base/module/export', {...queryParams}, 'filename.xlsx')`
- 权限按钮用 `v-hasPermi="['base:module:action']"`

### 8.3 树形页面模板

参考 [BaseStoreGroup](file://src/views/base/storeGroup/index.vue)。

额外要点：
- 表格加 `row-key="xxxId"` + `tree-props="{ children: 'children' }"`
- 使用 `useTreeTableExpand` 实现展开/折叠
- 对话框用 `useDialogState`（非 `useFormDialog`）
- 数据通过 `handleTree(res.data, 'xxxId')` 构建树
- 上级选择用 `<el-tree-select>` 组件
- `reset()` 函数手动实现（`form = {...initFormData}; formRef.resetFields()`）

### 8.4 路由

**无需手动注册路由**。后端 `sys_menu` 表的 `component` 字段指向 Vue 页面路径（如 `base/currency/index`），前端 `permission.ts` 自动加载。

---

## 9. 文档维护要求

### 9.1 MODULE.md

[./MODULE.md](./MODULE.md) 是模块**唯一权威文档**。以下变更**必须**同步更新：

- 新增数据表 → 在 MODULE.md §2 补充表结构
- 字段变更（增/删/改） → 更新对应表字段表格
- 新增字典数据 → 在 MODULE.md §3 补充
- 新增/修改 API → 在 MODULE.md §5 更新
- 在 MODULE.md §8（变更记录）追加一条带日期的记录

### 9.2 本文件（AGENTS.md）

以下情况需要更新本文件：
- 发现新的通用模式或反模式
- 框架升级导致 API 变化
- 新增模块类型（如主子表、多对多等）

---

## 10. 常见错误

| 错误 | 正确做法 |
|------|----------|
| BO 忘记加 `reverseConvertGenerate = false` | `@AutoMapper(target = Xxx.class, reverseConvertGenerate = false)` |
| VO 忘记加 `@ExcelIgnoreUnannotated` | 导出 Excel 时会包含所有字段 |
| Controller GET 方法给参数加 `@RequestBody` | GET 请求不能有 Body，参数直接接收 |
| 树形 updateByBo 忘记 `@Transactional` | 父节点变更时子节点 ancestors 更新失败 |
| 使用 Apache `StringUtils` | 必须用 `org.dromara.common.core.utils.StringUtils` |
| Controller 类忘记 `@Validated` | 方法级 `@Validated(AddGroup.class)` 不生效 |
| Mapper XML namespace 写错 | namespace 必须与 Mapper 接口全限定名一致 |
| 权限字符串前缀不对 | 统一 `base:{module}:{action}`，如 `base:store:list` |
| 前端忘记 `v-hasPermi` | 无权限用户仍能看到按钮（虽然后端会拦截） |
| SQL 使用 MySQL 类型 `bigint(20)` | PostgreSQL 用 `int8`，不要带显示宽度 |
| SQL 使用 `datetime` | PostgreSQL 用 `timestamp` |
| SQL 使用 `sysdate()` | PostgreSQL 用 `now()` |
| SQL 内联 `comment '...'` | PostgreSQL 用独立的 `comment on column ... is '...'` |
| SQL 默认值不加类型转换 | char 字段默认值加 `::bpchar`，varchar 加 `::varchar` |
