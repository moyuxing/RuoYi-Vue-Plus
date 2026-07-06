package org.dromara.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.dromara.base.domain.BaseCurrencyRate;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Data
@AutoMapper(target = BaseCurrencyRate.class, reverseConvertGenerate = false)
public class BaseCurrencyRateBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "汇率ID不能为空", groups = {EditGroup.class})
    private Long rateId;

    @NotNull(message = "币种不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long currencyId;

    @NotNull(message = "汇率值不能为空", groups = {AddGroup.class, EditGroup.class})
    private BigDecimal exchangeRate;

    @NotNull(message = "生效开始日期不能为空", groups = {AddGroup.class, EditGroup.class})
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveStartDate;

    @NotNull(message = "生效结束日期不能为空", groups = {AddGroup.class, EditGroup.class})
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveEndDate;

    @Size(min = 0, max = 30, message = "来源长度不能超过{max}个字符")
    private String rateSource;

    private String status;

    private Integer orderNum;

    @Size(min = 0, max = 500, message = "备注长度不能超过{max}个字符")
    private String remark;

    private Map<String, Object> params = new HashMap<>();

}
