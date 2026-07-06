package org.dromara.report.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.report.domain.vo.ReportDefinitionVo;
import org.dromara.report.mapper.ReportDefinitionMapper;
import org.dromara.report.service.IReportVueCodeService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Vue 代码生成与预览Service实现。
 * <p>
 * 使用内存缓存存储生成的预览HTML，生产环境可替换为 Redis 或文件存储。
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ReportVueCodeServiceImpl implements IReportVueCodeService {

    private final ReportDefinitionMapper definitionMapper;

    /**
     * 内存缓存：reportId → HTML内容
     */
    private final Map<Long, String> previewCache = new ConcurrentHashMap<>();

    /**
     * HTML模板：CDN 版本的 Vue 3 + Element Plus + ECharts
     */
    private static final String HTML_TEMPLATE = """
        <!DOCTYPE html>
        <html lang="zh-CN">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>报表预览 - {TITLE}</title>
            <!-- Element Plus CSS -->
            <link rel="stylesheet" href="https://unpkg.com/element-plus/dist/index.css">
            <style>
                * { margin: 0; padding: 0; box-sizing: border-box; }
                body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f5f7fa; padding: 20px; }
                .preview-header { margin-bottom: 16px; display: flex; align-items: center; gap: 12px; }
                .preview-header h2 { font-size: 18px; color: #303133; }
                .preview-header .el-tag { font-size: 12px; }
                .preview-body { background: #fff; border-radius: 8px; padding: 20px; min-height: 400px; }
                .el-table { width: 100%%; }
            </style>
            {EXTRA_STYLE}
        </head>
        <body>
            <div id="app">
                <div class="preview-header">
                    <h2>{TITLE}</h2>
                    <el-tag type="primary" size="small">预览模式</el-tag>
                </div>
                <div class="preview-body" v-loading="loading">
                    <!-- 用户自定义组件渲染区域 -->
                    {COMPONENT_TEMPLATE}
                </div>
            </div>
            <!-- Vue 3 -->
            <script src="https://unpkg.com/vue@3/dist/vue.global.prod.js"><{QQ_TAG}/script>
            <!-- Element Plus -->
            <script src="https://unpkg.com/element-plus"><{QQ_TAG}/script>
            <script src="https://unpkg.com/element-plus/dist/locale/zh-cn.min.js"><{QQ_TAG}/script>
            <!-- ECharts -->
            <script src="https://unpkg.com/echarts@5/dist/echarts.min.js"><{QQ_TAG}/script>
            <script>
                const { createApp, ref, onMounted, computed, watch, nextTick, reactive } = Vue;
                const ElementPlus = window.ElementPlus;
                const ECharts = window.echarts;

                // 模拟 axios 请求
                function request(url, method = 'GET', data) {
                    return new Promise((resolve, reject) => {
                        const xhr = new XMLHttpRequest();
                        xhr.open(method, url);
                        xhr.setRequestHeader('Content-Type', 'application/json');
                        xhr.setRequestHeader('Authorization', 'Bearer ' + (window.__trustedCredential || ''));
                        xhr.onload = () => {
                            if (xhr.status >= 200 && xhr.status < 300) {
                                resolve(JSON.parse(xhr.responseText));
                            } else {
                                reject(new Error(xhr.statusText));
                            }
                        };
                        xhr.onerror = () => reject(new Error('Network error'));
                        xhr.send(data ? JSON.stringify(data) : undefined);
                    });
                }

                // 查询数据API
                async function fetchReportData(reportId, params) {
                    const response = await request('/report/query/' + reportId, 'POST', params || {});
                    return response.data;
                }

                {COMPONENT_SCRIPT}
            <{QQ_TAG}/script>
        </body>
        </html>
        """;

    @Override
    public String generatePreviewHtml(Long reportId, String vueCode) {
        ReportDefinitionVo def = definitionMapper.selectVoById(reportId);
        String title = def != null ? def.getName() : "报表预览";

        // 解析Vue组件代码：提取 template / script / style 三部分
        String template = extractSection(vueCode, "<template>", "</template>");
        String script = extractSection(vueCode, "<script setup lang=\"ts\">", "</script>");
        if (script.isEmpty()) {
            script = extractSection(vueCode, "<script setup>", "</script>");
        }
        if (script.isEmpty()) {
            script = extractSection(vueCode, "<script>", "</script>");
        }
        // 清理TypeScript特有语法，使其能在浏览器JS中运行
        script = cleanupTypeScript(script);
        String extraStyle = extractSection(vueCode, "<style", "</style>");
        if (!extraStyle.isEmpty()) {
            // 提取 style 标签内的内容
            int idx = extraStyle.indexOf('>');
            if (idx >= 0) {
                extraStyle = "<style>" + extraStyle.substring(idx + 1);
            }
        }

        return HTML_TEMPLATE
            .replace("{TITLE}", title)
            .replace("{TITLE}", title)
            .replace("{EXTRA_STYLE}", extraStyle)
            .replace("{COMPONENT_TEMPLATE}", template)
            .replace("{COMPONENT_SCRIPT}", script)
            .replace("{QQ_TAG}", "")
            .replace("<{QQ_TAG}/script>", "</script>");
    }

    @Override
    public String cacheAndGetPreviewUrl(Long reportId, String vueCode) {
        String html = generatePreviewHtml(reportId, vueCode);
        previewCache.put(reportId, html);
        log.info("预览HTML已缓存: reportId={}, size={} bytes", reportId, html.length());
        return "/report/preview-html/" + reportId;
    }

    @Override
    public String getPreviewHtml(Long reportId) {
        String html = previewCache.get(reportId);
        if (html == null) {
            // 尝试重新生成一个基础预览
            ReportDefinitionVo def = definitionMapper.selectVoById(reportId);
            if (def == null) {
                return "<html><body><h2>报表不存在</h2></body></html>";
            }
            html = generatePreviewHtml(reportId, def.getRenderConfig() != null ? def.getRenderConfig() : "");
            previewCache.put(reportId, html);
        }
        return html;
    }

    /**
     * 提取Vue SFC中指定标签内的内容
     */
    private String extractSection(String code, String openTag, String closeTag) {
        int start = code.indexOf(openTag);
        if (start < 0) return "";
        start += openTag.length();
        int end = code.indexOf(closeTag, start);
        if (end < 0) return code.substring(start);
        return code.substring(start, end).trim();
    }

    /**
     * 清理TypeScript语法使其兼容浏览器JS
     */
    private String cleanupTypeScript(String code) {
        if (code.isEmpty()) return code;
        // 移除类型注解（简单的处理）
        code = code.replaceAll(": Ref<\\w+>", "");
        code = code.replaceAll(": ComputedRef<\\w+>", "");
        code = code.replaceAll(": string\\b(?!\\s*[=)])", "");
        code = code.replaceAll(": number\\b(?!\\s*[=)])", "");
        code = code.replaceAll(": boolean\\b(?!\\s*[=)])", "");
        code = code.replaceAll(": any\\b(?!\\s*[=)])", "");
        code = code.replaceAll(": Record<[^>]+>", "");
        // defineOptions → 删除
        code = code.replaceAll("defineOptions\\(\\{[^}]*\\}\\);?", "");
        return code;
    }

}
