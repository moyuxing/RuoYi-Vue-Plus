package org.dromara.dataCenter.domain.vo;

import lombok.Data;

/**
 * 文件导入结果对象
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Data
public class ImportResult {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 导入总数据条数
     */
    private Integer totalCount;

    /**
     * 成功条数
     */
    private Integer successCount;

    /**
     * 跳过条数（ON CONFLICT DO NOTHING去重时）
     */
    private Integer skipCount;

    public static ImportResult success(Integer totalCount) {
        ImportResult result = new ImportResult();
        result.setSuccess(true);
        result.setTotalCount(totalCount);
        result.setSuccessCount(totalCount);
        result.setSkipCount(0);
        return result;
    }

    public static ImportResult success(Integer totalCount, Integer skipCount) {
        ImportResult result = new ImportResult();
        result.setSuccess(true);
        result.setTotalCount(totalCount);
        result.setSuccessCount(totalCount - skipCount);
        result.setSkipCount(skipCount);
        return result;
    }

    public static ImportResult fail(String errorMsg) {
        ImportResult result = new ImportResult();
        result.setSuccess(false);
        result.setErrorMsg(errorMsg);
        result.setTotalCount(0);
        return result;
    }

    public static ImportResult fail(String errorMsg, Integer totalCount) {
        ImportResult result = new ImportResult();
        result.setSuccess(false);
        result.setErrorMsg(errorMsg);
        result.setTotalCount(totalCount);
        return result;
    }
}
