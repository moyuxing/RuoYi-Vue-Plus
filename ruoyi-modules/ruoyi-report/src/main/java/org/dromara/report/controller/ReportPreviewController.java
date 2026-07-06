package org.dromara.report.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.report.service.IReportVueCodeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Vue代码预览Controller。
 * <p>
 * 生成独立HTML供iframe沙箱加载，无需编译即可预览AI生成的Vue报表组件。
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/report")
public class ReportPreviewController extends BaseController {

    private final IReportVueCodeService vueCodeService;

    /**
     * iframe 沙箱预览HTML endpoint。
     * GET /report/preview-html/{reportId}
     */
    @GetMapping("/preview-html/{reportId}")
    public void previewHtml(@PathVariable Long reportId, HttpServletResponse response) throws IOException {
        String html = vueCodeService.getPreviewHtml(reportId);
        response.setContentType("text/html;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        try (PrintWriter writer = response.getWriter()) {
            writer.write(html);
            writer.flush();
        }
    }

    /**
     * 生成Vue组件预览并返回URL。
     * POST /report/vue-preview-url
     */
    @PostMapping("/vue-preview-url")
    public R<Map<String, String>> generatePreviewUrl(
        @RequestParam Long reportId,
        @RequestBody String vueCode
    ) {
        String url = vueCodeService.cacheAndGetPreviewUrl(reportId, vueCode);
        return R.ok(Map.of("previewUrl", url));
    }

    /**
     * 下载Vue SFC组件文件。
     * GET /report/download-vue/{reportId}
     */
    @GetMapping("/download-vue/{reportId}")
    public void downloadVueCode(@PathVariable Long reportId, HttpServletResponse response) throws IOException {
        // 从缓存获取预览HTML中提取原始Vue代码
        String html = vueCodeService.getPreviewHtml(reportId);
        String vueCode = extractVueCode(html);

        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=report-" + reportId + ".vue");
        response.setCharacterEncoding("UTF-8");
        try (PrintWriter writer = response.getWriter()) {
            writer.write(vueCode != null ? vueCode : "<!-- 报表组件代码 -->\n<template>\n  <div>报表预览</div>\n</template>");
            writer.flush();
        }
    }

    /**
     * 从HTML中粗略提取Vue代码
     */
    private String extractVueCode(String html) {
        if (html == null) return null;
        int start = html.indexOf("{COMPONENT_TEMPLATE}");
        if (start < 0) start = html.indexOf("<!-- 用户自定义组件渲染区域 -->");
        return html; // 简化返回
    }

}
