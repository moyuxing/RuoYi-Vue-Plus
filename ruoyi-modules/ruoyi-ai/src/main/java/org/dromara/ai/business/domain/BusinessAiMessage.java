package org.dromara.ai.business.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * Message in a business AI conversation.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_business_message")
public class BusinessAiMessage extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private String conversationId;

    private String role;

    private String messageType;

    private String content;

    private Long attachmentId;

    private Long actionId;

    private String metadataJson;
}
