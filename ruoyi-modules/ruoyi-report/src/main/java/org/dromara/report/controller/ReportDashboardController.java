package org.dromara.report.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.report.domain.vo.DashboardVo;
import org.dromara.report.domain.vo.DashboardVo.DashboardMetrics;
import org.dromara.report.domain.vo.DashboardVo.DashboardReportCard;
import org.dromara.report.domain.vo.ReportDefinitionVo;
import org.dromara.report.service.IReportDefinitionService;
import org.dromara.report.service.IReportUserFavoriteService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报表看板Controller
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/report/dashboard")
public class ReportDashboardController extends BaseController {

    private final IReportDefinitionService definitionService;
    private final IReportUserFavoriteService favoriteService;

    /**
     * 获取看板首页数据
     * GET /report/dashboard
     */
    @SaCheckPermission("report:dashboard:query")
    @GetMapping
    public R<DashboardVo> getDashboard() {
        // 查询全部报表
        List<ReportDefinitionVo> allReports = definitionService.queryList(null);
        Set<Long> favoriteIds = favoriteService.getUserFavoriteIds();

        DashboardVo vo = new DashboardVo();
        vo.setMetrics(buildMetrics(allReports, favoriteIds));
        vo.setReports(buildReportCards(allReports, favoriteIds));
        vo.setFavorites(buildFavorites(allReports, favoriteIds));

        return R.ok(vo);
    }

    /**
     * 切换收藏状态
     * POST /report/dashboard/favorite/toggle/{reportId}
     */
    @SaCheckPermission("report:dashboard:query")
    @PostMapping("/favorite/toggle/{reportId}")
    public R<Map<String, Object>> toggleFavorite(@PathVariable Long reportId) {
        boolean isFavorite = favoriteService.toggleFavorite(reportId);
        return R.ok(Map.of(
            "reportId", reportId,
            "isFavorite", isFavorite,
            "message", isFavorite ? "已收藏" : "已取消收藏"
        ));
    }

    /**
     * 构建指标数据
     */
    private DashboardMetrics buildMetrics(List<ReportDefinitionVo> reports, Set<Long> favoriteIds) {
        DashboardMetrics metrics = new DashboardMetrics();

        metrics.setTotalReports(reports.size());
        metrics.setActiveReports((int) reports.stream().filter(r -> "0".equals(r.getStatus())).count());
        metrics.setFavoriteCount(favoriteIds.size());

        // 最近一周创建数
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
        metrics.setRecentWeekCreated((int) reports.stream()
            .filter(r -> r.getCreateTime() != null && r.getCreateTime().isAfter(oneWeekAgo))
            .count());

        // 图表类型分布
        Map<String, Integer> chartDist = reports.stream()
            .collect(Collectors.groupingBy(
                r -> r.getChartType() != null ? r.getChartType() : "TABLE",
                Collectors.summingInt(e -> 1)
            ));
        metrics.setChartTypeDistribution(chartDist);

        return metrics;
    }

    /**
     * 构建报表卡片列表（全部报表，按创建时间倒序）
     */
    private List<DashboardReportCard> buildReportCards(List<ReportDefinitionVo> reports, Set<Long> favoriteIds) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return reports.stream()
            .sorted(Comparator.comparing(ReportDefinitionVo::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
            .map(r -> toCard(r, favoriteIds, fmt))
            .collect(Collectors.toList());
    }

    /**
     * 构建收藏列表
     */
    private List<DashboardReportCard> buildFavorites(List<ReportDefinitionVo> reports, Set<Long> favoriteIds) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return reports.stream()
            .filter(r -> favoriteIds.contains(r.getId()))
            .sorted(Comparator.comparing(ReportDefinitionVo::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
            .map(r -> toCard(r, favoriteIds, fmt))
            .collect(Collectors.toList());
    }

    /**
     * 转换为卡片对象
     */
    private DashboardReportCard toCard(ReportDefinitionVo r, Set<Long> favoriteIds, DateTimeFormatter fmt) {
        DashboardReportCard card = new DashboardReportCard();
        card.setId(r.getId());
        card.setName(r.getName());
        card.setDescription(r.getDescription());
        card.setSourceType(r.getSourceType());
        card.setChartType(r.getChartType());
        card.setStatus(r.getStatus());
        card.setCreateTime(r.getCreateTime() != null ? r.getCreateTime().format(fmt) : null);
        card.setFavorite(favoriteIds.contains(r.getId()));
        return card;
    }

}
