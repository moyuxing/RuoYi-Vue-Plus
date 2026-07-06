package org.dromara.dataCenter.service;

import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;

import java.util.List;

/**
 * 字段元数据Service
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface IFieldInfoService {

    List<FieldInfoVo> queryListByTableId(Long tableId);

    Boolean insertBatch(List<FieldInfo> fieldInfos);

    Boolean insert(String tableName, FieldInfo fieldInfo);

    Boolean update(String tableName, FieldInfo fieldInfo, FieldInfoVo oldField);

    Boolean deleteWithValidByIds(List<Long> ids, Boolean isValid);

    Boolean deleteByTableId(Long tableId);
}
