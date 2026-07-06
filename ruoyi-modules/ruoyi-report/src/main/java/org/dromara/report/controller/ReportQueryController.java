package org.dromara.report.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.report.service.IReportQueryService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 报表查询Controller
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/report/query")
public class ReportQueryController extends BaseController {

    private final IReportQueryService queryService;

    /**
     * 执行报表查询（通过报表ID）
     */
    @SaCheckPermission("report:definition:preview")
    @PostMapping("/{reportId}")
    public R<Map<String, Object>> queryByReportId(
        @PathVariable Long reportId,
        @RequestBody(required = false) Map<String, Object> params
    ) {
        return R.ok(queryService.queryByReportId(reportId, params));
    }

    /**
     * 预览查询（不保存，直接传SQL和参数）
     */
    @SaCheckPermission("report:definition:preview")
    @PostMapping("/preview")
    public R<Map<String, Object>> preview(
        @RequestParam String sql,
        @RequestBody(required = false) Map<String, Object> params
    ) {
        return R.ok(queryService.executeQuery(sql, params));
    }

}
