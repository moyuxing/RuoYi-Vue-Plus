package org.dromara.base.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.dromara.base.domain.BaseStoreGroup;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 店铺分组业务对象 base_store_group
 *
 * @author Lion Li
 */
@Data
@AutoMapper(target = BaseStoreGroup.class, reverseConvertGenerate = false)
public class BaseStoreGroupBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 分组ID
     */
    @NotNull(message = "分组ID不能为空", groups = {EditGroup.class})
    private Long groupId;

    /**
     * 父分组ID
     */
    private Long parentId;

    /**
     * 分组名称
     */
    @NotBlank(message = "分组名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 100, message = "分组名称长度不能超过{max}个字符")
    private String groupName;

    /**
     * 分组编码
     */
    @NotBlank(message = "分组编码不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(min = 0, max = 50, message = "分组编码长度不能超过{max}个字符")
    private String groupCode;

    /**
     * 状态
     */
    private String status;

    /**
     * 显示顺序
     */
    @NotNull(message = "显示顺序不能为空", groups = {AddGroup.class, EditGroup.class})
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
