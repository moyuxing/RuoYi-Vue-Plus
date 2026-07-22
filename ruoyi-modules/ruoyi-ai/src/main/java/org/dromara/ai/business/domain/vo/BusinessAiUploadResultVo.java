package org.dromara.ai.business.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Upload result for the business AI page.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessAiUploadResultVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private BusinessAiConversationVo conversation;

    private BusinessAiAttachmentVo attachment;
}
