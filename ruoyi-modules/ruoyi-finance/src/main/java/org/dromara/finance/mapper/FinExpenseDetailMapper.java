package org.dromara.finance.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.finance.domain.FinExpenseDetail;
import org.dromara.finance.domain.bo.FinExpenseDetailBo;
import org.dromara.finance.domain.vo.FinExpenseDetailVo;

import java.util.List;

/**
 * 财务数据明细Mapper
 *
 * @author ZDD
 * @date 2026-07-01
 */
public interface FinExpenseDetailMapper extends BaseMapperPlus<FinExpenseDetail, FinExpenseDetailVo> {

    /**
     * 分页查询财务明细（含关联名称）
     */
    Page<FinExpenseDetailVo> queryPageList(@Param("page") Page<FinExpenseDetailVo> page, @Param("bo") FinExpenseDetailBo bo);

    /**
     * 导出财务明细列表
     */
    List<FinExpenseDetailVo> exportList(@Param("bo") FinExpenseDetailBo bo);

}
