package org.dromara.dataCenter.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.TableInfo;
import org.dromara.dataCenter.domain.bo.TableInfoBo;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.mapper.TableInfoMapper;
import org.dromara.dataCenter.reader.MyReader;
import org.dromara.dataCenter.reader.ReaderFactory;
import org.dromara.dataCenter.rowHandler.impl.ParseTableHandler;
import org.dromara.dataCenter.service.IFieldInfoService;
import org.dromara.dataCenter.service.ITableInfoService;
import org.dromara.dataCenter.utils.FieldInfoUtil;
import org.dromara.dataCenter.utils.SqlHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据表元数据Service实现
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class TableInfoServiceImpl implements ITableInfoService {

    private static final String UPLOAD_TABLE_PREFIX = "dc_upload_";

    private final TableInfoMapper baseMapper;
    private final JdbcTemplate jdbcTemplate;
    private final IFieldInfoService fieldInfoService;

    @Override
    public TableInfoVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public PageResult<TableInfoVo> queryPageList(TableInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TableInfo> lqw = buildQueryWrapper(bo);
        Page<TableInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<TableInfoVo> queryList(TableInfoBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<TableInfo> buildQueryWrapper(TableInfoBo bo) {
        return Wrappers.<TableInfo>lambdaQuery()
            .like(StringUtils.isNotBlank(bo.getTableName()), TableInfo::getTableName, bo.getTableName())
            .like(StringUtils.isNotBlank(bo.getTableDisplay()), TableInfo::getTableDisplay, bo.getTableDisplay())
            .eq(StringUtils.isNotBlank(bo.getTableNumber()), TableInfo::getTableNumber, bo.getTableNumber())
            .eq(bo.getId() != null, TableInfo::getId, bo.getId())
            .orderByDesc(TableInfo::getCreateTime);
    }

    @Override
    public Boolean insertByBo(TableInfoBo bo) {
        TableInfo add = MapstructUtils.convert(bo, TableInfo.class);
        boolean success = baseMapper.insert(add) > 0;
        if (success) {
            bo.setId(add.getId());
        }
        return success;
    }

    @Override
    @Transactional
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        for (Long id : ids) {
            TableInfoVo tableInfoVo = queryById(id);
            if (tableInfoVo == null) {
                continue;
            }
            if (isValid) {
                fieldInfoService.deleteByTableId(id);
            }
            baseMapper.deleteById(id);
            dropTable(tableInfoVo.getTableName());
        }
        return true;
    }

    private void dropTable(String tableName) {
        jdbcTemplate.execute(SqlHelper.buildDropTable(tableName));
    }

    @Override
    public boolean existsTable(String tableName) {
        String trimmedTableName = StrUtil.trim(tableName);
        if (StrUtil.isBlank(trimmedTableName)) {
            return false;
        }
        return existsTableMeta(trimmedTableName) || existsPhysicalTable(trimmedTableName);
    }

    @Override
    public List<FieldInfo> parseFile(MultipartFile file, Integer sheetIndex, Integer titleRowStart, Integer dataRowStart) {
        ParseTableHandler handler = new ParseTableHandler(sheetIndex, titleRowStart, dataRowStart);
        MyReader myReader = ReaderFactory.getMyReader(file, handler);

        try {
            myReader.start();
        } catch (Exception e) {
            // 采样完成时会抛异常终止，这是预期行为
            log.debug("文件解析采样完成");
        }

        LinkedHashMap<String, Integer> titleMap = handler.getTitleMap();
        LinkedHashMap<Integer, List<Object>> sampleData = handler.getSampleData();

        List<FieldInfo> fieldInfos = new ArrayList<>();
        titleMap.forEach((title, index) -> {
            List<Object> samples = sampleData.getOrDefault(index, Collections.emptyList());
            fieldInfos.add(FieldInfoUtil.convert2FieldInfo(title, index, samples));
        });
        return fieldInfos;
    }

    @Override
    @Transactional
    public void createTable(TableInfoBo bo) {
        String tableName = normalizeUploadTableName(bo.getTableName());
        String tableDisplay = StrUtil.blankToDefault(bo.getTableDisplay(), tableName).trim();
        bo.setTableName(tableName);
        bo.setTableDisplay(tableDisplay);
        validateCreateTable(bo);

        // 1. 构建建表SQL（PostgreSQL语法）
        StringBuilder sb = new StringBuilder("CREATE TABLE " + SqlHelper.quote(tableName) + " (");
        sb.append("id ").append(SqlHelper.getIdColumnDef()).append(", ");

        List<FieldInfo> fieldInfos = new ArrayList<>();
        if (bo.getFieldInfoList() != null) {
            fieldInfos.addAll(bo.getFieldInfoList());
        }
        // 追加系统默认字段
        fieldInfos.addAll(FieldInfoUtil.getDefaultFieldInfos());

        List<String> columnDefs = new ArrayList<>();
        for (FieldInfo fieldInfo : fieldInfos) {
            if (StrUtil.equals(fieldInfo.getFieldName(), "id") && fieldInfo.getSysIdentifier() != null && fieldInfo.getSysIdentifier()) {
                continue; // id已在上面定义
            }
            String colDef = SqlHelper.quote(fieldInfo.getFieldName()) + " " + SqlHelper.getColumnDef(fieldInfo);
            if (fieldInfo.getIsNotNull() != null && fieldInfo.getIsNotNull()) {
                colDef += " NOT NULL";
            }
            // create_time和update_time设置默认值
            if ("create_time".equals(fieldInfo.getFieldName()) || "update_time".equals(fieldInfo.getFieldName())) {
                colDef += " DEFAULT CURRENT_TIMESTAMP";
            }
            columnDefs.add(colDef);
        }
        sb.append(String.join(", ", columnDefs));
        sb.append(", PRIMARY KEY (id)");
        sb.append(")");
        jdbcTemplate.execute(sb.toString());

        // 去重策略为UNIQUE_KEY时，创建联合唯一索引
        if (bo.getDedupStrategy() == DedupStrategyEnum.UNIQUE_KEY) {
            List<FieldInfo> uniqueFields = fieldInfos.stream()
                .filter(f -> Boolean.TRUE.equals(f.getIsUnique()))
                .toList();
            if (!uniqueFields.isEmpty()) {
                String colNames = uniqueFields.stream()
                    .map(f -> SqlHelper.quote(f.getFieldName()))
                    .collect(Collectors.joining(", "));
                String indexSql = SqlHelper.buildCreateUniqueIndex(SqlHelper.buildUniqueIndexName(tableName), tableName, colNames);
                jdbcTemplate.execute(indexSql);
            }
        }

        // 2. 保存元数据
        TableInfoBo saveBo = new TableInfoBo();
        saveBo.setTableName(tableName);
        saveBo.setTableDisplay(tableDisplay);
        saveBo.setTableNumber(bo.getTableNumber());
        saveBo.setTitleRowStart(bo.getTitleRowStart());
        saveBo.setDataRowStart(bo.getDataRowStart());
        saveBo.setSheetIndex(bo.getSheetIndex());
        saveBo.setDedupStrategy(bo.getDedupStrategy());
        saveBo.setEncoding(bo.getEncoding());
        saveBo.setRemark(bo.getRemark());
        insertByBo(saveBo);

        for (FieldInfo fieldInfo : fieldInfos) {
            fieldInfo.setTableId(saveBo.getId());
        }
        fieldInfoService.insertBatch(fieldInfos);
    }

    @Override
    @Transactional
    public Boolean updateTable(TableInfoBo bo) {
        bo.setTableDisplay(StrUtil.blankToDefault(bo.getTableDisplay(), bo.getTableName()).trim());
        if (existsTableDisplay(bo.getTableDisplay(), bo.getId())) {
            throw new ServiceException("表显示名称已存在：" + bo.getTableDisplay());
        }

        List<FieldInfoVo> oldFieldInfoVos = fieldInfoService.queryListByTableId(bo.getId());
        List<FieldInfo> newFieldInfos = bo.getFieldInfoList() != null ? new ArrayList<>(bo.getFieldInfoList()) : new ArrayList<>();

        // 补充系统默认字段（保留已有ID）
        newFieldInfos.addAll(buildDefaultField(oldFieldInfoVos, FieldInfoUtil.getDefaultFieldInfos()));

        // 找到需要删除的字段
        List<FieldInfoVo> delFieldInfoVos = oldFieldInfoVos.stream()
            .filter(f -> f.getSysIdentifier() == null || !f.getSysIdentifier())
            .filter(old -> newFieldInfos.stream().noneMatch(n -> n.getId() != null && n.getId().equals(old.getId())))
            .toList();

        // 处理唯一索引变化
        List<FieldInfoVo> oldUniques = oldFieldInfoVos.stream().filter(f -> Boolean.TRUE.equals(f.getIsUnique())).toList();
        List<FieldInfo> newUniques = newFieldInfos.stream().filter(f -> Boolean.TRUE.equals(f.getIsUnique())).toList();
        boolean indexChanged = hasUniqueFieldsChanged(oldUniques, newUniques);

        String tableName = bo.getTableName();
        String uniqueIndexName = SqlHelper.buildUniqueIndexName(tableName);
        if (indexChanged && existsIndex(tableName, uniqueIndexName)) {
            jdbcTemplate.execute(SqlHelper.buildDropIndex(uniqueIndexName, tableName));
        }

        // 删除字段
        for (FieldInfoVo delField : delFieldInfoVos) {
            if (columnExists(tableName, delField.getFieldName())) {
                jdbcTemplate.execute(SqlHelper.buildDropColumn(tableName, delField.getFieldName()));
            }
            fieldInfoService.deleteWithValidByIds(List.of(delField.getId()), false);
        }

        // 新增/修改字段
        for (FieldInfo fieldInfo : newFieldInfos) {
            if (fieldInfo.getId() == null) {
                fieldInfo.setTableId(bo.getId());
                fieldInfoService.insert(tableName, fieldInfo);
            } else {
                FieldInfoVo oldField = oldFieldInfoVos.stream()
                    .filter(f -> f.getId().equals(fieldInfo.getId())).findFirst().orElse(null);
                fieldInfoService.update(tableName, fieldInfo, oldField);
            }
        }

        // 重建唯一索引
        if (indexChanged && !newUniques.isEmpty()) {
            String colNames = newUniques.stream()
                .map(f -> SqlHelper.quote(f.getFieldName()))
                .collect(Collectors.joining(", "));
            jdbcTemplate.execute(SqlHelper.buildCreateUniqueIndex(uniqueIndexName, tableName, colNames));
        }

        TableInfo update = MapstructUtils.convert(bo, TableInfo.class);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public TableInfoVo getByTableName(String tableName) {
        TableInfoBo bo = new TableInfoBo();
        bo.setTableName(tableName);
        return baseMapper.selectVoOne(buildQueryWrapper(bo));
    }

    @Override
    public TableInfoVo getByTableNumber(String tableNumber) {
        TableInfoBo bo = new TableInfoBo();
        bo.setTableNumber(tableNumber);
        return baseMapper.selectVoOne(buildQueryWrapper(bo));
    }

    @Override
    public TableInfoVo queryByIdOrTableNumber(Long tableId, String tableNumber) {
        if (tableId != null) {
            return queryById(tableId);
        }
        if (StrUtil.isNotBlank(tableNumber)) {
            return getByTableNumber(tableNumber);
        }
        return null;
    }

    @Override
    public List<TableInfoVo> queryListByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return baseMapper.selectVoList(Wrappers.<TableInfo>lambdaQuery().in(TableInfo::getId, ids));
    }

    private boolean columnExists(String tableName, String columnName) {
        String sql = SqlHelper.buildColumnExistsSql();
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName, columnName);
        return count != null && count > 0;
    }

    private boolean existsIndex(String tableName, String indexName) {
        String sql = SqlHelper.buildIndexExistsSql();
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName, indexName);
        return count != null && count > 0;
    }

    private void validateCreateTable(TableInfoBo bo) {
        if (StrUtil.isBlank(bo.getTableName())) {
            throw new ServiceException("表名不能为空");
        }
        if (!bo.getTableName().matches("^[a-z][a-z0-9_]*$")) {
            throw new ServiceException("表名仅允许小写字母、数字、下划线，且必须以字母开头");
        }
        if (bo.getTableName().length() > 100) {
            throw new ServiceException("表名长度不能超过100个字符");
        }
        if (existsTableMeta(bo.getTableName()) || existsPhysicalTable(bo.getTableName())) {
            throw new ServiceException("数据库表名已存在：" + bo.getTableName());
        }
        if (existsTableDisplay(bo.getTableDisplay(), bo.getId())) {
            throw new ServiceException("表显示名称已存在：" + bo.getTableDisplay());
        }
    }

    private String normalizeUploadTableName(String tableName) {
        String normalized = StrUtil.trim(tableName);
        if (StrUtil.isBlank(normalized)) {
            return normalized;
        }
        normalized = normalized.toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9_]", "_")
            .replaceAll("_+", "_")
            .replaceAll("^_+|_+$", "");
        if (StrUtil.isBlank(normalized)) {
            return normalized;
        }
        if (!normalized.matches("^[a-z].*")) {
            normalized = "t_" + normalized;
        }
        if (!normalized.startsWith(UPLOAD_TABLE_PREFIX)) {
            normalized = UPLOAD_TABLE_PREFIX + normalized;
        }
        return normalized;
    }

    private boolean existsTableMeta(String tableName) {
        return baseMapper.selectCount(Wrappers.<TableInfo>lambdaQuery()
            .eq(TableInfo::getTableName, tableName)) > 0;
    }

    private boolean existsTableDisplay(String tableDisplay, Long excludeId) {
        if (StrUtil.isBlank(tableDisplay)) {
            return false;
        }
        return baseMapper.selectCount(Wrappers.<TableInfo>lambdaQuery()
            .eq(TableInfo::getTableDisplay, tableDisplay)
            .ne(excludeId != null, TableInfo::getId, excludeId)) > 0;
    }

    private boolean existsPhysicalTable(String tableName) {
        String sql = SqlHelper.buildTableExistsSql();
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
        return count != null && count > 0;
    }

    private List<FieldInfo> buildDefaultField(List<FieldInfoVo> oldFields, List<FieldInfo> defaults) {
        List<FieldInfo> result = new ArrayList<>();
        for (FieldInfo df : defaults) {
            oldFields.stream().filter(of -> StrUtil.equals(df.getFieldName(), of.getFieldName()))
                .findFirst().ifPresent(of -> df.setId(of.getId()));
            result.add(df);
        }
        return result;
    }

    private boolean hasUniqueFieldsChanged(List<FieldInfoVo> oldFields, List<FieldInfo> newFields) {
        Set<String> oldNames = oldFields.stream().map(FieldInfoVo::getFieldName).collect(Collectors.toSet());
        Set<String> newNames = newFields.stream().map(FieldInfo::getFieldName).collect(Collectors.toSet());
        return !oldNames.equals(newNames);
    }
}
