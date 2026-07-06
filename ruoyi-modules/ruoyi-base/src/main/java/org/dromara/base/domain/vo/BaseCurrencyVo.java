package org.dromara.base.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.base.domain.BaseCurrency;
import org.dromara.common.excel.annotation.ExcelDictFormat;
import org.dromara.common.excel.convert.ExcelDictConvert;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = BaseCurrency.class)
public class BaseCurrencyVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "币种ID")
    private Long currencyId;

    @ExcelProperty(value = "币种编码")
    private String currencyCode;

    @ExcelProperty(value = "币种名称")
    private String currencyName;

    @ExcelProperty(value = "币种符号")
    private String currencySymbol;

    @ExcelProperty(value = "基准币种")
    private String baseCurrency;

    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    private String status;

    private Integer orderNum;

    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
