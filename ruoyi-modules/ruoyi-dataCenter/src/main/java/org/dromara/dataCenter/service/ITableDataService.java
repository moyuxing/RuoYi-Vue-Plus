package org.dromara.dataCenter.service;

import jakarta.servlet.http.HttpServletResponse;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;
import org.dromara.dataCenter.domain.vo.ImportResult;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.rowHandler.MyRowHandler;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 动态表数据Service
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface ITableDataService {

    /**
     * 分页查询动态表数据
     */
    PageResult<Map<String, Object>> queryDataPageList(TableDataBo bo, PageQuery pageQuery);

    /**
     * 批量写入数据（由RowHandler回调）
     */
    void importData(List<Map<String, Object>> dataList, MyRowHandler rowHandler);

    /**
     * 直接导入数据（JSON方式）
     */
    void importData(Long tableId, List<Map<String, String>> list);

    /**
     * 查询列表
     */
    List<Map<String, Object>> queryList(TableDataBo bo);

    /**
     * 导入文件
     */
    ImportResult importFile(MultipartFile file, TableInfoVo tableInfoVo, TableDataBo tableDataBo);

    /**
     * 按ID删除
     */
    int deleteWithValidByIds(List<Long> ids, Long tableId, boolean b);

    /**
     * 按批次号删除
     */
    int deleteByBatchNo(Long tableId, String batchNo);

    /**
     * CSV流式导出
     */
    void exportData(TableDataBo bo, HttpServletResponse response);
}
