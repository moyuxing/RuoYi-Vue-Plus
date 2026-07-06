package org.dromara.base.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.base.domain.BaseStore;
import org.dromara.common.excel.annotation.ExcelDictFormat;
import org.dromara.common.excel.convert.ExcelDictConvert;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 店铺视图对象 base_store
 *
 * @author Lion Li
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = BaseStore.class)
public class BaseStoreVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 店铺ID
     */
    @ExcelProperty(value = "店铺ID")
    private Long storeId;

    /**
     * 店铺名称
     */
    @ExcelProperty(value = "店铺名称")
    private String storeName;

    /**
     * 店铺编码
     */
    @ExcelProperty(value = "店铺编码")
    private String storeCode;

    /**
     * 所属分组ID
     */
    private Long groupId;

    /**
     * 平台
     */
    @ExcelProperty(value = "平台", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "base_platform")
    private String platform;

    /**
     * 平台店铺名称
     */
    @ExcelProperty(value = "平台店铺名称")
    private String storePlatformName;

    /**
     * 店铺账号
     */
    @ExcelProperty(value = "店铺账号")
    private String storeAccount;

    /**
     * 所在国家/地区
     */
    @ExcelProperty(value = "国家/地区")
    private String country;

    /**
     * 默认结算币种
     */
    @ExcelProperty(value = "默认币种")
    private String defaultCurrency;

    /**
     * 联系人
     */
    @ExcelProperty(value = "联系人")
    private String contactPerson;

    /**
     * 联系电话
     */
    @ExcelProperty(value = "联系电话")
    private String contactPhone;

    /**
     * 联系邮箱
     */
    @ExcelProperty(value = "联系邮箱")
    private String contactEmail;

    /**
     * 结算周期
     */
    @ExcelProperty(value = "结算周期")
    private String settlementCycle;

    /**
     * 开店时间
     */
    @ExcelProperty(value = "开店时间")
    private String openTime;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_normal_disable")
    private String status;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

}
