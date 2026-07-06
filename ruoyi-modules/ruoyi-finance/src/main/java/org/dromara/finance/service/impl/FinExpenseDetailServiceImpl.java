package org.dromara.finance.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.finance.domain.bo.FinExpenseDetailBo;
import org.dromara.finance.domain.vo.FinExpenseDetailVo;
import org.dromara.finance.mapper.FinExpenseDetailMapper;
import org.dromara.finance.service.IFinExpenseDetailService;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 财务数据明细Service实现
 *
 * @author ZDD
 * @date 2026-07-01
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class FinExpenseDetailServiceImpl implements IFinExpenseDetailService {

    private final FinExpenseDetailMapper detailMapper;

    @Override
    public PageResult<FinExpenseDetailVo> queryPageList(FinExpenseDetailBo bo, PageQuery pageQuery) {
        var page = detailMapper.queryPageList(pageQuery.build(), bo);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public FinExpenseDetailVo queryById(Long detailId) {
        return detailMapper.selectVoById(detailId);
    }

    @Override
    public void export(FinExpenseDetailBo bo, HttpServletResponse response) {
        // TODO: 导出Excel实现（使用ExcelBuilder）
        log.info("导出财务明细");
    }

}
