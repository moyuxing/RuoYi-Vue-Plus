package org.dromara.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.dromara.base.domain.BaseBankAccount;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
@AutoMapper(target = BaseBankAccount.class, reverseConvertGenerate = false)
public class BaseBankAccountBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "账户ID不能为空", groups = {EditGroup.class})
    private Long accountId;

    @NotBlank(message = "账户名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 100, message = "账户名称长度不能超过{max}个字符")
    private String accountName;

    @NotBlank(message = "银行账号不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 50, message = "银行账号长度不能超过{max}个字符")
    private String accountNumber;

    @NotBlank(message = "开户银行不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 100, message = "开户银行长度不能超过{max}个字符")
    private String bankName;

    @Size(min = 0, max = 100, message = "支行名称长度不能超过{max}个字符")
    private String branchName;

    @NotBlank(message = "币种不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 10, message = "币种长度不能超过{max}个字符")
    private String currencyCode;

    @NotBlank(message = "开户人不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 100, message = "开户人长度不能超过{max}个字符")
    private String holderName;

    private String status;

    private Integer orderNum;

    @Size(min = 0, max = 500, message = "备注长度不能超过{max}个字符")
    private String remark;

    private Map<String, Object> params = new HashMap<>();

}
