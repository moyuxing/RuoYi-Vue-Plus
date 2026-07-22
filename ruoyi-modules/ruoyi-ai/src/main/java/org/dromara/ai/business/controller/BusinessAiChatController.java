package org.dromara.ai.business.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.ai.business.domain.bo.BusinessAiImportBo;
import org.dromara.ai.business.domain.bo.BusinessAiMessageBo;
import org.dromara.ai.business.domain.vo.BusinessAiActionVo;
import org.dromara.ai.business.domain.vo.BusinessAiAttachmentVo;
import org.dromara.ai.business.domain.vo.BusinessAiConversationVo;
import org.dromara.ai.business.domain.vo.BusinessAiMessageResultVo;
import org.dromara.ai.business.domain.vo.BusinessAiMessageVo;
import org.dromara.ai.business.domain.vo.BusinessAiUploadResultVo;
import org.dromara.ai.business.service.IBusinessAiChatService;
import org.dromara.common.core.domain.R;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Business AI chat page API.
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/ai/business-chat")
public class BusinessAiChatController extends BaseController {

    private final IBusinessAiChatService businessAiChatService;

    @SaCheckPermission("ai:businessChat:view")
    @PostMapping("/conversations")
    public R<BusinessAiConversationVo> createConversation() {
        return R.ok(businessAiChatService.createConversation());
    }

    @SaCheckPermission("ai:businessChat:view")
    @GetMapping("/conversations")
    public R<List<BusinessAiConversationVo>> listConversations() {
        return R.ok(businessAiChatService.listConversations());
    }

    @SaCheckPermission("ai:businessChat:view")
    @GetMapping("/conversations/{conversationId}/attachments")
    public R<List<BusinessAiAttachmentVo>> listAttachments(@PathVariable String conversationId) {
        return R.ok(businessAiChatService.listAttachments(conversationId));
    }

    @SaCheckPermission("ai:businessChat:view")
    @GetMapping("/conversations/{conversationId}/actions")
    public R<List<BusinessAiActionVo>> listActions(@PathVariable String conversationId) {
        return R.ok(businessAiChatService.listActions(conversationId));
    }

    @SaCheckPermission("ai:businessChat:view")
    @GetMapping("/conversations/{conversationId}/messages")
    public R<List<BusinessAiMessageVo>> listMessages(@PathVariable String conversationId) {
        return R.ok(businessAiChatService.listMessages(conversationId));
    }

    @SaCheckPermission("ai:businessChat:view")
    @RepeatSubmit
    @PostMapping("/messages")
    public R<BusinessAiMessageResultVo> sendMessage(@RequestBody BusinessAiMessageBo bo) {
        return R.ok(businessAiChatService.sendMessage(bo));
    }

    @SaCheckPermission("ai:businessChat:upload")
    @RepeatSubmit
    @PostMapping("/upload")
    public R<BusinessAiUploadResultVo> uploadFile(@RequestParam(value = "conversationId", required = false) String conversationId,
                                                  @RequestParam(value = "message", required = false) String message,
                                                  @RequestParam("file") MultipartFile file,
                                                  @RequestParam(value = "sheetIndex", required = false) Integer sheetIndex,
                                                  @RequestParam(value = "titleRowStart", required = false) Integer titleRowStart,
                                                  @RequestParam(value = "dataRowStart", required = false) Integer dataRowStart) {
        return R.ok(businessAiChatService.uploadFile(conversationId, message, file, sheetIndex, titleRowStart, dataRowStart));
    }

    @SaCheckPermission("ai:businessChat:import")
    @RepeatSubmit
    @PostMapping("/import")
    public R<BusinessAiActionVo> executeImport(@RequestBody BusinessAiImportBo bo) {
        return R.ok(businessAiChatService.executeImport(bo));
    }
}
