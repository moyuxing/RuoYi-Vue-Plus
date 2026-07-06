package org.dromara.finance.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.finance.domain.bo.FinExpenseDetailBo;
import org.dromara.finance.domain.vo.FinExpenseDetailVo;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 财务数据明细Service接口
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface IFinExpenseDetailService {

    /**
     * 分页查询财务明细
     */
    PageResult<FinExpenseDetailVo> queryPageList(FinExpenseDetailBo bo, PageQuery pageQuery);

    /**
     * 查询单条明细
     */
    FinExpenseDetailVo queryById(Long detailId);

    /**
     * 导出财务明细
     */
    void export(FinExpenseDetailBo bo, HttpServletResponse response);

}
