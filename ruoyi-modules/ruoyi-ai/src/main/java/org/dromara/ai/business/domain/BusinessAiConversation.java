package org.dromara.ai.business.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * Business AI conversation.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_business_conversation")
public class BusinessAiConversation extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private String conversationId;

    private String title;

    private String status;

    private String lastMessage;

    private String snailOpenId;

    private Long snailAgentId;

    private String snailConversationId;
}
