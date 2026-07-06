package org.dromara.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.dromara.base.domain.BaseCurrency;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
@AutoMapper(target = BaseCurrency.class, reverseConvertGenerate = false)
public class BaseCurrencyBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "币种ID不能为空", groups = {EditGroup.class})
    private Long currencyId;

    @NotBlank(message = "币种编码不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 10, message = "币种编码长度不能超过{max}个字符")
    private String currencyCode;

    @NotBlank(message = "币种名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 50, message = "币种名称长度不能超过{max}个字符")
    private String currencyName;

    @Size(min = 0, max = 10, message = "币种符号长度不能超过{max}个字符")
    private String currencySymbol;

    private String baseCurrency;

    private String status;

    private Integer orderNum;

    @Size(min = 0, max = 500, message = "备注长度不能超过{max}个字符")
    private String remark;

    private Map<String, Object> params = new HashMap<>();

}
