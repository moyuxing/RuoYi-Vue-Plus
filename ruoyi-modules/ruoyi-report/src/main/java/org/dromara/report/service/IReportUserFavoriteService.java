package org.dromara.report.service;

import java.util.Set;

/**
 * 用户报表收藏Service接口
 *
 * @author RuoYi
 * @date 2026-07-01
 */
public interface IReportUserFavoriteService {

    /**
     * 获取当前用户收藏的报表ID集合
     */
    Set<Long> getUserFavoriteIds();

    /**
     * 切换收藏状态
     *
     * @param reportId 报表ID
     * @return 操作后的收藏状态（true=已收藏，false=已取消）
     */
    boolean toggleFavorite(Long reportId);

    /**
     * 判断当前用户是否收藏了指定报表
     */
    boolean isFavorite(Long reportId);

}
