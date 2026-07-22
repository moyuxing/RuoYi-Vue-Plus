package org.dromara.ai.business.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * File attached to a business AI conversation.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ai_business_attachment")
public class BusinessAiAttachment extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private String conversationId;

    private String originalFilename;

    private String contentType;

    private Long fileSize;

    private String storagePath;

    private Integer sheetIndex;

    private Integer titleRowStart;

    private Integer dataRowStart;

    private String parseStatus;

    private String fieldSchemaJson;

    private String suggestedTableName;

    private String suggestedTableDisplay;

    private Long tableId;

    private String tableName;

    private String errorMsg;
}
