package org.dromara.ai.business.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * User message request from the business AI page.
 */
@Data
public class BusinessAiMessageBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String conversationId;

    private String content;
}
