package org.dromara.finance.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 财务数据明细对象 fin_expense_detail
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_expense_detail")
public class FinExpenseDetail extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    @TableId(value = "detail_id")
    private Long detailId;

    /**
     * 费用类型（base_expense_type.expense_type_id）
     */
    private Long expenseTypeId;

    /**
     * 发生日期
     */
    private LocalDate occurDate;

    /**
     * 金额（本币）
     */
    private BigDecimal amount;

    /**
     * 币种编码
     */
    private String currencyCode;

    /**
     * 外币金额
     */
    private BigDecimal foreignAmount;

    /**
     * 店铺ID（base_store.store_id）
     */
    private Long storeId;

    /**
     * 源数据表（data_center_table_info.id）
     */
    private Long sourceTableId;

    /**
     * 源数据记录ID（动态表id）
     */
    private Long sourceRecordId;

    /**
     * 解析规则ID（fin_parse_rule.rule_id）
     */
    private Long ruleId;

    /**
     * 备注
     */
    private String remark;

}
