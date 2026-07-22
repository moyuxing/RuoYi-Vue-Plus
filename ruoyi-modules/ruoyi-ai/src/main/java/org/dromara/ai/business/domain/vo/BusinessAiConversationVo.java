package org.dromara.ai.business.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.ai.business.domain.BusinessAiConversation;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Business AI conversation view object.
 */
@Data
@AutoMapper(target = BusinessAiConversation.class)
public class BusinessAiConversationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String conversationId;

    private String title;

    private String status;

    private String lastMessage;

    private String snailOpenId;

    private Long snailAgentId;

    private String snailConversationId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
