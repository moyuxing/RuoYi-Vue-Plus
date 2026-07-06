package org.dromara.dataCenter.utils;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import org.dromara.dataCenter.domain.FieldInfo;
import org.dromara.dataCenter.domain.enums.DataTypeEnum;
import org.dromara.dataCenter.domain.vo.FieldInfoVo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 字段信息工具类
 * 提供字段类型推断、类型转换、默认字段生成等功能
 *
 * @author ZDD
 * @date 2026-07-01
 */
public class FieldInfoUtil {

    /**
     * 将列名和样本数据转换为FieldInfo
     * 自动推断数据类型
     */
    public static FieldInfo convert2FieldInfo(String titleName, int index, List<Object> samples) {
        FieldInfo fieldInfo = new FieldInfo();
        fieldInfo.setFieldName(titleName);
        fieldInfo.setFieldDisplay(titleName);
        fieldInfo.setDataType(inferDataType(samples));
        fieldInfo.setCellIndex(index);
        fieldInfo.setIsShow(true);
        fieldInfo.setWidth(fieldInfo.getDataType() == DataTypeEnum.STRING ? 255 : null);
        return fieldInfo;
    }

    /**
     * 根据采样数据推断字段数据类型
     * 采样多行数据，取最宽泛的类型
     */
    public static DataTypeEnum inferDataType(List<Object> samples) {
        if (samples == null || samples.isEmpty()) {
            return DataTypeEnum.STRING;
        }

        // 过滤掉null和空字符串
        List<Object> validSamples = samples.stream()
            .filter(Objects::nonNull)
            .filter(v -> !(v instanceof String && StrUtil.isBlank((String) v)))
            .toList();

        if (validSamples.isEmpty()) {
            return DataTypeEnum.STRING;
        }

        boolean allInt = true;
        boolean allDecimal = true;
        boolean allDate = true;
        boolean allDateTime = true;
        boolean allBoolean = true;

        for (Object val : validSamples) {
            String strVal = val.toString().trim();

            // 超过10位的纯数字视为字符串（防止订单号被误判为数字）
            if (strVal.matches("^\\d{11,}$")) {
                return DataTypeEnum.STRING;
            }

            if (!strVal.matches("^-?\\d+$")) {
                allInt = false;
            }
            if (!strVal.matches("^-?\\d+\\.\\d+$") && !strVal.matches("^-?\\d+$")) {
                allDecimal = false;
            }
            if (!strVal.matches("^\\d{4}-\\d{2}-\\d{2}$") && !strVal.matches("^\\d{4}/\\d{2}/\\d{2}$")
                && !strVal.matches("^\\d{8}$")) {
                allDate = false;
            }
            if (!strVal.matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$")
                && !strVal.matches("^\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}:\\d{2}$")) {
                allDateTime = false;
            }
            if (!"true".equalsIgnoreCase(strVal) && !"false".equalsIgnoreCase(strVal)
                && !"0".equals(strVal) && !"1".equals(strVal)
                && !"是".equals(strVal) && !"否".equals(strVal)) {
                allBoolean = false;
            }
        }

        if (allBoolean && validSamples.size() >= 2) return DataTypeEnum.STRING; // 布尔类型存为字符串更灵活
        if (allInt) return DataTypeEnum.LONG;
        if (allDecimal) return DataTypeEnum.BIG_DECIMAL;
        if (allDateTime) return DataTypeEnum.DATETIME;
        if (allDate) return DataTypeEnum.DATE;
        return DataTypeEnum.STRING;
    }

    /**
     * 根据单个值推断类型（简化版）
     */
    public static DataTypeEnum matchDataType(Object val) {
        if (val instanceof Integer || val instanceof Long) {
            return DataTypeEnum.LONG;
        } else if (val instanceof Float || val instanceof Double || val instanceof BigDecimal) {
            return DataTypeEnum.BIG_DECIMAL;
        } else if (val instanceof DateTime || val instanceof LocalDateTime) {
            return DataTypeEnum.DATETIME;
        }
        return DataTypeEnum.STRING;
    }

    /**
     * 根据数据类型和字段信息获取建表SQL中的类型字符串
     */
    public static String getDataTypeStr(FieldInfo fieldInfo) {
        if (fieldInfo.getDataType() == DataTypeEnum.STRING) {
            int width = fieldInfo.getWidth() != null ? fieldInfo.getWidth() : 255;
            return "VARCHAR(" + width + ")";
        }
        return fieldInfo.getDataType().name;
    }

