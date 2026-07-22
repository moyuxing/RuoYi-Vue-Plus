package org.dromara.ai.business.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Result returned after sending a business AI message.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessAiMessageResultVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private BusinessAiConversationVo conversation;

    private List<BusinessAiMessageVo> messages;
}
