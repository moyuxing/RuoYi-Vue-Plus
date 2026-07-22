package org.dromara.ai.business.domain.bo;

import lombok.Data;
import org.dromara.dataCenter.domain.FieldInfo;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * Confirmed import request from the business AI page.
 */
@Data
public class BusinessAiImportBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String conversationId;

    private Long attachmentId;

    private String tableName;

    private String tableDisplay;

    private String tableNumber;

    private Integer sheetIndex;

    private Integer titleRowStart;

    private Integer dataRowStart;

    private String dedupStrategy;

    private String dataProcessType;

    private String encoding;

    private Long siteId;

    private LocalDate beginDate;

    private LocalDate endDate;

    private List<FieldInfo> fieldInfoList;
}
