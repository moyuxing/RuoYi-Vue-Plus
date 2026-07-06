package org.dromara.base.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 汇率对象 base_currency_rate
 *
 * @author Lion Li
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_currency_rate")
public class BaseCurrencyRate extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 汇率ID
     */
    @TableId(value = "rate_id")
    private Long rateId;

    /**
     * 币种ID
     */
    private Long currencyId;

    /**
     * 汇率值
     */
    private BigDecimal exchangeRate;

    /**
     * 生效开始日期
     */
    private LocalDate effectiveStartDate;

    /**
     * 生效结束日期
     */
    private LocalDate effectiveEndDate;

    /**
     * 来源（MANUAL/API）
     */
    private String rateSource;

    /**
     * 状态（0正常 1停用）
     */
    private String status;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
