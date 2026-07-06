package org.dromara.dataCenter.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;
import org.dromara.dataCenter.mapper.FieldInfoMapper;
import org.dromara.dataCenter.service.IFieldInfoService;
import org.dromara.dataCenter.utils.FieldInfoUtil;
import org.dromara.dataCenter.utils.SqlHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 字段元数据Service实现
 *
 * @author ZDD
 * @date 2026-07-01
 */
@RequiredArgsConstructor
@Service
public class FieldInfoServiceImpl implements IFieldInfoService {

    private final FieldInfoMapper baseMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<FieldInfoVo> queryListByTableId(Long tableId) {
        return baseMapper.selectVoList(
            Wrappers.<FieldInfo>lambdaQuery().eq(FieldInfo::getTableId, tableId).orderByAsc(FieldInfo::getCellIndex)
        );
    }

    @Override
    @Transactional
    public Boolean insertBatch(List<FieldInfo> fieldInfos) {
        return baseMapper.insertBatch(fieldInfos);
    }

    @Override
    @Transactional
    public Boolean insert(String tableName, FieldInfo fieldInfo) {
        // 动态表新增列
        if (!columnExists(tableName, fieldInfo.getFieldName())) {
            jdbcTemplate.execute(SqlHelper.buildAddColumn(tableName, fieldInfo.getFieldName(), FieldInfoUtil.getDataTypeStr(fieldInfo)));
        }
        return baseMapper.insert(fieldInfo) > 0;
    }

    @Override
    @Transactional
    public Boolean update(String tableName, FieldInfo fieldInfo, FieldInfoVo oldField) {
        if (oldField != null && FieldInfoUtil.isDiff(fieldInfo, oldField)) {
            String newType = FieldInfoUtil.getDataTypeStr(fieldInfo);
            jdbcTemplate.execute(SqlHelper.buildAlterColumnType(tableName, fieldInfo.getFieldName(), newType));
        }
        return baseMapper.updateById(fieldInfo) > 0;
    }

    @Override
    @Transactional
    public Boolean deleteWithValidByIds(List<Long> ids, Boolean isValid) {
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    @Transactional
    public Boolean deleteByTableId(Long tableId) {
        return baseMapper.delete(Wrappers.<FieldInfo>lambdaQuery().eq(FieldInfo::getTableId, tableId)) > 0;
    }

    private boolean columnExists(String tableName, String columnName) {
        String sql = SqlHelper.buildColumnExistsSql();
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName, columnName);
        return count != null && count > 0;
    }
}
