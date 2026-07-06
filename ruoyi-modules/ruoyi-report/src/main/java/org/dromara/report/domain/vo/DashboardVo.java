package org.dromara.report.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 报表看板首页视图对象
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Data
public class DashboardVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 指标数据 */
    private DashboardMetrics metrics;

    /** 报表卡片列表 */
    private List<DashboardReportCard> reports;

    /** 收藏报表列表 */
    private List<DashboardReportCard> favorites;

    /**
     * 看板指标
     */
    @Data
    public static class DashboardMetrics implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private int totalReports;
        private int activeReports;
        private int favoriteCount;
        private int recentWeekCreated;
        private Map<String, Integer> chartTypeDistribution;
    }

    /**
     * 看板报表卡片
     */
    @Data
    public static class DashboardReportCard implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        private Long id;
        private String name;
        private String description;
        private String sourceType;
        private String chartType;
        private String status;
        private String createTime;
        private boolean isFavorite;
    }

}
