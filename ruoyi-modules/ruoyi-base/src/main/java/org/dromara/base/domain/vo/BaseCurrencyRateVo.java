package org.dromara.base.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.base.domain.BaseCurrencyRate;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = BaseCurrencyRate.class)
public class BaseCurrencyRateVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "汇率ID")
    private Long rateId;

    private Long currencyId;

    @ExcelProperty(value = "币种编码")
    private String currencyCode;

    @ExcelProperty(value = "币种名称")
    private String currencyName;

    @ExcelProperty(value = "汇率值")
    private BigDecimal exchangeRate;

    @ExcelProperty(value = "生效开始日期")
    private LocalDate effectiveStartDate;

    @ExcelProperty(value = "生效结束日期")
    private LocalDate effectiveEndDate;

    @ExcelProperty(value = "汇率来源")
    private String rateSource;

    @ExcelProperty(value = "状态")
    private String status;

    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
