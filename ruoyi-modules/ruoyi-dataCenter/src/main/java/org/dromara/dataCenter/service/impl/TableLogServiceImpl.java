package org.dromara.dataCenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.dataCenter.domain.TableLog;
import org.dromara.dataCenter.domain.bo.TableLogBo;
import org.dromara.dataCenter.domain.vo.TableLogVo;
import org.dromara.dataCenter.mapper.TableLogMapper;
import org.dromara.dataCenter.service.ITableLogService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 导入日志Service实现
 *
 * @author ZDD
 * @date 2026-07-01
 */
@RequiredArgsConstructor
@Service
public class TableLogServiceImpl implements ITableLogService {

    private final TableLogMapper baseMapper;

    @Override
    public PageResult<TableLogVo> queryPageList(TableLogBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<TableLog> lqw = Wrappers.<TableLog>lambdaQuery()
            .eq(bo.getTableId() != null, TableLog::getTableId, bo.getTableId())
            .eq(bo.getStatus() != null, TableLog::getStatus, bo.getStatus())
            .orderByDesc(TableLog::getCreateTime);
        Page<TableLogVo> page = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public TableLogVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public Boolean insertByBo(TableLogBo bo) {
        TableLog add = MapstructUtils.convert(bo, TableLog.class);
        return baseMapper.insert(add) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(List<Long> ids, Boolean isValid) {
        return baseMapper.deleteByIds(ids) > 0;
    }
}
