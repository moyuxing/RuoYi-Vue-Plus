package org.dromara.dataCenter.service;

import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.bo.TableInfoBo;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;

/**
 * 数据表元数据Service
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface ITableInfoService {

    TableInfoVo queryById(Long id);

    PageResult<TableInfoVo> queryPageList(TableInfoBo bo, PageQuery pageQuery);

    List<TableInfoVo> queryList(TableInfoBo bo);

    Boolean insertByBo(TableInfoBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 检查表名是否已存在
     */
    boolean existsTable(String tableName);

    /**
     * 解析Excel/CSV文件，返回字段列表（供前端预览）
     */
    List<FieldInfo> parseFile(MultipartFile file, Integer sheetIndex, Integer titleRowStart, Integer dataRowStart);

    /**
     * 创建动态表
     */
    void createTable(TableInfoBo bo);

    /**
     * 修改表结构
     */
    Boolean updateTable(TableInfoBo bo);

    /**
     * 根据表名查询
     */
    TableInfoVo getByTableName(String tableName);

    /**
     * 根据表编号查询
     */
    TableInfoVo getByTableNumber(String tableNumber);

    /**
     * 根据ID或编号查询
     */
    TableInfoVo queryByIdOrTableNumber(Long tableId, String tableNumber);

    /**
     * 批量根据ID查询
     */
    List<TableInfoVo> queryListByIds(List<Long> ids);
}
