package org.dromara.report.service;

/**
 * Vue 代码生成与预览Service接口
 *
 * @author RuoYi
 * @date 2026-07-01
 */
public interface IReportVueCodeService {

    /**
     * 生成独立可预览的HTML文件内容。
     * 包含 Vue CDN + Element Plus CDN + ECharts CDN + 组件代码。
     *
     * @param reportId  报表ID
     * @param vueCode   Vue 组件代码（template + script + style）
     * @return 完整HTML字符串
     */
    String generatePreviewHtml(Long reportId, String vueCode);

    /**
     * 缓存预览HTML并返回访问路径。
     *
     * @param reportId 报表ID
     * @param vueCode  Vue组件代码
     * @return 预览访问URL路径
     */
    String cacheAndGetPreviewUrl(Long reportId, String vueCode);

    /**
     * 获取已缓存的预览HTML。
     *
     * @param reportId 报表ID
     * @return HTML内容
     */
    String getPreviewHtml(Long reportId);

}
