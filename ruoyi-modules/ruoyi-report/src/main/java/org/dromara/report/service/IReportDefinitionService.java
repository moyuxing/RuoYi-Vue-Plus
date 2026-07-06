package org.dromara.report.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.report.domain.bo.ReportDefinitionBo;
import org.dromara.report.domain.vo.ReportDefinitionVo;

import java.util.Collection;
import java.util.List;

public interface IReportDefinitionService {

    ReportDefinitionVo queryById(Long id);

    PageResult<ReportDefinitionVo> queryPageList(ReportDefinitionBo bo, PageQuery pageQuery);

    List<ReportDefinitionVo> queryList(ReportDefinitionBo bo);

    Boolean insertByBo(ReportDefinitionBo bo);

    Boolean updateByBo(ReportDefinitionBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
