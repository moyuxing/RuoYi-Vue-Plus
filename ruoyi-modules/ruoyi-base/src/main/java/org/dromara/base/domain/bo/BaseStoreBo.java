package org.dromara.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.dromara.base.domain.BaseStore;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 店铺业务对象 base_store
 *
 * @author Lion Li
 */
@Data
@AutoMapper(target = BaseStore.class, reverseConvertGenerate = false)
public class BaseStoreBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 店铺ID
     */
    @NotNull(message = "店铺ID不能为空", groups = {EditGroup.class})
    private Long storeId;

    /**
     * 店铺名称
     */
    @NotBlank(message = "店铺名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 100, message = "店铺名称长度不能超过{max}个字符")
    private String storeName;

    /**
     * 店铺编码
     */
    @NotBlank(message = "店铺编码不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 50, message = "店铺编码长度不能超过{max}个字符")
    private String storeCode;

    /**
     * 所属分组ID
     */
    private Long groupId;

    /**
     * 平台
     */
    @NotBlank(message = "平台不能为空", groups = {AddGroup.class, EditGroup.class})
    private String platform;

    /**
     * 平台店铺名称
     */
    @Size(min = 0, max = 100, message = "平台店铺名称长度不能超过{max}个字符")
    private String storePlatformName;

    /**
     * 店铺账号
     */
    @Size(min = 0, max = 100, message = "店铺账号长度不能超过{max}个字符")
    private String storeAccount;

    /**
     * 店铺密码
     */
    @Size(min = 0, max = 200, message = "店铺密码长度不能超过{max}个字符")
    private String storePassword;

    /**
     * 所在国家/地区
     */
    @Size(min = 0, max = 50, message = "国家/地区长度不能超过{max}个字符")
    private String country;

    /**
     * 默认结算币种
     */
    @Size(min = 0, max = 10, message = "默认币种长度不能超过{max}个字符")
    private String defaultCurrency;

    /**
     * 联系人
     */
    @Size(min = 0, max = 50, message = "联系人长度不能超过{max}个字符")
    private String contactPerson;

    /**
     * 联系电话
     */
    @Size(min = 0, max = 30, message = "联系电话长度不能超过{max}个字符")
    private String contactPhone;

    /**
     * 联系邮箱
     */
    @Size(min = 0, max = 100, message = "联系邮箱长度不能超过{max}个字符")
    private String contactEmail;

    /**
     * 结算周期
     */
    private String settlementCycle;

    /**
     * 开店时间
     */
    @Size(min = 0, max = 20, message = "开店时间长度不能超过{max}个字符")
    private String openTime;

    /**
     * 状态
     */
    private String status;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 备注
     */
    @Size(min = 0, max = 500, message = "备注长度不能超过{max}个字符")
    private String remark;

    /**
     * 请求参数
     */
    private Map<String, Object> params = new HashMap<>();

}
