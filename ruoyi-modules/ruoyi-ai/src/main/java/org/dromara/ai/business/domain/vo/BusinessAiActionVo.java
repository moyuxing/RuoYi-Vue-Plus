package org.dromara.ai.business.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.ai.business.domain.BusinessAiAction;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Business AI action view object.
 */
@Data
@AutoMapper(target = BusinessAiAction.class)
public class BusinessAiActionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String conversationId;

    private Long attachmentId;

    private String actionType;

    private String status;

    private String resultJson;

    private Long tableId;

    private String tableName;

    private String errorMsg;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
