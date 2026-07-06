package org.dromara.base.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 店铺对象 base_store
 *
 * @author Lion Li
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_store")
public class BaseStore extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 店铺ID
     */
    @TableId(value = "store_id")
    private Long storeId;

    /**
     * 店铺名称
     */
    private String storeName;

    /**
     * 店铺编码
     */
    private String storeCode;

    /**
     * 所属分组ID
     */
    private Long groupId;

    /**
     * 平台
     */
    private String platform;

    /**
     * 平台店铺名称
     */
    private String storePlatformName;

    /**
     * 店铺账号
     */
    private String storeAccount;

    /**
     * 店铺密码
     */
    private String storePassword;

    /**
     * 所在国家/地区
     */
    private String country;

    /**
     * 默认结算币种
     */
    private String defaultCurrency;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系邮箱
     */
    private String contactEmail;

    /**
     * 结算周期
     */
    private String settlementCycle;

    /**
     * 开店时间
     */
    private String openTime;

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
