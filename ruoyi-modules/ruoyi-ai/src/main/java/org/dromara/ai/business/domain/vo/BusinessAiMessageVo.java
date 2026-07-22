package org.dromara.ai.business.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.ai.business.domain.BusinessAiMessage;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Business AI message view object.
 */
@Data
@AutoMapper(target = BusinessAiMessage.class)
public class BusinessAiMessageVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String conversationId;

    private String role;

    private String messageType;

    private String content;

    private Long attachmentId;

    private Long actionId;

    private String metadataJson;

    private LocalDateTime createTime;
}
