package org.dromara.ai.business.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.aizuda.snail.ai.common.execption.SnailAiException;
import com.aizuda.snail.ai.common.model.PageResult;
import com.aizuda.snail.ai.common.model.Result;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiAgentQueryRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiAgentVO;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiChatRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiChatSyncResponse;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiCreateConversationRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiConversationVO;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiUserQueryRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiUserRegisterRequest;
import com.aizuda.snail.ai.common.openapi.dto.OpenApiUserVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.ai.business.domain.BusinessAiAction;
import org.dromara.ai.business.domain.BusinessAiAttachment;
import org.dromara.ai.business.domain.BusinessAiConversation;
import org.dromara.ai.business.domain.BusinessAiMessage;
import org.dromara.ai.business.domain.bo.BusinessAiImportBo;
import org.dromara.ai.business.domain.bo.BusinessAiMessageBo;
import org.dromara.ai.business.domain.vo.BusinessAiActionVo;
import org.dromara.ai.business.domain.vo.BusinessAiAttachmentVo;
import org.dromara.ai.business.domain.vo.BusinessAiConversationVo;
import org.dromara.ai.business.domain.vo.BusinessAiMessageResultVo;
import org.dromara.ai.business.domain.vo.BusinessAiMessageVo;
import org.dromara.ai.business.domain.vo.BusinessAiUploadResultVo;
import org.dromara.ai.business.mapper.BusinessAiActionMapper;
import org.dromara.ai.business.mapper.BusinessAiAttachmentMapper;
import org.dromara.ai.business.mapper.BusinessAiConversationMapper;
import org.dromara.ai.business.mapper.BusinessAiMessageMapper;
import org.dromara.ai.business.service.IBusinessAiChatService;
import org.dromara.ai.business.support.StoredMultipartFile;
import org.dromara.ai.service.TenantSnailAiOpenApiClient;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.tenant.context.TenantContext;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.bo.TableDataBo;
import org.dromara.dataCenter.domain.bo.TableInfoBo;
import org.dromara.dataCenter.domain.enums.DataProcessTypeEnum;
import org.dromara.dataCenter.domain.enums.DedupStrategyEnum;
import org.dromara.dataCenter.domain.enums.FieldAttributeEnum;
import org.dromara.dataCenter.domain.vo.ImportResult;
import org.dromara.dataCenter.domain.vo.TableInfoVo;
import org.dromara.dataCenter.service.ITableDataService;
import org.dromara.dataCenter.service.ITableInfoService;
import org.dromara.system.api.model.LoginUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Business AI page service implementation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessAiChatServiceImpl implements IBusinessAiChatService {

    private static final String CONVERSATION_STATUS_ACTIVE = "ACTIVE";
    private static final String ATTACHMENT_STATUS_PARSED = "PARSED";
    private static final String ACTION_TYPE_CREATE_IMPORT = "CREATE_TABLE_IMPORT";
    private static final String ACTION_STATUS_SUCCESS = "SUCCESS";
    private static final String ACTION_STATUS_FAILED = "FAILED";
    private static final String ROLE_USER = "USER";
    private static final String ROLE_ASSISTANT = "ASSISTANT";
    private static final String MESSAGE_TYPE_TEXT = "TEXT";
    private static final String MESSAGE_TYPE_FILE = "FILE";
    private static final String MESSAGE_TYPE_ACTION = "ACTION";
    private static final int SNAIL_AI_SUCCESS = 1;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".csv", ".xls", ".xlsx");
    private static final int AUTO_DETECT_MAX_SHEETS = 8;
    private static final int AUTO_DETECT_MAX_TITLE_ROWS = 12;
    private static final Set<String> RESERVED_FIELDS = Set.of(
        "id", "batch_no", "site_id", "import_time", "create_time", "update_time", "period"
    );
    private static final Pattern SQL_IDENTIFIER = Pattern.compile("^[a-z][a-z0-9_]{1,62}$");
    private static final DateTimeFormatter TITLE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final BusinessAiConversationMapper conversationMapper;
    private final BusinessAiAttachmentMapper attachmentMapper;
    private final BusinessAiActionMapper actionMapper;
    private final BusinessAiMessageMapper messageMapper;
    private final ITableInfoService tableInfoService;
    private final ITableDataService tableDataService;
    private final TenantSnailAiOpenApiClient snailAiOpenApiClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BusinessAiConversationVo createConversation() {
        BusinessAiConversation conversation = createConversationEntity();
        return toConversationVo(conversation);
    }

    @Override
    public List<BusinessAiConversationVo> listConversations() {
        Long userId = LoginHelper.getUserId();
        return conversationMapper.selectVoList(Wrappers.<BusinessAiConversation>lambdaQuery()
            .eq(userId != null, BusinessAiConversation::getCreateBy, userId)
            .orderByDesc(BusinessAiConversation::getUpdateTime)
            .orderByDesc(BusinessAiConversation::getCreateTime));
    }

    @Override
    public List<BusinessAiAttachmentVo> listAttachments(String conversationId) {
        requireConversation(conversationId);
        return attachmentMapper.selectList(Wrappers.<BusinessAiAttachment>lambdaQuery()
                .eq(BusinessAiAttachment::getConversationId, conversationId)
                .orderByDesc(BusinessAiAttachment::getCreateTime))
            .stream()
            .map(this::toAttachmentVo)
            .toList();
    }

    @Override
    public List<BusinessAiActionVo> listActions(String conversationId) {
        requireConversation(conversationId);
        return actionMapper.selectVoList(Wrappers.<BusinessAiAction>lambdaQuery()
            .eq(BusinessAiAction::getConversationId, conversationId)
            .orderByDesc(BusinessAiAction::getCreateTime));
    }

    @Override
    public List<BusinessAiMessageVo> listMessages(String conversationId) {
        requireConversation(conversationId);
        return messageMapper.selectVoList(Wrappers.<BusinessAiMessage>lambdaQuery()
            .eq(BusinessAiMessage::getConversationId, conversationId)
            .orderByAsc(BusinessAiMessage::getCreateTime)
            .orderByAsc(BusinessAiMessage::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BusinessAiMessageResultVo sendMessage(BusinessAiMessageBo bo) {
        if (bo == null || StrUtil.isBlank(bo.getContent())) {
            throw new ServiceException("消息内容不能为空");
        }
        BusinessAiConversation conversation = StrUtil.isBlank(bo.getConversationId())
            ? createConversationEntity()
            : requireConversation(bo.getConversationId());
        String content = bo.getContent().trim();

        BusinessAiMessage userMessage = insertMessage(conversation.getConversationId(), ROLE_USER, MESSAGE_TYPE_TEXT, content, null, null, null);
        String assistantReply = chatWithSnailAi(conversation, content);
        BusinessAiMessage assistantMessage = insertMessage(conversation.getConversationId(), ROLE_ASSISTANT, MESSAGE_TYPE_TEXT, assistantReply, null, null, null);
        updateConversationMessage(conversation, content);
        return new BusinessAiMessageResultVo(toConversationVo(conversation), List.of(toMessageVo(userMessage), toMessageVo(assistantMessage)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BusinessAiUploadResultVo uploadFile(String conversationId,
                                               String message,
                                               MultipartFile file,
                                               Integer sheetIndex,
                                               Integer titleRowStart,
                                               Integer dataRowStart) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }
        String originalFilename = StrUtil.blankToDefault(file.getOriginalFilename(), "upload.xlsx");
        validateFileName(originalFilename);

        BusinessAiConversation conversation = StrUtil.isBlank(conversationId)
            ? createConversationEntity()
            : requireConversation(conversationId);

        Path storedPath = storeFile(conversation.getConversationId(), file, originalFilename);
        MultipartFile storedFile = new StoredMultipartFile(storedPath, originalFilename, file.getContentType());
        AutoParseResult parseResult = parseUploadFile(storedFile, sheetIndex, titleRowStart, dataRowStart);
        List<FieldInfo> normalizedFields = normalizeFields(parseResult.fields());

        BusinessAiAttachment attachment = new BusinessAiAttachment();
        attachment.setConversationId(conversation.getConversationId());
        attachment.setOriginalFilename(originalFilename);
        attachment.setContentType(file.getContentType());
        attachment.setFileSize(file.getSize());
        attachment.setStoragePath(storedPath.toString());
        attachment.setSheetIndex(parseResult.sheetIndex());
        attachment.setTitleRowStart(parseResult.titleRowStart());
        attachment.setDataRowStart(parseResult.dataRowStart());
        attachment.setParseStatus(ATTACHMENT_STATUS_PARSED);
        attachment.setFieldSchemaJson(JsonUtils.toJsonString(normalizedFields));
        attachment.setSuggestedTableDisplay(displayNameFromFile(originalFilename));
        attachment.setSuggestedTableName(normalizeIdentifier(fileBaseName(originalFilename), "upload_table"));
        attachmentMapper.insert(attachment);

        String userContent = StrUtil.blankToDefault(message, "上传文件：" + originalFilename);
        insertMessage(conversation.getConversationId(), ROLE_USER, MESSAGE_TYPE_FILE, userContent, attachment.getId(), null, JsonUtils.toJsonString(Map.of(
            "filename", originalFilename,
            "fieldCount", normalizedFields.size()
        )));
        String assistantReply = chatWithSnailAi(conversation, buildFileContextMessage(attachment, normalizedFields, userContent));
        insertMessage(conversation.getConversationId(), ROLE_ASSISTANT, MESSAGE_TYPE_TEXT, assistantReply, attachment.getId(), null, null);
        updateConversationMessage(conversation, "已解析文件：" + originalFilename);
        return new BusinessAiUploadResultVo(toConversationVo(conversation), toAttachmentVo(attachment));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BusinessAiActionVo executeImport(BusinessAiImportBo bo) {
        if (bo == null || bo.getAttachmentId() == null) {
            throw new ServiceException("附件ID不能为空");
        }
        BusinessAiAttachment attachment = requireAttachment(bo.getAttachmentId());
        BusinessAiConversation conversation = requireConversation(
            StrUtil.blankToDefault(bo.getConversationId(), attachment.getConversationId())
        );
        if (!Objects.equals(conversation.getConversationId(), attachment.getConversationId())) {
            throw new ServiceException("附件不属于当前会话");
        }

        BusinessAiAction action = new BusinessAiAction();
        action.setConversationId(conversation.getConversationId());
        action.setAttachmentId(attachment.getId());
        action.setActionType(ACTION_TYPE_CREATE_IMPORT);
        action.setStatus("RUNNING");
        action.setRequestJson(JsonUtils.toJsonString(bo));
        actionMapper.insert(action);

        try {
            TableInfoBo tableBo = buildTableInfoBo(bo, attachment);
            tableInfoService.createTable(tableBo);
            TableInfoVo table = tableInfoService.getByTableName(tableBo.getTableName());
            if (table == null) {
                throw new ServiceException("数据中心表创建后未找到：" + tableBo.getTableName());
            }

            TableDataBo tableDataBo = new TableDataBo();
            tableDataBo.setTableId(table.getId());
            tableDataBo.setSiteId(bo.getSiteId());
            tableDataBo.setSheetIndex(bo.getSheetIndex() == null ? attachment.getSheetIndex() : bo.getSheetIndex());
            tableDataBo.setTitleRowStart(bo.getTitleRowStart() == null ? attachment.getTitleRowStart() : bo.getTitleRowStart());
            tableDataBo.setDataRowStart(bo.getDataRowStart() == null ? attachment.getDataRowStart() : bo.getDataRowStart());
            tableDataBo.setBeginDate(bo.getBeginDate());
            tableDataBo.setEndDate(bo.getEndDate());

            MultipartFile storedFile = new StoredMultipartFile(
                Path.of(attachment.getStoragePath()),
                attachment.getOriginalFilename(),
                attachment.getContentType()
            );
            ImportResult importResult = tableDataService.importFile(storedFile, table, tableDataBo);
            if (!importResult.isSuccess()) {
                throw new ServiceException(importResult.getErrorMsg());
            }

            attachment.setTableId(table.getId());
            attachment.setTableName(table.getTableName());
            attachmentMapper.updateById(attachment);

            action.setStatus(ACTION_STATUS_SUCCESS);
            action.setTableId(table.getId());
            action.setTableName(table.getTableName());
            action.setResultJson(JsonUtils.toJsonString(Map.of(
                "tableId", table.getId(),
                "tableName", table.getTableName(),
                "tableDisplay", table.getTableDisplay(),
                "importResult", importResult
            )));
            actionMapper.updateById(action);

            insertMessage(conversation.getConversationId(), ROLE_ASSISTANT, MESSAGE_TYPE_ACTION,
                "已创建并导入数据表：" + table.getTableDisplay() + "（" + table.getTableName() + "）。",
                attachment.getId(), action.getId(), action.getResultJson());
            updateConversationMessage(conversation, "已创建并导入数据表：" + table.getTableDisplay());
            return toActionVo(action);
        } catch (Exception e) {
            log.error("Business AI import failed", e);
            action.setStatus(ACTION_STATUS_FAILED);
            action.setErrorMsg(e.getMessage());
            actionMapper.updateById(action);
            insertMessage(conversation.getConversationId(), ROLE_ASSISTANT, MESSAGE_TYPE_ACTION,
                "建表导入失败：" + e.getMessage(), attachment.getId(), action.getId(), null);
            throw e;
        }
    }

    private BusinessAiConversation createConversationEntity() {
        SnailAiChatContext chatContext = createSnailAiChatContext("业务AI会话 " + LocalDateTime.now().format(TITLE_TIME));
        BusinessAiConversation conversation = new BusinessAiConversation();
        conversation.setConversationId(IdUtil.fastSimpleUUID());
        conversation.setTitle(chatContext.title());
        conversation.setStatus(CONVERSATION_STATUS_ACTIVE);
        conversation.setLastMessage(StrUtil.blankToDefault(chatContext.greeting(), "可以开始对话"));
        conversation.setSnailOpenId(chatContext.openId());
        conversation.setSnailAgentId(chatContext.agentId());
        conversation.setSnailConversationId(chatContext.snailConversationId());
        conversationMapper.insert(conversation);
        if (StrUtil.isNotBlank(chatContext.greeting())) {
            insertMessage(conversation.getConversationId(), ROLE_ASSISTANT, MESSAGE_TYPE_TEXT, chatContext.greeting(), null, null, null);
        }
        return conversation;
    }

    private BusinessAiConversation requireConversation(String conversationId) {
        if (StrUtil.isBlank(conversationId)) {
            throw new ServiceException("会话ID不能为空");
        }
        BusinessAiConversation conversation = conversationMapper.selectOne(Wrappers.<BusinessAiConversation>lambdaQuery()
            .eq(BusinessAiConversation::getConversationId, conversationId));
        if (conversation == null) {
            throw new ServiceException("业务AI会话不存在");
        }
        Long userId = LoginHelper.getUserId();
        if (conversation.getCreateBy() != null && userId != null && !Objects.equals(conversation.getCreateBy(), userId)) {
            throw new ServiceException("无权访问该业务AI会话");
        }
        return conversation;
    }

    private BusinessAiAttachment requireAttachment(Long attachmentId) {
        BusinessAiAttachment attachment = attachmentMapper.selectById(attachmentId);
        if (attachment == null) {
            throw new ServiceException("附件不存在");
        }
        Long userId = LoginHelper.getUserId();
        if (attachment.getCreateBy() != null && userId != null && !Objects.equals(attachment.getCreateBy(), userId)) {
            throw new ServiceException("无权访问该附件");
        }
        return attachment;
    }

    private TableInfoBo buildTableInfoBo(BusinessAiImportBo bo, BusinessAiAttachment attachment) {
        List<FieldInfo> fields = bo.getFieldInfoList();
        if (fields == null || fields.isEmpty()) {
            fields = JsonUtils.parseArray(attachment.getFieldSchemaJson(), FieldInfo.class);
        }
        if (fields == null || fields.isEmpty()) {
            throw new ServiceException("字段列表不能为空");
        }

        TableInfoBo tableBo = new TableInfoBo();
        tableBo.setTableName(normalizeIdentifier(StrUtil.blankToDefault(bo.getTableName(), attachment.getSuggestedTableName()), "upload_table"));
        tableBo.setTableDisplay(StrUtil.blankToDefault(bo.getTableDisplay(), attachment.getSuggestedTableDisplay()));
        tableBo.setTableNumber(bo.getTableNumber());
        tableBo.setTitleRowStart(bo.getTitleRowStart() == null ? attachment.getTitleRowStart() : bo.getTitleRowStart());
        tableBo.setDataRowStart(bo.getDataRowStart() == null ? attachment.getDataRowStart() : bo.getDataRowStart());
        tableBo.setSheetIndex(bo.getSheetIndex() == null ? attachment.getSheetIndex() : bo.getSheetIndex());
        tableBo.setDedupStrategy(parseDedupStrategy(bo.getDedupStrategy()));
        tableBo.setDataProcessType(parseDataProcessType(bo.getDataProcessType()));
        tableBo.setEncoding(bo.getEncoding());
        tableBo.setRemark("Created from Business AI attachment: " + attachment.getOriginalFilename());
        tableBo.setFieldInfoList(normalizeFields(fields));
        return tableBo;
    }

    private AutoParseResult parseUploadFile(MultipartFile file,
                                            Integer sheetIndex,
                                            Integer titleRowStart,
                                            Integer dataRowStart) {
        int safeSheetIndex = sheetIndex == null || sheetIndex < 0 ? 0 : sheetIndex;
        int safeTitleRow = titleRowStart == null || titleRowStart <= 0 ? 1 : titleRowStart;
        int safeDataRow = dataRowStart == null || dataRowStart <= 0 ? safeTitleRow + 1 : dataRowStart;
        if (sheetIndex != null || titleRowStart != null || dataRowStart != null) {
            List<FieldInfo> fields = tableInfoService.parseFile(file, safeSheetIndex, safeTitleRow, safeDataRow);
            return new AutoParseResult(safeSheetIndex, safeTitleRow, safeDataRow, fields);
        }

        AutoParseResult best = null;
        int sheetLimit = extensionOf(file.getOriginalFilename()).equals(".csv") ? 1 : AUTO_DETECT_MAX_SHEETS;
        for (int currentSheet = 0; currentSheet < sheetLimit; currentSheet++) {
            for (int titleRow = 1; titleRow <= AUTO_DETECT_MAX_TITLE_ROWS; titleRow++) {
                AutoParseResult candidate = tryParseFile(file, currentSheet, titleRow, titleRow + 1);
                if (candidate == null || candidate.fields().isEmpty()) {
                    continue;
                }
                if (best == null || scoreAutoParse(candidate) > scoreAutoParse(best)) {
                    best = candidate;
                }
            }
        }
        if (best == null) {
            throw new ServiceException("未能自动识别文件标题行，请检查文件内容");
        }
        return best;
    }

    private AutoParseResult tryParseFile(MultipartFile file, int sheetIndex, int titleRowStart, int dataRowStart) {
        try {
            List<FieldInfo> fields = tableInfoService.parseFile(file, sheetIndex, titleRowStart, dataRowStart);
            return new AutoParseResult(sheetIndex, titleRowStart, dataRowStart, fields);
        } catch (Exception e) {
            return null;
        }
    }

    private int scoreAutoParse(AutoParseResult result) {
        int fieldScore = result.fields().size() * 100;
        int sampleScore = result.fields().stream()
            .mapToInt(field -> field.getDataType() == null ? 0 : 3)
            .sum();
        return fieldScore + sampleScore - result.titleRowStart();
    }

    private List<FieldInfo> normalizeFields(List<FieldInfo> fields) {
        List<FieldInfo> result = new ArrayList<>();
        Set<String> usedNames = new HashSet<>();
        int index = 1;
        for (FieldInfo input : fields) {
            if (input == null) {
                continue;
            }
            FieldInfo field = new FieldInfo();
            String display = StrUtil.blankToDefault(input.getFieldDisplay(), input.getFieldName());
            field.setFieldDisplay(display);
            field.setFieldName(uniqueFieldName(normalizeIdentifier(input.getFieldName(), "col_" + index), usedNames, index));
            field.setDataType(input.getDataType());
            field.setCellIndex(input.getCellIndex());
            field.setWidth(input.getWidth());
            field.setIsUnique(Boolean.TRUE.equals(input.getIsUnique()));
            field.setIsShow(input.getIsShow() == null || input.getIsShow());
            field.setIsNotNull(Boolean.TRUE.equals(input.getIsNotNull()));
            field.setFieldAttribute(input.getFieldAttribute() == null ? FieldAttributeEnum.NORMAL : input.getFieldAttribute());
            field.setSysIdentifier(false);
            result.add(field);
            index++;
        }
        return result;
    }

    private String uniqueFieldName(String candidate, Set<String> usedNames, int index) {
        String value = RESERVED_FIELDS.contains(candidate) ? "col_" + index : candidate;
        String base = value;
        int suffix = 2;
        while (!usedNames.add(value)) {
            value = base + "_" + suffix++;
        }
        return value;
    }

    private String normalizeIdentifier(String value, String fallback) {
        String normalized = value == null ? "" : Normalizer.normalize(value, Normalizer.Form.NFKD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9_]", "_")
            .replaceAll("_+", "_")
            .replaceAll("^_+|_+$", "");
        if (StrUtil.isBlank(normalized) || !normalized.matches("^[a-z].*")) {
            normalized = fallback;
        }
        if (normalized.length() > 60) {
            normalized = normalized.substring(0, 60).replaceAll("_+$", "");
        }
        if (!SQL_IDENTIFIER.matcher(normalized).matches()) {
            normalized = fallback;
        }
        return normalized;
    }

    private Path storeFile(String conversationId, MultipartFile file, String originalFilename) {
        String tenantCode = StrUtil.blankToDefault(TenantContext.getTenantCode(), "default");
        String extension = extensionOf(originalFilename);
        Path dir = Path.of(System.getProperty("user.dir"), "uploads", "ai-business-chat", tenantCode, conversationId);
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(IdUtil.fastSimpleUUID() + extension);
            Files.copy(file.getInputStream(), target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return target;
        } catch (IOException e) {
            throw new ServiceException("保存上传文件失败：" + e.getMessage());
        }
    }

    private void validateFileName(String originalFilename) {
        String extension = extensionOf(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ServiceException("仅支持 CSV/XLS/XLSX 文件");
        }
    }

    private String extensionOf(String filename) {
        int index = filename == null ? -1 : filename.lastIndexOf('.');
        if (index < 0) {
            return "";
        }
        return filename.substring(index).toLowerCase(Locale.ROOT);
    }

    private String fileBaseName(String filename) {
        if (StrUtil.isBlank(filename)) {
            return "upload_table";
        }
        int slash = Math.max(filename.lastIndexOf('/'), filename.lastIndexOf('\\'));
        String name = slash >= 0 ? filename.substring(slash + 1) : filename;
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    private String displayNameFromFile(String filename) {
        return StrUtil.blankToDefault(fileBaseName(filename), "上传数据");
    }

    private DedupStrategyEnum parseDedupStrategy(String value) {
        if (StrUtil.isBlank(value)) {
            return DedupStrategyEnum.NONE;
        }
        try {
            return DedupStrategyEnum.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ServiceException("不支持的去重策略：" + value);
        }
    }

    private DataProcessTypeEnum parseDataProcessType(String value) {
        if (StrUtil.isBlank(value)) {
            return DataProcessTypeEnum.SKIP;
        }
        try {
            return DataProcessTypeEnum.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ServiceException("不支持的数据处理方式：" + value);
        }
    }

    private String chatWithSnailAi(BusinessAiConversation conversation, String content) {
        SnailAiChatContext chatContext = ensureSnailAiChatContext(conversation);
        OpenApiChatRequest request = new OpenApiChatRequest();
        request.setAgentId(chatContext.agentId());
        request.setOpenId(chatContext.openId());
        request.setConversationId(chatContext.snailConversationId());
        request.setContent(content);
        request.setTimeout(120000L);

        OpenApiChatSyncResponse response = requireSuccess(snailAiOpenApiClient.chatSync(request), "调用 SnailAI 聊天接口");
        if (StrUtil.isNotBlank(response.getConversationId())
            && !Objects.equals(response.getConversationId(), conversation.getSnailConversationId())) {
            conversation.setSnailConversationId(response.getConversationId());
            conversationMapper.updateById(conversation);
        }
        return StrUtil.blankToDefault(response.getContent(), "SnailAI 未返回内容");
    }

    private SnailAiChatContext createSnailAiChatContext(String title) {
        OpenApiUserVO user = ensureOpenApiUser();
        OpenApiAgentVO agent = resolveDefaultAgent(user.getOpenId());
        OpenApiConversationVO conversation = createSnailConversation(user.getOpenId(), agent.getId(), title);
        return new SnailAiChatContext(
            user.getOpenId(),
            agent.getId(),
            conversation.getConversationId(),
            StrUtil.blankToDefault(conversation.getTitle(), title),
            agent.getGreeting()
        );
    }

    private SnailAiChatContext ensureSnailAiChatContext(BusinessAiConversation conversation) {
        OpenApiUserVO user = ensureOpenApiUser();
        Long agentId = conversation.getSnailAgentId();
        boolean changed = false;
        if (agentId == null) {
            agentId = resolveDefaultAgent(user.getOpenId()).getId();
            conversation.setSnailAgentId(agentId);
            changed = true;
        }

        if (StrUtil.isBlank(conversation.getSnailConversationId())
            || !Objects.equals(conversation.getSnailOpenId(), user.getOpenId())) {
            OpenApiConversationVO snailConversation = createSnailConversation(user.getOpenId(), agentId, conversation.getTitle());
            conversation.setSnailOpenId(user.getOpenId());
            conversation.setSnailConversationId(snailConversation.getConversationId());
            conversationMapper.updateById(conversation);
        } else if (changed) {
            conversationMapper.updateById(conversation);
        }

        return new SnailAiChatContext(
            user.getOpenId(),
            conversation.getSnailAgentId(),
            conversation.getSnailConversationId(),
            conversation.getTitle(),
            null
        );
    }

    private OpenApiUserVO ensureOpenApiUser() {
        Long userId = LoginHelper.getUserId();
        LoginUser loginUser = LoginHelper.getLoginUser();
        if (loginUser == null || userId == null) {
            throw new ServiceException("当前登录用户为空");
        }

        OpenApiUserRegisterRequest request = new OpenApiUserRegisterRequest();
        request.setExternalId(buildExternalId(userId));
        request.setNickname(loginUser.getNickname());
        return requireSuccess(snailAiOpenApiClient.registerUser(request), "注册 SnailAI OpenAPI 用户");
    }

    private OpenApiAgentVO resolveDefaultAgent(String openId) {
        OpenApiUserQueryRequest userAgentRequest = new OpenApiUserQueryRequest();
        userAgentRequest.setOpenId(openId);
        Result<List<OpenApiAgentVO>> userAgentResult = snailAiOpenApiClient.listUserAgents(userAgentRequest);
        checkResult(userAgentResult, "查询 SnailAI 用户智能体");
        List<OpenApiAgentVO> userAgents = userAgentResult.getData();
        OpenApiAgentVO subscribedAgent = firstAgent(userAgents);
        if (subscribedAgent != null) {
            return subscribedAgent;
        }

        OpenApiAgentQueryRequest agentQueryRequest = new OpenApiAgentQueryRequest();
        agentQueryRequest.setPage(1);
        agentQueryRequest.setSize(20);
        PageResult<List<OpenApiAgentVO>> agentResult = snailAiOpenApiClient.listAgents(agentQueryRequest);
        checkResult(agentResult, "查询 SnailAI 智能体列表");
        OpenApiAgentVO agent = firstAgent(agentResult.getData());
        if (agent == null) {
            throw new ServiceException("当前 SnailAI 应用没有可用智能体");
        }
        return agent;
    }

    private OpenApiAgentVO firstAgent(List<OpenApiAgentVO> agents) {
        if (agents == null || agents.isEmpty()) {
            return null;
        }
        return agents.stream()
            .filter(agent -> agent != null && agent.getId() != null)
            .findFirst()
            .orElse(null);
    }

    private OpenApiConversationVO createSnailConversation(String openId, Long agentId, String title) {
        OpenApiCreateConversationRequest request = new OpenApiCreateConversationRequest();
        request.setOpenId(openId);
        request.setAgentId(agentId);
        request.setTitle(StrUtil.blankToDefault(title, "业务AI会话 " + LocalDateTime.now().format(TITLE_TIME)));
        return requireSuccess(snailAiOpenApiClient.createConversation(request), "创建 SnailAI 会话");
    }

    private String buildFileContextMessage(BusinessAiAttachment attachment, List<FieldInfo> fields, String userContent) {
        StringBuilder builder = new StringBuilder();
        builder.append("用户上传了一个数据文件，请根据你的智能体设定回复，并结合下面的解析结果指导下一步。\n\n")
            .append("文件名：").append(attachment.getOriginalFilename()).append('\n')
            .append("用户说明：").append(userContent).append('\n')
            .append("建议表名：").append(attachment.getSuggestedTableName()).append('\n')
            .append("建议显示名：").append(attachment.getSuggestedTableDisplay()).append('\n')
            .append("字段数量：").append(fields.size()).append('\n')
            .append("字段列表：");
        int max = Math.min(fields.size(), 40);
        for (int i = 0; i < max; i++) {
            FieldInfo field = fields.get(i);
            builder.append("\n- ")
                .append(StrUtil.blankToDefault(field.getFieldDisplay(), field.getFieldName()))
                .append(" / ")
                .append(field.getFieldName())
                .append(" / ")
                .append(field.getDataType());
        }
        if (fields.size() > max) {
            builder.append("\n- ...其余 ").append(fields.size() - max).append(" 个字段已省略");
        }
        builder.append("\n\n系统已在右侧准备建表导入确认区。请提醒用户确认表名、字段类型、唯一键和去重策略后再执行导入。");
        return builder.toString();
    }

    private <T> T requireSuccess(Result<T> result, String action) {
        checkResult(result, action);
        if (result.getData() == null) {
            throw new ServiceException(action + "失败：返回数据为空");
        }
        return result.getData();
    }

    private void checkResult(Result<?> result, String action) {
        if (result == null) {
            throw new ServiceException(action + "失败：返回为空");
        }
        if (result.getStatus() != SNAIL_AI_SUCCESS) {
            throw new ServiceException(action + "失败：" + StrUtil.blankToDefault(result.getMessage(), "未知错误"));
        }
    }

    private String buildExternalId(Long userId) {
        String tenantCode = TenantContext.getTenantCode();
        if (StrUtil.isBlank(tenantCode)) {
            return String.valueOf(userId);
        }
        return tenantCode + ":" + userId;
    }

    private BusinessAiMessage insertMessage(String conversationId,
                                            String role,
                                            String messageType,
                                            String content,
                                            Long attachmentId,
                                            Long actionId,
                                            String metadataJson) {
        BusinessAiMessage message = new BusinessAiMessage();
        message.setConversationId(conversationId);
        message.setRole(role);
        message.setMessageType(messageType);
        message.setContent(content);
        message.setAttachmentId(attachmentId);
        message.setActionId(actionId);
        message.setMetadataJson(metadataJson);
        messageMapper.insert(message);
        return message;
    }

    private void updateConversationMessage(BusinessAiConversation conversation, String lastMessage) {
        conversation.setLastMessage(limitMessage(lastMessage));
        conversationMapper.updateById(conversation);
    }

    private String limitMessage(String value) {
        if (value == null || value.length() <= 500) {
            return value;
        }
        return value.substring(0, 497) + "...";
    }

    private record SnailAiChatContext(String openId,
                                      Long agentId,
                                      String snailConversationId,
                                      String title,
                                      String greeting) {
    }

    private record AutoParseResult(Integer sheetIndex,
                                   Integer titleRowStart,
                                   Integer dataRowStart,
                                   List<FieldInfo> fields) {
    }

    private BusinessAiConversationVo toConversationVo(BusinessAiConversation conversation) {
        return MapstructUtils.convert(conversation, BusinessAiConversationVo.class);
    }

    private BusinessAiAttachmentVo toAttachmentVo(BusinessAiAttachment attachment) {
        BusinessAiAttachmentVo vo = MapstructUtils.convert(attachment, BusinessAiAttachmentVo.class);
        if (vo != null) {
            vo.setFieldInfoList(JsonUtils.parseArray(attachment.getFieldSchemaJson(), FieldInfo.class));
        }
        return vo;
    }

    private BusinessAiActionVo toActionVo(BusinessAiAction action) {
        return MapstructUtils.convert(action, BusinessAiActionVo.class);
    }

    private BusinessAiMessageVo toMessageVo(BusinessAiMessage message) {
        return MapstructUtils.convert(message, BusinessAiMessageVo.class);
    }
}
