package org.dromara.base.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.base.domain.BaseBankAccount;
import org.dromara.common.excel.annotation.ExcelDictFormat;
import org.dromara.common.excel.convert.ExcelDictConvert;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = BaseBankAccount.class)
public class BaseBankAccountVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "账户ID")
    private Long accountId;

    @ExcelProperty(value = "账户名称")
    private String accountName;

    @ExcelProperty(value = "银行账号")
    private String accountNumber;

    @ExcelProperty(value = "开户银行")
    private String bankName;

    @ExcelProperty(value = "支行名称")
    private String branchName;

    @ExcelProperty(value = "币种")
    private String currencyCode;

    @ExcelProperty(value = "开户人")
    private String holderName;

    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    private String status;

    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
