package org.dromara.ai.business.service;

import org.dromara.ai.business.domain.bo.BusinessAiImportBo;
import org.dromara.ai.business.domain.bo.BusinessAiMessageBo;
import org.dromara.ai.business.domain.vo.BusinessAiActionVo;
import org.dromara.ai.business.domain.vo.BusinessAiAttachmentVo;
import org.dromara.ai.business.domain.vo.BusinessAiConversationVo;
import org.dromara.ai.business.domain.vo.BusinessAiMessageResultVo;
import org.dromara.ai.business.domain.vo.BusinessAiMessageVo;
import org.dromara.ai.business.domain.vo.BusinessAiUploadResultVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Business AI page service.
 */
public interface IBusinessAiChatService {

    BusinessAiConversationVo createConversation();

    List<BusinessAiConversationVo> listConversations();

    List<BusinessAiAttachmentVo> listAttachments(String conversationId);

    List<BusinessAiActionVo> listActions(String conversationId);

    List<BusinessAiMessageVo> listMessages(String conversationId);

    BusinessAiMessageResultVo sendMessage(BusinessAiMessageBo bo);

    BusinessAiUploadResultVo uploadFile(String conversationId,
                                        String message,
                                        MultipartFile file,
                                        Integer sheetIndex,
                                        Integer titleRowStart,
                                        Integer dataRowStart);

    BusinessAiActionVo executeImport(BusinessAiImportBo bo);
}
