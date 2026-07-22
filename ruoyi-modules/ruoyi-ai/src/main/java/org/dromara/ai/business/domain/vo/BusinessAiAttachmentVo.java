package org.dromara.ai.business.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.ai.business.domain.BusinessAiAttachment;
import org.dromara.dataCenter.domain.FieldInfo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Business AI attachment view object.
 */
@Data
@AutoMapper(target = BusinessAiAttachment.class)
public class BusinessAiAttachmentVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String conversationId;

    private String originalFilename;

    private String contentType;

    private Long fileSize;

    private Integer sheetIndex;

    private Integer titleRowStart;

    private Integer dataRowStart;

    private String parseStatus;

    private List<FieldInfo> fieldInfoList;

    private String suggestedTableName;

    private String suggestedTableDisplay;

    private Long tableId;

    private String tableName;

    private String errorMsg;

    private LocalDateTime createTime;
}
