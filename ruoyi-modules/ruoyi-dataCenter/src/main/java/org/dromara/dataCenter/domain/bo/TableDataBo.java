package org.dromara.dataCenter.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据管理业务对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
public class TableDataBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 表ID
     */
    private Long tableId;

    /**
     * 表唯一标识
     */
    private String tableNumber;

    /**
     * 店铺ID
     */
    private Long siteId;

    /**
     * Sheet索引
     */
    private Integer sheetIndex;

    /**
     * 标题行号
     */
    private Integer titleRowStart;

    /**
     * 数据起始行号
     */
    private Integer dataRowStart;

    /**
     * 文件编码
     */
    private String encoding;

    /**
     * 时间范围开始（TIME_RANGE去重策略）
     */
    private LocalDate beginDate;

    /**
     * 时间范围结束（TIME_RANGE去重策略）
     */
    private LocalDate endDate;

    /**
     * 导入类型（web/rpa）
     */
    private String importType;

    /**
     * 分页大小
     */
    private Integer pageSize;

    /**
     * 页码
     */
    private Integer pageNo;

    /**
     * 原始数据（直接导入JSON数据）
     */
    private List<Map<String, String>> data;

    /**
     * 查询条件扩展
     */
    private Map<String, Object> params = new HashMap<>();

}
