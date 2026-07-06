package org.dromara.finance.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 财务数据明细视图对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
public class FinExpenseDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long detailId;

    private Long expenseTypeId;

    private String expenseTypeName;

    private LocalDate occurDate;

    private BigDecimal amount;

    private String currencyCode;

    private BigDecimal foreignAmount;

    private Long storeId;

    private String storeName;

    private Long sourceTableId;

    private String sourceTableName;

    private Long sourceRecordId;

    private Long ruleId;

    private String ruleName;

    private String remark;

    private LocalDateTime createTime;

}
