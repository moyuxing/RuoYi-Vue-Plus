package org.dromara.finance.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 财务数据明细业务对象（查询条件）
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
public class FinExpenseDetailBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 费用类型ID
     */
    private Long expenseTypeId;

    /**
     * 发生日期开始
     */
    private LocalDate beginDate;

    /**
     * 发生日期结束
     */
    private LocalDate endDate;

    /**
     * 币种编码
     */
    private String currencyCode;

    /**
     * 店铺ID
     */
    private Long storeId;

    /**
     * 源数据表ID
     */
    private Long sourceTableId;

    /**
     * 解析规则ID
     */
    private Long ruleId;

    /**
     * 分页参数
     */
    private Integer pageSize;
    private Integer pageNo;

}