    /**
     * 获取动态表的默认系统字段
     */
    public static List<FieldInfo> getDefaultFieldInfos() {
        List<FieldInfo> fieldInfos = new ArrayList<>();

        FieldInfo id = new FieldInfo();
        id.setFieldName("id");
        id.setFieldDisplay("ID");
        id.setDataType(DataTypeEnum.LONG);
        id.setSysIdentifier(true);
        id.setIsShow(false);
        fieldInfos.add(id);

        FieldInfo batchNo = new FieldInfo();
        batchNo.setFieldName("batch_no");
        batchNo.setFieldDisplay("批次号");
        batchNo.setDataType(DataTypeEnum.STRING);
        batchNo.setWidth(32);
        batchNo.setSysIdentifier(true);
        batchNo.setIsShow(true);
        fieldInfos.add(batchNo);

        FieldInfo siteId = new FieldInfo();
        siteId.setFieldName("site_id");
        siteId.setFieldDisplay("店铺ID");
        siteId.setDataType(DataTypeEnum.LONG);
        siteId.setSysIdentifier(true);
        siteId.setIsShow(false);
        fieldInfos.add(siteId);

        FieldInfo importTime = new FieldInfo();
        importTime.setFieldName("import_time");
        importTime.setFieldDisplay("导入时间");
        importTime.setDataType(DataTypeEnum.DATETIME);
        importTime.setSysIdentifier(true);
        importTime.setIsShow(false);
        fieldInfos.add(importTime);

        FieldInfo createTime = new FieldInfo();
        createTime.setFieldName("create_time");
        createTime.setFieldDisplay("创建时间");
        createTime.setDataType(DataTypeEnum.DATETIME);
        createTime.setSysIdentifier(true);
        createTime.setIsShow(false);
        fieldInfos.add(createTime);

        FieldInfo updateTime = new FieldInfo();
        updateTime.setFieldName("update_time");
        updateTime.setFieldDisplay("更新时间");
        updateTime.setDataType(DataTypeEnum.DATETIME);
        updateTime.setSysIdentifier(true);
        updateTime.setIsShow(false);
        fieldInfos.add(updateTime);

        FieldInfo period = new FieldInfo();
        period.setFieldName("period");
        period.setFieldDisplay("期间");
        period.setDataType(DataTypeEnum.STRING);
        period.setWidth(7);
        period.setSysIdentifier(true);
        period.setIsShow(true);
        fieldInfos.add(period);

        return fieldInfos;
    }

    /**
     * 根据DataTypeEnum转换值
     */
    public static Object convertVal(DataTypeEnum dataType, Object value) {
        if (value == null) {
            return null;
        }
        Object val;
        if (dataType == DataTypeEnum.INT || dataType == DataTypeEnum.LONG) {
            val = Convert.convert(Long.class, value);
        } else if (dataType == DataTypeEnum.DOUBLE || dataType == DataTypeEnum.BIG_DECIMAL) {
            val = Convert.convert(BigDecimal.class, value, BigDecimal.ZERO);
        } else if (dataType == DataTypeEnum.DATE) {
            val = Convert.convert(LocalDate.class, value, null);
        } else if (dataType == DataTypeEnum.DATETIME) {
            val = Convert.convert(LocalDateTime.class, value, null);
        } else if (dataType == DataTypeEnum.BOOLEAN) {
            val = Convert.convert(Boolean.class, value, null);
        } else {
            val = Convert.convert(String.class, value, null);
        }
        return val;
    }

    /**
     * 从日期字符串中提取年月（yyyy-MM格式）
     * 支持: yyyy-MM / yyyy-MM-dd / yyyy-MM-dd HH:mm:ss / yyyy/MM/dd / yyyyMMdd
     */
    public static String extractYearMonth(String dateStr) {
        if (StrUtil.isBlank(dateStr)) {
            return null;
        }
        String trimmed = dateStr.trim();
        // 已经是yyyy-MM格式
        if (trimmed.matches("^\\d{4}-\\d{2}$")) {
            return trimmed;
        }
        // yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss
        if (trimmed.matches("^\\d{4}-\\d{2}.*$")) {
            return trimmed.substring(0, 7);
        }
        // yyyy/MM/dd
        if (trimmed.matches("^\\d{4}/\\d{2}.*$")) {
            return trimmed.substring(0, 4) + "-" + trimmed.substring(5, 7);
        }
        // yyyyMMdd
        if (trimmed.matches("^\\d{8}$")) {
            return trimmed.substring(0, 4) + "-" + trimmed.substring(4, 6);
        }
        return null;
    }

    /**
     * 判断两个字段信息是否有差异
     */
    public static boolean isDiff(FieldInfo fieldInfo, FieldInfoVo fieldInfoVo) {
        return !StrUtil.equals(fieldInfo.getFieldName(), fieldInfoVo.getFieldName())
            || fieldInfoVo.getDataType() != fieldInfo.getDataType()
            || !Objects.equals(fieldInfo.getWidth(), fieldInfoVo.getWidth());
    }
}
