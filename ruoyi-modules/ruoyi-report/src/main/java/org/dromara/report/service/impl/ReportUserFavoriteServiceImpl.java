package org.dromara.report.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.report.domain.ReportUserFavorite;
import org.dromara.report.mapper.ReportUserFavoriteMapper;
import org.dromara.report.service.IReportUserFavoriteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户报表收藏Service实现
 *
 * @author RuoYi
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ReportUserFavoriteServiceImpl implements IReportUserFavoriteService {

    private final ReportUserFavoriteMapper baseMapper;

    @Override
    public Set<Long> getUserFavoriteIds() {
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            return Collections.emptySet();
        }
        List<ReportUserFavorite> list = baseMapper.selectList(
            new LambdaQueryWrapper<ReportUserFavorite>()
                .eq(ReportUserFavorite::getUserId, userId)
        );
        return list.stream().map(ReportUserFavorite::getReportId).collect(Collectors.toSet());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleFavorite(Long reportId) {
        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            return false;
        }

        List<ReportUserFavorite> existing = baseMapper.selectList(
            new LambdaQueryWrapper<ReportUserFavorite>()
                .eq(ReportUserFavorite::getUserId, userId)
                .eq(ReportUserFavorite::getReportId, reportId)
        );

        if (CollUtil.isNotEmpty(existing)) {
            // 已收藏 → 取消收藏
            baseMapper.deleteByIds(existing.stream().map(ReportUserFavorite::getId).collect(Collectors.toList()));
            return false;
        } else {
            // 未收藏 → 添加收藏
            ReportUserFavorite favorite = new ReportUserFavorite();
            favorite.setUserId(userId);
            favorite.setReportId(reportId);
            baseMapper.insert(favorite);
            return true;
        }
    }

    @Override
    public boolean isFavorite(Long reportId) {
        return getUserFavoriteIds().contains(reportId);
    }

}
