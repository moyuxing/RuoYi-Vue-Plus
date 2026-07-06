package org.dromara.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.report.domain.ReportDefinition;
import org.dromara.report.domain.bo.ReportDefinitionBo;
import org.dromara.report.domain.vo.ReportDefinitionVo;
import org.dromara.report.mapper.ReportDefinitionMapper;
import org.dromara.report.service.IReportDefinitionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class ReportDefinitionServiceImpl implements IReportDefinitionService {

    private final ReportDefinitionMapper baseMapper;

    @Override
    public ReportDefinitionVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public PageResult<ReportDefinitionVo> queryPageList(ReportDefinitionBo bo, PageQuery pageQuery) {
        Page<ReportDefinitionVo> page = baseMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<ReportDefinitionVo> queryList(ReportDefinitionBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<ReportDefinition> buildQueryWrapper(ReportDefinitionBo bo) {
        LambdaQueryWrapper<ReportDefinition> lqw = Wrappers.lambdaQuery();
        if (bo == null) {
            return lqw.orderByDesc(ReportDefinition::getCreateTime);
        }
        lqw.like(StringUtils.isNotBlank(bo.getName()), ReportDefinition::getName, bo.getName());
        lqw.eq(StringUtils.isNotBlank(bo.getSourceType()), ReportDefinition::getSourceType, bo.getSourceType());
        lqw.eq(StringUtils.isNotBlank(bo.getStatus()), ReportDefinition::getStatus, bo.getStatus());
        lqw.orderByDesc(ReportDefinition::getCreateTime);
        return lqw;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(ReportDefinitionBo bo) {
        ReportDefinition add = MapstructUtils.convert(bo, ReportDefinition.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(ReportDefinitionBo bo) {
        ReportDefinition update = MapstructUtils.convert(bo, ReportDefinition.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(ReportDefinition entity) {
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 预留业务校验：例如已发布报表、被收藏报表是否允许删除。
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

}
