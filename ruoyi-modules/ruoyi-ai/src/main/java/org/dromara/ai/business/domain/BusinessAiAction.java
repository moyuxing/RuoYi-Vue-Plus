package org.dromara.ai.business.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * Confirmed action executed from the business AI page.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_business_action")
public class BusinessAiAction extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private String conversationId;

    private Long attachmentId;

    private String actionType;

    private String status;

    private String requestJson;

    private String resultJson;

    private Long tableId;

    private String tableName;

    private String errorMsg;
}
